package com.harsh.profilehub.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.harsh.profilehub.data.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class UserViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    // Load initial users
    fun loadUsers() {
        if (_uiState.value.currentPage != 0) return

        fetchUsers(page = 1)
    }

    // Load next page
    fun loadNextPage() {
        val state = _uiState.value

        if (state.currentPage == 0 || state.isLastPage) return

        fetchUsers(page = state.currentPage + 1)
    }

    // Pull to refresh
    fun refreshUsers() {
        fetchUsers(
            page = 1,
            isRefresh = true
        )
    }

    // Fetch users from API
    private fun fetchUsers(
        page: Int,
        isRefresh: Boolean = false
    ) {
        val state = _uiState.value

        // Prevent multiple API requests
        if (
            state.isLoading ||
            state.isRefreshing ||
            state.isPaginating
        ) return

        _uiState.update {
            it.copy(
                isLoading = page == 1 && !isRefresh,
                isRefreshing = isRefresh,
                isPaginating = page > 1,
                error = null
            )
        }

        viewModelScope.launch {

            try {

                val response = repository.getUsers(page)

                _uiState.update { currentState ->

                    currentState.copy(

                        users = if (page == 1) {
                            response.data
                        } else {
                            (currentState.users + response.data)
                                .distinctBy { it.id }
                        },

                        currentPage = response.page,

                        totalPages = response.totalPages,

                        totalUsers = response.total,

                        isLastPage =
                            response.page >= response.totalPages,

                        error = null
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                _uiState.update {
                    it.copy(
                        error = "Network error. Check your internet connection."
                    )
                }

            } catch (e: HttpException) {

                val message = when (e.code()) {

                    401, 403 -> "API access denied."

                    429 -> "Too many requests. Please try again later."

                    in 500..599 -> "Server error. Please try again."

                    else -> "Unable to load users. Please try again."
                }

                _uiState.update {
                    it.copy(error = message)
                }

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        error = "Something went wrong. Please try again."
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isPaginating = false
                    )
                }
            }
        }
    }
}