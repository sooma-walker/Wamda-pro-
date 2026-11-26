package com.wamdapro.app

import android.app.Application
import com.wamdapro.app.core.auth.SessionManager
import com.wamdapro.app.core.network.NetworkClient
import com.wamdapro.app.core.util.NotificationHelper
import com.wamdapro.app.data.repository.WamdaRepository
import okhttp3.OkHttpClient

class WamdaApplication : Application() {

    lateinit var sessionManager: SessionManager
        private set
    lateinit var okHttpClient: OkHttpClient
        private set
    lateinit var repository: WamdaRepository
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
        sessionManager = SessionManager(this)
        okHttpClient = NetworkClient.createOkHttpClient(sessionManager)
        val apiService = NetworkClient.createApiService(okHttpClient)
        repository = WamdaRepository(apiService, sessionManager)
    }
}
