package com.hyeok.recipebook.data.database.model

data class RecipeSummaryModel(
    val id: Long,
    val name: String,
    val registerDate: Long,
    val cookingTime: Int,
    val photoUrl: String?,
    val rawIngredients: String,
    val averageScore: Float,
)

