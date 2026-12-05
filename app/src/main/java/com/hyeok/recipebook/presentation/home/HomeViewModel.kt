package com.hyeok.recipebook.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyeok.recipebook.core.time.TimeProvider
import com.hyeok.recipebook.data.database.model.RecipeModel
import com.hyeok.recipebook.data.database.model.RecipeSummaryModel
import com.hyeok.recipebook.data.repository.IngredientRepository
import com.hyeok.recipebook.data.repository.RecipeRepository
import com.hyeok.recipebook.presentation.home.component.RecipeRecommendationState
import com.hyeok.recipebook.presentation.home.model.OwnedIngredientUiModel
import com.hyeok.recipebook.presentation.home.model.RecipeRecommendationUiModel
import com.hyeok.recipebook.presentation.home.model.toOwnIngredientUiModel
import com.hyeok.recipebook.presentation.home.model.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.zip
import kotlinx.datetime.LocalDate
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val ingredientRepository: IngredientRepository,
    private val recipeRepository: RecipeRepository,
    private val timeProvider: TimeProvider
) : ViewModel() {

    // 날이 바뀔 때 마다 현재 LocalDate 를 방출한다
    private val _today: Flow<LocalDate> = timeProvider.observeToday()

    private val _ownedIngredients: Flow<List<OwnedIngredientUiModel>> = ingredientRepository.getIngredients()
        .combine(_today) { ingredientUiModels, today ->
            ingredientUiModels.map { model ->
                val daysToExpiration = model.expirationDay?.let {
                    it - today.toEpochDays()
                }?.toInt()

                model.toOwnIngredientUiModel(
                    daysToExpiration = daysToExpiration
                )
            }
        }

    // 추천 이벤트 트리거로 사용할 채널
    private val _rerollEvent = Channel<Unit>(Channel.CONFLATED)

    private val _recommendationRecipe: Flow<RecipeRecommendationUiModel?> = flow {
        val rerollEventFlow = _rerollEvent
            .receiveAsFlow()
            .onStart { emit(Unit) }

        val recipeRecommendation = recipeRepository.getRecipeRecommendationsStream()
            .map { it.toUiModel() }
            .onCompletion<RecipeRecommendationUiModel?> { cause ->
                if (cause == null) emit(null)
            }
            .zip(rerollEventFlow) { recommendation, _ -> recommendation }

        emitAll(recipeRecommendation)
    }

    private val _recipeCount: Flow<Int> = flow {
        emit(
            recipeRepository
                .getRecipeCount()
                .getOrElse { 0 }
        )
    }

    private val _readyToCookRecipes = flow {
        emit(
            recipeRepository.getReadyToCookRecipes(4)
                .getOrElse { emptyList() }
                .map { it.toSummaryModel() }
        )
    }

    private val _recentlyCookedRecipes = flow {
        emit(
            recipeRepository.getRecentlyCookedRecipes(4)
                .getOrElse { emptyList() }
                .map { it.toSummaryModel() }
        )
    }

    val uiState = combine(
        _ownedIngredients,
        _recommendationRecipe,
        _recipeCount,
        _readyToCookRecipes,
        _recentlyCookedRecipes
    ) { ownedIngredients, recommendationRecipe, recipeCount, readyToCookRecipes, recentlyCookedRecipes ->
        val expiredIngredients = ownedIngredients.filter {
            it.daysToExpiration != null && it.daysToExpiration < 0
        }

        val expiringIngredients = ownedIngredients.filter {
            it.daysToExpiration in 0..EXPIRATION_DAY_WARNING
        }

        val recommendationState = if (recommendationRecipe == null) {
            if (ownedIngredients.isEmpty() && recipeCount == 0) {
                RecipeRecommendationState.Empty
            } else if (ownedIngredients.isEmpty()) {
                RecipeRecommendationState.EmptyIngredient
            } else if (recipeCount == 0) {
                RecipeRecommendationState.EmptyRecipe
            } else {
                RecipeRecommendationState.NoRecommendation
            }
        } else {
            RecipeRecommendationState.Recommendation(recommendationRecipe)
        }

        HomeUiState.Success(
            recommendationState = recommendationState,
            expiredIngredients = expiredIngredients,
            expiringIngredients = expiringIngredients,
            readyToCookRecipes = readyToCookRecipes,
            recentlyCookedRecipes = recentlyCookedRecipes
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState.empty())

    fun onRerollRecommendation() {
        _rerollEvent.trySend(Unit)
    }
}

private fun RecipeModel.toSummaryModel(): RecipeSummaryModel = RecipeSummaryModel(
    id = id,
    name = name,
    registerDate = registerDate,
    cookingTime = cookingTime,
    photoUrl = photoUrl,
    rawIngredients = ingredients.joinToString { it.name },
    averageScore = averageScore
)

// TODO:: 소비시간을 모델링하기 전 사용하는 곳을 추적하기 위해 추가한 임시 상수
const val EXPIRATION_DAY_URGENT = 1
const val EXPIRATION_DAY_WARNING = 5