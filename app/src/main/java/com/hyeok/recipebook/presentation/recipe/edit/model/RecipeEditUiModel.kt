package com.hyeok.recipebook.presentation.recipe.edit.model

import androidx.compose.runtime.Stable
import com.hyeok.recipebook.data.database.model.RecipeEditModel
import com.hyeok.recipebook.data.database.model.RecipeModel
import com.hyeok.recipebook.presentation.recipe.detail.records.RecipeRecordUiModel
import com.hyeok.recipebook.presentation.recipe.detail.records.toModel
import com.hyeok.recipebook.presentation.recipe.detail.records.toUiModel
import com.hyeok.recipebook.presentation.recipe.detail.step.RecipeStepUiModel
import com.hyeok.recipebook.presentation.recipe.detail.step.toModel
import com.hyeok.recipebook.presentation.recipe.detail.step.toUiModel

@Stable
data class RecipeEditUiModel(
    val name: String,
    val cookingTime: Int,
    val photoUrl: String? = null,
    val ingredients: List<RecipeIngredientEditUiModel>,
    val steps: List<RecipeStepUiModel>,
    val cookingRecords: List<RecipeRecordUiModel>,
) {
    companion object {
        fun empty() = RecipeEditUiModel(
            name = "",
            cookingTime = 0,
            ingredients = emptyList(),
            steps = emptyList(),
            cookingRecords = emptyList()
        )
    }
}

fun RecipeEditUiModel.toModel() = RecipeEditModel(
    name = name,
    cookingTime = cookingTime,
    photoUrl = photoUrl,
    ingredients = ingredients.map { it.toModel() },
    steps = steps.map { it.toModel() },
    records = cookingRecords.map { it.toModel() },
)

fun RecipeModel.toEditUiModel(): RecipeEditUiModel = RecipeEditUiModel(
    name = name,
    cookingTime = cookingTime,
    photoUrl = photoUrl,
    ingredients = ingredients.map { it.toEditUiModel() },
    steps = steps.map { it.toUiModel() },
    cookingRecords = records.map { it.toUiModel() }
)