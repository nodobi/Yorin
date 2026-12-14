package com.hyeok.recipebook.presentation.ingredient.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hyeok.recipebook.R
import com.hyeok.recipebook.data.validation.FormType
import com.hyeok.recipebook.designsystem.components.ButtonShape
import com.hyeok.recipebook.designsystem.components.ButtonSize
import com.hyeok.recipebook.designsystem.components.YorinAppbar
import com.hyeok.recipebook.designsystem.components.YorinDatePicker
import com.hyeok.recipebook.designsystem.components.YorinModalBottomSheet
import com.hyeok.recipebook.designsystem.components.YorinText
import com.hyeok.recipebook.designsystem.components.YorinTextButton
import com.hyeok.recipebook.designsystem.components.YorinTextField
import com.hyeok.recipebook.designsystem.components.rememberYorinDatePickerState
import com.hyeok.recipebook.designsystem.theme.YorinTheme
import com.hyeok.recipebook.presentation.ingredient.edit.model.IngredientEditUiModel
import com.hyeok.recipebook.presentation.recipe.component.formfield.BasicFormField
import com.hyeok.recipebook.presentation.recipe.component.formfield.FormFieldState
import com.hyeok.recipebook.presentation.recipe.component.formfield.rememberFormFieldState
import com.hyeok.recipebook.presentation.util.DateTimeUtil
import com.hyeok.recipebook.presentation.util.ext.toLocalDate
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngredientEditSheet(
    state: IngredientEditUiState,
    isNewIngredient: Boolean,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(),
    onDismiss: () -> Unit = {},
    onComplete: (IngredientEditUiModel) -> Unit = {}
) {
    when (state) {
        IngredientEditUiState.Loading, IngredientEditUiState.FailToLoad -> Unit

        is IngredientEditUiState.Success -> {
            val name = rememberFormFieldState(state.name, FormType.IngredientName)
            val purchaseState = rememberTextFieldState(
                state.purchaseDate.format(DateTimeUtil.Patterns.YYYYMMDD)
            )
            val expirationState = rememberTextFieldState(
                state.expirationDate?.format(DateTimeUtil.Patterns.YYYYMMDD) ?: ""
            )
            val descriptionState = rememberTextFieldState(state.description)

            YorinModalBottomSheet(
                modifier = Modifier.fillMaxWidth(),
                sheetState = sheetState,
                onDismiss = onDismiss
            ) {
                IngredientEditLayout(
                    modifier = modifier,
                    title = if (isNewIngredient)
                        stringResource(R.string.ingredient_edit_add_title)
                    else
                        stringResource(R.string.ingredient_edit_edit_title),
                    name = name,
                    purchaseState = purchaseState,
                    expirationState = expirationState,
                    descriptionState = descriptionState,
                    initialSelectedPurchaseDate = state.purchaseDate,
                    initialSelectedExpirationDate = state.expirationDate,
                    onChangePurchaseDate = { utcEpochMilliseconds ->
                        purchaseState.setTextAndPlaceCursorAtEnd(
                            utcEpochMilliseconds.toLocalDate().format(DateTimeUtil.Patterns.YYYYMMDD)
                        )
                    },
                    onChangeExpirationDate = { utcEpochMilliseconds ->
                        expirationState.setTextAndPlaceCursorAtEnd(
                            utcEpochMilliseconds.toLocalDate().format(DateTimeUtil.Patterns.YYYYMMDD)
                        )
                    },
                    onCompleteEdit = {
                        name.revealError()

                        if (name.isValid) {
                            onComplete(
                                IngredientEditUiModel(
                                    name = name.text,
                                    purchaseDate = LocalDate.parse(
                                        purchaseState.text,
                                        DateTimeUtil.Patterns.YYYYMMDD
                                    ),
                                    expirationDate = expirationState.text
                                        .takeIf { it.isNotEmpty() }
                                        ?.let { LocalDate.parse(it, DateTimeUtil.Patterns.YYYYMMDD) },
                                    description = descriptionState.text.toString(),
                                )
                            )
                        }
                    },
                    onDismiss = onDismiss
                )
            }
        }
    }
}

@Composable
fun IngredientEditLayout(
    title: String,
    name: FormFieldState,
    purchaseState: TextFieldState,
    expirationState: TextFieldState,
    descriptionState: TextFieldState,
    initialSelectedPurchaseDate: LocalDate?,
    initialSelectedExpirationDate: LocalDate?,
    modifier: Modifier = Modifier,
    onChangePurchaseDate: (Long) -> Unit = {},
    onChangeExpirationDate: (Long) -> Unit = {},
    onCompleteEdit: () -> Unit = {},
    onDismiss: () -> Unit = {},
) {
    Column(
        modifier = modifier
    ) {
        YorinAppbar(
            title = title,
            titleAlignment = Alignment.CenterStart,
            action = {
                Icon(
                    modifier = Modifier
                        .clickable {
                            onDismiss()
                        },
                    imageVector = ImageVector.vectorResource(R.drawable.ic_close),
                    contentDescription = null
                )
            }
        )
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            LabeledFormField(
                modifier = Modifier.fillMaxWidth(),
                state = name,
                label = stringResource(R.string.ingredient_edit_name_label),
                placeHolder = stringResource(R.string.ingredient_edit_name_hint)
            )

            LabeledSpinner(
                modifier = Modifier.fillMaxWidth(),
                state = purchaseState,
                label = stringResource(R.string.ingredient_edit_purchase_label),
                placeHolder = stringResource(R.string.ingredient_edit_purchase_hint),
                initialSelectedDate = initialSelectedPurchaseDate,
                onSelectDate = onChangePurchaseDate
            )

            LabeledSpinner(
                modifier = Modifier.fillMaxWidth(),
                state = expirationState,
                label = stringResource(R.string.ingredient_edit_expiration_label),
                placeHolder = stringResource(R.string.ingredient_edit_expiration_hint),
                initialSelectedDate = initialSelectedExpirationDate,
                onSelectDate = onChangeExpirationDate
            )

            LabeledTextField(
                modifier = Modifier.fillMaxWidth(),
                state = descriptionState,
                label = stringResource(R.string.ingredient_edit_description_label),
                placeHolder = stringResource(R.string.ingredient_edit_description_hint)
            )
        }
        HorizontalDivider(
            color = YorinTheme.colors.black5
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            YorinTextButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.btn_do_save),
                shape = ButtonShape.Round,
                size = ButtonSize.Large,
                onClick = onCompleteEdit
            )
        }
    }
}

@Composable
private fun LabeledFormField(
    label: String,
    state: FormFieldState,
    modifier: Modifier = Modifier,
    placeHolder: String = ""
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        YorinText(
            modifier = Modifier
                .fillMaxWidth(),
            text = label,
            textAlign = TextAlign.Start,
            style = YorinTheme.typography.body2
        )

        BasicFormField(
            modifier = Modifier
                .fillMaxWidth(),
            state = state,
            placeHolder = placeHolder
        )
    }
}

@Composable
private fun LabeledTextField(
    label: String,
    state: TextFieldState,
    modifier: Modifier = Modifier,
    placeHolder: String = ""
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        YorinText(
            modifier = Modifier
                .fillMaxWidth(),
            text = label,
            textAlign = TextAlign.Start,
            style = YorinTheme.typography.body2
        )

        YorinTextField(
            modifier = Modifier
                .fillMaxWidth(),
            state = state,
            placeHolder = placeHolder
        )
    }
}

@Composable
private fun LabeledSpinner(
    label: String,
    state: TextFieldState,
    onSelectDate: (Long) -> Unit,
    modifier: Modifier = Modifier,
    placeHolder: String = "",
    initialSelectedDate: LocalDate?,
    selectableDates: SelectableDates = DatePickerDefaults.AllDates
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    val datePickerState = rememberYorinDatePickerState(
        initialSelectedDate = initialSelectedDate,
        selectableDates = selectableDates
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        YorinText(
            modifier = Modifier
                .fillMaxWidth(),
            text = label,
            textAlign = TextAlign.Start,
            style = YorinTheme.typography.body2
        )

        YorinTextField(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(selectedDate) {
                    awaitEachGesture {
                        awaitFirstDown(pass = PointerEventPass.Initial)
                        val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                        if (upEvent != null) {
                            showDatePicker = true
                        }
                    }
                },
            state = state,
            enabled = false,
            readOnly = true,
            placeHolder = placeHolder,
            leadingIcon = {
                Icon(
                    modifier = Modifier.size(16.dp),
                    imageVector = ImageVector.vectorResource(R.drawable.ic_calendar),
                    contentDescription = null
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_arrow_down_mini),
                    contentDescription = null
                )
            }
        )
    }

    if (showDatePicker) {
        YorinDatePicker(
            state = datePickerState,
            onDismiss = {
                showDatePicker = false
            },
            onConfirm = { selectedDateMillis ->
                onSelectDate(selectedDateMillis)
                showDatePicker = false
            }
        )
    }
}

@Preview
@Composable
private fun IngredientEditSheetPreview() {
    YorinTheme {
        IngredientEditLayout(
            modifier = Modifier.background(YorinTheme.colors.black7),
            title = stringResource(R.string.ingredient_edit_add_title),
            name = rememberFormFieldState("", FormType.IngredientName),
            purchaseState = rememberTextFieldState(),
            expirationState = rememberTextFieldState(),
            descriptionState = rememberTextFieldState(),
            initialSelectedPurchaseDate = LocalDate(2026, 7, 21),
            initialSelectedExpirationDate = LocalDate(2026, 7, 21),
        )
    }
}