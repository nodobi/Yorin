package com.hyeok.recipebook.core.time

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class TimeProviderImpl(
    private val timeZone: TimeZone
) : TimeProvider {
    @OptIn(ExperimentalTime::class)
    private fun now(): Instant = Clock.System.now()

    @OptIn(ExperimentalTime::class)
    override fun today(): LocalDate {
        return now().toLocalDateTime(timeZone).date
    }

    @OptIn(ExperimentalTime::class)
    override fun observeToday(): Flow<LocalDate> = flow {
        while (true) {
            val now = Clock.System.now()
            val today = now.toLocalDateTime(timeZone).date
            // 써머타임과 같은 변수를 고려한 자정 시간
            val midnight = today.plus(1, DateTimeUnit.DAY).atStartOfDayIn(timeZone)

            emit(today)
            delay(midnight - now)
        }
    }
}