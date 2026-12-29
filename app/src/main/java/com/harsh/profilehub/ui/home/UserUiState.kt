package com.harsh.profilehub.ui.home

import com.harsh.profilehub.data.model.User

data class UserUiState(
    val users: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isPaginating: Boolean = false,
    val isLastPage: Boolean = false,
    val error: String? = null
)