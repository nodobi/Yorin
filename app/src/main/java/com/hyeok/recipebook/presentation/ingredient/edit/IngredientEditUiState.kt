package com.hyeok.recipebook.presentation.ingredient.edit

import com.hyeok.recipebook.presentation.ingredient.model.IngredientUiModel

data class IngredientEditUiState(
    val ingredient: IngredientUiModel?,
) {
    companion object {
        fun fake(): IngredientEditUiState = IngredientEditUiState(
            ingredient = IngredientUiModel.fake(),
        )

        fun empty(): IngredientEditUiState = IngredientEditUiState(
            ingredient = null,
        )
    }
}
