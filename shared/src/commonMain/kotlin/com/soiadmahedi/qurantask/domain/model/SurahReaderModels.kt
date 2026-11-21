package com.soiadmahedi.qurantask.domain.model

/**
 * Footnote reference extracted from a translation's `footnotes_json`.
 */
data class TranslationFootnote(
    val index: String,
    val text: String,
)

/**
 * Translation text block (with raw footnotes metadata) for a single Ayah and edition.
 */
data class AyahTranslationBlock(
    val editionId: String,
    val displayName: String,
    val langCode: String,
    val rawText: String,
    val footnotesJson: String?,
)

/**
 * Single Arabic word aligned with its localized word-by-word meanings from `quran_extras.db`.
 */
data class ReaderWordItem(
    val wordIndex: Int,
    val arabicText: String,
    val meaningBn: String,
    val meaningEn: String,
    val meaningIn: String,
) {
    fun meaningFor(language: WordByWordLanguage): String = when (language) {
        WordByWordLanguage.OFF -> ""
        WordByWordLanguage.ENGLISH -> meaningEn
        WordByWordLanguage.BANGLA -> meaningBn
        WordByWordLanguage.INDONESIAN -> meaningIn
    }
}

/**
 * Complete content and reading progress state for one Ayah in the Surah Reader.
 */
data class ReaderAyahItem(
    val ayahId: Int,
    val ayahNumber: Int,
    val juzNumber: Int,
    val rukuNumber: Int,
    val sajdahType: Int,
    val arabicPlainText: String,
    val trailingAyahSymbol: String,
    val words: List<ReaderWordItem>,
    val tajweedMarkup: String?,
    val transliterationText: String?,
    val banglaTranslation: AyahTranslationBlock?,
    val englishTranslations: List<AyahTranslationBlock>,
    val tafsirBlock: AyahTranslationBlock? = null,
    val completedTracks: Set<ReadingTrack>,
) {
    val surahNumber: Int
        get() = ayahId / 1000
}
