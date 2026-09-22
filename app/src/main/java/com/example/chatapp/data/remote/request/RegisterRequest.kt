package com.example.chatapp.data.remote.request

import com.google.gson.annotations.SerializedName

data class RegisterRequest(

    @SerializedName("full_name")
    val fullName: String,

    val password: String

)