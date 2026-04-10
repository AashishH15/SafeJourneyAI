package com.volkswagen.androidfrontend.utils

import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import io.ktor.client.plugins.HttpTimeout

object KtorClient {
    //private const val BASE_URL = "http://10.0.2.2:8000/api"
    private const val BASE_URL = "https://androidbackendapis.onrender.com/api"


    fun getBaseUrl() = BASE_URL

    val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
        install(HttpTimeout) {
            connectTimeoutMillis = 90000
            requestTimeoutMillis = 90000
            socketTimeoutMillis = 90000
        }
        engine{
            connectTimeout = 10000
            socketTimeout = 10000
        }
    }
}