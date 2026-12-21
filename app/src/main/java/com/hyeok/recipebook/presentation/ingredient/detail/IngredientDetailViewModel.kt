package com.hyeok.recipebook.presentation.ingredient.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyeok.recipebook.core.time.TimeProvider
import com.hyeok.recipebook.data.repository.IngredientRepository
import com.hyeok.recipebook.data.repository.RecipeRepository
import com.hyeok.recipebook.presentation.ingredient.IngredientDetailNavKey
import com.hyeok.recipebook.presentation.ingredient.model.toUiModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.until
import timber.log.Timber

@HiltViewModel(assistedFactory = IngredientDetailViewModel.Factory::class)
class IngredientDetailViewModel @AssistedInject constructor(
    private val ingredientRepository: IngredientRepository,
    private val recipeRepository: RecipeRepository,
    private val timeProvider: TimeProvider,
    @Assisted navKey: IngredientDetailNavKey
) : ViewModel() {

    private val ingredientId = navKey.ingredientId

    private val _isRemoved = MutableStateFlow(false)
    private val _isRemoveFailed = MutableStateFlow(false)

    private val _ingredient = flow {
        emit(ingredientRepository.getIngredient(ingredientId).firstOrNull()?.toUiModel())
    }

    private val _recipes = flow {
        emit(recipeRepository.getRecipeSummariesByIngredient(ingredientId))
    }

    val uiState: StateFlow<IngredientDetailUiState> = combine(
        _isRemoved, _ingredient, _recipes, _isRemoveFailed
    ) { isRemoved, ingredient, recipes, isRemoveFailed ->
        if (ingredient == null) {
            IngredientDetailUiState.IngredientNotFound
        } else {
            val today = timeProvider.today()

            val remainExpirationDays = ingredient.expirationDate?.let {
                val day = today.until(it, DateTimeUnit.DAY).toInt()

                if (day < 0) day * -1 else day
            }

            val expirationProgress = ingredient.expirationDate?.let {
                val totalDay = it.until(ingredient.purchaseDate, DateTimeUnit.DAY).toInt().let { num ->
                    if (num < 0) num * -1 else num
                }

                if (totalDay == remainExpirationDays) {
                    1f
                } else if (remainExpirationDays == null) {
                    0.5f
                } else {
                    1f - remainExpirationDays.toFloat() / totalDay.toFloat()
                }
            } ?: 0.5f

            IngredientDetailUiState.Success(
                ingredient = ingredient,
                remainExpirationDays = remainExpirationDays,
                expirationProgress = expirationProgress,
                relatedRecipes = recipes.map { it.name },
                isRemoved = isRemoved,
                isRemoveFailed = isRemoveFailed
            )
        }
    }.catch { reason ->
        Timber.d("Fail to load ingredient, id: $ingredientId, reason: $reason")
        emit(IngredientDetailUiState.FailToLoad)
    }.stateIn(viewModelScope, SharingStarted.Lazily, IngredientDetailUiState.Loading)

    fun removeIngredient() {
        viewModelScope.launch {
            ingredientRepository.removeIngredient(ingredientId)
                .onSuccess {
                    _isRemoved.value = true
                }
                .onFailure { reason ->
                    _isRemoveFailed.value = true
                    Timber.d("Fail to remove ingredient, id: $ingredientId, reason: $reason")
                }
        }
    }

    fun consumeRemoveFailure() {
        _isRemoveFailed.value = false
    }

    @AssistedFactory
    interface Factory {
        fun create(navKey: IngredientDetailNavKey): IngredientDetailViewModel
    }
}
