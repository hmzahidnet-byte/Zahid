package com.mohona.erp

import android.app.Application

/**
 * App-level entry point. Wire real dependency injection (Hilt/Koin), the
 * production backend client, and Gemini API initialization here when moving
 * off the in-memory MockRepository.
 */
class MohonaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
