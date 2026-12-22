package com.hyeok.recipebook

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.hyeok.recipebook.data.database.AppDatabase
import com.hyeok.recipebook.data.database.entity.IngredientEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class IngredientDaoTest {

    lateinit var db: AppDatabase
        private set

    @Before
    fun createDB() {
        db = Room.inMemoryDatabaseBuilder<AppDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()


        runBlocking {
            val ingredientDao = db.ingredientDao()

            ingredientDao.insertIngredient(
                IngredientEntity(
                    id = 1,
                    name = "김치",
                    purchaseDay = LocalDate(2026, 9, 4).toEpochDays(),
                    expirationDay = LocalDate(2026, 9, 6).toEpochDays(),
                    description = ""
                )
            )

            ingredientDao.insertIngredient(
                IngredientEntity(
                    id = 2,
                    name = "두부",
                    purchaseDay = LocalDate(2026, 9, 4).toEpochDays(),
                    expirationDay = LocalDate(2026, 9, 6).toEpochDays(),
                    description = ""
                )
            )
        }
    }

    @Test
    fun 재료_로드_테스트() = runTest {
        val ingredient = db.ingredientDao().getIngredient(1).first()
        assertEquals(1L, ingredient?.id)
        assertEquals("김치", ingredient?.name)
    }

    @Test
    fun 모든_재료_로드_테스트() = runTest {
        val ingredients = db.ingredientDao().getAllIngredients().first()

        assertEquals(2, ingredients.size)
    }

    @After
    fun closeDB() {
        db.close()
    }
}