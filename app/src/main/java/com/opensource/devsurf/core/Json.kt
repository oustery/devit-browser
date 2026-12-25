package com.opensource.devsurf.core

/** Small JSON codec shared by pure logic and Android UI; no external runtime dependency. */
object Json {
    fun stringify(value: Any?): String = when (value) {
        null -> "null"; is String -> quote(value); is Number, is Boolean -> value.toString(); is Map<*, *> -> value.entries.joinToString(",", "{", "}") { quote(it.key.toString()) + ":" + stringify(it.value) }; is Iterable<*> -> value.joinToString(",", "[", "]") { stringify(it) }; is Array<*> -> value.joinToString(",", "[", "]") { stringify(it) }; else -> quote(value.toString())
    }
    fun parse(text: String): Any? = Parser(text).parse()
    fun obj(text: String): Map<String, Any?> = runCatching { (parse(text) as? Map<*, *>)?.entries?.associate { it.key.toString() to it.value } ?: emptyMap<String, Any?>() }.getOrDefault(emptyMap())
    fun list(text: String): List<Any?> = runCatching { (parse(text) as? List<*>)?.toList() ?: emptyList<Any?>() }.getOrDefault(emptyList())
    fun quote(s: String): String = buildString { append('"'); for (c in s) when (c) { '"' -> append("\\\""); '\\' -> append("\\\\"); '\b' -> append("\\b"); '\u000C' -> append("\\f"); '\n' -> append("\\n"); '\r' -> append("\\r"); '\t' -> append("\\t"); else -> if (c.code < 32) append("\\u%04x".format(c.code)) else append(c) }; append('"') }
    private class Parser(private val text: String) {
        var i = 0
        fun parse(): Any? { val v = value(); ws(); if (i != text.length) error("Unexpected JSON at $i"); return v }
        private fun ws() { while (i < text.length && text[i].isWhitespace()) i++ }
        private fun value(): Any? { ws(); if (i >= text.length) error("Unexpected end"); return when (text[i]) { '{' -> obj(); '[' -> arr(); '"' -> string(); 't' -> literal("true", true); 'f' -> literal("false", false); 'n' -> literal("null", null); else -> number() } }
        private fun obj(): Map<String, Any?> { i++; ws(); val out = linkedMapOf<String, Any?>(); if (take('}')) return out; while (true) { ws(); val k = string(); ws(); expect(':'); out[k] = value(); ws(); if (take('}')) return out; expect(',') } }
        private fun arr(): List<Any?> { i++; ws(); val out = mutableListOf<Any?>(); if (take(']')) return out; while (true) { out += value(); ws(); if (take(']')) return out; expect(',') } }
        private fun string(): String { expect('"'); val b = StringBuilder(); while (i < text.length) { val c = text[i++]; if (c == '"') return b.toString(); if (c != '\\') { b.append(c); continue }; if (i >= text.length) error("Invalid escape"); when (val e = text[i++]) { '"','\\','/' -> b.append(e); 'b' -> b.append('\b'); 'f' -> b.append('\u000C'); 'n' -> b.append('\n'); 'r' -> b.append('\r'); 't' -> b.append('\t'); 'u' -> { if (i + 4 > text.length) error("Invalid unicode"); b.append(text.substring(i, i + 4).toInt(16).toChar()); i += 4 }; else -> error("Invalid escape $e") } }; error("Unclosed string") }
        private fun number(): Number { val start = i; if (text[i] == '-') i++; while (i < text.length && text[i].isDigit()) i++; if (i < text.length && text[i] == '.') { i++; while (i < text.length && text[i].isDigit()) i++ }; if (i < text.length && (text[i] == 'e' || text[i] == 'E')) { i++; if (i < text.length && (text[i] == '+' || text[i] == '-')) i++; while (i < text.length && text[i].isDigit()) i++ }; val n = text.substring(start, i); return if (n.contains('.') || n.contains('e', true)) n.toDouble() else n.toLongOrNull() ?: error("Invalid number") }
        private fun literal(s: String, v: Any?): Any? { if (!text.startsWith(s, i)) error("Invalid literal"); i += s.length; return v }
        private fun take(c: Char): Boolean { if (i < text.length && text[i] == c) { i++; return true }; return false }
        private fun expect(c: Char) { if (!take(c)) error("Expected $c at $i") }
    }
}
