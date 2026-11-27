package com.soiadmahedi.qurantask.ui.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soiadmahedi.qurantask.data.repository.ReadingProgressRepository
import com.soiadmahedi.qurantask.data.repository.SurahReaderRepository
import com.soiadmahedi.qurantask.data.repository.SurahRepository
import com.soiadmahedi.qurantask.domain.model.JuzInfo
import com.soiadmahedi.qurantask.domain.model.JuzMeta
import com.soiadmahedi.qurantask.domain.model.MushafPageSummary
import com.soiadmahedi.qurantask.domain.model.PageViewMode
import com.soiadmahedi.qurantask.domain.model.QuranArabicScript
import com.soiadmahedi.qurantask.domain.model.ReaderAyahItem
import com.soiadmahedi.qurantask.domain.model.ReadingTrack
import com.soiadmahedi.qurantask.domain.model.SurahSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Distinguishes what portion of the Quran is currently loaded in the Reader.
 */
sealed interface ReaderContentTarget {
    data class Surah(val surah: SurahSummary) : ReaderContentTarget
    data class Juz(val juzNumber: Int, val info: JuzInfo) : ReaderContentTarget
    data class Page(val pageNumber: Int, val summary: MushafPageSummary) : ReaderContentTarget
}

sealed interface SurahReaderUiState {
    data class Loading(
        val target: ReaderContentTarget? = null,
        val pageViewMode: PageViewMode = PageViewMode.COMBINED,
    ) : SurahReaderUiState

    data class Success(
        val target: ReaderContentTarget,
        val arabicScript: QuranArabicScript,
        val ayahs: List<ReaderAyahItem>,
        val pageViewMode: PageViewMode = PageViewMode.COMBINED,
    ) : SurahReaderUiState {
        val surahNo: Int
            get() = when (target) {
                is ReaderContentTarget.Surah -> target.surah.surahNumber
                is ReaderContentTarget.Juz -> target.juzNumber
                is ReaderContentTarget.Page -> target.pageNumber
            }
    }

    data class Error(
        val target: ReaderContentTarget?,
        val detailMessage: String?,
    ) : SurahReaderUiState
}

/**
 * Coordinates loading Ayah text/translations/progress for a Surah, Juz, or Page and persists
 * per-Ayah and batch track completion toggles to `user_data.db`.
 */
class SurahReaderViewModel(
    private val readerRepository: SurahReaderRepository = SurahReaderRepository(),
    private val surahRepository: SurahRepository = SurahRepository(),
    private val progressRepository: ReadingProgressRepository = ReadingProgressRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<SurahReaderUiState>(SurahReaderUiState.Loading(null))
    val uiState: StateFlow<SurahReaderUiState> = _uiState.asStateFlow()

    private val writeMutex = Mutex()
    private var loadJob: Job? = null
    private var currentPageViewMode: PageViewMode = PageViewMode.COMBINED

    fun loadSurah(surah: SurahSummary, arabicScript: QuranArabicScript, forceReload: Boolean = false) {
        val target = ReaderContentTarget.Surah(surah)
        val current = _uiState.value
        val isSame = current is SurahReaderUiState.Success && current.target == target

        if (isSame && current.arabicScript == arabicScript && !forceReload) {
            viewModelScope.launch {
                runCatching { progressRepository.getSurahCompletedTracks(surah.surahNumber) }
                    .onSuccess { latestTicks ->
                        _uiState.update { state ->
                            if (state is SurahReaderUiState.Success && state.target == target) {
                                state.copy(
                                    ayahs = state.ayahs.map { item ->
                                        item.copy(completedTracks = latestTicks[item.ayahNumber].orEmpty())
                                    }
                                )
                            } else {
                                state
                            }
                        }
                    }
            }
            return
        }

        loadJob?.cancel()
        if (!isSame || forceReload) {
            _uiState.value = SurahReaderUiState.Loading(target)
        }

        loadJob = viewModelScope.launch {
            try {
                val ayahs = readerRepository.loadSurahAyahs(surah.surahNumber, arabicScript)
                _uiState.value = SurahReaderUiState.Success(
                    target = target,
                    arabicScript = arabicScript,
                    ayahs = ayahs,
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                _uiState.value = SurahReaderUiState.Error(target, t.message)
            }
        }
    }

    fun loadSurah(surahNo: Int, arabicScript: QuranArabicScript, forceReload: Boolean = false) {
        viewModelScope.launch {
            val surahs = runCatching { surahRepository.getAllSurahs() }.getOrDefault(emptyList())
            val targetSurah = surahs.firstOrNull { it.surahNumber == surahNo }
            if (targetSurah != null) {
                loadSurah(targetSurah, arabicScript, forceReload)
            } else {
                _uiState.value = SurahReaderUiState.Error(null, "Surah $surahNo not found")
            }
        }
    }

    fun loadJuz(juzNo: Int, arabicScript: QuranArabicScript, forceReload: Boolean = false) {
        val target = ReaderContentTarget.Juz(juzNo, JuzMeta.infoFor(juzNo))
        val current = _uiState.value
        val isSame = current is SurahReaderUiState.Success && current.target == target

        if (isSame && current.arabicScript == arabicScript && !forceReload) {
            return
        }

        loadJob?.cancel()
        if (!isSame || forceReload) {
            _uiState.value = SurahReaderUiState.Loading(target)
        }

        loadJob = viewModelScope.launch {
            try {
                val ayahs = readerRepository.loadJuzAyahs(juzNo, arabicScript)
                _uiState.value = SurahReaderUiState.Success(
                    target = target,
                    arabicScript = arabicScript,
                    ayahs = ayahs,
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                _uiState.value = SurahReaderUiState.Error(target, t.message)
            }
        }
    }

    fun loadPage(pageNo: Int, arabicScript: QuranArabicScript, forceReload: Boolean = false) {
        val current = _uiState.value
        val preservedMode = when (current) {
            is SurahReaderUiState.Success -> current.pageViewMode
            is SurahReaderUiState.Loading -> current.pageViewMode
            is SurahReaderUiState.Error -> currentPageViewMode
        }
        currentPageViewMode = preservedMode

        val isSame = current is SurahReaderUiState.Success &&
            current.target is ReaderContentTarget.Page &&
            current.target.pageNumber == pageNo &&
            current.arabicScript == arabicScript
        if (isSame && !forceReload) {
            return
        }

        loadJob?.cancel()
        val loadingTarget = ReaderContentTarget.Page(
            pageNumber = pageNo,
            summary = MushafPageSummary(pageNo, 1, emptyList()),
        )
        _uiState.value = SurahReaderUiState.Loading(loadingTarget, pageViewMode = preservedMode)

        loadJob = viewModelScope.launch {
            try {
                val ayahs = readerRepository.loadPageAyahs(pageNo, arabicScript)
                val ranges = runCatching { surahRepository.getMushafPageRanges(1, pageNo) }.getOrDefault(emptyList())
                val actualJuz = ayahs.firstOrNull()?.juzNumber ?: 1
                val resolvedTarget = ReaderContentTarget.Page(
                    pageNumber = pageNo,
                    summary = MushafPageSummary(
                        pageNumber = pageNo,
                        juzNumber = actualJuz,
                        ranges = ranges,
                    ),
                )
                _uiState.value = SurahReaderUiState.Success(
                    target = resolvedTarget,
                    arabicScript = arabicScript,
                    ayahs = ayahs,
                    pageViewMode = currentPageViewMode,
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                _uiState.value = SurahReaderUiState.Error(loadingTarget, t.message)
            }
        }
    }

    fun setPageViewMode(mode: PageViewMode) {
        currentPageViewMode = mode
        _uiState.update { state ->
            when (state) {
                is SurahReaderUiState.Success -> state.copy(pageViewMode = mode)
                is SurahReaderUiState.Loading -> state.copy(pageViewMode = mode)
                is SurahReaderUiState.Error -> state
            }
        }
    }

    suspend fun resolvePageForAyah(ayahId: Int): Int =
        surahRepository.resolvePageForAyah(ayahId)

    fun toggleAyahTrack(surahNo: Int, ayahNo: Int, track: ReadingTrack) {
        val current = _uiState.value as? SurahReaderUiState.Success ?: return
        val targetItem = current.ayahs.firstOrNull { it.surahNumber == surahNo && it.ayahNumber == ayahNo } ?: return
        val newCompleted = track !in targetItem.completedTracks

        _uiState.update { state ->
            if (state !is SurahReaderUiState.Success) return@update state
            state.copy(
                ayahs = state.ayahs.map { item ->
                    if (item.ayahId == targetItem.ayahId) {
                        val updatedSet = if (newCompleted) {
                            item.completedTracks + track
                        } else {
                            item.completedTracks - track
                        }
                        item.copy(completedTracks = updatedSet)
                    } else {
                        item
                    }
                }
            )
        }

        viewModelScope.launch {
            writeMutex.withLock {
                runCatching {
                    progressRepository.setAyahsCompleted(
                        track = track,
                        surahNo = surahNo,
                        ayahNumbers = listOf(ayahNo),
                        completed = newCompleted,
                    )
                }
            }
        }
    }

    fun toggleWholeSurahTrack(track: ReadingTrack) {
        val current = _uiState.value as? SurahReaderUiState.Success ?: return
        if (current.ayahs.isEmpty()) return

        val allCompleted = current.ayahs.all { track in it.completedTracks }
        val targetCompleted = !allCompleted
        val affectedAyahs = if (targetCompleted) {
            current.ayahs.filter { track !in it.completedTracks }
        } else {
            current.ayahs.filter { track in it.completedTracks }
        }
        if (affectedAyahs.isEmpty()) return

        _uiState.update { state ->
            if (state !is SurahReaderUiState.Success) return@update state
            state.copy(
                ayahs = state.ayahs.map { item ->
                    val updatedSet = if (targetCompleted) {
                        item.completedTracks + track
                    } else {
                        item.completedTracks - track
                    }
                    item.copy(completedTracks = updatedSet)
                }
            )
        }

        viewModelScope.launch {
            writeMutex.withLock {
                for ((sNo, items) in affectedAyahs.groupBy { it.surahNumber }) {
                    runCatching {
                        progressRepository.setAyahsCompleted(
                            track = track,
                            surahNo = sNo,
                            ayahNumbers = items.map { it.ayahNumber },
                            completed = targetCompleted,
                        )
                    }
                }
            }
        }
    }

    fun markTracksUpToAyah(surahNo: Int, upToAyahNo: Int, tracks: List<ReadingTrack>) {
        val current = _uiState.value as? SurahReaderUiState.Success ?: return
        if (tracks.isEmpty()) return

        val targetIndex = current.ayahs.indexOfFirst { it.surahNumber == surahNo && it.ayahNumber == upToAyahNo }
        if (targetIndex < 0) return

        val ayahsUpToTarget = current.ayahs.subList(0, targetIndex + 1)
        val missingByTrack = tracks.associateWith { track ->
            ayahsUpToTarget.filter { track !in it.completedTracks }
        }.filterValues { it.isNotEmpty() }

        if (missingByTrack.isEmpty()) return

        _uiState.update { state ->
            if (state !is SurahReaderUiState.Success) return@update state
            val affectedIds = ayahsUpToTarget.map { it.ayahId }.toSet()
            state.copy(
                ayahs = state.ayahs.map { item ->
                    if (item.ayahId in affectedIds) {
                        item.copy(completedTracks = item.completedTracks + missingByTrack.keys)
                    } else {
                        item
                    }
                }
            )
        }

        viewModelScope.launch {
            writeMutex.withLock {
                for ((track, items) in missingByTrack) {
                    for ((sNo, sItems) in items.groupBy { it.surahNumber }) {
                        runCatching {
                            progressRepository.setAyahsCompleted(
                                track = track,
                                surahNo = sNo,
                                ayahNumbers = sItems.map { it.ayahNumber },
                                completed = true,
                            )
                        }
                    }
                }
            }
        }
    }
}
