package com.abra.presentation.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abra.domain.model.AppLocale
import com.abra.domain.model.AppLocalePreference
import com.abra.presentation.R

@Composable
fun AppLocale.uiLabel(): String =
    stringResource(
        when (this) {
            AppLocale.EN_US -> R.string.settings_app_locale_en_us
            AppLocale.EN_GB -> R.string.settings_app_locale_en_gb
            AppLocale.ES_ES -> R.string.settings_app_locale_es_es
            AppLocale.ES_419 -> R.string.settings_app_locale_es_419
            AppLocale.PT_BR -> R.string.settings_app_locale_pt_br
            AppLocale.PT_PT -> R.string.settings_app_locale_pt_pt
        },
    )

@Composable
fun AppLocalePreference.uiLabel(): String =
    when (this) {
        AppLocalePreference.FollowSystem ->
            stringResource(R.string.settings_app_language_follow_system)
        is AppLocalePreference.Explicit -> locale.uiLabel()
    }
