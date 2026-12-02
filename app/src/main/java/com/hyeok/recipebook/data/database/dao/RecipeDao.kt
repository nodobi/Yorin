package com.hyeok.recipebook.data.database.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.hyeok.recipebook.data.database.entity.RecipeEntity
import com.hyeok.recipebook.data.database.entity.RecipeIngredientEntity
import com.hyeok.recipebook.data.database.entity.RecipeRecordEntity
import com.hyeok.recipebook.data.database.entity.RecipeStepEntity
import com.hyeok.recipebook.data.database.entity.RecipeWithDetailsRecord
import com.hyeok.recipebook.data.database.model.RecipeEditModel
import com.hyeok.recipebook.data.database.model.RecipeIngredientModel
import com.hyeok.recipebook.data.database.model.RecipeRecordModel
import com.hyeok.recipebook.data.database.model.RecipeStepModel
import com.hyeok.recipebook.data.database.model.RecipeSummaryModel
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Query("SELECT COUNT(*) FROM recipe")
    suspend fun getRecipeCount(): Int

    @Insert
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Query(
        """
        UPDATE recipe
        SET
            name = :name,
            cookingTime = :cookingTime,
            photoUrl = :photoUrl
        WHERE id = :id
    """
    )
    suspend fun updateRecipe(
        id: Long,
        name: String,
        cookingTime: Int,
        photoUrl: String?
    )

    @Query("DELETE FROM recipe WHERE id = :id")
    suspend fun deleteRecipe(id: Long)

    @Insert
    suspend fun insertRecipeIngredients(ingredients: List<RecipeIngredientEntity>)

    @Upsert
    suspend fun upsertRecipeIngredients(ingredients: List<RecipeIngredientEntity>)

    @Delete
    suspend fun deleteRecipeIngredients(ingredients: List<RecipeIngredientEntity>)

    @Query("SELECT * FROM recipe_ingredient WHERE recipeId = :recipeId")
    suspend fun getRecipeIngredientsByRecipeId(recipeId: Long): List<RecipeIngredientEntity>

    @Transaction
    suspend fun replaceRecipeIngredients(recipeId: Long, ingredients: List<RecipeIngredientEntity>) {
        val oldIngredients = getRecipeIngredientsByRecipeId(recipeId)

        // 새로운 재료에 없는 기존 재료는 삭제되어야 한다
        val ingredientsToDelete = oldIngredients.filter { oldIngredient ->
            ingredients.none { it.id == oldIngredient.id }
        }

        deleteRecipeIngredients(ingredientsToDelete)
        upsertRecipeIngredients(ingredients)
    }

    @Insert
    suspend fun insertRecipeSteps(ingredients: List<RecipeStepEntity>)

    @Upsert
    suspend fun upsertRecipeSteps(steps: List<RecipeStepEntity>)

    @Query("SELECT * FROM recipe_step WHERE recipeId = :recipeId")
    suspend fun getRecipeStepsByRecipeId(recipeId: Long): List<RecipeStepEntity>

    @Delete
    suspend fun deleteRecipeSteps(steps: List<RecipeStepEntity>)

    @Transaction
    suspend fun replaceRecipeSteps(recipeId: Long, steps: List<RecipeStepEntity>) {
        val savedSteps = getRecipeStepsByRecipeId(recipeId)

        val stepsToDelete = savedSteps.filter { oldStep ->
            steps.none { it.id == oldStep.id }
        }

        deleteRecipeSteps(stepsToDelete)
        upsertRecipeSteps(steps)
    }

    @Insert
    suspend fun insertRecipeRecord(record: RecipeRecordEntity)

    @Insert
    suspend fun insertRecipeRecords(records: List<RecipeRecordEntity>)

    @Upsert
    suspend fun upsertRecipeRecords(records: List<RecipeRecordEntity>)

    @Query("SELECT * FROM recipe_record WHERE recipeId = :recipeId")
    suspend fun getRecipeRecordsByRecipeId(recipeId: Long): List<RecipeRecordEntity>

    @Delete
    suspend fun deleteRecipeRecords(records: List<RecipeRecordEntity>)

    @Transaction
    suspend fun replaceRecipeRecords(recipeId: Long, records: List<RecipeRecordEntity>) {
        val savedRecords = getRecipeRecordsByRecipeId(recipeId)

        val recordsToDelete = savedRecords.filter { oldRecord ->
            records.none { it.id == oldRecord.id }
        }

        deleteRecipeRecords(recordsToDelete)
        upsertRecipeRecords(records)
    }

    @Query(
        """
        SELECT
            r.id AS id,
            r.name AS name,
            r.registerDate AS registerDate,
            r.cookingTime AS cookingTime,
            r.photoUrl AS photoUrl,
            (
                SELECT GROUP_CONCAT(name, char(44, 32))
                FROM (SELECT DISTINCT name FROM recipe_ingredient WHERE recipeId = r.id)
            ) AS rawIngredients,
            COALESCE((
                SELECT AVG(rr.score)
                FROM recipe_record rr
                WHERE rr.recipeId = r.id
            ), 0.0) AS averageScore
        FROM recipe r
        LEFT JOIN recipe_ingredient ri ON ri.recipeId = r.id
        GROUP BY r.id
    """
    )
    fun getRecipesSummaries(): Flow<List<RecipeSummaryModel>>

    @Transaction
    @Query("SELECT * From recipe")
    suspend fun getRecipeWithDetails(): List<RecipeWithDetailsRecord>

    @Transaction
    @Query("SELECT * FROM recipe WHERE id = :id")
    fun getRecipeWithDetailsByRecipeId(id: Long): Flow<RecipeWithDetailsRecord?>

    @Transaction
    @Query(
        """
        SELECT r.*
        FROM recipe r
        WHERE EXISTS (
            SELECT 1
            FROM recipe_ingredient ri
            WHERE ri.recipeId = r.id AND ri.name = :ingredientName
        )
    """
    )
    suspend fun getRecipeByIngredientName(ingredientName: String): List<RecipeWithDetailsRecord>

    @Transaction
    @Query(
        """
        SELECT r.*
        FROM recipe r
        INNER JOIN (
            SELECT recipeId, MAX(cookedAt) AS lastCookedAt
            FROM recipe_record
            GROUP BY recipeId
        ) latest ON latest.recipeId = r.id
        ORDER BY latest.lastCookedAt DESC, r.id DESC
        LIMIT :limit
    """
    )
    suspend fun getRecentlyCookedRecipes(limit: Int): List<RecipeWithDetailsRecord>

    @Transaction
    suspend fun insertRecipeWithDetails(
        recipe: RecipeEditModel,
        registerDate: Long,
        weightUnitMap: Map<String, Long>
    ): Long {
        val recipeId = insertRecipe(
            RecipeEntity(
                name = recipe.name,
                registerDate = registerDate,
                cookingTime = recipe.cookingTime,
                photoUrl = recipe.photoUrl
            )
        )

        // 새 레시피에는 기존 데이터가 없으므로 교체 없이 그대로 저장
        insertRecipeIngredients(recipe.ingredients.toEntities(recipeId, weightUnitMap))
        insertRecipeSteps(recipe.steps.toEntities(recipeId))
        insertRecipeRecords(recipe.records.toEntities(recipeId))

        return recipeId
    }

    @Transaction
    suspend fun updateRecipeWithDetails(
        recipeId: Long,
        recipe: RecipeEditModel,
        weightUnitMap: Map<String, Long>
    ) {
        updateRecipe(
            id = recipeId,
            name = recipe.name,
            cookingTime = recipe.cookingTime,
            photoUrl = recipe.photoUrl
        )

        replaceRecipeIngredients(
            recipeId = recipeId,
            ingredients = recipe.ingredients.toEntities(recipeId, weightUnitMap)
        )
        replaceRecipeSteps(
            recipeId = recipeId,
            steps = recipe.steps.toEntities(recipeId)
        )
        replaceRecipeRecords(
            recipeId = recipeId,
            records = recipe.records.toEntities(recipeId)
        )
    }
}

@JvmName("ingredientModelToEntities")
private fun List<RecipeIngredientModel>.toEntities(
    recipeId: Long,
    weightUnitMap: Map<String, Long>
) = map { model ->
    RecipeIngredientEntity(
        id = model.id,
        name = model.name,
        weightUnitId = weightUnitMap.getValue(model.weightUnit),
        requireQuantity = model.requireQuantity,
        recipeId = recipeId
    )
}

@JvmName("stepModelToEntities")
private fun List<RecipeStepModel>.toEntities(recipeId: Long) = map { model ->
    RecipeStepEntity(
        id = model.id,
        order = model.order,
        description = model.description,
        recipeId = recipeId
    )
}

@JvmName("recordModelToEntities")
private fun List<RecipeRecordModel>.toEntities(recipeId: Long) = map { model ->
    RecipeRecordEntity(
        id = model.id,
        cookedAt = model.cookedAt,
        title = model.title,
        description = model.description,
        score = model.score,
        recipeId = recipeId
    )
}