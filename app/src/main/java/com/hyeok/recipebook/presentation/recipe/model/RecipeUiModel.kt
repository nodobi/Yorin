package com.hyeok.recipebook.presentation.recipe.model

import com.hyeok.recipebook.data.database.model.RecipeDetailsModel
import com.hyeok.recipebook.data.database.model.RecipeRecordModel
import com.hyeok.recipebook.data.database.model.RecipeStepModel
import com.hyeok.recipebook.presentation.recipe.detail.ingredients.RecipeIngredientUiModel
import com.hyeok.recipebook.presentation.recipe.detail.ingredients.toModel
import com.hyeok.recipebook.presentation.recipe.detail.ingredients.toUiModel
import com.hyeok.recipebook.presentation.recipe.detail.records.RecipeRecordUiModel
import com.hyeok.recipebook.presentation.recipe.detail.records.toModel
import com.hyeok.recipebook.presentation.recipe.detail.records.toUiModel
import com.hyeok.recipebook.presentation.recipe.detail.step.RecipeStepUiModel
import com.hyeok.recipebook.presentation.recipe.detail.step.toModel
import com.hyeok.recipebook.presentation.recipe.detail.step.toUiModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class RecipeUiModel(
    val id: Long,
    val name: String,
    val registerDate: LocalDate,
    val cookingTime: Int,
    val averageScore: Float,
    val photoUrl: String?,
    val ingredients: List<RecipeIngredientUiModel>,
    val steps: List<RecipeStepUiModel>,
    val cookingRecords: List<RecipeRecordUiModel>,
) {
    companion object {
        fun fake(): RecipeUiModel = RecipeUiModel(
            id = 1,
            name = "김치찌개",
            registerDate = LocalDate(2026, 8, 16),
            cookingTime = 30,
            averageScore = 4.4f,
            photoUrl = "",
            ingredients = listOf(
                RecipeIngredientUiModel(
                    id = 1,
                    name = "김치",
                    unit = "g",
                    requireQuantity = 100,
                    stockQuantity = 200
                ),
                RecipeIngredientUiModel(
                    id = 2,
                    name = "두부",
                    unit = "g",
                    requireQuantity = 100,
                    stockQuantity = 50
                )
            ),
            steps = listOf(),
            cookingRecords = listOf(),
        )

        @OptIn(ExperimentalTime::class)
        fun empty() = RecipeUiModel(
            id = 0,
            name = "",
            registerDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
            cookingTime = 0,
            averageScore = 0.0f,
            photoUrl = null,
            ingredients = listOf(),
            steps = listOf(),
            cookingRecords = listOf()
        )
    }
}

fun RecipeDetailsModel.toUiModel(stockQuantity: Map<String, Int>) = RecipeUiModel(
    id = id,
    name = name,
    registerDate = LocalDate.fromEpochDays(registerDate),
    cookingTime = cookingTime,
    averageScore = averageScore,
    photoUrl = photoUrl,
    ingredients = ingredients.map { ingredient -> ingredient.toUiModel(stockQuantity[ingredient.name] ?: 0) },
    steps = steps.map(RecipeStepModel::toUiModel),
    cookingRecords = records.map(RecipeRecordModel::toUiModel)
)

fun RecipeUiModel.toModel() = RecipeDetailsModel(
    id = id,
    name = name,
    registerDate = registerDate.toEpochDays(),
    cookingTime = cookingTime,
    photoUrl = photoUrl,
    ingredients = ingredients.map { it.toModel() },
    steps = steps.map { it.toModel() },
    records = cookingRecords.map { it.toModel() }
)