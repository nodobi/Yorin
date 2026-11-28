package com.hyeok.recipebook.data.repository

import com.hyeok.recipebook.data.database.model.RecipeEditModel
import com.hyeok.recipebook.data.database.model.RecipeIngredientModel
import com.hyeok.recipebook.data.database.model.RecipeModel
import com.hyeok.recipebook.data.database.model.RecipeRecommendationModel
import com.hyeok.recipebook.presentation.recipe.list.RecipeItemUiModel
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {

    suspend fun getRecipeCount(): Result<Int>

    suspend fun getRecipesByIngredient(ingredientId: Long): Result<List<RecipeItemUiModel>>

    fun getRecipesSummaries(): Flow<Result<List<RecipeItemUiModel>>>

    fun getRecipeById(recipeId: Long): Flow<RecipeModel?>

    suspend fun updateRecipe(
        recipeId: Long,
        editModel: RecipeEditModel
    ): Result<Long>

    suspend fun addRecipe(editModel: RecipeEditModel): Result<Long>

    suspend fun addRecipeRecord(
        recipeId: Long,
        title: String,
        cookedAt: Long,
        description: String,
        score: Int
    ): Result<Unit>

    suspend fun removeRecipe(recipeId: Long): Result<Unit>

    fun getRecipeRecommendationsStream(): Flow<RecipeRecommendationModel>

    suspend fun getReadyToCookRecipes(limit: Int): Result<List<RecipeModel>>

    suspend fun getRecentlyCookedRecipes(limit: Int): Result<List<RecipeModel>>

    suspend fun checkStockIngredients(recipeIngredients: List<RecipeIngredientModel>): Result<Set<RecipeIngredientModel>>
}