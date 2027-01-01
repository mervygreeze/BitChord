package com.music.bitchord.data.discord

import com.music.bitchord.data.NerdStats
import com.music.bitchord.data.settings.AppSettings
import java.util.Locale

/**
 * The optional audio line shown on BitChord's Discord activity card.
 *
 * Only premium formats earn a line, unless [forceDolby] is on. The technical
 * figures are the decoder's measured ones from [NerdStats], never the quality a
 * source merely advertised. The Dolby Atmos tag follows the player's badge.
 */
fun discordAudioQualityLine(
    stats: NerdStats.Snapshot?,
    forceDolby: Boolean = AppSettings.alwaysShowDolbyTag.value,
): String? {
    val dolby = forceDolby || stats?.isDolbyAtmos == true ||
        (stats?.isLossless == true && stats.isHiRes)

    val quality = when {
        dolby -> "◗◖ Dolby Atmos"
        stats?.isHiRes == true -> "Hi-Res Lossless"
        stats?.isLossless == true -> "Lossless"
        else -> return null
    }

    return buildList {
        add(quality)
        if (stats == null) return@buildList
        NerdStats.codecLabel(stats.mimeType)?.let(::add)
        stats.bitrateKbps?.takeIf { it > 0 }?.let { add("$it kbps") }
        stats.bitDepth?.takeIf { it > 0 }?.let { add("$it-bit") }
        stats.sampleRateHz?.takeIf { it > 0 }?.let {
            val khz = String.format(Locale.ROOT, "%.1f", it / 1000f).removeSuffix(".0")
            add(NerdStats.megahertzLabel(it) ?: "$khz kHz")
        }
        stats.channels?.takeIf { it > 0 }?.let {
            add(
                when (it) {
                    1 -> "Mono"
                    2 -> "Stereo"
                    else -> "$it ch"
                },
            )
        }
    }.joinToString(" · ").take(DISCORD_TEXT_LIMIT).trimEnd()
}

/** Discord caps each activity text field at 128 characters. */
private const val DISCORD_TEXT_LIMIT = 128
