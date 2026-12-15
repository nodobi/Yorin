package com.hyeok.recipebook.presentation.ingredient.detail

import androidx.compose.runtime.Stable
import com.hyeok.recipebook.presentation.ingredient.model.IngredientUiModel

@Stable
sealed interface IngredientDetailUiState {
    data object Loading : IngredientDetailUiState

    data class Success(
        val ingredient: IngredientUiModel,
        val remainExpirationDays: Int?,
        val expirationProgress: Float,
        val relatedRecipes: List<String>,
        val isRemoved: Boolean = false,
        val isRemoveFailed: Boolean = false
    ) : IngredientDetailUiState {
        companion object {
            fun fake(): Success = Success(
                ingredient = IngredientUiModel.fake(),
                remainExpirationDays = 5,
                expirationProgress = 0.5f,
                relatedRecipes = emptyList()
            )
        }
    }

    data object IngredientNotFound : IngredientDetailUiState
    data object FailToLoad : IngredientDetailUiState
}
