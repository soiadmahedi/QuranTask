package com.soiadmahedi.qurantask.data.repository

import androidx.sqlite.SQLiteConnection
import com.soiadmahedi.qurantask.core.database.QuranCoreDatabase
import com.soiadmahedi.qurantask.core.database.QuranExtrasDatabase
import com.soiadmahedi.qurantask.domain.model.AyahSearchHit
import com.soiadmahedi.qurantask.domain.model.AyahSearchHitSource
import com.soiadmahedi.qurantask.domain.model.QuranArabicScript
import com.soiadmahedi.qurantask.domain.model.QuranEditionIds
import com.soiadmahedi.qurantask.domain.model.QuranSearchResults
import com.soiadmahedi.qurantask.domain.model.QuranSearchScope
import com.soiadmahedi.qurantask.domain.model.SurahSummary
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/**
 * Unified offline Full Quran search across:
 * 1. `surah_search_aliases_fts` (37,789 aliases across 23 languages) + `SurahRepository.filterSurahs`
 * 2. Direct `Surah:Ayah` reference jump (ASCII, Bengali, or Arabic digits)
 * 3. `arabic_search` (FTS5 unvocalized Arabic across 6,236 ayahs)
 * 4. `translations_fts` (FTS5 across Bangla & English translations / transliteration)
 * 5. `tafsirs_fts` (FTS5 across `bn_zakaria_tafsir`)
 */
class QuranSearchRepository {

    suspend fun search(
        query: String,
        scope: QuranSearchScope,
        allSurahs: List<SurahSummary>,
    ): QuranSearchResults = coroutineScope {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return@coroutineScope QuranSearchResults(
                query = query,
                scope = scope,
                matchingSurahs = allSurahs,
            )
        }

        val surahsByNumber = allSurahs.associateBy { it.surahNumber }
        val limitPerSection = if (scope == QuranSearchScope.ALL) 15 else 35

        val coreDeferred = async {
            QuranCoreDatabase.withConnection { coreConn ->
                searchCore(
                    coreConn = coreConn,
                    rawQuery = trimmed,
                    scope = scope,
                    allSurahs = allSurahs,
                    surahsByNumber = surahsByNumber,
                    limit = limitPerSection,
                )
            }
        }

        val shouldQueryExtras = trimmed.length >= MIN_FTS_QUERY_LENGTH &&
            (scope == QuranSearchScope.ALL || scope == QuranSearchScope.TRANSLATION || scope == QuranSearchScope.TAFSIR)

        val extrasDeferred = async {
            if (!shouldQueryExtras) {
                ExtrasSearchBundle()
            } else {
                QuranExtrasDatabase.withConnection { extrasConn ->
                    searchExtras(
                        extrasConn = extrasConn,
                        rawQuery = trimmed,
                        scope = scope,
                        limit = limitPerSection,
                    )
                }
            }
        }

        val core = coreDeferred.await()
        val extras = extrasDeferred.await()

        val allNeededAyahIds = buildSet {
            core.directRefHit?.let { add(it.surahNumber * 1000 + it.ayahNumber) }
            extras.translationHits.forEach { add(it.surahNumber * 1000 + it.ayahNumber) }
            extras.tafsirHits.forEach { add(it.surahNumber * 1000 + it.ayahNumber) }
        }
        val arabicPreviewByAyahId = if (allNeededAyahIds.isNotEmpty()) {
            QuranCoreDatabase.withConnection { coreConn ->
                readArabicAyahLines(coreConn, allNeededAyahIds)
            }
        } else {
            emptyMap()
        }

        QuranSearchResults(
            query = query,
            scope = scope,
            matchingSurahs = core.matchingSurahs,
            directRefHit = core.directRefHit?.let { hit ->
                val ar = arabicPreviewByAyahId[hit.surahNumber * 1000 + hit.ayahNumber].orEmpty()
                hit.copy(arabicText = ar)
            },
            arabicHits = core.arabicHits,
            translationHits = extras.translationHits.map { hit ->
                val ar = arabicPreviewByAyahId[hit.surahNumber * 1000 + hit.ayahNumber].orEmpty()
                hit.copy(arabicText = ar)
            },
            tafsirHits = extras.tafsirHits.map { hit ->
                val ar = arabicPreviewByAyahId[hit.surahNumber * 1000 + hit.ayahNumber].orEmpty()
                hit.copy(arabicText = ar)
            },
        )
    }

    data class CoreSearchBundle(
        val matchingSurahs: List<SurahSummary> = emptyList(),
        val directRefHit: AyahSearchHit? = null,
        val arabicHits: List<AyahSearchHit> = emptyList(),
    )

    data class ExtrasSearchBundle(
        val translationHits: List<AyahSearchHit> = emptyList(),
        val tafsirHits: List<AyahSearchHit> = emptyList(),
    )

    companion object {
        const val MIN_FTS_QUERY_LENGTH = 2

        private val FN_TAG_REGEX = Regex("<fn[^>]*>.*?</fn>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        private val ANY_HTML_TAG_REGEX = Regex("<[^>]+>")

        fun searchCore(
            coreConn: SQLiteConnection,
            rawQuery: String,
            scope: QuranSearchScope,
            allSurahs: List<SurahSummary>,
            surahsByNumber: Map<Int, SurahSummary> = allSurahs.associateBy { it.surahNumber },
            limit: Int = 20,
        ): CoreSearchBundle {
            val matchingSurahs = if (scope == QuranSearchScope.ALL || scope == QuranSearchScope.SURAHS) {
                matchSurahsWithAliases(coreConn, rawQuery, allSurahs, surahsByNumber)
            } else {
                emptyList()
            }

            val directRef = parseDirectAyahReference(rawQuery, surahsByNumber)?.let { (sNo, aNo) ->
                val ayahId = sNo * 1000 + aNo
                val arMap = readArabicAyahLines(coreConn, setOf(ayahId))
                val surah = surahsByNumber[sNo]
                AyahSearchHit(
                    source = AyahSearchHitSource.DIRECT_REF,
                    surahNumber = sNo,
                    ayahNumber = aNo,
                    sourceLabel = surah?.nameEnglish ?: "Surah $sNo",
                    arabicText = arMap[ayahId].orEmpty(),
                    snippetText = "",
                    isBanglaText = false,
                    isRtlText = false,
                )
            }

            val arabicHits = if (
                rawQuery.length >= MIN_FTS_QUERY_LENGTH &&
                (scope == QuranSearchScope.ALL || scope == QuranSearchScope.ARABIC)
            ) {
                queryArabicFts(coreConn, rawQuery, surahsByNumber, limit)
            } else {
                emptyList()
            }

            return CoreSearchBundle(
                matchingSurahs = matchingSurahs,
                directRefHit = directRef,
                arabicHits = arabicHits,
            )
        }

        fun searchExtras(
            extrasConn: SQLiteConnection,
            rawQuery: String,
            scope: QuranSearchScope,
            limit: Int = 20,
        ): ExtrasSearchBundle {
            val ftsQuery = buildFts5PrefixQuery(rawQuery) ?: return ExtrasSearchBundle()

            val editionMeta = mutableMapOf<String, Pair<String, String>>()
            val edStmt = extrasConn.prepare("SELECT id, display_name, lang_code FROM editions")
            try {
                while (edStmt.step()) {
                    editionMeta[edStmt.getText(0)] = edStmt.getText(1) to edStmt.getText(2)
                }
            } finally {
                edStmt.close()
            }

            val translationHits = if (scope == QuranSearchScope.ALL || scope == QuranSearchScope.TRANSLATION) {
                queryTranslationsFts(extrasConn, ftsQuery, editionMeta, limit)
            } else {
                emptyList()
            }

            val tafsirHits = if (scope == QuranSearchScope.ALL || scope == QuranSearchScope.TAFSIR) {
                queryTafsirsFts(extrasConn, ftsQuery, editionMeta, limit)
            } else {
                emptyList()
            }

            return ExtrasSearchBundle(
                translationHits = translationHits,
                tafsirHits = tafsirHits,
            )
        }

        fun matchSurahsWithAliases(
            coreConn: SQLiteConnection,
            rawQuery: String,
            allSurahs: List<SurahSummary>,
            surahsByNumber: Map<Int, SurahSummary> = allSurahs.associateBy { it.surahNumber },
        ): List<SurahSummary> {
            val normalizedNumeric = normalizeDigitsToAscii(rawQuery).trim()
            val directMatches = SurahRepository.filterSurahs(allSurahs, normalizedNumeric)
            val ftsQuery = buildFts5PrefixQuery(rawQuery) ?: return directMatches

            val aliasSurahIds = mutableListOf<Int>()
            val stmt = coreConn.prepare(
                """
                SELECT DISTINCT surah_no
                FROM surah_search_aliases_fts
                WHERE surah_search_aliases_fts MATCH ?
                LIMIT 30
                """.trimIndent()
            )
            try {
                stmt.bindText(1, ftsQuery)
                runCatching {
                    while (stmt.step()) {
                        aliasSurahIds.add(stmt.getLong(0).toInt())
                    }
                }
            } finally {
                stmt.close()
            }

            if (aliasSurahIds.isEmpty()) return directMatches

            val seen = LinkedHashSet<Int>(directMatches.size + aliasSurahIds.size)
            val combined = ArrayList<SurahSummary>(directMatches.size + aliasSurahIds.size)
            for (s in directMatches) {
                if (seen.add(s.surahNumber)) combined.add(s)
            }
            for (sNo in aliasSurahIds) {
                val surah = surahsByNumber[sNo] ?: continue
                if (seen.add(surah.surahNumber)) combined.add(surah)
            }
            return combined
        }

        private fun queryArabicFts(
            coreConn: SQLiteConnection,
            rawQuery: String,
            surahsByNumber: Map<Int, SurahSummary>,
            limit: Int,
        ): List<AyahSearchHit> {
            val ftsQuery = buildFts5PrefixQuery(rawQuery) ?: return emptyList()
            val stmt = coreConn.prepare(
                """
                SELECT s.ayah_id, a.surah_no, a.ayah_no, s.text
                FROM arabic_search s
                INNER JOIN ayahs a ON a.ayah_id = s.ayah_id
                WHERE arabic_search MATCH ?
                ORDER BY s.ayah_id ASC
                LIMIT ?
                """.trimIndent()
            )
            return try {
                stmt.bindText(1, ftsQuery)
                stmt.bindLong(2, limit.toLong())
                buildList {
                    runCatching {
                        while (stmt.step()) {
                            val surahNo = stmt.getLong(1).toInt()
                            val ayahNo = stmt.getLong(2).toInt()
                            val plainArabic = stmt.getText(3)
                            add(
                                AyahSearchHit(
                                    source = AyahSearchHitSource.ARABIC,
                                    surahNumber = surahNo,
                                    ayahNumber = ayahNo,
                                    sourceLabel = surahsByNumber[surahNo]?.nameArabic ?: "",
                                    arabicText = plainArabic,
                                    snippetText = "",
                                    isBanglaText = false,
                                    isRtlText = true,
                                )
                            )
                        }
                    }
                }
            } finally {
                stmt.close()
            }
        }

        private fun queryTranslationsFts(
            extrasConn: SQLiteConnection,
            ftsQuery: String,
            editionMeta: Map<String, Pair<String, String>>,
            limit: Int,
        ): List<AyahSearchHit> {
            val stmt = extrasConn.prepare(
                """
                SELECT edition_id, surah_no, ayah_no, text
                FROM translations_fts
                WHERE translations_fts MATCH ?
                LIMIT ?
                """.trimIndent()
            )
            return try {
                stmt.bindText(1, ftsQuery)
                stmt.bindLong(2, limit.toLong())
                buildList {
                    runCatching {
                        while (stmt.step()) {
                            val editionId = stmt.getText(0)
                            val surahNo = stmt.getLong(1).toInt()
                            val ayahNo = stmt.getLong(2).toInt()
                            val cleanText = cleanSnippetText(stmt.getText(3))
                            val (displayName, langCode) = editionMeta[editionId] ?: (editionId to "en")
                            add(
                                AyahSearchHit(
                                    source = AyahSearchHitSource.TRANSLATION,
                                    surahNumber = surahNo,
                                    ayahNumber = ayahNo,
                                    sourceLabel = displayName,
                                    arabicText = "",
                                    snippetText = cleanText,
                                    isBanglaText = langCode == "bn" || editionId == QuranEditionIds.BANGLA_MUJIBUR_RAHMAN,
                                    isRtlText = false,
                                )
                            )
                        }
                    }
                }
            } finally {
                stmt.close()
            }
        }

        private fun queryTafsirsFts(
            extrasConn: SQLiteConnection,
            ftsQuery: String,
            editionMeta: Map<String, Pair<String, String>>,
            limit: Int,
        ): List<AyahSearchHit> {
            val stmt = extrasConn.prepare(
                """
                SELECT edition_id, surah_no, ayah_no, snippet(tafsirs_fts, 4, '', '', '…', 22)
                FROM tafsirs_fts
                WHERE tafsirs_fts MATCH ?
                LIMIT ?
                """.trimIndent()
            )
            return try {
                stmt.bindText(1, ftsQuery)
                stmt.bindLong(2, limit.toLong())
                buildList {
                    runCatching {
                        while (stmt.step()) {
                            val editionId = stmt.getText(0)
                            val surahNo = stmt.getLong(1).toInt()
                            val ayahNo = stmt.getLong(2).toInt()
                            val snippet = cleanSnippetText(stmt.getText(3))
                            val (displayName, _) = editionMeta[editionId] ?: ("তাফসীর যাকারিয়া" to "bn")
                            add(
                                AyahSearchHit(
                                    source = AyahSearchHitSource.TAFSIR,
                                    surahNumber = surahNo,
                                    ayahNumber = ayahNo,
                                    sourceLabel = displayName,
                                    arabicText = "",
                                    snippetText = snippet,
                                    isBanglaText = true,
                                    isRtlText = false,
                                )
                            )
                        }
                    }
                }
            } finally {
                stmt.close()
            }
        }

        private fun readArabicAyahLines(
            coreConn: SQLiteConnection,
            ayahIds: Set<Int>,
        ): Map<Int, String> {
            if (ayahIds.isEmpty()) return emptyMap()
            val idList = ayahIds.toList()
            val placeholders = idList.joinToString(",") { "?" }
            val stmt = coreConn.prepare(
                """
                SELECT w.ayah_id, w.text
                FROM ayah_words w
                WHERE w.script_id = ? AND w.ayah_id IN ($placeholders)
                ORDER BY w.ayah_id ASC, w.word_index ASC
                """.trimIndent()
            )
            val tokensByAyah = mutableMapOf<Int, MutableList<String>>()
            try {
                stmt.bindLong(1, QuranArabicScript.INDOPAK.scriptId.toLong())
                idList.forEachIndexed { idx, ayahId ->
                    stmt.bindLong(idx + 2, ayahId.toLong())
                }
                while (stmt.step()) {
                    val ayahId = stmt.getLong(0).toInt()
                    tokensByAyah.getOrPut(ayahId) { mutableListOf() }.add(stmt.getText(1))
                }
            } finally {
                stmt.close()
            }
            return tokensByAyah.mapValues { (_, tokens) ->
                val filtered = if (tokens.lastOrNull() == "\u06DD") tokens.dropLast(1) else tokens
                filtered.joinToString(" ")
            }
        }

        /**
         * Safely builds an SQLite FTS5 prefix-AND query (`"token1"* "token2"*`) while preserving
         * combining marks (essential for Bangla vowel signs/virama and Arabic diacritics).
         */
        fun buildFts5PrefixQuery(raw: String): String? {
            val tokens = extractSearchTokens(raw)
            if (tokens.isEmpty()) return null
            return tokens.joinToString(" ") { token -> "\"$token\"*" }
        }

        private fun extractSearchTokens(raw: String): List<String> {
            val result = mutableListOf<String>()
            val current = StringBuilder()
            for (ch in raw) {
                val isSearchChar = ch.isLetterOrDigit() ||
                    ch.category == CharCategory.NON_SPACING_MARK ||
                    ch.category == CharCategory.COMBINING_SPACING_MARK
                if (isSearchChar) {
                    current.append(ch)
                } else if (current.isNotEmpty()) {
                    result.add(current.toString())
                    current.clear()
                }
            }
            if (current.isNotEmpty()) {
                result.add(current.toString())
            }
            return result.filter { it.isNotEmpty() }
        }

        /**
         * Parses `surah:ayah` (e.g. `2:255`, `২:২৫৫`, `112 1`) into validated `(surahNo, ayahNo)`.
         */
        fun parseDirectAyahReference(
            raw: String,
            surahsByNumber: Map<Int, SurahSummary>,
        ): Pair<Int, Int>? {
            val normalized = normalizeDigitsToAscii(raw).trim()
            val parts = normalized.split(':', '-', '/', ' ', '।')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            if (parts.size != 2) return null
            val surahNo = parts[0].toIntOrNull()?.takeIf { it in 1..114 } ?: return null
            val ayahNo = parts[1].toIntOrNull() ?: return null
            val maxAyah = surahsByNumber[surahNo]?.ayahCount ?: return null
            if (ayahNo !in 1..maxAyah) return null
            return surahNo to ayahNo
        }

        fun normalizeDigitsToAscii(input: String): String {
            val sb = StringBuilder(input.length)
            for (ch in input) {
                val mapped = when (ch) {
                    in '\u09E6'..'\u09EF' -> ('0'.code + (ch.code - 0x09E6)).toChar()
                    in '\u0660'..'\u0669' -> ('0'.code + (ch.code - 0x0660)).toChar()
                    in '\u06F0'..'\u06F9' -> ('0'.code + (ch.code - 0x06F0)).toChar()
                    else -> ch
                }
                sb.append(mapped)
            }
            return sb.toString()
        }

        fun cleanSnippetText(raw: String): String {
            return raw
                .replace(FN_TAG_REGEX, "")
                .replace(ANY_HTML_TAG_REGEX, "")
                .replace('\r', ' ')
                .replace('\n', ' ')
                .replace(Regex("\\s{2,}"), " ")
                .trim()
        }
    }
}

