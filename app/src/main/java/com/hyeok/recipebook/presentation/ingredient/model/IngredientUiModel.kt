package com.hyeok.recipebook.presentation.ingredient.model

import com.hyeok.recipebook.data.database.model.IngredientModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.format.char

data class IngredientUiModel(
    val id: Long,
    val name: String,
    val purchaseDate: LocalDate,
    val expirationDate: LocalDate?,
    val description: String
) {
    fun formatPurchaseDate(
        format: DateTimeFormat<LocalDate> = LocalDate.Format {
            year()
            char('-')
            monthNumber()
            char('-')
            day()
        }
    ): String {
        return purchaseDate.format(format)
    }

    fun formatExpirationDate(
        format: DateTimeFormat<LocalDate> = LocalDate.Format {
            year()
            char('-')
            monthNumber()
            char('-')
            day()
        }
    ): String? {
        return expirationDate?.format(format)
    }

    companion object {
        fun fake(): IngredientUiModel = IngredientUiModel(
            id = 0,
            name = "돼지고기",
            purchaseDate = LocalDate(2026, 7, 21),
            expirationDate = LocalDate(2026, 7, 26),
            description = "메모"
        )
    }
}

fun IngredientModel.toUiModel(): IngredientUiModel =
    IngredientUiModel(
        id = id,
        name = name,
        purchaseDate = LocalDate.fromEpochDays(purchaseDay),
        expirationDate = expirationDay?.let { LocalDate.fromEpochDays(it) },
        description = description
    )

fun IngredientUiModel.toModel() =
    IngredientModel(
        id = id,
        name = name,
        purchaseDay = purchaseDate.toEpochDays(),
        expirationDay = expirationDate?.toEpochDays(),
        description = description
    )