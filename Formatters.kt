package com.example.sleeptrack.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Formatta un numero con una cifra decimale e la virgola (es. 7,5)
fun formatNumber(value: Double): String =
    String.format(Locale.ITALIAN, "%.1f", value)

// Trasforma i "giorni dall'epoca" in una data leggibile (es. "gio 17 dic 2026")
fun formatDate(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay)
        .format(DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.ITALIAN))
