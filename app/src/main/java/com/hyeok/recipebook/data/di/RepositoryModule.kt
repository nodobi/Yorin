package com.hyeok.recipebook.data.di

import com.hyeok.recipebook.core.time.TimeProvider
import com.hyeok.recipebook.data.repository.IngredientRepository
import com.hyeok.recipebook.data.repository.RecipeRepository
import com.hyeok.recipebook.data.repository.impl.IngredientRepositoryImpl
import com.hyeok.recipebook.data.repository.impl.RecipeRepositoryImpl
import com.hyeok.recipebook.data.source.IngredientLocalDataSource
import com.hyeok.recipebook.data.source.RecipeLocalDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun providesIngredientRepository(
        ingredientLocalDataSource: IngredientLocalDataSource
    ): IngredientRepository = IngredientRepositoryImpl(
        ingredientLocalDataSource
    )

    @Provides
    @Singleton
    fun providesRecipeRepository(
        recipeLocalDataSource: RecipeLocalDataSource,
        ingredientLocalDataSource: IngredientLocalDataSource,
        timeProvider: TimeProvider,
    ): RecipeRepository = RecipeRepositoryImpl(
        recipeLocalDataSource,
        ingredientLocalDataSource,
        timeProvider
    )
}