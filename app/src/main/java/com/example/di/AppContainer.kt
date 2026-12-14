package com.example.di

import android.content.Context
import com.example.data.local.CraftVaultDatabase
import com.example.data.local.PreferencesManager
import com.example.data.remote.ModrinthApi
import com.example.data.repository.ModRepository
import com.example.data.repository.SkinRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", "CraftVault-Android/1.0")
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(logging)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    private val modrinthApi: ModrinthApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.modrinth.com/v2/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ModrinthApi::class.java)
    }

    private val database: CraftVaultDatabase by lazy {
        CraftVaultDatabase.getInstance(appContext)
    }

    val preferencesManager: PreferencesManager by lazy {
        PreferencesManager(appContext)
    }

    val skinRepository: SkinRepository by lazy {
        SkinRepository(appContext, database.craftVaultDao(), okHttpClient)
    }

    val modRepository: ModRepository by lazy {
        ModRepository(appContext, database.craftVaultDao(), modrinthApi, okHttpClient)
    }
}
