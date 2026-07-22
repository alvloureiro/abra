package com.abra.presentation.settings

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.core.net.toUri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abra.domain.model.AppLocale
import com.abra.domain.model.AppLocalePreference
import com.abra.domain.model.LanguageOption
import com.abra.domain.model.VoiceOption
import com.abra.domain.model.VoiceProfile
import com.abra.presentation.R

@Composable
fun SettingsRoute(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showLicenses by remember { mutableStateOf(false) }

    if (showLicenses) {
        OpenSourceLicensesScreen(
            onBack = { showLicenses = false },
            modifier = modifier,
        )
    } else {
        SettingsScreen(
            state = state,
            onAppLocalePreferenceSelected = viewModel::selectAppLocalePreference,
            onLanguageSelected = viewModel::selectLanguage,
            onVoiceProfileSelected = viewModel::selectVoiceProfile,
            onVoiceSelected = viewModel::selectVoice,
            onManageAdConsent = viewModel::manageAdConsent,
            onOpenLicenses = { showLicenses = true },
            onVersionLabelTapped = viewModel::onVersionLabelTapped,
            onForceTestNonFatal = viewModel::forceTestNonFatal,
            onForceTestCrash = viewModel::forceTestCrash,
            modifier = modifier,
        )
    }
}

@Composable
private fun SettingsScreen(
    state: SettingsUiState,
    onAppLocalePreferenceSelected: (AppLocalePreference) -> Unit,
    onLanguageSelected: (LanguageOption) -> Unit,
    onVoiceProfileSelected: (VoiceProfile) -> Unit,
    onVoiceSelected: (String?) -> Unit,
    onManageAdConsent: () -> Unit,
    onOpenLicenses: () -> Unit,
    onVersionLabelTapped: () -> Unit,
    onForceTestNonFatal: () -> Unit,
    onForceTestCrash: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val versionName =
        remember {
            runCatching {
                val packageManager = context.packageManager
                val packageName = context.packageName
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    packageManager.getPackageInfo(
                        packageName,
                        PackageManager.PackageInfoFlags.of(0),
                    ).versionName
                } else {
                    @Suppress("DEPRECATION")
                    packageManager.getPackageInfo(packageName, 0).versionName
                }
            }.getOrNull().orEmpty()
        }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        AppLanguageSection(
            preference = state.appLocalePreference,
            onPreferenceSelected = onAppLocalePreferenceSelected,
        )

        VoiceSettingsContent(
            state = state,
            onLanguageSelected = onLanguageSelected,
            onVoiceProfileSelected = onVoiceProfileSelected,
            onVoiceSelected = onVoiceSelected,
        )

        AdsAndPrivacySection(
            onPrivacyPolicyClick = {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, PRIVACY_POLICY_URL.toUri()),
                )
            },
            onManageAdConsentClick = onManageAdConsent,
        )

        AboutSection(
            versionName = versionName,
            crashlyticsValidationUnlocked = state.crashlyticsValidationUnlocked,
            validationMessage = state.validationMessage,
            onVersionLabelTapped = onVersionLabelTapped,
            onForceTestNonFatal = onForceTestNonFatal,
            onForceTestCrash = onForceTestCrash,
            onSourceRepositoryClick = {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, SOURCE_REPOSITORY_URL.toUri()),
                )
            },
            onOpenLicensesClick = onOpenLicenses,
        )
    }
}

@Composable
private fun AppLanguageSection(
    preference: AppLocalePreference,
    onPreferenceSelected: (AppLocalePreference) -> Unit,
) {
    Text(
        text = stringResource(R.string.settings_app_language_title),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
    )
    Text(
        text = stringResource(R.string.settings_app_language_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    HorizontalOptions {
        FilterChip(
            selected = preference is AppLocalePreference.FollowSystem,
            onClick = { onPreferenceSelected(AppLocalePreference.FollowSystem) },
            label = { Text(stringResource(R.string.settings_app_language_follow_system)) },
        )
        AppLocale.entries.forEach { locale ->
            FilterChip(
                selected = preference == AppLocalePreference.Explicit(locale),
                onClick = { onPreferenceSelected(AppLocalePreference.Explicit(locale)) },
                label = { Text(locale.uiLabel()) },
            )
        }
    }
}

@Composable
private fun VoiceSettingsContent(
    state: SettingsUiState,
    onLanguageSelected: (LanguageOption) -> Unit,
    onVoiceProfileSelected: (VoiceProfile) -> Unit,
    onVoiceSelected: (String?) -> Unit,
) {
    Text(
        text = stringResource(R.string.settings_voice_title),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
    )

    SettingsSection(title = stringResource(R.string.settings_section_language)) {
        HorizontalOptions {
            LanguageOption.entries.forEach { language ->
                FilterChip(
                    selected = state.settings.language == language,
                    onClick = { onLanguageSelected(language) },
                    label = { Text(language.uiLabel()) },
                )
            }
        }
    }

    SettingsSection(title = stringResource(R.string.settings_section_voice_profile)) {
        HorizontalOptions {
            VoiceProfile.entries.forEach { profile ->
                FilterChip(
                    selected = state.settings.voiceProfile == profile,
                    onClick = { onVoiceProfileSelected(profile) },
                    label = { Text(profile.uiLabel()) },
                )
            }
        }
    }

    SettingsSection(title = stringResource(R.string.settings_section_available_voices)) {
        when {
            state.isLoadingVoices -> CircularProgressIndicator()
            state.errorMessage != null ->
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                )
            else ->
                VoiceList(
                    voices =
                        state.availableVoices.filterForProfile(
                            state.settings.voiceProfile,
                        ),
                    selectedVoiceId = state.settings.voiceId,
                    onVoiceSelected = onVoiceSelected,
                )
        }
    }
}

@Composable
private fun AdsAndPrivacySection(
    onPrivacyPolicyClick: () -> Unit,
    onManageAdConsentClick: () -> Unit,
) {
    SettingsSection(title = stringResource(R.string.settings_section_ads_privacy)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.settings_ads_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.settings_ads_partners),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.settings_ads_ad_free_teaser),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AboutLink(
                text = stringResource(R.string.settings_manage_ad_consent),
                onClick = onManageAdConsentClick,
            )
            AboutLink(
                text = stringResource(R.string.settings_privacy_policy),
                onClick = onPrivacyPolicyClick,
            )
        }
    }
}

@Composable
private fun AboutSection(
    versionName: String,
    crashlyticsValidationUnlocked: Boolean,
    validationMessage: String?,
    onVersionLabelTapped: () -> Unit,
    onForceTestNonFatal: () -> Unit,
    onForceTestCrash: () -> Unit,
    onSourceRepositoryClick: () -> Unit,
    onOpenLicensesClick: () -> Unit,
) {
    SettingsSection(title = stringResource(R.string.settings_section_about)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (versionName.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.settings_version, versionName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable(onClick = onVersionLabelTapped),
                )
            }
            if (crashlyticsValidationUnlocked) {
                Text(
                    text = stringResource(R.string.settings_crashlytics_validation),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                AboutLink(
                    text = stringResource(R.string.settings_send_test_non_fatal),
                    onClick = onForceTestNonFatal,
                )
                AboutLink(
                    text = stringResource(R.string.settings_force_test_crash),
                    onClick = onForceTestCrash,
                )
                if (validationMessage != null) {
                    Text(
                        text = validationMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            AboutLink(
                text = stringResource(R.string.settings_open_source_licenses),
                onClick = onOpenLicensesClick,
            )
            AboutLink(
                text = stringResource(R.string.settings_source_code),
                onClick = onSourceRepositoryClick,
            )
        }
    }
}

@Composable
private fun AboutLink(
    text: String,
    onClick: () -> Unit,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        content()
    }
}

@Composable
private fun HorizontalOptions(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        content()
    }
}

@Composable
private fun VoiceList(
    voices: List<VoiceOption>,
    selectedVoiceId: String?,
    onVoiceSelected: (String?) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items(
            items = voices,
            key = { it.id },
        ) { voice ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RadioButton(
                    selected =
                        selectedVoiceId == voice.id ||
                            (selectedVoiceId == null && voice.id == "system"),
                    onClick = {
                        onVoiceSelected(if (voice.id == "system") null else voice.id)
                    },
                )
                Column {
                    val connectionLabel =
                        if (voice.requiresNetwork) {
                            stringResource(R.string.settings_voice_connection_network)
                        } else {
                            stringResource(R.string.settings_voice_connection_local)
                        }

                    Text(voice.name)
                    Text(
                        text =
                            stringResource(
                                R.string.settings_voice_subtitle,
                                voice.profile.uiLabel(),
                                connectionLabel,
                            ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun List<VoiceOption>.filterForProfile(profile: VoiceProfile): List<VoiceOption> {
    if (profile == VoiceProfile.SYSTEM) return this
    return filter { it.profile == profile }.ifEmpty { this }
}
