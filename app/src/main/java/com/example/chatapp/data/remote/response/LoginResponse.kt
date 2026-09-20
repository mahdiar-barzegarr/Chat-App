package com.example.chatapp.data.remote.response

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    val full_name: String? = null,
    val access: String? = null,
    val refresh: String? = null
)
