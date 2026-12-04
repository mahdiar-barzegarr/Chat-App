package com.example.chatapp.data.remote.request

import com.google.gson.annotations.SerializedName

data class LoginRequest(

    val email: String,

    val password: String

)
