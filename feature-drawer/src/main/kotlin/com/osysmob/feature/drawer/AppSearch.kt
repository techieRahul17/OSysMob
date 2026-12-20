package com.osysmob.feature.drawer

import com.osysmob.core.data.apps.InstalledApp
import java.text.Normalizer

/**
 * Finds apps by name, best match first. For "ma" the order is: names starting with it (Maps), words starting with it
 * (Google Maps), initials (My Account), then names containing it (Gmail). Case and accents are ignored.
 */
internal fun List<InstalledApp>.matching(query: String): List<InstalledApp> {
    val wanted = query.simplified()
    if (wanted.isEmpty()) return this
    return mapNotNull { app -> matchQuality(app.label.simplified(), wanted)?.let { app to it } }
        // Sorting is stable, so equally good matches stay in alphabetical order.
        .sortedBy { (_, quality) -> quality }
        .map { (app, _) -> app }
}

private enum class MatchQuality { NAME_START, WORD_START, INITIALS, ANYWHERE }

private fun matchQuality(name: String, wanted: String): MatchQuality? {
    val words = name.split(WORD_SEPARATOR).filter { it.isNotEmpty() }
    return when {
        name.startsWith(wanted) -> MatchQuality.NAME_START
        words.joinToString(separator = " ", prefix = " ").contains(" $wanted") -> MatchQuality.WORD_START
        words.joinToString(separator = "") { it.take(1) }.startsWith(wanted) -> MatchQuality.INITIALS
        name.contains(wanted) -> MatchQuality.ANYWHERE
        else -> null
    }
}

private fun String.simplified() = Normalizer.normalize(trim(), Normalizer.Form.NFD).replace(ACCENTS, "").lowercase()

private val WORD_SEPARATOR = Regex("[\\s\\-_.:&]+")

// Only Latin, Greek and Cyrillic accents. Vowel signs in scripts such as Tamil and Hindi carry meaning.
private val ACCENTS = Regex("\\p{InCombiningDiacriticalMarks}+")
