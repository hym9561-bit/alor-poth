package com.example.util

import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppLanguage = staticCompositionLocalOf { "bn" }

fun tr(lang: String, bn: String, en: String): String = if (lang == "en") en else bn

fun toBengaliDigits(input: String): String {
    val map = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯'
    )
    return buildString(input.length) {
        input.forEach { ch -> append(map[ch] ?: ch) }
    }
}

fun formatNumber(lang: String, number: Int): String {
    val s = number.toString()
    return if (lang == "en") s else toBengaliDigits(s)
}

fun formatDurationMs(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = ms / 1000L
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%d:%02d".format(min, sec)
}
