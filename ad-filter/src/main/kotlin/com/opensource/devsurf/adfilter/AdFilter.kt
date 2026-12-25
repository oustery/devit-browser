package com.opensource.devsurf.adfilter

import java.io.File
import java.net.URI
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/** No Android dependency: the app supplies an adapter for WebView and storage. */
interface FilterContext {
    val filesDir: File
    fun readMetadata(key: String): String?
    fun writeMetadata(key: String, value: String)
    fun enqueueDownload(id: String, url: String)
}
interface FilterWebView { fun evaluateJavascript(source: String); fun addBridge(name: String, bridge: Any) }
data class FilterRequest(val url: String, val method: String = "GET", val headers: Map<String, String> = emptyMap())
enum class RequestType { DOCUMENT, IMAGE, SCRIPT, STYLESHEET, XMLHTTPREQUEST, MEDIA, SUBDOCUMENT, OTHER, PING, WEBSOCKET }

data class RuleWarning(val line: Int, val rule: String, val reason: String)
data class FilterSubscription(val id: String, val name: String, val url: String, val status: String = "Enqueued", val updatedAt: Long = 0)

class AdFilter internal constructor(private val context: FilterContext) {
    @Volatile private var rules: List<FilterRule> = emptyList()
    @Volatile private var custom: List<FilterRule> = emptyList()
    @Volatile private var customEnabled = true
    private var revision = 0
    @Volatile private var effectiveCache: Pair<Int, List<FilterRule>>? = null
    private val bridge = FilterBridge(this)
    private fun bump() { synchronized(this) { revision++ } }
    /** Combined, cached rule list so hot request paths do not rebuild it per request. */
    private fun effective(): List<FilterRule> {
        val current = synchronized(this) { revision to (if (customEnabled) custom else emptyList()) }
        effectiveCache?.takeIf { it.first == current.first }?.let { return it.second }
        val all = current.second + rules
        effectiveCache = current.first to all
        return all
    }
    fun setCustomEnabled(enabled: Boolean) { if (customEnabled != enabled) { customEnabled = enabled; bump() } }
    fun setCustom(text: String): List<RuleWarning> { val parsed = parse(text); custom = parsed.rules; context.writeMetadata("custom", text); bump(); return parsed.warnings }
    fun setSubscriptions(texts: List<String>) { rules = texts.flatMap { parse(it).rules }; bump() }
    fun merge(texts: List<String>, customText: String = context.readMetadata("custom") ?: ""): List<RuleWarning> { val c = parse(customText); custom = c.rules; rules = texts.flatMap { parse(it).rules }; bump(); return c.warnings }
    fun shouldIntercept(request: FilterRequest, documentUrl: String?, type: RequestType = RequestType.OTHER): Boolean = shouldBlock(request.url, documentUrl, type)
    fun shouldBlock(url: String, documentUrl: String?, type: RequestType = RequestType.OTHER): Boolean {
        val doc = documentUrl ?: url
        // Single pass: any matching exception wins, then important, then any other matching rule.
        var important = false
        var generic = false
        for (rule in effective()) {
            if (!rule.matches(url, doc, type)) continue
            if (rule.exception) return false
            if (rule.important) important = true else generic = true
        }
        return important || generic
    }
    fun selectors(documentUrl: String): List<String> { val all = (if (customEnabled) custom else emptyList()) + rules; return all.filter { it.kind == RuleKind.COSMETIC && !it.exception && it.domainApplies(documentUrl) }.mapNotNull { it.selector }.distinct().filter { selector -> all.none { it.kind == RuleKind.COSMETIC && it.exception && it.selector == selector && it.domainApplies(documentUrl) } } }
    fun scriptlets(documentUrl: String): List<Scriptlet> = ((if (customEnabled) custom else emptyList()) + rules).filter { it.kind == RuleKind.SCRIPTLET && it.domainApplies(documentUrl) }.mapNotNull { it.scriptlet }
    fun setupWebView(wv: FilterWebView) { wv.addBridge("ElementHiding", bridge); wv.addBridge("Scriptlet", bridge) }
    fun performScript(wv: FilterWebView, url: String) { wv.evaluateJavascript(cosmeticBundle(url)) }
    fun cosmeticBundle(url: String): String { val selectors = selectors(url); val scriptlets = scriptlets(url); return """(function(){var s=${selectors.joinToString(",", "[", "]") { quote(it) }};function h(){s.forEach(function(x){try{document.querySelectorAll(x).forEach(function(n){n.style.setProperty('display','none','important')})}catch(e){}})};h();if(document.documentElement&&typeof MutationObserver!=='undefined'){new MutationObserver(h).observe(document.documentElement,{childList:true,subtree:true})}var a=${scriptlets.joinToString(",", "[", "]") { quote(it.name) }};a.forEach(function(n){if((n==='setConstant'||n==='adbreak')&&window.ElementHiding)window.ElementHiding.noop();});})();""" }
    fun allRules(): List<String> = (custom + rules).map { it.raw }
    fun loadFiles() { val dir = File(context.filesDir, "adblock/processed"); if (dir.isDirectory) setSubscriptions(dir.listFiles()?.filter { it.extension == "txt" }?.map { it.readText() } ?: emptyList()) }
    fun rawFile(id: String) = File(context.filesDir, "adblock/raw/$id.txt").apply { parentFile?.mkdirs() }
    fun processedFile(id: String) = File(context.filesDir, "adblock/processed/$id.txt").apply { parentFile?.mkdirs() }
    fun enqueue(id: String, url: String) = context.enqueueDownload(id, url)
    companion object {
        @Volatile private var instance: AdFilter? = null
        fun create(context: FilterContext): AdFilter = synchronized(this) { instance ?: AdFilter(context).also { instance = it } }
        fun get(): AdFilter = instance ?: error("AdFilter not initialized")
        fun parse(text: String): ParsedFilter = FilterParser.parse(text)
    }
}

class FilterBridge(private val filter: AdFilter) {
    fun selectors(url: String): String = filter.selectors(url).joinToString("\n")
    fun scriptlets(url: String): String = filter.scriptlets(url).joinToString("\n") { it.name }
    fun noop() = Unit
}

data class Scriptlet(val name: String, val args: List<String> = emptyList())
enum class RuleKind { NETWORK, COSMETIC, SCRIPTLET }
data class ParsedFilter(val rules: List<FilterRule>, val warnings: List<RuleWarning>)
data class FilterRule(val raw: String, val kind: RuleKind, val exception: Boolean = false, val important: Boolean = false, val pattern: Regex? = null, val selector: String? = null, val scriptlet: Scriptlet? = null, val types: Set<RequestType> = emptySet(), val thirdParty: Boolean? = null, val domains: List<String> = emptyList(), val excludedDomains: List<String> = emptyList()) {
    fun domainApplies(url: String): Boolean { val host = host(url); if (domains.isEmpty() && excludedDomains.isEmpty()) return true; if (excludedDomains.any { hostMatches(host, it) }) return false; return domains.isEmpty() || domains.any { hostMatches(host, it) } }
    fun matches(url: String, documentUrl: String, type: RequestType): Boolean {
        if (kind != RuleKind.NETWORK || pattern == null) return false
        if (types.isNotEmpty() && type !in types) return false
        if (!domainApplies(documentUrl)) return false
        if (thirdParty != null && isThirdParty(url, documentUrl) != thirdParty) return false
        return pattern.containsMatchIn(url)
    }
}

object FilterParser {
    private val options = setOf("third-party", "first-party", "image", "script", "stylesheet", "xmlhttprequest", "media", "subdocument", "document", "other", "ping", "websocket", "generichide", "genericblock", "important", "domain", "scriptlet")
    fun parse(text: String): ParsedFilter {
        val rules = mutableListOf<FilterRule>(); val warnings = mutableListOf<RuleWarning>()
        text.lineSequence().forEachIndexed { index, original ->
            val line = original.trim(); if (line.isEmpty() || line.startsWith('!') || line.startsWith('[')) return@forEachIndexed
            try { parseLine(line)?.let(rules::add) } catch (e: IllegalArgumentException) { warnings += RuleWarning(index + 1, line, e.message ?: "invalid") }
        }
        return ParsedFilter(rules, warnings)
    }
    fun parseLine(line: String): FilterRule? {
        if (line.contains("#@#") || line.contains("##") || line.contains("#?#")) {
            val marker = listOf("#@#", "#?#", "##").first { line.contains(it) }; val at = line.indexOf(marker); val dom = line.substring(0, at); val selector = line.substring(at + marker.length); if (selector.isBlank()) throw IllegalArgumentException("empty selector")
            if (selector.startsWith("+js(")) { val inner = selector.removePrefix("+js(").removeSuffix(")"); val parts = inner.split(',').map { it.trim().trim('\'', '"') }; return FilterRule(line, RuleKind.SCRIPTLET, scriptlet = Scriptlet(parts.first(), parts.drop(1)), domains = domains(dom).first, excludedDomains = domains(dom).second) }
            if (marker == "#?#" && selector.contains(":has-text")) return null
            if (selector.contains("$$") || selector.contains("##")) throw IllegalArgumentException("invalid selector")
            val d = domains(dom); return FilterRule(line, RuleKind.COSMETIC, marker == "#@#", selector = selector, domains = d.first, excludedDomains = d.second)
        }
        val exception = line.startsWith("@@"); val body = if (exception) line.removePrefix("@@") else line
        if (body.startsWith("/") && body.endsWith("/")) { val regex = Regex(body.drop(1).dropLast(1)); return FilterRule(line, RuleKind.NETWORK, exception, pattern = regex) }
        val dollar = body.indexOf('$'); val pattern = if (dollar >= 0) body.substring(0, dollar) else body
        if (pattern.isBlank()) throw IllegalArgumentException("empty pattern")
        val opts = if (dollar >= 0) body.substring(dollar + 1).split(',').map { it.trim() } else emptyList()
        val types = mutableSetOf<RequestType>(); var third: Boolean? = null; var important = false; val d = mutableListOf<String>(); val excluded = mutableListOf<String>(); var scriptlet: Scriptlet? = null
        var domainMode = false
        for (opt in opts) { val name = opt.substringBefore('=').lowercase(Locale.ROOT); if (name !in options) { if (domainMode && (opt.startsWith('~') || opt.contains('.') || !opt.contains('='))) { val parsed = domains(opt); d += parsed.first; excluded += parsed.second; continue }; throw IllegalArgumentException("unknown option $name") }; domainMode = name == "domain"; when (name) {
            "third-party" -> third = true; "first-party" -> third = false; "important" -> important = true
            "domain" -> { val parsed = domains(opt.substringAfter('=')); d += parsed.first; excluded += parsed.second }
            "scriptlet" -> scriptlet = Scriptlet(opt.substringAfter('=').trim(), emptyList())
            "generichide", "genericblock" -> Unit
            else -> types += when (name) { "image" -> RequestType.IMAGE; "script" -> RequestType.SCRIPT; "stylesheet" -> RequestType.STYLESHEET; "xmlhttprequest" -> RequestType.XMLHTTPREQUEST; "media" -> RequestType.MEDIA; "subdocument" -> RequestType.SUBDOCUMENT; "document" -> RequestType.DOCUMENT; "other" -> RequestType.OTHER; "ping" -> RequestType.PING; "websocket" -> RequestType.WEBSOCKET; else -> RequestType.OTHER }
        } }
        if (scriptlet != null) return FilterRule(line, RuleKind.SCRIPTLET, exception, important, scriptlet = scriptlet, domains = d, excludedDomains = excluded)
        return FilterRule(line, RuleKind.NETWORK, exception, important, networkRegex(pattern), types = types, thirdParty = third, domains = d, excludedDomains = excluded)
    }
    private fun domains(text: String): Pair<List<String>, List<String>> { val parts = text.split(',', '|').map { it.trim() }.filter { it.isNotEmpty() }; return parts.filterNot { it.startsWith('~') } to parts.filter { it.startsWith('~') }.map { it.removePrefix("~") } }
    private fun networkRegex(pattern: String): Regex {
        var p = pattern; val b = StringBuilder(); var anchorStart = false
        if (p.startsWith("||")) { b.append("^https?://(?:[^/]+\\.)?"); p = p.drop(2); anchorStart = true }
        else if (p.startsWith('|')) { b.append('^'); p = p.drop(1); anchorStart = true }
        var i = 0
        while (i < p.length) { when (p[i]) { '*' -> b.append(".*"); '^' -> b.append("(?:[^a-zA-Z0-9_.%-]|$)"); '|' -> if (i == p.lastIndex) b.append('$') else b.append("\\|"); else -> b.append(Regex.escape(p[i].toString())) }; i++ }
        if (!anchorStart) b.insert(0, ".*")
        return Regex(b.toString(), RegexOption.IGNORE_CASE)
    }
}

fun host(url: String): String = runCatching { URI(url).host?.lowercase(Locale.ROOT) ?: "" }.getOrDefault("")
fun hostMatches(host: String, rule: String): Boolean { val h = host.lowercase(Locale.ROOT); val r = rule.lowercase(Locale.ROOT).removePrefix("."); return h == r || h.endsWith(".$r") }
fun isThirdParty(url: String, document: String): Boolean { val a = host(url); val b = host(document); if (a.isEmpty() || b.isEmpty()) return false; fun base(h: String): String { return h.split('.').takeLast(2).joinToString(".") }; return base(a) != base(b) }
private fun quote(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + "\""
