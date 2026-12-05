package com.hyeok.recipebook.core.time

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface TimeProvider {

    fun today(): LocalDate
    fun observeToday(): Flow<LocalDate>
}