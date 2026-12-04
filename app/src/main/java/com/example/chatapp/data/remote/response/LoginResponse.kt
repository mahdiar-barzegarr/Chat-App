package com.example.chatapp.data.remote.response

import com.google.gson.annotations.SerializedName


data class LoginResponse(
    @SerializedName("access_token")
    val accessToken: String? = null,

    @SerializedName("refresh_token")
    val refreshToken: String? = null,

    val token_type: String? = null
)
