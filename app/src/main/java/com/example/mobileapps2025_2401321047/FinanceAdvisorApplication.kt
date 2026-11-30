package com.example.mobileapps2025_2401321047

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class. @HiltAndroidApp makes Hilt generate the app-wide dependency container
 * (SingletonComponent), where the database and repositories live.
 */
@HiltAndroidApp
class FinanceAdvisorApplication : Application()
