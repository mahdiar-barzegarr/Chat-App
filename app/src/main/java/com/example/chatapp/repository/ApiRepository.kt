package com.example.chatapp.repository


import com.example.chatapp.data.remote.api.ApiService
import com.example.chatapp.data.remote.request.LoginRequest
import com.example.chatapp.data.remote.request.RegisterRequest
import com.example.chatapp.data.remote.response.LoginResponse
import com.example.chatapp.data.remote.response.ProfileResponse
import com.example.chatapp.data.remote.response.RegisterResponseModel
import com.example.loginproject.data.remote.request.LoginRequest
import com.example.loginproject.data.remote.request.RegisterRequest
import com.example.loginproject.data.remote.response.ProfileResponse
import com.example.loginproject.models.LoginResponseModel
import com.example.loginproject.models.RegisterResponseModel
import jakarta.inject.Inject
import retrofit2.Response

class ApiRepository @Inject constructor(

    private val api: ApiService

) {

    suspend fun register(

        request: RegisterRequest

    ): Response<RegisterResponseModel> {

        return api.register(request)

    }


    suspend fun login(

        request: LoginRequest

    ): Response<LoginResponse> {

        return api.login(request)

    }

    suspend fun getProfile(): Response<ProfileResponse> = api.getProfile()

}