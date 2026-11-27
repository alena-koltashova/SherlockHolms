package com.example.sherlock.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

// Глобальная переменная для хранения текущего языка
val LocalLanguage = staticCompositionLocalOf { "ru" }

// Универсальная функция для перевода текста прямо в коде
@Composable
fun t(ru: String, en: String): String {
    return if (LocalLanguage.current == "en") en else ru
}