

package com.example.ad_block

import java.util.concurrent.ConcurrentHashMap

class DnsBlocker {

    private val blockedDomains =
        ConcurrentHashMap.newKeySet<String>()

    private val allowedDomains =
        ConcurrentHashMap.newKeySet<String>()

    init {
        blockedDomains.addAll(
            listOf(
                "doubleclick.net",
                "googlesyndication.com",
                "googleadservices.com",
                "adservice.google.com",
                "adnxs.com",
                "popads.net",
                "popcash.net",
                "taboola.com",
                "outbrain.com",
                "imasdk.googleapis.com",
                "ads.yahoo.com",
                "adcolony.com",
                "applovin.com",
                "unityads.unity3d.com",
                "app-measurement.com",
                "scorecardresearch.com",
                "advertising.com",
                "adform.net",
                "criteo.com",
                "smartadserver.com"
            )
        )
    }

    fun loadRules(text: String) {
        for (raw in text.lineSequence()) {
            val line = raw.trim()

            if (line.isEmpty() || line.startsWith("!")) continue

            if (line.startsWith("@@||") && line.endsWith("^")) {
                normalize(line.substring(4, line.length - 1))
                    ?.let { allowedDomains.add(it) }
                continue
            }

            if (line.startsWith("||") && line.endsWith("^")) {
                normalize(line.substring(2, line.length - 1))
                    ?.let { blockedDomains.add(it) }
                continue
            }

            val parts = line.split(Regex("\\s+"))

            if (parts.size >= 2 &&
                (parts[0] == "0.0.0.0" ||
                 parts[0] == "127.0.0.1")) {

                parts.drop(1).forEach {
                    normalize(it)?.let { domain ->
                        blockedDomains.add(domain)
                    }
                }
            }
        }
    }

    fun shouldBlock(host: String): Boolean {
        val domain = normalize(host) ?: return false

        if (allowedDomains.any {
                domain == it || domain.endsWith(".$it")
            }) return false

        return blockedDomains.any {
            domain == it || domain.endsWith(".$it")
        }
    }

    private fun normalize(host: String): String? {
        val domain = host
            .lowercase()
            .trim()
            .trimEnd('.')

        if (domain.isEmpty() || domain.length > 253) return null
        if (domain.any { it.isWhitespace() }) return null

        return domain
    }
}
