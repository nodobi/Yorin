package com.hyeok.recipebook.presentation.util

import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.char

object DateTimeUtil {

    object Patterns {
        val YYYYMMDD = LocalDate.Format {
            year()
            char('-')
            monthNumber()
            char('-')
            day()
        }
    }
}