package com.soiadmahedi.qurantask.ui.theme

/**
 * Maps Surah numbers (1..114) to the private-use-area glyphs in `suracon.ttf`.
 */
object SurahCalligraphy {
    private const val SURAH_PREFIX_GLYPH = "\uE903"

    // Ordered 1..114 matching the codepoints verified in `font/suracon.ttf`
    private val SURAH_GLYPHS = arrayOf(
        "\uE904", "\uE905", "\uE906", "\uE907", "\uE908", "\uE90B", "\uE90C", "\uE90D", "\uE90E", "\uE90F",
        "\uE910", "\uE911", "\uE912", "\uE913", "\uE914", "\uE915", "\uE916", "\uE917", "\uE918", "\uE919",
        "\uE91A", "\uE91B", "\uE91C", "\uE91D", "\uE91E", "\uE91F", "\uE920", "\uE921", "\uE922", "\uE923",
        "\uE924", "\uE925", "\uE926", "\uE92E", "\uE92F", "\uE930", "\uE931", "\uE909", "\uE90A", "\uE927",
        "\uE928", "\uE929", "\uE92A", "\uE92B", "\uE92C", "\uE92D", "\uE932", "\uE902", "\uE933", "\uE934",
        "\uE935", "\uE936", "\uE937", "\uE938", "\uE939", "\uE93A", "\uE93B", "\uE93C", "\uE900", "\uE901",
        "\uE941", "\uE942", "\uE943", "\uE944", "\uE945", "\uE946", "\uE947", "\uE948", "\uE949", "\uE94A",
        "\uE94B", "\uE94C", "\uE94D", "\uE94E", "\uE94F", "\uE950", "\uE951", "\uE952", "\uE93D", "\uE93E",
        "\uE93F", "\uE940", "\uE953", "\uE954", "\uE955", "\uE956", "\uE957", "\uE958", "\uE959", "\uE95A",
        "\uE95B", "\uE95C", "\uE95D", "\uE95E", "\uE95F", "\uE960", "\uE961", "\uE962", "\uE963", "\uE964",
        "\uE965", "\uE966", "\uE967", "\uE968", "\uE969", "\uE96A", "\uE96B", "\uE96C", "\uE96D", "\uE96E",
        "\uE96F", "\uE970", "\uE971", "\uE972",
    )

    /**
     * Returns the glyph string for [surahNumber] (1..114).
     * Because PUA characters lay out left-to-right, the Arabic "Surah" prefix is appended
     * after the name glyph so it appears on the right in Arabic calligraphy reading order.
     */
    fun glyphFor(surahNumber: Int, includeSurahPrefix: Boolean = true): String {
        val nameGlyph = SURAH_GLYPHS.getOrNull(surahNumber - 1) ?: return ""
        return if (includeSurahPrefix) "$nameGlyph$SURAH_PREFIX_GLYPH" else nameGlyph
    }
}

