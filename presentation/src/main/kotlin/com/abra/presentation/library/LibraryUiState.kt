package com.abra.presentation.library

import com.abra.domain.model.Ebook
import com.abra.domain.monetization.model.AdSlotUiState

data class LibraryUiState(
    val ebooks: List<Ebook> = emptyList(),
    val isLoading: Boolean = true,
    val isImporting: Boolean = false,
    val errorMessage: String? = null,
    val bannerAdState: AdSlotUiState = AdSlotUiState.Hidden,
)
