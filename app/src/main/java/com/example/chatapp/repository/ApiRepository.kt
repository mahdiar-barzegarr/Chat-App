package com.example.chatapp.repository


import com.example.chatapp.data.remote.api.ApiService
import com.example.chatapp.data.remote.request.ChangePassRequest
import com.example.chatapp.data.remote.request.LoginRequest
import com.example.chatapp.data.remote.request.ProfileImageRequest
import com.example.chatapp.data.remote.request.RefreshRequest
import com.example.chatapp.data.remote.request.RegisterRequest
import com.example.chatapp.data.remote.request.VerifyRequest
import com.example.chatapp.data.remote.response.ChangePassResponse
import com.example.chatapp.data.remote.response.LoginResponse
import com.example.chatapp.data.remote.response.ProfileImageResponse
import com.example.chatapp.data.remote.response.ProfileResponse
import com.example.chatapp.data.remote.response.RefreshResponse
import com.example.chatapp.data.remote.response.RegisterResponseModel
import com.example.chatapp.data.remote.response.VerifyResponse
import jakarta.inject.Inject
import okhttp3.MultipartBody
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


    suspend fun verify(

        request: VerifyRequest

    ): Response<VerifyResponse> {

        return api.verify(request)

    }


    suspend fun refresh(

        request: RefreshRequest

    ): Response<RefreshResponse> {

        return api.refresh(request)

    }

    suspend fun change_password(

        request: ChangePassRequest

    ): Response<ChangePassResponse> {

        return api.change_password(request)

    }

    suspend fun profile(): Response<ProfileResponse> {

        return api.profile()

    }

    suspend fun profile_mage(image: MultipartBody.Part): Response<ProfileImageResponse> =
        api.profile_image(image)



}