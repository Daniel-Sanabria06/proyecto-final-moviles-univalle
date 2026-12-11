package com.example.mirecetario.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Aquí configuramos cómo nos comunicamos con TheMealDB, como en Red.kt de la clase 7.
// object crea una instancia compartida: el repositorio puede usar RetrofitInstance.api.
object RetrofitInstance {
    // Builder permite configurar Retrofit paso a paso antes de crear el servicio.
    val api: MealApiService = Retrofit.Builder()
        // Las rutas de MealApiService se añaden a esta dirección. El último 1 es
        // la clave pública de prueba de TheMealDB para el desarrollo educativo.
        .baseUrl("https://www.themealdb.com/api/json/v1/1/")
        // Gson convierte el texto JSON recibido en nuestras clases Kotlin.
        .addConverterFactory(GsonConverterFactory.create())
        // Construimos Retrofit con la dirección y el conversor que acabamos de indicar.
        .build()
        // Retrofit genera la implementación de la interfaz; no escribimos las peticiones a mano.
        .create(MealApiService::class.java)
}
