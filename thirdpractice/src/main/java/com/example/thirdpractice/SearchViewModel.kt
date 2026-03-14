package com.example.thirdpractice

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed class SearchState {
    object Initial : SearchState()
    object Typing : SearchState()
    object Loading : SearchState()
    data class Success(val repos: List<RepoUiModel>) : SearchState()
    data class Error(val message: String) : SearchState()
}

class SearchViewModel(
    private val repository: RepoRepository
) : ViewModel() {

    // Используем mutableStateOf для создания State
    private val _searchState = mutableStateOf<SearchState>(SearchState.Initial)
    val searchState: State<SearchState> = _searchState

    private val _searchQuery = mutableStateOf("")
    val searchQuery: State<String> = _searchQuery

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            repository.loadRepos()
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query

        searchJob?.cancel()

        if (query.isBlank()) {
            _searchState.value = SearchState.Initial
            return
        }

        _searchState.value = SearchState.Typing

        searchJob = viewModelScope.launch {
            delay(500)

            _searchState.value = SearchState.Loading

            try {
                val results = repository.searchRepos(query)
                _searchState.value = if (results.isEmpty()) {
                    SearchState.Success(emptyList())
                } else {
                    SearchState.Success(results)
                }
            } catch (e: Exception) {
                _searchState.value = SearchState.Error(e.message ?: "Unknown error")
            }
        }
    }
}