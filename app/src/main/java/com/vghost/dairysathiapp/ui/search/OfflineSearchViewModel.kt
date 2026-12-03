package com.vghost.dairysathiapp.ui.search

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vghost.dairysathiapp.data.repository.RoomAnimalRepository
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.FarmerId
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Immutable
data class OfflineSearchState(
    val isOpen: Boolean = false,
    val query: String = "",
    val results: List<Animal> = emptyList(),
    val searchLatencyMs: Long = 0L,
    val isSearching: Boolean = false
)

sealed interface OfflineSearchAction {
    data object Open : OfflineSearchAction
    data object Close : OfflineSearchAction
    data class SetQuery(val query: String) : OfflineSearchAction
    data object ClearQuery : OfflineSearchAction
}

class OfflineSearchViewModel(
    private val farmerId: FarmerId,
    private val animalRepository: RoomAnimalRepository,
    private val debounceMs: Long = 300L
) : ViewModel() {

    private val _state = mutableStateOf(OfflineSearchState())
    val state: State<OfflineSearchState> = _state

    private var searchJob: Job? = null

    fun onAction(action: OfflineSearchAction) {
        when (action) {
            OfflineSearchAction.Open -> _state.value = _state.value.copy(isOpen = true)
            OfflineSearchAction.Close -> {
                searchJob?.cancel()
                _state.value = OfflineSearchState(isOpen = false)
            }
            OfflineSearchAction.ClearQuery -> {
                searchJob?.cancel()
                _state.value = _state.value.copy(query = "", results = emptyList(), isSearching = false)
            }
            is OfflineSearchAction.SetQuery -> handleQuery(action.query)
        }
    }

    private fun handleQuery(raw: String) {
        _state.value = _state.value.copy(query = raw)
        searchJob?.cancel()
        if (raw.trim().length < 2) {
            _state.value = _state.value.copy(results = emptyList(), isSearching = false, searchLatencyMs = 0L)
            return
        }
        searchJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            _state.value = _state.value.copy(isSearching = true)
            val startNs = System.nanoTime()
            val hits = animalRepository.searchOffline(farmerId, raw)
            val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L
            _state.value = _state.value.copy(
                results = hits,
                searchLatencyMs = elapsedMs,
                isSearching = false
            )
        }
    }
}
