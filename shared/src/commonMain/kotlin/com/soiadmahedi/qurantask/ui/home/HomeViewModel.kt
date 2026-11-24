package com.soiadmahedi.qurantask.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soiadmahedi.qurantask.data.repository.QuranSearchRepository
import com.soiadmahedi.qurantask.data.repository.ReadingProgressEvents
import com.soiadmahedi.qurantask.data.repository.ReadingProgressRepository
import com.soiadmahedi.qurantask.data.repository.SurahRepository
import com.soiadmahedi.qurantask.domain.model.LastReadPosition
import com.soiadmahedi.qurantask.domain.model.NavigationUnitType
import com.soiadmahedi.qurantask.domain.model.QuranNavigationUnit
import com.soiadmahedi.qurantask.domain.model.QuranSearchResults
import com.soiadmahedi.qurantask.domain.model.QuranSearchScope
import com.soiadmahedi.qurantask.domain.model.ReadingProgressSnapshot
import com.soiadmahedi.qurantask.domain.model.ReadingReportSummary
import com.soiadmahedi.qurantask.domain.model.SurahSummary
import com.soiadmahedi.qurantask.domain.model.SurahTrackProgress
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/**
 * Top-level browse mode on the card-free Home surface.
 */
enum class HomeBrowseTab {
    SURAHS,
    JUZ,
    HIZB,
}

/**
 * UI state for the Surah/Juz/Hizb directory, Full Quran Search, and reading progress dashboard.
 */
sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Success(
        val allSurahs: List<SurahSummary>,
        val filteredSurahs: List<SurahSummary>,
        val juzUnits: List<QuranNavigationUnit> = emptyList(),
        val hizbUnits: List<QuranNavigationUnit> = emptyList(),
        val activeBrowseTab: HomeBrowseTab = HomeBrowseTab.SURAHS,
        val progressBySurah: Map<Int, SurahTrackProgress>,
        val reportSummary: ReadingReportSummary,
        val lastRead: LastReadPosition? = null,
        val searchQuery: String,
        val searchScope: QuranSearchScope = QuranSearchScope.ALL,
        val searchResults: QuranSearchResults? = null,
        val isSearching: Boolean = false,
    ) : HomeUiState

    data class Error(val detailMessage: String?) : HomeUiState
}

/**
 * Loads the offline Surah/Juz/Hizb directory alongside per-Surah track progress,
 * last-read bookmark, daily/monthly reports, and unified FTS5 Full Quran Search.
 */
class HomeViewModel(
    private val surahRepository: SurahRepository = SurahRepository(),
    private val progressRepository: ReadingProgressRepository = ReadingProgressRepository(),
    private val searchRepository: QuranSearchRepository = QuranSearchRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadHomeData()
        viewModelScope.launch {
            ReadingProgressEvents.revision.drop(1).collect {
                refreshProgress()
            }
        }
    }

    fun retry() {
        loadHomeData()
    }

    fun refreshProgress() {
        val current = _uiState.value as? HomeUiState.Success ?: return
        viewModelScope.launch {
            runCatching {
                val totals = current.allSurahs.associate { it.surahNumber to it.ayahCount }
                progressRepository.getProgressSnapshot(totals)
            }.onSuccess { snapshot ->
                val latest = _uiState.value as? HomeUiState.Success ?: return@onSuccess
                _uiState.value = latest.copy(
                    progressBySurah = snapshot.perSurah,
                    reportSummary = snapshot.report,
                    lastRead = snapshot.lastRead,
                )
            }
        }
    }

    fun onBrowseTabChange(tab: HomeBrowseTab) {
        val current = _uiState.value as? HomeUiState.Success ?: return
        _uiState.value = current.copy(activeBrowseTab = tab)
    }

    fun onSearchScopeChange(scope: QuranSearchScope) {
        val current = _uiState.value as? HomeUiState.Success ?: return
        _uiState.value = current.copy(searchScope = scope)
        executeSearch(current.searchQuery, scope, immediate = true)
    }

    fun onSearchQueryChange(query: String) {
        val current = _uiState.value as? HomeUiState.Success ?: return
        val asciiNormalized = QuranSearchRepository.normalizeDigitsToAscii(query)
        val localSurahs = SurahRepository.filterSurahs(current.allSurahs, asciiNormalized)
        _uiState.value = current.copy(
            searchQuery = query,
            filteredSurahs = localSurahs,
        )
        executeSearch(query, current.searchScope, immediate = query.trim().isEmpty())
    }

    private fun executeSearch(
        rawQuery: String,
        scope: QuranSearchScope,
        immediate: Boolean,
    ) {
        searchJob?.cancel()
        val current = _uiState.value as? HomeUiState.Success ?: return
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) {
            _uiState.value = current.copy(
                searchResults = null,
                isSearching = false,
            )
            return
        }

        _uiState.value = current.copy(isSearching = true)
        searchJob = viewModelScope.launch {
            if (!immediate) {
                delay(180L)
            }
            val latest = _uiState.value as? HomeUiState.Success ?: return@launch
            val results = runCatching {
                searchRepository.search(
                    query = rawQuery,
                    scope = scope,
                    allSurahs = latest.allSurahs,
                )
            }.getOrNull()

            val after = _uiState.value as? HomeUiState.Success ?: return@launch
            if (after.searchQuery == rawQuery && after.searchScope == scope) {
                _uiState.value = after.copy(
                    filteredSurahs = results?.matchingSurahs ?: after.filteredSurahs,
                    searchResults = results,
                    isSearching = false,
                )
            }
        }
    }

    private fun loadHomeData() {
        _uiState.value = HomeUiState.Loading
        viewModelScope.launch {
            try {
                val surahsDeferred = async { surahRepository.getAllSurahs() }
                val juzDeferred = async {
                    runCatching { surahRepository.getNavigationUnits(NavigationUnitType.JUZ) }
                        .getOrDefault(emptyList())
                }
                val hizbDeferred = async {
                    runCatching { surahRepository.getNavigationUnits(NavigationUnitType.HIZB) }
                        .getOrDefault(emptyList())
                }

                val surahs = surahsDeferred.await()
                val juzUnits = juzDeferred.await()
                val hizbUnits = hizbDeferred.await()
                val surahTotals = surahs.associate { it.surahNumber to it.ayahCount }
                val snapshot: ReadingProgressSnapshot = runCatching {
                    progressRepository.getProgressSnapshot(surahTotals)
                }.getOrElse {
                    ReadingProgressSnapshot()
                }
                _uiState.value = HomeUiState.Success(
                    allSurahs = surahs,
                    filteredSurahs = surahs,
                    juzUnits = juzUnits,
                    hizbUnits = hizbUnits,
                    progressBySurah = snapshot.perSurah,
                    reportSummary = snapshot.report,
                    lastRead = snapshot.lastRead,
                    searchQuery = "",
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                _uiState.value = HomeUiState.Error(t.message)
            }
        }
    }
}
