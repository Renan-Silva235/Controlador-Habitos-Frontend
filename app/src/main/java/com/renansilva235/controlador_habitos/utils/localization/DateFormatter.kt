package com.renansilva235.controlador_habitos.utils.localization

import android.text.format.DateFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateFormatter {

    fun fullDate(date: LocalDate, locale: Locale): String {
        val pattern = DateFormat.getBestDateTimePattern(locale, "dMMMMy")
        return date.format(DateTimeFormatter.ofPattern(pattern, locale))
    }

    fun shortDate(date: LocalDate, locale: Locale): String {
        val pattern = DateFormat.getBestDateTimePattern(locale, "dMMMy")
        return date.format(DateTimeFormatter.ofPattern(pattern, locale))
    }

    fun monthAndYear(month: YearMonth, locale: Locale): String {
        val pattern = DateFormat.getBestDateTimePattern(locale, "MMMMy")
        return month.format(DateTimeFormatter.ofPattern(pattern, locale))
    }
}