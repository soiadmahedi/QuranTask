package com.soiadmahedi.qurantask.data.repository

import androidx.sqlite.SQLiteConnection
import com.soiadmahedi.qurantask.core.database.QuranCoreDatabase
import com.soiadmahedi.qurantask.core.database.QuranExtrasDatabase
import com.soiadmahedi.qurantask.core.database.UserDatabase
import com.soiadmahedi.qurantask.domain.model.AppLanguage
import com.soiadmahedi.qurantask.domain.model.AyahTranslationBlock
import com.soiadmahedi.qurantask.domain.model.NavigationSurahRange
import com.soiadmahedi.qurantask.domain.model.QuranArabicScript
import com.soiadmahedi.qurantask.domain.model.QuranEditionIds
import com.soiadmahedi.qurantask.domain.model.ReaderAyahItem
import com.soiadmahedi.qurantask.domain.model.ReaderWordItem
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.TajweedRuleItem
import com.soiadmahedi.qurantask.ui.i18n.localizeDigits
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/**
 * Loads Ayah scripts, word-by-word meanings, translations, transliteration, Tajweed markups, and
 * user completion ticks for a Surah by joining `quran_core.db`, `quran_extras.db`, and
 * `user_data.db`.
 */
class SurahReaderRepository {

    suspend fun loadSurahAyahs(
        surahNo: Int,
        arabicScript: QuranArabicScript,
    ): List<ReaderAyahItem> = coroutineScope {
        val coreDeferred = async {
            QuranCoreDatabase.withConnection { coreConn ->
                readCoreAyahs(coreConn, surahNo, arabicScript)
            }
        }
        val extrasDeferred = async {
            QuranExtrasDatabase.withConnection { extrasConn ->
                readExtrasForSurah(extrasConn, surahNo)
            }
        }
        val progressDeferred = async {
            UserDatabase.withConnection { userConn ->
                ReadingProgressRepository.readSurahCompletedTracks(userConn, surahNo)
            }
        }

        assembleReaderItems(
            coreAyahs = coreDeferred.await(),
            extras = extrasDeferred.await(),
            completedByAyah = progressDeferred.await(),
            arabicScript = arabicScript,
        )
    }

    suspend fun loadRangesAyahs(
        ranges: List<NavigationSurahRange>,
        arabicScript: QuranArabicScript,
    ): List<ReaderAyahItem> = coroutineScope {
        if (ranges.isEmpty()) return@coroutineScope emptyList()

        val coreDeferred = async {
            QuranCoreDatabase.withConnection { coreConn ->
                readCoreAyahsForRanges(coreConn, ranges, arabicScript)
            }
        }
        val extrasDeferred = async {
            QuranExtrasDatabase.withConnection { extrasConn ->
                readExtrasForRanges(extrasConn, ranges)
            }
        }
        val progressDeferred = async {
            UserDatabase.withConnection { userConn ->
                ReadingProgressRepository.readRangesCompletedTracks(userConn, ranges)
            }
        }

        assembleReaderItems(
            coreAyahs = coreDeferred.await(),
            extras = extrasDeferred.await(),
            completedByAyah = progressDeferred.await(),
            arabicScript = arabicScript,
        )
    }

    suspend fun loadJuzAyahs(juzNo: Int, arabicScript: QuranArabicScript): List<ReaderAyahItem> {
        val ranges = QuranCoreDatabase.withConnection { coreConn ->
            SurahRepository.readNavigationRangesForUnit(coreConn, "juz", juzNo)
        }
        return loadRangesAyahs(ranges, arabicScript)
    }

    suspend fun loadPageAyahs(
        pageNo: Int,
        arabicScript: QuranArabicScript,
        mushafId: Int = 1,
    ): List<ReaderAyahItem> {
        val ranges = QuranCoreDatabase.withConnection { coreConn ->
            SurahRepository.readMushafPageRanges(coreConn, mushafId, pageNumber = pageNo)
        }
        return loadRangesAyahs(ranges, arabicScript)
    }

    suspend fun loadTajweedRules(): List<TajweedRuleItem> =
        QuranExtrasDatabase.withConnection { extrasConn ->
            readTajweedRules(extrasConn)
        }

    data class CoreAyahData(
        val ayahId: Int,
        val ayahNumber: Int,
        val juzNumber: Int,
        val rukuNumber: Int,
        val sajdahType: Int,
        val wordTokens: List<String>,
        val arabicPlainText: String,
    )

    data class WordMeaningRow(
        val wordIndex: Int,
        val meaningBn: String,
        val meaningEn: String,
        val meaningIn: String,
    )

    data class ExtrasSurahData(
        val translationsByAyah: Map<Int, List<AyahTranslationBlock>>,
        val transliterationByAyah: Map<Int, String>,
        val tajweedByAyah: Map<Int, String>,
        val wbwByAyah: Map<Int, List<WordMeaningRow>>,
        val tafsirByAyah: Map<Int, AyahTranslationBlock> = emptyMap(),
    )

    companion object {
        fun readCoreAyahs(
            coreConn: SQLiteConnection,
            surahNo: Int,
            arabicScript: QuranArabicScript,
        ): List<CoreAyahData> {
            val wordsByAyah = mutableMapOf<Int, MutableList<String>>()
            val wordStmt =
                coreConn.prepare(
                    """
                    SELECT w.ayah_id, w.text
                    FROM ayah_words w
                    INNER JOIN ayahs a ON a.ayah_id = w.ayah_id
                    WHERE a.surah_no = ? AND w.script_id = ?
                    ORDER BY a.ayah_no ASC, w.word_index ASC
                    """
                        .trimIndent()
                )
            try {
                wordStmt.bindLong(1, surahNo.toLong())
                wordStmt.bindLong(2, arabicScript.scriptId.toLong())
                while (wordStmt.step()) {
                    val ayahId = wordStmt.getLong(0).toInt()
                    val safeToken = sanitizeBidiOverrides(wordStmt.getText(1))
                    wordsByAyah.getOrPut(ayahId) { mutableListOf() }.add(safeToken)
                }
            } finally {
                wordStmt.close()
            }

            val ayahStmt =
                coreConn.prepare(
                    """
                    SELECT ayah_id, ayah_no, juz_no, ruku_no, COALESCE(sajdah_type, 0)
                    FROM ayahs
                    WHERE surah_no = ?
                    ORDER BY ayah_no ASC
                    """
                        .trimIndent()
                )
            return try {
                ayahStmt.bindLong(1, surahNo.toLong())
                buildList {
                    while (ayahStmt.step()) {
                        val ayahId = ayahStmt.getLong(0).toInt()
                        val ayahNo = ayahStmt.getLong(1).toInt()
                        val tokens = wordsByAyah[ayahId].orEmpty()
                        val joinedArabic = formatArabicTokens(tokens, ayahNo, arabicScript)
                        add(
                            CoreAyahData(
                                ayahId = ayahId,
                                ayahNumber = ayahNo,
                                juzNumber = ayahStmt.getLong(2).toInt(),
                                rukuNumber = ayahStmt.getLong(3).toInt(),
                                sajdahType = ayahStmt.getLong(4).toInt(),
                                wordTokens = tokens,
                                arabicPlainText = joinedArabic,
                            )
                        )
                    }
                }
            } finally {
                ayahStmt.close()
            }
        }

        fun readCoreAyahsForRanges(
            coreConn: SQLiteConnection,
            ranges: List<NavigationSurahRange>,
            arabicScript: QuranArabicScript,
        ): List<CoreAyahData> {
            if (ranges.isEmpty()) return emptyList()
            val wordsByAyah = mutableMapOf<Int, MutableList<String>>()
            val wordStmt =
                coreConn.prepare(
                    """
                    SELECT w.ayah_id, w.text
                    FROM ayah_words w
                    INNER JOIN ayahs a ON a.ayah_id = w.ayah_id
                    WHERE a.surah_no = ? AND a.ayah_no BETWEEN ? AND ? AND w.script_id = ?
                    ORDER BY a.surah_no ASC, a.ayah_no ASC, w.word_index ASC
                    """
                        .trimIndent()
                )
            try {
                for (range in ranges) {
                    wordStmt.reset()
                    wordStmt.bindLong(1, range.surahNumber.toLong())
                    wordStmt.bindLong(2, range.startAyah.toLong())
                    wordStmt.bindLong(3, range.endAyah.toLong())
                    wordStmt.bindLong(4, arabicScript.scriptId.toLong())
                    while (wordStmt.step()) {
                        val ayahId = wordStmt.getLong(0).toInt()
                        val safeToken = sanitizeBidiOverrides(wordStmt.getText(1))
                        wordsByAyah.getOrPut(ayahId) { mutableListOf() }.add(safeToken)
                    }
                }
            } finally {
                wordStmt.close()
            }

            val ayahStmt =
                coreConn.prepare(
                    """
                    SELECT ayah_id, ayah_no, juz_no, ruku_no, COALESCE(sajdah_type, 0)
                    FROM ayahs
                    WHERE surah_no = ? AND ayah_no BETWEEN ? AND ?
                    ORDER BY ayah_no ASC
                    """
                        .trimIndent()
                )
            return try {
                buildList {
                    for (range in ranges) {
                        ayahStmt.reset()
                        ayahStmt.bindLong(1, range.surahNumber.toLong())
                        ayahStmt.bindLong(2, range.startAyah.toLong())
                        ayahStmt.bindLong(3, range.endAyah.toLong())
                        while (ayahStmt.step()) {
                            val ayahId = ayahStmt.getLong(0).toInt()
                            val ayahNo = ayahStmt.getLong(1).toInt()
                            val tokens = wordsByAyah[ayahId].orEmpty()
                            val joinedArabic = formatArabicTokens(tokens, ayahNo, arabicScript)
                            add(
                                CoreAyahData(
                                    ayahId = ayahId,
                                    ayahNumber = ayahNo,
                                    juzNumber = ayahStmt.getLong(2).toInt(),
                                    rukuNumber = ayahStmt.getLong(3).toInt(),
                                    sajdahType = ayahStmt.getLong(4).toInt(),
                                    wordTokens = tokens,
                                    arabicPlainText = joinedArabic,
                                )
                            )
                        }
                    }
                }
            } finally {
                ayahStmt.close()
            }
        }

        fun readExtrasForSurah(extrasConn: SQLiteConnection, surahNo: Int): ExtrasSurahData {
            val editionMeta = mutableMapOf<String, Pair<String, String>>()
            val edStmt = extrasConn.prepare("SELECT id, display_name, lang_code FROM editions")
            try {
                while (edStmt.step()) {
                    editionMeta[edStmt.getText(0)] = edStmt.getText(1) to edStmt.getText(2)
                }
            } finally {
                edStmt.close()
            }

            val translationsByAyah = mutableMapOf<Int, MutableList<AyahTranslationBlock>>()
            val transliterationByAyah = mutableMapOf<Int, String>()

            val transStmt =
                extrasConn.prepare(
                    """
                    SELECT ayah_id, edition_id, text, footnotes_json
                    FROM ayah_translations
                    WHERE surah_no = ?
                    ORDER BY ayah_id ASC
                    """
                        .trimIndent()
                )
            try {
                transStmt.bindLong(1, surahNo.toLong())
                while (transStmt.step()) {
                    val ayahId = transStmt.getLong(0).toInt()
                    val editionId = transStmt.getText(1)
                    val text = transStmt.getText(2)
                    val footnotesJson = if (transStmt.isNull(3)) null else transStmt.getText(3)

                    if (editionId == QuranEditionIds.ENGLISH_TRANSLITERATION) {
                        transliterationByAyah[ayahId] = text
                    } else {
                        val (displayName, langCode) = editionMeta[editionId] ?: (editionId to "")
                        translationsByAyah
                            .getOrPut(ayahId) { mutableListOf() }
                            .add(
                                AyahTranslationBlock(
                                    editionId = editionId,
                                    displayName = displayName,
                                    langCode = langCode,
                                    rawText = text,
                                    footnotesJson = footnotesJson,
                                )
                            )
                    }
                }
            } finally {
                transStmt.close()
            }

            val tajweedByAyah = mutableMapOf<Int, String>()
            val tajweedStmt =
                extrasConn.prepare(
                    "SELECT ayah_id, markup_text FROM ayah_tajweed WHERE surah_no = ?"
                )
            try {
                tajweedStmt.bindLong(1, surahNo.toLong())
                while (tajweedStmt.step()) {
                    tajweedByAyah[tajweedStmt.getLong(0).toInt()] = tajweedStmt.getText(1)
                }
            } finally {
                tajweedStmt.close()
            }

            val wbwByAyah = mutableMapOf<Int, MutableList<WordMeaningRow>>()
            val startAyahId = surahNo * 1000
            val endAyahId = surahNo * 1000 + 999
            val wbwStmt =
                extrasConn.prepare(
                    """
                    SELECT ayah_id, word_index, meaning_bn, meaning_en, meaning_in
                    FROM word_by_word
                    WHERE ayah_id BETWEEN ? AND ?
                    ORDER BY ayah_id ASC, word_index ASC
                    """
                        .trimIndent()
                )
            try {
                wbwStmt.bindLong(1, startAyahId.toLong())
                wbwStmt.bindLong(2, endAyahId.toLong())
                while (wbwStmt.step()) {
                    val ayahId = wbwStmt.getLong(0).toInt()
                    wbwByAyah
                        .getOrPut(ayahId) { mutableListOf() }
                        .add(
                            WordMeaningRow(
                                wordIndex = wbwStmt.getLong(1).toInt(),
                                meaningBn = wbwStmt.getText(2),
                                meaningEn = wbwStmt.getText(3),
                                meaningIn = wbwStmt.getText(4),
                            )
                        )
                }
            } finally {
                wbwStmt.close()
            }

            val tafsirByAyah = mutableMapOf<Int, AyahTranslationBlock>()
            val tafsirStmt =
                extrasConn.prepare(
                    """
                    SELECT ayah_id, edition_id, text
                    FROM ayah_tafsirs
                    WHERE surah_no = ? AND edition_id = ?
                    ORDER BY ayah_id ASC
                    """
                        .trimIndent()
                )
            try {
                tafsirStmt.bindLong(1, surahNo.toLong())
                tafsirStmt.bindText(2, QuranEditionIds.BANGLA_ZAKARIA_TAFSIR)
                while (tafsirStmt.step()) {
                    val ayahId = tafsirStmt.getLong(0).toInt()
                    val editionId = tafsirStmt.getText(1)
                    val text = tafsirStmt.getText(2).trim()
                    if (text.isNotEmpty()) {
                        val (displayName, langCode) = editionMeta[editionId] ?: (editionId to "bn")
                        tafsirByAyah[ayahId] =
                            AyahTranslationBlock(
                                editionId = editionId,
                                displayName = displayName,
                                langCode = langCode,
                                rawText = text,
                                footnotesJson = null,
                            )
                    }
                }
            } finally {
                tafsirStmt.close()
            }

            return ExtrasSurahData(
                translationsByAyah = translationsByAyah,
                transliterationByAyah = transliterationByAyah,
                tajweedByAyah = tajweedByAyah,
                wbwByAyah = wbwByAyah,
                tafsirByAyah = tafsirByAyah,
            )
        }

        fun readExtrasForRanges(
            extrasConn: SQLiteConnection,
            ranges: List<NavigationSurahRange>,
        ): ExtrasSurahData {
            if (ranges.isEmpty()) {
                return ExtrasSurahData(emptyMap(), emptyMap(), emptyMap(), emptyMap(), emptyMap())
            }

            val editionMeta = mutableMapOf<String, Pair<String, String>>()
            val edStmt = extrasConn.prepare("SELECT id, display_name, lang_code FROM editions")
            try {
                while (edStmt.step()) {
                    editionMeta[edStmt.getText(0)] = edStmt.getText(1) to edStmt.getText(2)
                }
            } finally {
                edStmt.close()
            }

            val translationsByAyah = mutableMapOf<Int, MutableList<AyahTranslationBlock>>()
            val transliterationByAyah = mutableMapOf<Int, String>()
            val transStmt =
                extrasConn.prepare(
                    """
                    SELECT ayah_id, edition_id, text, footnotes_json
                    FROM ayah_translations
                    WHERE surah_no = ? AND ayah_no BETWEEN ? AND ?
                    ORDER BY ayah_id ASC
                    """
                        .trimIndent()
                )
            try {
                for (range in ranges) {
                    transStmt.reset()
                    transStmt.bindLong(1, range.surahNumber.toLong())
                    transStmt.bindLong(2, range.startAyah.toLong())
                    transStmt.bindLong(3, range.endAyah.toLong())
                    while (transStmt.step()) {
                        val ayahId = transStmt.getLong(0).toInt()
                        val editionId = transStmt.getText(1)
                        val text = transStmt.getText(2)
                        val footnotesJson = if (transStmt.isNull(3)) null else transStmt.getText(3)

                        if (editionId == QuranEditionIds.ENGLISH_TRANSLITERATION) {
                            transliterationByAyah[ayahId] = text
                        } else {
                            val (displayName, langCode) =
                                editionMeta[editionId] ?: (editionId to "")
                            translationsByAyah
                                .getOrPut(ayahId) { mutableListOf() }
                                .add(
                                    AyahTranslationBlock(
                                        editionId = editionId,
                                        displayName = displayName,
                                        langCode = langCode,
                                        rawText = text,
                                        footnotesJson = footnotesJson,
                                    )
                                )
                        }
                    }
                }
            } finally {
                transStmt.close()
            }

            val tajweedByAyah = mutableMapOf<Int, String>()
            val tajweedStmt =
                extrasConn.prepare(
                    "SELECT ayah_id, markup_text FROM ayah_tajweed WHERE surah_no = ? AND ayah_no BETWEEN ? AND ?"
                )
            try {
                for (range in ranges) {
                    tajweedStmt.reset()
                    tajweedStmt.bindLong(1, range.surahNumber.toLong())
                    tajweedStmt.bindLong(2, range.startAyah.toLong())
                    tajweedStmt.bindLong(3, range.endAyah.toLong())
                    while (tajweedStmt.step()) {
                        tajweedByAyah[tajweedStmt.getLong(0).toInt()] = tajweedStmt.getText(1)
                    }
                }
            } finally {
                tajweedStmt.close()
            }

            val wbwByAyah = mutableMapOf<Int, MutableList<WordMeaningRow>>()
            val wbwStmt =
                extrasConn.prepare(
                    """
                    SELECT ayah_id, word_index, meaning_bn, meaning_en, meaning_in
                    FROM word_by_word
                    WHERE ayah_id BETWEEN ? AND ?
                    ORDER BY ayah_id ASC, word_index ASC
                    """
                        .trimIndent()
                )
            try {
                for (range in ranges) {
                    val startAyahId = range.surahNumber * 1000 + range.startAyah
                    val endAyahId = range.surahNumber * 1000 + range.endAyah
                    wbwStmt.reset()
                    wbwStmt.bindLong(1, startAyahId.toLong())
                    wbwStmt.bindLong(2, endAyahId.toLong())
                    while (wbwStmt.step()) {
                        val ayahId = wbwStmt.getLong(0).toInt()
                        wbwByAyah
                            .getOrPut(ayahId) { mutableListOf() }
                            .add(
                                WordMeaningRow(
                                    wordIndex = wbwStmt.getLong(1).toInt(),
                                    meaningBn = wbwStmt.getText(2),
                                    meaningEn = wbwStmt.getText(3),
                                    meaningIn = wbwStmt.getText(4),
                                )
                            )
                    }
                }
            } finally {
                wbwStmt.close()
            }

            val tafsirByAyah = mutableMapOf<Int, AyahTranslationBlock>()
            val tafsirStmt =
                extrasConn.prepare(
                    """
                    SELECT ayah_id, edition_id, text
                    FROM ayah_tafsirs
                    WHERE surah_no = ? AND ayah_no BETWEEN ? AND ? AND edition_id = ?
                    ORDER BY ayah_id ASC
                    """
                        .trimIndent()
                )
            try {
                for (range in ranges) {
                    tafsirStmt.reset()
                    tafsirStmt.bindLong(1, range.surahNumber.toLong())
                    tafsirStmt.bindLong(2, range.startAyah.toLong())
                    tafsirStmt.bindLong(3, range.endAyah.toLong())
                    tafsirStmt.bindText(4, QuranEditionIds.BANGLA_ZAKARIA_TAFSIR)
                    while (tafsirStmt.step()) {
                        val ayahId = tafsirStmt.getLong(0).toInt()
                        val editionId = tafsirStmt.getText(1)
                        val text = tafsirStmt.getText(2).trim()
                        if (text.isNotEmpty()) {
                            val (displayName, langCode) =
                                editionMeta[editionId] ?: (editionId to "bn")
                            tafsirByAyah[ayahId] =
                                AyahTranslationBlock(
                                    editionId = editionId,
                                    displayName = displayName,
                                    langCode = langCode,
                                    rawText = text,
                                    footnotesJson = null,
                                )
                        }
                    }
                }
            } finally {
                tafsirStmt.close()
            }

            return ExtrasSurahData(
                translationsByAyah = translationsByAyah,
                transliterationByAyah = transliterationByAyah,
                tajweedByAyah = tajweedByAyah,
                wbwByAyah = wbwByAyah,
                tafsirByAyah = tafsirByAyah,
            )
        }

        fun assembleReaderItems(
            coreAyahs: List<CoreAyahData>,
            extras: ExtrasSurahData,
            completedByAyah: Map<Int, Set<ReadingTrack>>,
            arabicScript: QuranArabicScript = QuranArabicScript.INDOPAK,
        ): List<ReaderAyahItem> {
            val englishOrder =
                QuranEditionIds.ALL_ENGLISH_TRANSLATIONS.withIndex().associate { (idx, id) ->
                    id to idx
                }

            return coreAyahs.map { core ->
                val allTranslations = extras.translationsByAyah[core.ayahId].orEmpty()
                val bangla = allTranslations.firstOrNull {
                    it.editionId == QuranEditionIds.BANGLA_MUJIBUR_RAHMAN || it.langCode == "bn"
                }
                val englishList =
                    allTranslations
                        .filter { it.langCode == "en" }
                        .sortedBy { englishOrder[it.editionId] ?: Int.MAX_VALUE }

                val wbwRows = extras.wbwByAyah[core.ayahId].orEmpty()
                val alignedWords = wbwRows.mapNotNull { row ->
                    val token = core.wordTokens.getOrNull(row.wordIndex) ?: return@mapNotNull null
                    ReaderWordItem(
                        wordIndex = row.wordIndex,
                        arabicText = token,
                        meaningBn = row.meaningBn,
                        meaningEn = row.meaningEn,
                        meaningIn = row.meaningIn,
                    )
                }

                val trailingSymbol =
                    resolveTrailingAyahMarker(
                        tokens = core.wordTokens,
                        contentWordCount = alignedWords.size,
                        ayahNo = core.ayahNumber,
                        arabicScript = arabicScript,
                    )

                ReaderAyahItem(
                    ayahId = core.ayahId,
                    ayahNumber = core.ayahNumber,
                    juzNumber = core.juzNumber,
                    rukuNumber = core.rukuNumber,
                    sajdahType = core.sajdahType,
                    arabicPlainText = core.arabicPlainText,
                    trailingAyahSymbol = trailingSymbol,
                    words = alignedWords,
                    tajweedMarkup = extras.tajweedByAyah[core.ayahId],
                    transliterationText = extras.transliterationByAyah[core.ayahId],
                    banglaTranslation = bangla,
                    englishTranslations = englishList,
                    tafsirBlock = extras.tafsirByAyah[core.ayahId],
                    completedTracks =
                        completedByAyah[core.ayahId] ?: completedByAyah[core.ayahNumber].orEmpty(),
                )
            }
        }

        /**
         * Reads all 15 Tajweed rules from `quran_extras.db` and pairs them with concise English and
         * Arabic names/descriptions when the DB columns are empty.
         */
        fun readTajweedRules(extrasConn: SQLiteConnection): List<TajweedRuleItem> {
            val stmt =
                extrasConn.prepare(
                    """
                    SELECT
                        rule_id,
                        COALESCE(rule_name_bn, ''),
                        COALESCE(description_bn, ''),
                        COALESCE(rule_name_en, ''),
                        COALESCE(description_en, ''),
                        COALESCE(rule_name_ar, ''),
                        COALESCE(description_ar, ''),
                        COALESCE(example_ar, ''),
                        COALESCE(quran_reference, ''),
                        COALESCE(color_hex, ''),
                        COALESCE(sample_ayat_markup, '')
                    FROM tajweed_rules
                    ORDER BY rule_id ASC
                    """
                        .trimIndent()
                )
            return try {
                buildList {
                    while (stmt.step()) {
                        val ruleId = stmt.getLong(0).toInt()
                        val ref = stmt.getText(8).trim()
                        val parsedRef = parseSurahAyahPair(ref)
                        val localizedFallback = TajweedRuleLocalizedCatalog[ruleId]
                        add(
                            TajweedRuleItem(
                                ruleId = ruleId,
                                ruleNameBn = stmt.getText(1),
                                descriptionBn = stmt.getText(2),
                                ruleNameEn =
                                    stmt.getText(3).ifBlank { localizedFallback?.first.orEmpty() },
                                descriptionEn =
                                    stmt.getText(4).ifBlank { localizedFallback?.second.orEmpty() },
                                ruleNameAr =
                                    stmt.getText(5).ifBlank { localizedFallback?.third.orEmpty() },
                                descriptionAr =
                                    stmt.getText(6).ifBlank { localizedFallback?.fourth.orEmpty() },
                                exampleAr = stmt.getText(7),
                                quranReference = ref,
                                refSurahNumber = parsedRef?.first,
                                refAyahNumber = parsedRef?.second,
                                colorHex = stmt.getText(9),
                                sampleAyatMarkup = stmt.getText(10),
                            )
                        )
                    }
                }
            } finally {
                stmt.close()
            }
        }

        private fun parseSurahAyahPair(ref: String): Pair<Int, Int>? {
            val parts = ref.split(':')
            if (parts.size != 2) return null
            val s = parts[0].trim().toIntOrNull()?.takeIf { it in 1..114 } ?: return null
            val a = parts[1].trim().toIntOrNull()?.takeIf { it >= 1 } ?: return null
            return s to a
        }

        private data class Quad(
            val first: String,
            val second: String,
            val third: String,
            val fourth: String,
        )

        private val TajweedRuleLocalizedCatalog: Map<Int, Quad> =
            mapOf(
                1 to
                    Quad(
                        "Idgham Shamsiyyah (Sun Letter Lam)",
                        "The Lam of Al- (ال) is assimilated silently into the following Sun letter, which takes a Shaddah.",
                        "الإدغام الشمسي (اللام الشمسية)",
                        "تدغم لام التعريف في الحرف الشمسي الذي يليها إدغاماً كاملاً مع تشديد الحرف.",
                    ),
                2 to
                    Quad(
                        "Madd Tabi'i / Asli (Natural Madd - 2 Counts)",
                        "Natural elongation of a vowel letter (Alif, Waw, or Ya) for two harakat when not followed by Hamzah or Sukun.",
                        "المد الطبيعي / الأصلي (حركتان)",
                        "مد حروف المد الثلاثة (الألف والواو والياء) بمقدار حركتين دون همز أو سكون بعدها.",
                    ),
                3 to
                    Quad(
                        "Madd Ja'iz Munfasil (Separated Madd - 2/4/5 Counts)",
                        "Occurs when a Madd letter at the end of a word is followed by a Hamzah at the start of the next word.",
                        "المد الجائز المنفصل (٢ أو ٤ أو ٥ حركات)",
                        "أن يأتي حرف المد في آخر كلمة والهمزة في أول الكلمة التي تليها.",
                    ),
                4 to
                    Quad(
                        "Madd Wajib Muttasil (Connected Madd - 4–5 Counts)",
                        "Obligatory prolongation of 4–5 harakat when a Madd letter is followed by a Hamzah in the same word.",
                        "المد الواجب المتصل (٤–٥ حركات)",
                        "أن يتصل حرف المد والهمزة بعده في كلمة واحدة، ويمد أربعاً أو خمس حركات.",
                    ),
                5 to
                    Quad(
                        "Madd Lazim (Necessary Madd - 6 Counts)",
                        "Required full prolongation of 6 harakat when a Madd letter is followed by a permanent Sukun or Shaddah.",
                        "المد اللازم (٦ حركات)",
                        "أن يأتي بعد حرف المد سكون أصلي لازم وصلاً ووقفاً، ويمد ست حركات.",
                    ),
                6 to
                    Quad(
                        "Qalqalah (Echoing Bounce)",
                        "Slight echoing resonance when pronouncing the five Qalqalah letters (ق ط ب ج د) carrying Sukun or paused upon.",
                        "القلقلة",
                        "اضطراب المخرج عند النطق بأحد حروف (قطب جد) الساكنة حتى يسمع له نبرة قوية.",
                    ),
                7 to
                    Quad(
                        "Ghunnah (Nasalization - 2 Counts)",
                        "Clear two-count nasal sound produced from the nasal passage on doubled Nun (نّ) or doubled Mim (مّ).",
                        "الغنة (مقدار حركتين)",
                        "صوت أغن يخرج من الخيشوم بمقدار حركتين في النون والميم المشددتين.",
                    ),
                8 to
                    Quad(
                        "Idgham with Ghunnah (ي ن م و)",
                        "Merging Nun Sakinah or Tanwin into ي، ن، م، و accompanied by a two-count nasal Ghunnah.",
                        "الإدغام بغنة (ينمو)",
                        "إدغام النون الساكنة أو التنوين في أحد حروف (ينمو) مع بقاء الغنة حركتين.",
                    ),
                9 to
                    Quad(
                        "Idgham without Ghunnah (ل ر)",
                        "Complete merging of Nun Sakinah or Tanwin into Lam (ل) or Ra (ر) with no nasal sound.",
                        "الإدغام بغير غنة (ل، ر)",
                        "إدغام النون الساكنة أو التنوين في اللام أو الراء إدغاماً كاملاً بلا غنة.",
                    ),
                10 to
                    Quad(
                        "Iqlab (Conversion to Concealed Mim)",
                        "Converting Nun Sakinah or Tanwin into a light hidden Mim with Ghunnah before the letter Ba (ب).",
                        "الإقلاب",
                        "قلب النون الساكنة أو التنوين ميماً مخفاة بغنة عند لقائها بحرف الباء.",
                    ),
                11 to
                    Quad(
                        "Ikhfa Haqiqi (Real Concealment)",
                        "Pronouncing Nun Sakinah or Tanwin in an intermediate state between Izhar and Idgham with Ghunnah before 15 letters.",
                        "الإخفاء الحقيقي",
                        "النطق بالنون الساكنة أو التنوين بصفة بين الإظهار والإدغام مع غنة عند حروف الإخفاء.",
                    ),
                12 to
                    Quad(
                        "Idgham Shafawi (Labial Merging)",
                        "Merging a Mim Sakinah into a following Mim with a clear two-count nasal Ghunnah.",
                        "الإدغام الشفوي (إدغام المتماثلين)",
                        "إدغام الميم الساكنة في ميم متحركة بعدها فتصيران ميماً واحدة مشددة بغنة.",
                    ),
                13 to
                    Quad(
                        "Ikhfa Shafawi (Labial Concealment)",
                        "Concealing Mim Sakinah gently with nasalization when immediately followed by the letter Ba (ب).",
                        "الإخفاء الشفوي",
                        "إخفاء الميم الساكنة مع الغنة عند وقوع حرف الباء بعدها.",
                    ),
                14 to
                    Quad(
                        "Idgham Mutajanisayn (Homorganic Merging)",
                        "Assimilating two adjacent letters sharing the exact same articulation point (makhraj) but differing in qualities.",
                        "إدغام المتجانسين",
                        "إدغام حرفين اتحدا مخرجاً واختلفا صفةً، مثل الدال في التاء والتاء في الطاء.",
                    ),
                15 to
                    Quad(
                        "Idgham Mutaqaribayn (Close-Articulation Merging)",
                        "Assimilating two adjacent letters whose articulation points and qualities are close, such as Ba into Mim or Qaf into Kaf.",
                        "إدغام المتقاربين",
                        "إدغام حرفين تقاربا مخرجاً وصفةً، مثل القاف في الكاف واللام في الراء.",
                    ),
            )

        private fun sanitizeBidiOverrides(token: String): String =
            if ('\u202E' in token && '\u202C' !in token) "$token\u202C" else token

        private fun formatArabicTokens(
            tokens: List<String>,
            ayahNo: Int,
            arabicScript: QuranArabicScript,
        ): String {
            if (tokens.isEmpty()) return ""
            if (arabicScript == QuranArabicScript.INDOPAK && tokens.lastOrNull() == "\u06DD") {
                val easternDigits = localizeDigits(ayahNo.toString(), AppLanguage.ARABIC)
                val body = tokens.dropLast(1).joinToString(" ")
                return if (body.isEmpty()) "\u06DD$easternDigits" else "$body \u06DD$easternDigits"
            }
            return tokens.joinToString(" ")
        }

        private fun resolveTrailingAyahMarker(
            tokens: List<String>,
            contentWordCount: Int,
            ayahNo: Int,
            arabicScript: QuranArabicScript,
        ): String {
            val last = if (tokens.size > contentWordCount) tokens.last() else null
            return when {
                arabicScript == QuranArabicScript.INDOPAK && last == "\u06DD" ->
                    "\u06DD${localizeDigits(ayahNo.toString(), AppLanguage.ARABIC)}"
                !last.isNullOrBlank() -> last
                else -> localizeDigits(ayahNo.toString(), AppLanguage.ARABIC)
            }
        }
    }
}
