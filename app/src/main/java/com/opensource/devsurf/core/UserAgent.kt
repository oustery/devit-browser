package com.opensource.devsurf.core

object UserAgent {
    const val CHROME = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Safari/537.36"
    const val EDGE = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Safari/537.36 Edg/132.0.0.0"
    const val FIREFOX = "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:135.0) Gecko/20100101 Firefox/135.0"
    const val ANDROID = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Mobile Safari/537.36"
    const val ANDROID_FIREFOX = "Mozilla/5.0 (Android 14; Mobile; rv:135.0) Gecko/135.0 Firefox/135.0"
    const val IPHONE = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_5 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.5 Mobile/15E148 Safari/604.1"
    const val IPAD = "Mozilla/5.0 (iPad; CPU OS 17_5 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.5 Mobile/15E148 Safari/604.1"
    const val MAC = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.5 Safari/605.1.15"
    const val SAMSUNG = "Mozilla/5.0 (Linux; Android 14; SM-S928B) AppleWebKit/537.36 (KHTML, like Gecko) SamsungBrowser/26.0 Chrome/122.0.0.0 Mobile Safari/537.36"
    const val GALAXY = "Mozilla/5.0 (Linux; Android 14; SM-S928B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Mobile Safari/537.36"
    const val OPERA = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Mobile Safari/537.36 OPR/80.0.0.0"
    const val GOOGLEBOT = "Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)"
    const val BINGBOT = "Mozilla/5.0 (compatible; bingbot/2.0; +http://www.bing.com/bingbot.htm)"
    const val CRAWLER = "Mozilla/5.0 (compatible; DevSurfCrawler/1.0)"
    fun presets(current: String): List<Pair<String, String>> = listOf("This device" to current, "Mobile" to ANDROID, "Desktop Chrome" to CHROME, "Desktop Edge" to EDGE, "Desktop Firefox" to FIREFOX, "Android Chrome" to ANDROID, "Android Firefox" to ANDROID_FIREFOX, "iPhone Safari" to IPHONE, "iPad Safari" to IPAD, "iPadOS 17" to IPAD, "iOS 17" to IPHONE, "macOS Safari" to MAC, "Samsung Internet" to SAMSUNG, "Galaxy Android" to GALAXY, "Opera Mobile" to OPERA, "Googlebot" to GOOGLEBOT, "Bingbot" to BINGBOT, "Search crawler" to CRAWLER, "Desktop Safari" to MAC)
    fun construct(browser: String, device: String, os: String): String {
        val mobile = device.equals("phone", true) || device.equals("tablet", true)
        val platform = when (os.lowercase()) { "android" -> if (device == "tablet") "Linux; Android 14; Tablet" else "Linux; Android 14; Pixel 8"; "ios" -> if (device == "tablet") "iPad; CPU OS 17_5 like Mac OS X" else "iPhone; CPU iPhone OS 17_5 like Mac OS X"; "macos" -> "Macintosh; Intel Mac OS X 10_15_7"; "linux" -> "X11; Linux x86_64"; else -> "Windows NT 10.0; Win64; x64" }
        val token = when (browser.lowercase()) { "edge" -> "Chrome/132.0.0.0 Safari/537.36 Edg/132.0.0.0"; "firefox" -> "Gecko/20100101 Firefox/135.0"; "safari" -> "Version/17.5 Mobile/15E148 Safari/604.1"; "opera" -> "Chrome/132.0.0.0 Safari/537.36 OPR/80.0.0.0"; "samsung" -> "SamsungBrowser/26.0 Chrome/122.0.0.0 Mobile Safari/537.36"; else -> "Chrome/132.0.0.0 ${if (mobile) "Mobile " else ""}Safari/537.36" }
        val engine = if (browser.equals("Firefox", true)) "Gecko/20100101" else if (browser.equals("Safari", true)) "AppleWebKit/605.1.15" else "AppleWebKit/537.36"
        return "Mozilla/5.0 ($platform) $engine (KHTML, like Gecko) $token"
    }
}
