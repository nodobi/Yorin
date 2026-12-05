package com.hyeok.recipebook.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hyeok.recipebook.R
import com.hyeok.recipebook.designsystem.theme.YorinTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@Composable
fun YorinDatePicker(
    state: DatePickerState,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
    onConfirm: (Long) -> Unit = {}
) {
    DatePickerDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {},
        colors = DatePickerDefaults.colors(
            containerColor = YorinTheme.colors.black7
        )
    ) {
        Column {
            DatePicker(
                state = state,
                title = null,
                headline = null,
                showModeToggle = false,
                colors = DatePickerDefaults.colors(
                    containerColor = YorinTheme.colors.black7,
                    selectedDayContainerColor = YorinTheme.colors.main2,
                    selectedDayContentColor = YorinTheme.colors.black7,
                    todayDateBorderColor = YorinTheme.colors.main2,
                    weekdayContentColor = YorinTheme.colors.main1
                )
            )
            Row(
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                YorinTextButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.btn_cancel),
                    onClick = onDismiss,
                    shape = ButtonShape.Round,
                    size = ButtonSize.Large,
                    color = ButtonColor.Secondary
                )

                YorinTextButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.btn_confirm),
                    onClick = {
                        // initialDate 가 항상 제공된다고 가정
                        // TODO:: 선택한 날짜가 없는 경우 비활성화되도록 변경
                        onConfirm(state.selectedDateMillis ?: 0L)
                    },
                    shape = ButtonShape.Round,
                    size = ButtonSize.Large,
                    color = ButtonColor.Primary
                )
            }
        }
    }
}

@Preview
@Composable
private fun IngredientDatePickerPreview() {
    YorinTheme {
        val datePickerState = rememberYorinDatePickerState(
            initialSelectedDate = LocalDate(2026, 7, 21)
        )

        YorinDatePicker(
            state = datePickerState,
        )
    }
}

@OptIn(ExperimentalTime::class)
@Composable
fun rememberYorinDatePickerState(
    initialSelectedDate: LocalDate?,
    yearRange: IntRange = DatePickerDefaults.YearRange,
    initialDisplayMode: DisplayMode = DisplayMode.Picker,
    selectableDates: SelectableDates = DatePickerDefaults.AllDates,
): DatePickerState {
    val date = initialSelectedDate ?: Clock.System.todayIn(TimeZone.currentSystemDefault())
    val millis = date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

    return rememberDatePickerState(
        initialSelectedDateMillis = millis,
        yearRange = yearRange,
        initialDisplayMode = initialDisplayMode,
        selectableDates = selectableDates
    )
}