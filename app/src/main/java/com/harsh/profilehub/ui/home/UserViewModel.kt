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

    private var currentPage = 0

    init {
        loadUsers()
    }

    fun loadUsers() {
        if (currentPage == 0) {
            fetchUsers(page = 1)
        }
    }

    fun loadNextPage() {
        if (currentPage == 0 || _uiState.value.isLastPage) return

        fetchUsers(page = currentPage + 1)
    }

    fun refreshUsers() {
        fetchUsers(page = 1, refresh = true)
    }

    private fun fetchUsers(
        page: Int,
        refresh: Boolean = false
    ) {
        val state = _uiState.value

        if (state.isLoading ||
            state.isRefreshing ||
            state.isPaginating
        ) return

        _uiState.update {
            it.copy(
                isLoading = page == 1 && !refresh,
                isRefreshing = refresh,
                isPaginating = page > 1,
                error = null
            )
        }

        viewModelScope.launch {
            try {
                val response = repository.getUsers(page)

                currentPage = response.page

                _uiState.update {
                    it.copy(
                        users = if (page == 1) {
                            response.data.distinctBy { user -> user.id }
                        } else {
                            (it.users + response.data)
                                .distinctBy { user -> user.id }
                        },
                        isLastPage = response.page >= response.totalPages
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = getErrorMessage(e))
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

    private fun getErrorMessage(e: Exception): String {
        return when (e) {
            is IOException ->
                "Network error. Please check your connection."

            is HttpException -> when (e.code()) {
                401, 403 -> "API access denied."
                429 -> "Too many requests. Please try again later."
                in 500..599 -> "Server error. Please try again."
                else -> "Unable to load users."
            }

            else -> "Something went wrong."
        }
    }
}