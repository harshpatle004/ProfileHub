package com.harsh.profilehub.data.repository

import com.harsh.profilehub.data.remote.ApiService
import com.harsh.profilehub.data.model.UserResponse

class UserRepository(private val apiService: ApiService) {

    suspend fun getUsers(page: Int): UserResponse {
        return apiService.getUsers(
            page = page,
            perPage = 5
        )
    }
}