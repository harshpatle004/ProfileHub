package com.harsh.profilehub.data.repository

import com.harsh.profilehub.data.model.UserResponse
import com.harsh.profilehub.data.remote.RetrofitClient

class UserRepository {

    suspend fun getUsers(page: Int): UserResponse {
        return RetrofitClient.api.getUsers(
            page = page,
            perPage = 5
        )
    }
}