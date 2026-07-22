package com.abra.presentation.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abra.domain.model.LanguageOption
import com.abra.domain.model.VoiceProfile
import com.abra.presentation.R

@Composable
fun LanguageOption.uiLabel(): String =
    stringResource(
        when (this) {
            LanguageOption.ENGLISH -> R.string.settings_voice_language_english
            LanguageOption.PORTUGUESE_BR -> R.string.settings_voice_language_portuguese_br
        },
    )

@Composable
fun VoiceProfile.uiLabel(): String =
    stringResource(
        when (this) {
            VoiceProfile.SYSTEM -> R.string.settings_voice_profile_system
            VoiceProfile.FEMALE -> R.string.settings_voice_profile_female
            VoiceProfile.MALE -> R.string.settings_voice_profile_male
            VoiceProfile.NEUTRAL -> R.string.settings_voice_profile_neutral
        },
    )
