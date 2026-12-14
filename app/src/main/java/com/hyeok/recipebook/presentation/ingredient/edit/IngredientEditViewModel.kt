package com.hyeok.recipebook.presentation.ingredient.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyeok.recipebook.core.time.TimeProvider
import com.hyeok.recipebook.data.repository.IngredientRepository
import com.hyeok.recipebook.presentation.ingredient.IngredientEditNavKey
import com.hyeok.recipebook.presentation.ingredient.edit.model.IngredientEditUiModel
import com.hyeok.recipebook.presentation.ingredient.edit.model.toEditUiModel
import com.hyeok.recipebook.presentation.ingredient.model.toUiModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

@HiltViewModel(assistedFactory = IngredientEditViewModel.Factory::class)
class IngredientEditViewModel @AssistedInject constructor(
    private val ingredientRepository: IngredientRepository,
    private val timeProvider: TimeProvider,
    @Assisted navKey: IngredientEditNavKey
) : ViewModel() {
    // 새로운 재료를 추가할 때 null
    private val ingredientId = navKey.ingredientId

    private val _ingredient = flow {
        val id = ingredientId

        if (id == null) {
            emit(IngredientEditUiModel.empty(purchaseDate = timeProvider.today()))
        } else {
            emitAll(
                ingredientRepository.getIngredient(id).map { it?.toUiModel()?.toEditUiModel() }
            )
        }
    }

    val uiState: StateFlow<IngredientEditUiState> = _ingredient.map { editUiModel ->
        if (editUiModel == null) {
            IngredientEditUiState.FailToLoad
        } else {
            IngredientEditUiState.Success(
                name = editUiModel.name,
                purchaseDate = editUiModel.purchaseDate,
                expirationDate = editUiModel.expirationDate,
                description = editUiModel.description,
            )
        }
    }.catch { reason ->
        Timber.d("Fail to load ingredient, id: $ingredientId, reason: $reason")
        emit(IngredientEditUiState.FailToLoad)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = IngredientEditUiState.Loading
    )

    fun addIngredient(editUiModel: IngredientEditUiModel) {
        viewModelScope.launch {
            // TODO::#96 개선된 UiState 로 호출하기
//            ingredientRepository.addIngredient(ingredient)
//                .onSuccess {
//                    // TODO::#96 화면 전환 이벤트 컴포저블로 전달
//                }
//                .onFailure { }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(navKey: IngredientEditNavKey): IngredientEditViewModel
    }
}
