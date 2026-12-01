# Privacy Policy - QuranTask (Quran Task)

**Effective Date:** December 1, 2026  
**Developer:** Soiad Mahedi ([soiadmahedi.top](https://soiadmahedi.top/) · [soiadmahedi.github.io](https://soiadmahedi.github.io/))  
**Application:** Quran Task (`com.soiadmahedi.qurantask`)

QuranTask is built with a strict **offline-first, zero-tracking** philosophy.

## 1. Data Collection & Sharing
- **We do not collect, store, transmit, or share any personal or device data.**
- QuranTask does **not** connect to remote servers, does **not** use analytics SDKs, crash reporting tools, advertising networks, or third-party trackers, and requests **zero internet or sensitive device permissions** (see `androidApp/src/main/AndroidManifest.xml`).

## 2. Local On-Device Storage
- Your reading progress (`ayah_reading_progress`, `daily_reading_logs`) and app preferences (`app_preferences`) are stored strictly locally on your device inside a private SQLite database (`user_data.db`).
- This local data never leaves your device unless you have Android's standard OS device backup enabled (`android:allowBackup="true"`).
- **Data Deletion:** You can permanently delete all locally stored progress and preferences at any time by clearing the app's storage in your device settings or uninstalling the app.

## 3. Offline Bundled Content
All Quranic scripts, translations, Bangla Tafsir, Tajweed rules, Word-by-Word meanings, and fonts are bundled directly inside the app (`quran_core.db` and `quran_extras.db`) and work 100% offline.

## 4. Children's Privacy
Because QuranTask collects no personal information from any user, it does not knowingly or unknowingly collect personal data from children under 13 (or the applicable age in your jurisdiction).

## 5. Changes to This Policy
If future versions introduce optional online features, this Privacy Policy will be updated before release with clear notice.

## 6. Contact
If you have any questions about this Privacy Policy, please contact:
- **Email:** `contactsoiadmahedi@gmail.com`
- **GitHub Issues:** https://github.com/soiadmahedi/QuranTask/issues
