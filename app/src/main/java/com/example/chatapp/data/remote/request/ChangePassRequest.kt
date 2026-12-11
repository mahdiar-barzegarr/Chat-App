package com.example.chatapp.data.remote.request

data class ChangePassRequest(

    val old_password: String,

    val password: String,

    val confirm_password: String,

)
