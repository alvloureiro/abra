package com.abra.domain.monetization.model

sealed interface AdShowResult {
    data object Shown : AdShowResult

    data object Skipped : AdShowResult

    data object NotReady : AdShowResult
}
