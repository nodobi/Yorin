package com.hyeok.recipebook.presentation.ingredient.edit.model

import androidx.compose.runtime.Stable
import com.hyeok.recipebook.presentation.ingredient.model.IngredientUiModel
import kotlinx.datetime.LocalDate

@Stable
data class IngredientEditUiModel(
    val name: String,
    val purchaseDate: LocalDate,
    val expirationDate: LocalDate?,
    val description: String,
)

fun IngredientUiModel.toEditUiModel(): IngredientEditUiModel = IngredientEditUiModel(
    name = name,
    purchaseDate = purchaseDate,
    expirationDate = expirationDate,
    description = description,
)
