package com.example.chatapp.data.remote.response

import com.google.gson.annotations.SerializedName

data class RefreshResponse(
    @SerializedName("access_token") val access: String?,
    @SerializedName("refresh_token") val refresh: String?
)
