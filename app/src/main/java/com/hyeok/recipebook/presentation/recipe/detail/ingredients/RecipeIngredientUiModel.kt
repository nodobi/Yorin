package com.hyeok.recipebook.presentation.recipe.detail.ingredients

import com.hyeok.recipebook.data.database.model.RecipeIngredientModel

/**
 * 레시피 화면의 재료 데이터를 갖는 UiModel
 *
 * @property id 재료의 id
 * @property name 재료의 이름
 * @property unit 단위
 * @property requireQuantity 필요한 재료의 양
 * @property isInStock 요리에 사용할 재료가 있는지 여부
 */
data class RecipeIngredientUiModel(
    val id: Long,
    val name: String,
    val unit: String,
    val requireQuantity: Int,
    val isInStock: Boolean
) {
    companion object Companion {
        val dummy1 = RecipeIngredientUiModel(
            id = 0,
            name = "재료 이름",
            unit = "g",
            requireQuantity = 100,
            isInStock = true
        )
        val dummy2 = RecipeIngredientUiModel(
            id = 1,
            name = "재료 이름",
            unit = "g",
            requireQuantity = 100,
            isInStock = false
        )
    }
}

fun RecipeIngredientModel.toUiModel(isInStock: Boolean) = RecipeIngredientUiModel(
    id = id,
    name = name,
    unit = weightUnit,
    requireQuantity = requireQuantity,
    isInStock = isInStock
)

fun RecipeIngredientUiModel.toModel() = RecipeIngredientModel(
    id = id,
    name = name,
    weightUnit = unit,
    requireQuantity = requireQuantity
)