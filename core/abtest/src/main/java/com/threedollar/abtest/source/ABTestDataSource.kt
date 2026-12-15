package com.threedollar.abtest.source

import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.firebase.remoteconfig.remoteConfig
import com.threedollar.abtest.BuildConfig
import com.threedollar.abtest.model.ABTest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

interface ABTestDataSource {
    val activatedABTests: List<ABTest>

    suspend fun activate()

    fun getActivatedABTestValue(key: String): String?

    fun getLong(key: String): Long?
}

internal class ABTestDataSourceImpl @Inject constructor() : ABTestDataSource {

    private val firebaseRemoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig

    private val _activatedABTests = MutableStateFlow<List<ABTest>>(emptyList())

    override val activatedABTests: List<ABTest>
        get() = _activatedABTests.value

    init {
        firebaseRemoteConfig.setConfigSettingsAsync(
            FirebaseRemoteConfigSettings
                .Builder()
                .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) DEBUG_FETCH_INTERVAL_SECONDS else RELEASE_FETCH_INTERVAL_SECONDS)
                .build()
        )
    }

    override suspend fun activate() {
        if (!fetchAndActivate()) {
            return
        }

        _activatedABTests.update { fetchActivatedABTests() }
    }

    override fun getActivatedABTestValue(key: String): String? =
        activatedABTests.firstOrNull { it.key == key }?.value

    override fun getLong(key: String): Long? = firebaseRemoteConfig
        .getValue(key)
        .takeIf { it.source != FirebaseRemoteConfig.VALUE_SOURCE_STATIC }
        ?.asString()
        ?.trim()
        ?.toLongOrNull()

    private fun fetchActivatedABTests() = firebaseRemoteConfig
        .getKeysByPrefix(PREFIX)
        .mapNotNull { key ->
            runCatching {
                ABTest(
                    key = key,
                    value = firebaseRemoteConfig.getString(key)
                )
            }.getOrNull()
        }

    private suspend fun fetchAndActivate(): Boolean = suspendCancellableCoroutine { cont ->
        firebaseRemoteConfig
            .fetchAndActivate()
            .addOnSuccessListener {
                if (cont.isActive) {
                    cont.resume(true)
                }
            }
            .addOnFailureListener {
                if (cont.isActive) {
                    cont.resume(false)
                }
            }
    }

    companion object {
        private const val PREFIX = "abtest"
        private const val DEBUG_FETCH_INTERVAL_SECONDS = 10 * 60L
        private const val RELEASE_FETCH_INTERVAL_SECONDS = 60 * 60L
    }
}
