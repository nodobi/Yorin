package com.hyeok.recipebook.data.repository.impl

import com.hyeok.recipebook.core.time.TimeProvider
import com.hyeok.recipebook.data.database.model.RecipeEditModel
import com.hyeok.recipebook.data.database.model.RecipeIngredientModel
import com.hyeok.recipebook.data.database.model.RecipeModel
import com.hyeok.recipebook.data.database.model.RecipeRecommendationModel
import com.hyeok.recipebook.data.database.model.RecipeRecordModel
import com.hyeok.recipebook.data.database.model.RecipeSummaryModel
import com.hyeok.recipebook.data.database.model.RecommendationReason
import com.hyeok.recipebook.data.repository.RecipeRepository
import com.hyeok.recipebook.data.source.IngredientLocalDataSource
import com.hyeok.recipebook.data.source.RecipeLocalDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class RecipeRepositoryImpl @Inject constructor(
    private val recipeLocalDataSource: RecipeLocalDataSource,
    private val ingredientLocalDataSource: IngredientLocalDataSource,
    private val timeProvider: TimeProvider
) : RecipeRepository {
    override suspend fun getRecipeCount(): Result<Int> = runCatching {
        recipeLocalDataSource.getRecipeCount()
    }

    override suspend fun getRecipeSummariesByIngredient(ingredientId: Long): List<RecipeSummaryModel> {
        val ingredient = ingredientLocalDataSource.getIngredient(ingredientId).firstOrNull()

        return if (ingredient == null) emptyList()
        else {
            recipeLocalDataSource.getRecipeByIngredient(
                ingredientName = ingredient.name
            ).map {
                RecipeSummaryModel(
                    id = it.id,
                    name = it.name,
                    registerDate = it.registerDate,
                    cookingTime = it.cookingTime,
                    photoUrl = it.photoUrl,
                    rawIngredients = it.ingredients.joinToString { it.name },
                    averageScore = it.averageScore
                )
            }
        }
    }

    override fun getRecipesSummaries(): Flow<List<RecipeSummaryModel>> = recipeLocalDataSource
        .getRecipesSummaries()

    override fun getRecipeById(recipeId: Long): Flow<RecipeModel?> = recipeLocalDataSource
        .getRecipesWithDetailsById(recipeId)

    override suspend fun updateRecipe(
        recipeId: Long,
        editModel: RecipeEditModel
    ): Result<Long> = runCatching {
        recipeLocalDataSource.updateRecipe(
            recipeId = recipeId,
            recipeEditModel = editModel
        )
    }

    override suspend fun addRecipe(editModel: RecipeEditModel): Result<Long> = runCatching {
        recipeLocalDataSource.addRecipe(
            recipeEditModel = editModel,
            registerDate = timeProvider.today().toEpochDays()
        )
    }

    override suspend fun addRecipeRecord(
        recipeId: Long,
        title: String,
        cookedAt: Long,
        description: String,
        score: Int
    ): Result<Unit> = runCatching {
        recipeLocalDataSource.addRecipeRecord(
            recipeId = recipeId,
            record = RecipeRecordModel(
                id = 0,
                cookedAt = cookedAt,
                title = title,
                description = description,
                score = score,
            )
        )
    }

    override suspend fun removeRecipe(recipeId: Long): Result<Unit> = runCatching {
        recipeLocalDataSource.removeRecipe(recipeId)
    }

    override fun getRecipeRecommendationsStream(): Flow<RecipeRecommendationModel> = flow {
        val recipes = recipeLocalDataSource.getRecipesWithDetails()

        // 이름이 같은 재료가 있을 수 있다
        val stockMap = ingredientLocalDataSource.getIngredients().first().groupBy { it.name }

        val recommends = recipes.map { recipeDetail ->
            val reason = mutableSetOf<RecommendationReason>()
            val today = timeProvider.today().toEpochDays()

            val missingIngredient = recipeDetail.ingredients.filterNot { it.isInStock(stockMap.keys) }

            // 같은 이름을 가진 재료들이 모두 소비기한에 가깝다면 모두 포함한다
            val expiringIngredients = recipeDetail.ingredients
                .flatMap { stockMap[it.name].orEmpty() }
                .filter { ownedIngredient ->
                    val expirationDay = ownedIngredient.expirationDay ?: return@filter false
                    val daysToExpiration = expirationDay - today

                    daysToExpiration in 0..2
                }

            if (missingIngredient.isEmpty()) {
                reason.add(RecommendationReason.ReadyToCook)
            } else if (missingIngredient.size <= 2) {
                reason.add(RecommendationReason.MissingIngredients(missingIngredient))
            }

            if (expiringIngredients.isNotEmpty()) {
                reason.add(RecommendationReason.UseExpiringIngredients(expiringIngredients))
            }

            if (reason.isEmpty()) null
            else RecipeRecommendationModel(
                recipe = recipeDetail,
                reason = reason
            )
        }.filterNotNull()

        recommends.forEach {
            emit(it)
        }
    }

    override suspend fun getReadyToCookRecipes(limit: Int): Result<List<RecipeModel>> = runCatching {
        val recipes = recipeLocalDataSource.getRecipesWithDetails()
        val ownedIngredientNames = ingredientLocalDataSource.getIngredients().first()
            .map { it.name }
            .toSet()

        recipes.filter {
            it.ingredients.all { requiredIngredient -> requiredIngredient.isInStock(ownedIngredientNames) }
        }.take(limit)
    }

    override suspend fun getRecentlyCookedRecipes(limit: Int): Result<List<RecipeModel>> = runCatching {
        recipeLocalDataSource.getRecentlyCookedRecipes(limit)
    }

    override suspend fun checkStockIngredients(recipeIngredients: List<RecipeIngredientModel>): Result<Set<RecipeIngredientModel>> = runCatching {
        // 이름이 정확하게 일치하는 재료만 보유한 것으로 판단
        val ownedIngredientNames = recipeIngredients
            .map { it.name }
            .filter { name -> ingredientLocalDataSource.getIngredients(name).isNotEmpty() }
            .toSet()

        recipeIngredients.filter { it.isInStock(ownedIngredientNames) }.toSet()
    }
}

private fun RecipeIngredientModel.isInStock(ownedIngredientNames: Set<String>): Boolean =
    name in ownedIngredientNames