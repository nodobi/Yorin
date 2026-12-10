package com.hyeok.recipebook.presentation.ingredient.list

import com.hyeok.recipebook.presentation.ingredient.model.IngredientUiModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

data class IngredientsUiState(
    val ingredients: List<IngredientItemUiModel>,
    val expiredCount: Int,
) {
    companion object {
        fun fake() = IngredientsUiState(
            ingredients = listOf(IngredientItemUiModel.fake()),
            expiredCount = 1,
        )

        fun empty() = IngredientsUiState(
            ingredients = emptyList(),
            expiredCount = 0,
        )
    }
}

/**
 * 재료 목록의 아이템을 나타내는 model
 *
 * @property remainExpirationDays 유효기간까지 남은 일수, 유효기간이 지난 경우 -1, 유효기간이 없는 경우 null
 * @property daysSincePurchase 구매일로부터 지난 일수
 */
data class IngredientItemUiModel(
    val id: Long,
    val name: String,
    val purchaseDate: LocalDate,
    val expirationDate: LocalDate?,
    val description: String,
    val remainExpirationDays: Int?,
    val daysSincePurchase: Int,
) {
    companion object {
        fun fake() = IngredientItemUiModel(
            id = 0,
            name = "돼지고기",
            purchaseDate = LocalDate(2026, 7, 21),
            expirationDate = LocalDate(2026, 7, 26),
            description = "메모",
            remainExpirationDays = 1,
            daysSincePurchase = 4,
        )
    }
}

fun IngredientUiModel.toItemUiModel(today: LocalDate): IngredientItemUiModel =
    IngredientItemUiModel(
        id = id,
        name = name,
        purchaseDate = purchaseDate,
        expirationDate = expirationDate,
        description = description,
        remainExpirationDays = expirationDate?.let { today.daysUntil(it).coerceAtLeast(-1) },
        daysSincePurchase = purchaseDate.daysUntil(today),
    )
