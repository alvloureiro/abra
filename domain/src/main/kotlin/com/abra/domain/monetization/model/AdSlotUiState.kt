package com.abra.domain.monetization.model

sealed interface AdSlotUiState {
    data object Hidden : AdSlotUiState

    data object Loading : AdSlotUiState

    data class Ready(
        val placement: AdPlacement,
    ) : AdSlotUiState

    data object Empty : AdSlotUiState

    data object Error : AdSlotUiState
}
