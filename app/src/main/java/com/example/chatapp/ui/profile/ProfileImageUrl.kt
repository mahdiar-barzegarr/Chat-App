package com.example.chatapp.ui.profile

import com.example.chatapp.data.ApiConfig

fun profileImageUrl(path: String?): String? =
    path?.takeIf { it.isNotBlank() }?.let { "${ApiConfig.SERVER_HOST}/uploads/$it" }
