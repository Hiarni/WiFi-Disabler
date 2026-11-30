package dev.hiarni.wifidisabler.core

/** Helpers for the raw SSID strings Android hands out. Pure Kotlin, unit-tested. */
object Ssid {
    /** Placeholder Android returns when the SSID is hidden from the app (e.g. no location access). */
    const val UNKNOWN = "<unknown ssid>"

    /** Older Android versions return the bare hex prefix for hidden networks without a readable name. */
    private const val EMPTY_HEX = "0x"

    /**
     * Converts [android.net.wifi.WifiInfo.getSSID] output into a plain network name.
     * UTF-8 names come wrapped in quotes; non-UTF-8 names come as raw hex (kept as-is).
     * Returns `null` when no usable name is available.
     */
    fun normalize(raw: String?): String? {
        if (raw.isNullOrEmpty() || raw == UNKNOWN || raw == EMPTY_HEX) return null
        val name = if (raw.length >= 2 && raw.first() == '"' && raw.last() == '"') {
            raw.substring(1, raw.length - 1)
        } else {
            raw
        }
        return name.ifEmpty { null }
    }

    /** Cleans up a name typed by the user. Returns `null` if nothing usable is left or it is too long. */
    fun fromUserInput(input: String): String? {
        val trimmed = input.trim()
        return normalize(trimmed)?.takeIf { it.toByteArray(Charsets.UTF_8).size <= MAX_LENGTH_BYTES }
    }

    /** SSIDs are case-sensitive, so matching is exact. */
    fun isBlocked(ssid: String?, blocked: Collection<String>): Boolean =
        ssid != null && ssid in blocked

    /**
     * 32 bytes per IEEE 802.11. Umlauts take two bytes, emoji four – counting characters would accept
     * names no network can have, which then silently never match.
     */
    private const val MAX_LENGTH_BYTES = 32
}
