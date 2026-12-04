package com.example.chatapp.utilities

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

fun setLanguage(tag: String) {
    AppCompatDelegate.setApplicationLocales(
        LocaleListCompat.forLanguageTags(tag)
    )
}