package com.abra.data.monetization.consent

import android.content.Context
import com.abra.data.monetization.CurrentActivityHolder
import com.abra.domain.monetization.model.AdConsentState
import com.abra.domain.monetization.repository.AdConsentFormGateway
import com.abra.domain.monetization.repository.AdConsentRepository
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine

@Singleton
class UmpAdConsentRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val currentActivityHolder: CurrentActivityHolder,
    ) : AdConsentRepository,
        AdConsentFormGateway {
        private val consentInformation: ConsentInformation =
            UserMessagingPlatform.getConsentInformation(context)

        private val consentState = MutableStateFlow(mapConsentStatus())

        override fun observeConsentState(): Flow<AdConsentState> = consentState.asStateFlow()

        override suspend fun refreshConsentInfo() {
            val activity = currentActivityHolder.getActivity() ?: return
            suspendCancellableCoroutine { continuation ->
                val params =
                    ConsentRequestParameters.Builder()
                        .build()
                consentInformation.requestConsentInfoUpdate(
                    activity,
                    params,
                    {
                        publishConsentState()
                        if (continuation.isActive) {
                            continuation.resume(Unit)
                        }
                    },
                    {
                        publishConsentState()
                        if (continuation.isActive) {
                            continuation.resume(Unit)
                        }
                    },
                )
            }
        }

        override suspend fun showConsentFormIfRequired(): Boolean {
            val activity = currentActivityHolder.getActivity() ?: return false
            return suspendCancellableCoroutine { continuation ->
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { _ ->
                    publishConsentState()
                    if (continuation.isActive) {
                        continuation.resume(true)
                    }
                }
            }
        }

        override suspend fun showPrivacyOptionsForm(): Boolean {
            val activity = currentActivityHolder.getActivity() ?: return false
            if (!consentInformation.isConsentFormAvailable) {
                refreshConsentInfo()
            }
            return suspendCancellableCoroutine { continuation ->
                UserMessagingPlatform.showPrivacyOptionsForm(activity) { _ ->
                    publishConsentState()
                    if (continuation.isActive) {
                        continuation.resume(true)
                    }
                }
            }
        }

        private fun publishConsentState() {
            consentState.value = mapConsentStatus()
        }

        private fun mapConsentStatus(): AdConsentState =
            when (consentInformation.consentStatus) {
                ConsentInformation.ConsentStatus.NOT_REQUIRED ->
                    AdConsentState.NotRequired
                ConsentInformation.ConsentStatus.REQUIRED ->
                    AdConsentState.ConsentRequired
                ConsentInformation.ConsentStatus.OBTAINED ->
                    AdConsentState.Obtained(
                        canRequestPersonalizedAds = consentInformation.canRequestAds(),
                    )
                ConsentInformation.ConsentStatus.UNKNOWN ->
                    AdConsentState.ConsentRequired
                else -> AdConsentState.ConsentRequired
            }
    }
