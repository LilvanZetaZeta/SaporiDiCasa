package com.example.saporidicasa.data.api

import com.example.saporidicasa.data.model.SpoonacularResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

object ApiClient {
    private const val BASE_URL = "https://api.spoonacular.com/"

    // IMPORTANTE: Reemplaza "YOUR_API_KEY" con tu clave de API de Spoonacular
    private const val API_KEY = "9da7a2c05a9446db921f2aa587352def"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    fun getApiKey(): String = API_KEY
}

interface ApiService {
    @GET("recipes/random")
    suspend fun getRandomRecipes(
        @Query("number") number: Int = 20,
        @Query("apiKey") apiKey: String = ApiClient.getApiKey()
    ): SpoonacularResponse
}