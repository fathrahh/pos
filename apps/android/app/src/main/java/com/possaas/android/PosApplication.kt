package com.possaas.android

import android.app.Application
import com.possaas.android.data.local.PosDatabase
import com.possaas.android.data.local.SeedDataInitializer
import com.possaas.android.data.repository.OfflinePosRepository
import com.possaas.android.data.repository.PosRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PosApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: PosDatabase by lazy { PosDatabase.getInstance(this) }
    val repository: PosRepository by lazy { OfflinePosRepository(database) }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            SeedDataInitializer.ensureSeeded(database)
        }
    }
}
