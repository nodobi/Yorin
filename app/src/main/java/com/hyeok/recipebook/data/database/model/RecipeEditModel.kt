package com.hyeok.recipebook.data.database.model

data class RecipeEditModel(
    val name: String,
    val cookingTime: Int,
    val photoUrl: String? = null,
    val ingredients: List<RecipeIngredientModel>,
    val steps: List<RecipeStepModel>,
    val records: List<RecipeRecordModel>
)
