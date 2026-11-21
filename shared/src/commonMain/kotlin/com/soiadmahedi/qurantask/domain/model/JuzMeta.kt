package com.soiadmahedi.qurantask.domain.model

/**
 * Detailed metadata for one of the 30 Quranic Juz (Paras).
 */
data class JuzInfo(
    val juzNumber: Int,
    val calligraphyGlyph: String,
    val nameArabic: String,
    val nameBangla: String,
    val nameEnglish: String,
)

/**
 * Metadata provider and glyph registry for all 30 Juz divisions of the Holy Quran.
 * Calligraphy glyphs map directly to `quran_common.ttf` (`U+E900..U+E91D`).
 */
object JuzMeta {
    private val JUZ_GLYPHS = arrayOf(
        "\uE900", // 1: الم
        "\uE901", // 2: سَيَقُولُ
        "\uE902", // 3: تِلْكَ الرُّسُلُ
        "\uE903", // 4: لَنْ تَنَالُوا
        "\uE904", // 5: وَالْمُحْصَنَاتُ
        "\uE905", // 6: لَا يُحِبُّ اللَّهُ
        "\uE906", // 7: وَإِذَا سَمِعُوا
        "\uE907", // 8: وَلَوْ أَنَّنَا
        "\uE908", // 9: قَالَ الْمَلَأُ
        "\uE909", // 10: وَاعْلَمُوا
        "\uE90A", // 11: يَعْتَذِرُونَ
        "\uE90B", // 12: وَمَا مِنْ دَابَّةٍ
        "\uE90C", // 13: وَمَا أُبَرِّئُ
        "\uE90D", // 14: رُبَمَا
        "\uE90E", // 15: سُبْحَانَ الَّذِي
        "\uE90F", // 16: قَالَ أَلَمْ
        "\uE910", // 17: اقْتَرَبَ لِلনَّاسِ
        "\uE911", // 18: قَدْ أَفْلَحَ
        "\uE912", // 19: وَقَالَ الَّذِينَ
        "\uE913", // 20: أَمَّنْ خَلَقَ
        "\uE914", // 21: اتْلُ مَا أُوحِيَ
        "\uE915", // 22: وَمَنْ يَقْنُتْ
        "\uE916", // 23: وَمَا لِيَ
        "\uE917", // 24: فَمَنْ أَظْلَمُ
        "\uE918", // 25: إِلَيْهِ يُرَدُّ
        "\uE919", // 26: حم
        "\uE91A", // 27: قَالَ فَمَا خَطْبُكُمْ
        "\uE91B", // 28: قَدْ سَمِعَ اللَّهُ
        "\uE91C", // 29: تَبَارَكَ الَّذِي
        "\uE91D", // 30: عَمَّ يَتَسَاءَلُونَ
    )

    private val JUZ_NAMES_ARABIC = arrayOf(
        "الم",
        "سَيَقُولُ",
        "تِلْكَ الرُّسُلُ",
        "لَنْ تَنَالُوا",
        "وَالْمُحْصَنَاتُ",
        "لَا يُحِبُّ اللَّهُ",
        "وَإِذَا سَمِعُوا",
        "وَلَوْ أَنَّنَا",
        "قَالَ الْمَلَأُ",
        "وَاعْلَمُوا",
        "يَعْتَذِرُونَ",
        "وَمَا مِنْ دَابَّةٍ",
        "وَمَا أُبَرِّئُ",
        "رُبَمَا",
        "سُبْحَانَ الَّذِي",
        "قَالَ أَلَمْ",
        "اقْتَرَبَ لِلنَّاسِ",
        "قَدْ أَفْلَحَ",
        "وَقَالَ الَّذِينَ",
        "أَمَّنْ خَلَقَ",
        "اتْلُ مَا أُوحِيَ",
        "وَمَنْ يَقْنُتْ",
        "وَمَا لِيَ",
        "فَمَنْ أَظْلَمُ",
        "إِلَيْهِ يُرَدُّ",
        "حم",
        "قَالَ فَمَا خَطْبُكُمْ",
        "قَدْ سَمِعَ اللَّهُ",
        "تَبَارَكَ الَّذِي",
        "عَمَّ يَتَسَاءَلُونَ",
    )

    private val JUZ_NAMES_BANGLA = arrayOf(
        "আলিফ-লাম-মীম",
        "সাইয়াকুলু",
        "তিলকার রুসুলু",
        "লান তানালু",
        "ওয়াল মুহসানাতু",
        "লা ইউহিব্বুল্লাহু",
        "ওয়া ইযা সামিঊ",
        "ওয়া লাউ আন্নানা",
        "ক্বালাল মালাউ",
        "ওয়া'লামূ",
        "ইয়া'তাযিরূন",
        "ওয়া মা মিন দা-ব্বাহ",
        "ওয়া মা উবাররিউ",
        "রুবামা",
        "সুবহানাল্লাযী",
        "ক্বালা আলাম",
        "ইক্বতারাবা লিন্নাস",
        "ক্বাদ আফলাহা",
        "ওয়া ক্বালা আকুল",
        "আম্মান খালাক্বা",
        "উতলু মা ঊহিয়া",
        "ওয়া মান ইয়াক্বনুত",
        "ওয়া মা লিয়া",
        "ফামান আযলামু",
        "ইলাইহি ইউরাদ্দু",
        "হা-মীম",
        "ক্বালা ফামা খাতবুকুম",
        "ক্বাদ সামি'আল্লাহু",
        "তাবারাকাল্লাযী",
        "আম্মা ইয়াতাসাআলূন",
    )

    private val JUZ_NAMES_ENGLISH = arrayOf(
        "Alif-Lam-Meem",
        "Sayaqool",
        "Tilkar Rusul",
        "Lan Tanaalu",
        "Wal Muhsanat",
        "La Yuhibbullah",
        "Wa Iza Sami'oo",
        "Walau Annana",
        "Qalal Mala'o",
        "Wa'lamoo",
        "Ya'taziroon",
        "Wa Ma Min Da'abbah",
        "Wa Ma Ubarri'u",
        "Rubama",
        "Subhanallazi",
        "Qala Alam",
        "Iqtaraba Lin-Nas",
        "Qad Aflaha",
        "Wa Qalal Lazeena",
        "Amman Khalaqa",
        "Utlu Ma Oohiya",
        "Wa Man Yaqnut",
        "Wa Maliya",
        "Faman Azlamu",
        "Ilayhi Yuraddu",
        "Ha-Meem",
        "Qala Fama Khatbukum",
        "Qad Sami'allahu",
        "Tabarakallazi",
        "'Amma Yatasa'aloon",
    )

    fun glyphFor(juzNumber: Int): String {
        return JUZ_GLYPHS.getOrElse(juzNumber - 1) { "" }
    }

    fun nameArabicFor(juzNumber: Int): String {
        return JUZ_NAMES_ARABIC.getOrElse(juzNumber - 1) { "" }
    }

    fun nameBanglaFor(juzNumber: Int): String {
        return JUZ_NAMES_BANGLA.getOrElse(juzNumber - 1) { "" }
    }

    fun nameEnglishFor(juzNumber: Int): String {
        return JUZ_NAMES_ENGLISH.getOrElse(juzNumber - 1) { "" }
    }

    fun localizedName(juzNumber: Int, language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> nameBanglaFor(juzNumber)
        AppLanguage.ARABIC -> nameArabicFor(juzNumber)
        AppLanguage.ENGLISH -> nameEnglishFor(juzNumber)
    }

    fun infoFor(juzNumber: Int): JuzInfo {
        return JuzInfo(
            juzNumber = juzNumber,
            calligraphyGlyph = glyphFor(juzNumber),
            nameArabic = nameArabicFor(juzNumber),
            nameBangla = nameBanglaFor(juzNumber),
            nameEnglish = nameEnglishFor(juzNumber),
        )
    }

    fun allJuz(): List<JuzInfo> {
        return (1..30).map { infoFor(it) }
    }
}
