package com.yana.echo

import android.app.Application
import com.yana.echo.core.analytics.ScreenAnalytics
import com.yana.echo.core.database.EchoDatabase
import com.yana.echo.core.datastore.ThemePreferences
import com.yana.echo.core.network.createSupabaseRetrofit
import com.yana.echo.feature.auth.impl.data.createAuthRepository
import com.yana.echo.feature.auth.impl.presentation.AuthViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

class EchoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@EchoApplication)
            modules(module {
                single { ScreenAnalytics.firebase(androidContext()) }
                single {
                    createSupabaseRetrofit(
                        projectUrl = "https://msaugcqasvcxwaolbjfy.supabase.co/",
                        publishableKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
                    )
                }
                single { EchoDatabase.create(androidContext()) }
                single { ThemePreferences(androidContext()) }
                single {
                    createAuthRepository(
                        context = androidContext(),
                        configured = BuildConfig.SUPABASE_PUBLISHABLE_KEY.isNotBlank(),
                        retrofit = { get() },
                        clearAccountData = { accountId ->
                            get<EchoDatabase>().answerDrafts().deleteForAccount(accountId)
                        }
                    )
                }
                viewModelOf(::AuthViewModel)
            })
        }
    }
}
