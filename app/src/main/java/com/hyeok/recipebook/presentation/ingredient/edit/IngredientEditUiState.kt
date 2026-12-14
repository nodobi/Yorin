package com.hyeok.recipebook.presentation.ingredient.edit

import androidx.compose.runtime.Stable
import kotlinx.datetime.LocalDate

@Stable
sealed interface IngredientEditUiState {
    data object Loading : IngredientEditUiState

    data class Success(
        val name: String,
        val purchaseDate: LocalDate,
        val expirationDate: LocalDate?,
        val description: String,
        val isFinishEdit: Boolean = false,
    ) : IngredientEditUiState

    data object FailToLoad : IngredientEditUiState
}
