package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.LoadingScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.SearchErrorScreen
import com.example.ui.screens.SearchScreen

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun CheapestApp(
    viewModel: CheapestViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val includeShipping by viewModel.includeShipping.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        // Use a clean crossfade animation class to transition between different layouts
        AnimatedContent(
            targetState = uiState,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            label = "Cheapest App Screen Transition"
        ) { state ->
            when (state) {
                is CheapestUiState.Idle -> {
                    SearchScreen(
                        searchQuery = searchQuery,
                        includeShipping = includeShipping,
                        onQueryChanged = { viewModel.updateSearchQuery(it) },
                        onShippingToggled = { viewModel.toggleShipping(it) },
                        onSearchTriggered = { viewModel.triggerSearch() }
                    )
                }

                is CheapestUiState.Loading -> {
                    LoadingScreen(
                        loadingText = state.progressMessage
                    )
                }

                is CheapestUiState.Success -> {
                    ResultScreen(
                        winner = state.winner,
                        alternatives = state.alternatives,
                        searchKeyword = state.searchKeyword,
                        onResetClicked = { viewModel.resetToSearch() }
                    )
                }

                is CheapestUiState.Error -> {
                    SearchErrorScreen(
                        errorMessage = state.message,
                        errorType = state.type,
                        onRetryClicked = { viewModel.resetToSearch() }
                    )
                }
            }
        }
    }
}
