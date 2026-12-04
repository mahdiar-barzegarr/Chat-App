package com.example.chatapp.data.remote.response

data class RegisterResponseModel(
    val access_token: String,

    val refresh_token: String,

    val token_type: String
)

