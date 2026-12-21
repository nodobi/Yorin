package com.hyeok.recipebook.presentation.ingredient

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.hyeok.recipebook.R
import com.hyeok.recipebook.designsystem.components.YorinSnackbar
import com.hyeok.recipebook.presentation.LocalSnackbarHostState
import com.hyeok.recipebook.presentation.ingredient.detail.IngredientDetailSheet
import com.hyeok.recipebook.presentation.ingredient.detail.IngredientDetailUiState
import com.hyeok.recipebook.presentation.ingredient.detail.IngredientDetailViewModel
import com.hyeok.recipebook.presentation.ingredient.edit.IngredientEditSheet
import com.hyeok.recipebook.presentation.ingredient.edit.IngredientEditUiState
import com.hyeok.recipebook.presentation.ingredient.edit.IngredientEditViewModel
import com.hyeok.recipebook.presentation.ingredient.list.IngredientRoute
import com.hyeok.recipebook.presentation.ingredient.list.IngredientsViewModel
import com.hyeok.recipebook.presentation.navigation.BottomSheetSceneStrategy
import com.hyeok.recipebook.presentation.navigation.Navigator
import com.hyeok.recipebook.presentation.util.ext.hideKeyboardOnTapOutside
import kotlinx.serialization.Serializable

@Serializable
data object IngredientListNavKey : NavKey

@Serializable
data class IngredientDetailNavKey(val ingredientId: Long) : NavKey

@Serializable
data class IngredientEditNavKey(val ingredientId: Long?) : NavKey

fun Navigator.navigateToIngredient() {
    navigate(IngredientListNavKey)
}

fun Navigator.navigateToIngredientDetail(ingredientId: Long) {
    navigate(
        IngredientDetailNavKey(
            ingredientId = ingredientId
        )
    )
}

fun Navigator.navigateToIngredientEdit(ingredientId: Long?) {
    navigate(
        IngredientEditNavKey(
            ingredientId = ingredientId
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
fun EntryProviderScope<NavKey>.ingredientSection(
    navigator: Navigator
) {
    entry<IngredientListNavKey> {
        val viewModel = hiltViewModel<IngredientsViewModel>()
        val ingredientUiState by viewModel.ingredientsUiState.collectAsStateWithLifecycle()

        IngredientRoute(
            ingredientsUiState = ingredientUiState,
            searchQueryState = viewModel.searchQueryState,
            onClickAddIngredient = {
                navigator.navigateToIngredientEdit(ingredientId = null)
            },
            onClickIngredient = { ingredientId ->
                navigator.navigateToIngredientDetail(ingredientId = ingredientId)
            }
        )
    }

    entry<IngredientDetailNavKey>(
        metadata = BottomSheetSceneStrategy.bottomSheet()
    ) { key ->
        val viewModel = hiltViewModel<IngredientDetailViewModel, IngredientDetailViewModel.Factory>(
            creationCallback = { factory -> factory.create(key) }
        )
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        val snackbarHostState = LocalSnackbarHostState.current

        IngredientDetailSheet(
            modifier = Modifier
                .hideKeyboardOnTapOutside(),
            state = uiState,
            onDismiss = {
                navigator.goBack()
            },
            onClickRecipe = {},
            onEditIngredient = {
                navigator.replace(IngredientEditNavKey(key.ingredientId))
            },
            onDeleteIngredient = {
                viewModel.removeIngredient()
            },
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState.hostState,
                    snackbar = { YorinSnackbar(it) }
                )
            }
        )

        LaunchedEffect(uiState) {
            when (val state = uiState) {
                IngredientDetailUiState.Loading -> Unit
                IngredientDetailUiState.IngredientNotFound -> {
                    navigator.goBack()
                    snackbarHostState.showMessage(R.string.error_ingredient_not_found)
                }

                IngredientDetailUiState.FailToLoad -> {
                    navigator.goBack()
                    snackbarHostState.showMessage(R.string.error_fail_to_load_ingredient)
                }

                is IngredientDetailUiState.Success -> {
                    if (state.isRemoved) {
                        navigator.goBack()
                    } else if(state.isRemoveFailed) {
                        snackbarHostState.showMessage(R.string.error_fail_to_remove_ingredient)
                        viewModel.consumeRemoveFailure()
                    }
                }
            }
        }
    }

    entry<IngredientEditNavKey>(
        metadata = BottomSheetSceneStrategy.bottomSheet()
    ) { key ->
        val viewModel = hiltViewModel<IngredientEditViewModel, IngredientEditViewModel.Factory>(
            creationCallback = { factory -> factory.create(key) }
        )
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val snackbarHostState = LocalSnackbarHostState.current

        IngredientEditSheet(
            modifier = Modifier
                .hideKeyboardOnTapOutside(),
            state = uiState,
            isNewIngredient = key.ingredientId == null,
            sheetState = sheetState,
            onDismiss = {
                navigator.goBack()
            },
            onComplete = { editUiModel ->
                viewModel.completeEdit(editUiModel)
            }
        )

        LaunchedEffect(uiState) {
            when (val state = uiState) {
                IngredientEditUiState.Loading -> Unit
                IngredientEditUiState.FailToLoad -> {
                    navigator.goBack()
                    snackbarHostState.showMessage(R.string.error_fail_to_load_ingredient)
                }

                is IngredientEditUiState.Success -> {
                    if (state.isFinishEdit) {
                        navigator.goBack()
                    }
                }
            }
        }
    }
}
