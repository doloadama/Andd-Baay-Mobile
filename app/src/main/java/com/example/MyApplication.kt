package com.example

import android.app.Application
import com.example.core.database.AppDatabase
import com.example.core.datastore.PreferencesManager
import com.example.core.network.RetrofitClient

class MyApplication : Application() {

    lateinit var preferencesManager: PreferencesManager
        private set

    lateinit var database: AppDatabase
        private set

    lateinit var retrofitClient: RetrofitClient
        private set

    // Toggle sandbox mode to allow instant offline and visual sandbox simulations
    var useSandbox: Boolean = true

    override fun onCreate() {
        super.onCreate()
        preferencesManager = PreferencesManager(this)
        database = AppDatabase.getDatabase(this)
        retrofitClient = RetrofitClient(this, preferencesManager)
    }
}
