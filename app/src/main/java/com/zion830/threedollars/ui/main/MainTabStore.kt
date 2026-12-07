package com.zion830.threedollars.ui.main

import com.threedollar.common.serverdriven.model.BottomNavigationTabModel
import com.threedollar.domain.screen.repository.ScreenRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MainTabStore @Inject constructor(
    private val screenRepository: ScreenRepository,
) {

    @Volatile
    var tabs: List<BottomNavigationTabModel>? = null
        private set

    suspend fun load(): Boolean {
        val response = runCatching { screenRepository.getBottomNavigation().first() }.getOrNull()
        val loaded = response?.takeIf { it.ok }?.data ?: return false
        tabs = loaded
        return true
    }

    companion object {
        const val SPLASH_WAIT_MILLIS = 1_500L
    }
}

suspend fun Job.joinWithin(timeoutMillis: Long): Boolean =
    withTimeoutOrNull(timeoutMillis) { join() } != null
