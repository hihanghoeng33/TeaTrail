package com.example.coffeebliss

import android.app.Application
import com.example.coffeebliss.data.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TeaTrailApplication : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Seed the single built-in admin account on first run.
        appScope.launch { container.authRepository.ensureDefaultAdmin() }
    }
}
