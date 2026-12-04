package com.hyeok.recipebook.presentation.ingredient.edit

import com.hyeok.recipebook.presentation.ingredient.model.IngredientUiModel
import kotlinx.datetime.LocalDate

data class IngredientEditUiState(
    val ingredient: IngredientUiModel?,
    val today: LocalDate
) {
    companion object {
        fun fake(): IngredientEditUiState = IngredientEditUiState(
            ingredient = IngredientUiModel.fake(),
            today = LocalDate(2026, 7 ,21)
        )

        fun empty(today: LocalDate): IngredientEditUiState = IngredientEditUiState(
            ingredient = null,
            today = today
        )
    }
}
