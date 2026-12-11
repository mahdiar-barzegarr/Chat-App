package com.example.chatapp.data.remote.response

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName

data class ProfileResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("bio") val bio: String? = null,
    @SerializedName("image") val image: String? = null,
    @SerializedName("user") val user: User,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)

data class User(
    @SerializedName("id") val id: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)
