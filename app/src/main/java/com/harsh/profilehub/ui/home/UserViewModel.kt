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

    private var requestedPage = 1

    init {
        loadUsers()
    }

    fun loadUsers() {
        fetchUsers(page = 1)
    }

    fun loadNextPage() {
        val state = _uiState.value

        if (state.currentPage == 0 ||
            state.currentPage >= state.totalPages
        ) return

        fetchUsers(page = state.currentPage + 1)
    }

    fun loadPreviousPage() {
        val state = _uiState.value

        if (state.currentPage <= 1) return

        fetchUsers(page = state.currentPage - 1)
    }

    fun refreshUsers() {
        fetchUsers(
            page = _uiState.value.currentPage.coerceAtLeast(1),
            isRefresh = true
        )
    }

    fun retry() {
        fetchUsers(page = requestedPage)
    }

    private fun fetchUsers(
        page: Int,
        isRefresh: Boolean = false
    ) {
        val state = _uiState.value

        if (
            state.isLoading ||
            state.isRefreshing ||
            state.isPaginating
        ) return

        if (page < 1) return

        if (state.totalPages > 0 &&
            page > state.totalPages
        ) return

        requestedPage = page

        _uiState.update {
            it.copy(
                isLoading = !isRefresh && state.currentPage == 0,
                isRefreshing = isRefresh,
                isPaginating = !isRefresh && state.currentPage != 0,
                error = null
            )
        }

        viewModelScope.launch {

            try {

                val response = repository.getUsers(page)

                _uiState.update {
                    it.copy(
                        users = response.data,
                        currentPage = response.page,
                        totalPages = response.totalPages,
                        totalUsers = response.total,
                        isLastPage = response.page >= response.totalPages,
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
                    429 -> "Too many requests. Try again later."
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