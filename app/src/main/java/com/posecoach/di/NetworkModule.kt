package com.posecoach.di

import retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.posecoach.BuildConfig
import com.posecoach.network.PoseApiService
import com.posecoach.network.PexelsApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * kotlinx.serialization Json instance.
     * ignoreUnknownKeys = true is important — Supabase may return extra fields
     * that we don't map, and we don't want crashes.
     */
    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true   // null → default for non-nullable primitives
    }

    /**
     * OkHttpClient that injects Supabase auth headers on every request.
     * The anon key is safe to embed — Supabase RLS policies control access.
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
                    else HttpLoggingInterceptor.Level.NONE
        }

        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val original = chain.request()
                val request = original.newBuilder()
                    .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    .header("Authorization", "Bearer ${BuildConfig.SUPABASE_ANON_KEY}")
                    .header("Content-Type", "application/json")
                    // Ask PostgREST to return array even for single rows
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit {
        // Fall back to a valid but unreachable URL when credentials are not configured.
        // All network calls will fail gracefully; the app works fully from Room cache.
        val base = BuildConfig.SUPABASE_URL
            .takeIf { it.startsWith("http") }
            ?: "https://placeholder.supabase.co"
        return Retrofit.Builder()
            .baseUrl("$base/rest/v1/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun providePoseApiService(retrofit: Retrofit): PoseApiService =
        retrofit.create(PoseApiService::class.java)

    // ---- Pexels API (separate base URL + auth header) --------------------

    /**
     * OkHttpClient for Pexels — injects only the Pexels Authorization header.
     * No Supabase headers here.
     */
    @Provides
    @Singleton
    @Named("pexels")
    fun providePexelsOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.HEADERS
                    else HttpLoggingInterceptor.Level.NONE
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("Authorization", BuildConfig.PEXELS_API_KEY)
                    .build()
                chain.proceed(req)
            }
            .build()
    }

    @Provides
    @Singleton
    @Named("pexels")
    fun providePexelsRetrofit(@Named("pexels") client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://api.pexels.com/v1/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun providePexelsApiService(@Named("pexels") retrofit: Retrofit): PexelsApiService =
        retrofit.create(PexelsApiService::class.java)
}
