package com.hyeok.recipebook.presentation.ingredient.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyeok.recipebook.core.time.TimeProvider
import com.hyeok.recipebook.data.database.model.IngredientModel
import com.hyeok.recipebook.data.repository.IngredientRepository
import com.hyeok.recipebook.presentation.ingredient.IngredientEditNavKey
import com.hyeok.recipebook.presentation.ingredient.edit.model.IngredientEditUiModel
import com.hyeok.recipebook.presentation.ingredient.edit.model.toEditUiModel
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
    @Assisted private val navKey: IngredientEditNavKey
) : ViewModel() {
    // 새로운 재료를 추가할 때 null
    private val ingredientId = navKey.ingredientId

    private val _isSaving = MutableStateFlow(false)
    private val _isFinishEdit = MutableStateFlow(false)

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

    val uiState: StateFlow<IngredientEditUiState> = combine(
        _isFinishEdit, _ingredient
    ) { isFinishEdit, editUiModel ->
        if (editUiModel == null) {
            IngredientEditUiState.FailToLoad
        } else {
            IngredientEditUiState.Success(
                name = editUiModel.name,
                purchaseDate = editUiModel.purchaseDate,
                expirationDate = editUiModel.expirationDate,
                description = editUiModel.description,
                isFinishEdit = isFinishEdit,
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

    fun completeEdit(editUiModel: IngredientEditUiModel) {
        if (_isSaving.value || _isFinishEdit.value) return
        _isSaving.value = true

        viewModelScope.launch {
            if (ingredientId == null) {
                ingredientRepository.addIngredient(
                    name = editUiModel.name,
                    purchaseDay = editUiModel.purchaseDate.toEpochDays(),
                    expirationDay = editUiModel.expirationDate?.toEpochDays(),
                    description = editUiModel.description
                )
            } else {
                ingredientRepository.updateIngredient(
                    IngredientModel(
                        id = ingredientId,
                        name = editUiModel.name,
                        purchaseDay = editUiModel.purchaseDate.toEpochDays(),
                        expirationDay = editUiModel.expirationDate?.toEpochDays(),
                        description = editUiModel.description
                    )
                )
            }.onFailure { reason ->
                _isSaving.value = false
                Timber.d("Fail to save ingredient, id: $ingredientId, reason: $reason")
            }.onSuccess {
                _isSaving.value = false
                _isFinishEdit.value = true
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(navKey: IngredientEditNavKey): IngredientEditViewModel
    }
}
