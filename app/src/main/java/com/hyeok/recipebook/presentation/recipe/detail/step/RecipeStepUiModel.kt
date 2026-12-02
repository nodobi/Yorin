package com.hyeok.recipebook.presentation.recipe.detail.step

import androidx.compose.runtime.Stable
import com.hyeok.recipebook.data.database.model.RecipeStepModel

// TODO:: 순서 변경은 나중에 구현
@Stable
data class RecipeStepUiModel(
    val id: Long,
    val order: Int,
    val description: String
) {
    companion object {
        fun fake() = RecipeStepUiModel(
            id = 1,
            order = 1,
            description = "Recipe Step 1"
        )

        fun fakes(): List<RecipeStepUiModel> = listOf(
            RecipeStepUiModel(1, 1, "Recipe Step 1"),
            RecipeStepUiModel(2, 2, "Recipe Step 2")
        )
    }
}

fun RecipeStepModel.toUiModel() = RecipeStepUiModel(
    id = id,
    order = order,
    description = description
)

fun RecipeStepUiModel.toModel() = RecipeStepModel(
    id = id,
    order = order,
    description = description
)