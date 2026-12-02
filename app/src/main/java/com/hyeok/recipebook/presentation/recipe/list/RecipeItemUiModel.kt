package com.hyeok.recipebook.presentation.recipe.list

import com.hyeok.recipebook.data.database.model.RecipeSummaryModel

data class RecipeItemUiModel(
    val id: Long,
    val name: String,
    val photoUri: String? = null,
    val ingredients: List<String>,
    val averageScore: Float,
    val cookingTime: Int,
)

internal fun RecipeSummaryModel.toUiModel(): RecipeItemUiModel =
    RecipeItemUiModel(
        id = id,
        name = name,
        photoUri = photoUrl,
        ingredients = rawIngredients.split(","),
        averageScore = averageScore,
        cookingTime = cookingTime
    )