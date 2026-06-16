package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ProductRepository
import com.example.domain.Product
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.net.UnknownHostException

sealed interface CheapestUiState {
    object Idle : CheapestUiState
    data class Loading(val progressMessage: String) : CheapestUiState
    data class Success(
        val winner: Product,
        val alternatives: List<Product>,
        val searchKeyword: String
    ) : CheapestUiState
    data class Error(val message: String, val type: ErrorType) : CheapestUiState
}

enum class ErrorType {
    NETWORK_DISCONNECT,
    NO_RESULTS,
    TIMEOUT,
    UNKNOWN
}

class CheapestViewModel(
    private val repository: ProductRepository = ProductRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<CheapestUiState>(CheapestUiState.Idle)
    val uiState: StateFlow<CheapestUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _includeShipping = MutableStateFlow(true)
    val includeShipping: StateFlow<Boolean> = _includeShipping.asStateFlow()

    private var searchJob: Job? = null

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleShipping(include: Boolean) {
        _includeShipping.value = include
    }

    fun triggerSearch() {
        val query = _searchQuery.value.trim()
        if (query.isEmpty() || !query.any { it.isLetterOrDigit() }) {
            _uiState.value = CheapestUiState.Error(
                "Please enter a valid search term.",
                ErrorType.UNKNOWN
            )
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.value = CheapestUiState.Loading("Initializing search crawler...")

            // Start cycling progress loading messages concurrently
            val messageCycleJob = launch {
                val stages = listOf(
                    "Sifting through Amazon catalog...",
                    "Scanning eBay APIs for bargain bids...",
                    "Querying Walmart Value marketplaces...",
                    "Filtering third-party listing attachments...",
                    "Normalizing shipping costs & base discounts...",
                    "Running bottom-dollar ranking algorithm..."
                )
                var index = 0
                while (true) {
                    delay(1200L) // updates programmatically every 1.2 seconds
                    if (index < stages.size) {
                        _uiState.value = CheapestUiState.Loading(stages[index])
                        index++
                    } else {
                        _uiState.value = CheapestUiState.Loading("Finalizing bottom-dollar options...")
                    }
                }
            }

            try {
                // Enforce a strict global maximum gateway timeout of 8.0 seconds
                val results = withTimeout(8000L) {
                    // Inject a tiny artificial delay so the progress transitions are visible to the user
                    delay(1500L)
                    repository.searchCheapestProducts(query, _includeShipping.value)
                }

                messageCycleJob.cancel()

                if (results.isEmpty()) {
                    _uiState.value = CheapestUiState.Error(
                        "No matches found matching \"$query\". Peripheral listings were dropped to ensure accurate mapping.",
                        ErrorType.NO_RESULTS
                    )
                } else {
                    val winner = results.first()
                    val alternatives = results.drop(1).take(3)
                    _uiState.value = CheapestUiState.Success(
                        winner = winner,
                        alternatives = alternatives,
                        searchKeyword = query
                    )
                }

            } catch (e: TimeoutCancellationException) {
                messageCycleJob.cancel()
                _uiState.value = CheapestUiState.Error(
                    "Search timed out (8.0s limit reached). The servers are struggling to resolve queries right now.",
                    ErrorType.TIMEOUT
                )
            } catch (e: UnknownHostException) {
                messageCycleJob.cancel()
                _uiState.value = CheapestUiState.Error(
                    "Connection lost. Please check your internet connection and try search again.",
                    ErrorType.NETWORK_DISCONNECT
                )
            } catch (e: Exception) {
                messageCycleJob.cancel()
                _uiState.value = CheapestUiState.Error(
                    "An unexpected error occurred: ${e.localizedMessage ?: "API exception"}",
                    ErrorType.UNKNOWN
                )
            }
        }
    }

    fun resetToSearch() {
        _uiState.value = CheapestUiState.Idle
    }
}
