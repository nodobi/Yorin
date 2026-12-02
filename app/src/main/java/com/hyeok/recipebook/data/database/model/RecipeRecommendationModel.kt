package com.hyeok.recipebook.data.database.model

data class RecipeRecommendationModel(
    val recipe: RecipeModel,
    val reason: Set<RecommendationReason>
)