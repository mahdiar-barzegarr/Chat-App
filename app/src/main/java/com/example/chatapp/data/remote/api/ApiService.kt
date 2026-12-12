package com.example.chatapp.data.remote.api

import com.example.chatapp.data.ApiConfig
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
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {



    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("verify")
    suspend fun verify(@Body request: VerifyRequest): Response<VerifyResponse>

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponseModel>

    @POST("refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<RefreshResponse>

    @POST("change-password")
    suspend fun change_password(@Body request: ChangePassRequest): Response<ChangePassResponse>

    @GET("profile")
    suspend fun profile(): Response<ProfileResponse>

    @Multipart
    @POST("profile/image")
    suspend fun profile_image(@Part image: MultipartBody.Part): Response<ProfileImageResponse>
//
//    @POST("search/")
//    suspend fun search(@Body request: ChangePassRequest): Response<ChangePassResponse>

}