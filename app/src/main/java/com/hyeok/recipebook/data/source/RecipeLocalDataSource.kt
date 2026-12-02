package com.hyeok.recipebook.data.source

import com.hyeok.recipebook.data.database.dao.RecipeDao
import com.hyeok.recipebook.data.database.dao.WeightUnitDao
import com.hyeok.recipebook.data.database.entity.RecipeRecordEntity
import com.hyeok.recipebook.data.database.model.RecipeModel
import com.hyeok.recipebook.data.database.model.RecipeEditModel
import com.hyeok.recipebook.data.database.model.RecipeIngredientModel
import com.hyeok.recipebook.data.database.model.RecipeRecordModel
import com.hyeok.recipebook.data.database.model.RecipeStepModel
import com.hyeok.recipebook.data.database.model.RecipeSummaryModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RecipeLocalDataSource @Inject constructor(
    private val recipeDao: RecipeDao,
    private val weightUnitDao: WeightUnitDao,
) {
    suspend fun getRecipeCount(): Int = recipeDao.getRecipeCount()

    fun getRecipesSummaries(): Flow<List<RecipeSummaryModel>> = recipeDao.getRecipesSummaries()

    suspend fun getRecipeByIngredient(ingredientName: String): List<RecipeModel> =
        recipeDao.getRecipeByIngredientName(ingredientName)
            .map { (recipe, ingredients, steps, records) ->
                RecipeModel(
                    id = recipe.id,
                    name = recipe.name,
                    registerDate = recipe.registerDate,
                    cookingTime = recipe.cookingTime,
                    photoUrl = recipe.photoUrl,
                    ingredients = ingredients.map { ingredient ->
                        RecipeIngredientModel(
                            id = ingredient.id,
                            name = ingredient.name,
                            weightUnit = weightUnitDao.getNameById(ingredient.weightUnitId),
                            requireQuantity = ingredient.requireQuantity,
                        )
                    },
                    steps = steps.map { step ->
                        RecipeStepModel(
                            id = step.id,
                            order = step.order,
                            description = step.description
                        )
                    },
                    records = records.map { record ->
                        RecipeRecordModel(
                            id = record.id,
                            cookedAt = record.cookedAt,
                            title = record.title,
                            description = record.description,
                            score = record.score,
                        )
                    }
                )
            }

    suspend fun getRecipesWithDetails(): List<RecipeModel> = recipeDao.getRecipeWithDetails()
        .map { (recipe, ingredients, steps, records) ->
            RecipeModel(
                id = recipe.id,
                name = recipe.name,
                registerDate = recipe.registerDate,
                cookingTime = recipe.cookingTime,
                photoUrl = recipe.photoUrl,
                ingredients = ingredients.map { ingredient ->
                    RecipeIngredientModel(
                        id = ingredient.id,
                        name = ingredient.name,
                        weightUnit = weightUnitDao.getNameById(ingredient.weightUnitId),
                        requireQuantity = ingredient.requireQuantity,
                    )
                },
                steps = steps.map { step ->
                    RecipeStepModel(
                        id = step.id,
                        order = step.order,
                        description = step.description
                    )
                },
                records = records.map { record ->
                    RecipeRecordModel(
                        id = record.id,
                        cookedAt = record.cookedAt,
                        title = record.title,
                        description = record.description,
                        score = record.score,
                    )
                }
            )
        }

    fun getRecipesWithDetailsById(recipeId: Long): Flow<RecipeModel?> = recipeDao.getRecipeWithDetailsByRecipeId(recipeId)
        .map {
            it?.let { (recipe, ingredients, steps, records) ->
                RecipeModel(
                    id = recipe.id,
                    name = recipe.name,
                    registerDate = recipe.registerDate,
                    cookingTime = recipe.cookingTime,
                    photoUrl = recipe.photoUrl,
                    ingredients = ingredients.map { ingredient ->
                        RecipeIngredientModel(
                            id = ingredient.id,
                            name = ingredient.name,
                            weightUnit = weightUnitDao.getNameById(ingredient.weightUnitId),
                            requireQuantity = ingredient.requireQuantity,
                        )
                    },
                    steps = steps.map { step ->
                        RecipeStepModel(
                            id = step.id,
                            order = step.order,
                            description = step.description
                        )
                    },
                    records = records.map { record ->
                        RecipeRecordModel(
                            id = record.id,
                            cookedAt = record.cookedAt,
                            title = record.title,
                            description = record.description,
                            score = record.score,
                        )
                    }
                )
            }
        }

    suspend fun getRecentlyCookedRecipes(limit: Int): List<RecipeModel> = recipeDao.getRecentlyCookedRecipes(limit)
        .map { (recipe, ingredients, steps, records) ->
            RecipeModel(
                id = recipe.id,
                name = recipe.name,
                registerDate = recipe.registerDate,
                cookingTime = recipe.cookingTime,
                photoUrl = recipe.photoUrl,
                ingredients = ingredients.map { ingredient ->
                    RecipeIngredientModel(
                        id = ingredient.id,
                        name = ingredient.name,
                        weightUnit = weightUnitDao.getNameById(ingredient.weightUnitId),
                        requireQuantity = ingredient.requireQuantity,
                    )
                },
                steps = steps.map { step ->
                    RecipeStepModel(
                        id = step.id,
                        order = step.order,
                        description = step.description
                    )
                },
                records = records.map { record ->
                    RecipeRecordModel(
                        id = record.id,
                        cookedAt = record.cookedAt,
                        title = record.title,
                        description = record.description,
                        score = record.score,
                    )
                }
            )
        }

    suspend fun addRecipe(
        recipeEditModel: RecipeEditModel,
        registerDate: Long,
    ): Long {
        val weightUnitMap = weightUnitDao.getAllUnits().associate { (id, unit) ->
            unit to id
        }

        return recipeDao.insertRecipeWithDetails(
            recipe = recipeEditModel,
            registerDate = registerDate,
            weightUnitMap = weightUnitMap,
        )
    }

    suspend fun updateRecipe(
        recipeId: Long,
        recipeEditModel: RecipeEditModel
    ): Long {
        val weightUnitMap = weightUnitDao.getAllUnits().associate { (id, unit) ->
            unit to id
        }

        recipeDao.updateRecipeWithDetails(
            recipeId = recipeId,
            recipe = recipeEditModel,
            weightUnitMap = weightUnitMap,
        )

        return recipeId
    }

    suspend fun addRecipeRecord(recipeId: Long, record: RecipeRecordModel) {
        recipeDao.insertRecipeRecord(
            record = RecipeRecordEntity(
                id = record.id,
                cookedAt = record.cookedAt,
                title = record.title,
                description = record.description,
                score = record.score,
                recipeId = recipeId
            )
        )
    }

    suspend fun removeRecipe(recipeId: Long) {
        recipeDao.deleteRecipe(recipeId)
    }

}