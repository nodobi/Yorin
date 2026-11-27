package com.hyeok.recipebook.data.database.model

data class RecipeDetailsModel(
    val id: Long = 0,
    val name: String,
    val registerDate: Long,
    val cookingTime: Int,
    val photoUrl: String?,
    val ingredients: List<RecipeIngredientModel>,
    val steps: List<RecipeStepModel>,
    val records: List<RecipeRecordModel>
) {
    val averageScore: Float = records.sumOf { record ->
        record.score
    }.toFloat() / records.size
}

data class RecipeIngredientModel(
    val id: Long,
    val name: String,
    val weightUnit: String,
    val requireQuantity: Int,
)

data class RecipeStepModel(
    val id: Long = 0,
    val order: Int,
    val description: String,
)

data class RecipeRecordModel(
    val id: Long = 0,
    val cookedAt: Long,
    val title: String,
    val description: String,
    val score: Int,
)
