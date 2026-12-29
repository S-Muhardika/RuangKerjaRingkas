package com.ruangkerja.companion.network

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

internal object HttpClients {
    private val root: OkHttpClient by lazy { OkHttpClient.Builder().build() }

    val ai: OkHttpClient by lazy {
        root.newBuilder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(75, TimeUnit.SECONDS)
            .callTimeout(90, TimeUnit.SECONDS)
            .build()
    }

    val calendar: OkHttpClient by lazy {
        root.newBuilder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val drive: OkHttpClient by lazy {
        root.newBuilder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    val image: OkHttpClient by lazy {
        root.newBuilder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .followSslRedirects(false)
            .build()
    }

    val webReader: OkHttpClient by lazy {
        root.newBuilder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(40, TimeUnit.SECONDS)
            .build()
    }

    val diagnostics: OkHttpClient by lazy {
        root.newBuilder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .callTimeout(25, TimeUnit.SECONDS)
            .build()
    }
}
