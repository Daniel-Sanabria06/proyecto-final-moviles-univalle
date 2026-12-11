package com.example.mirecetario.data.remote

import com.example.mirecetario.data.model.CategoryResponse
import com.example.mirecetario.data.model.MealResponse
import retrofit2.http.GET
import retrofit2.http.Query

// Esta interfaz describe las consultas que necesitamos. No crea el servidor ni guarda datos.
// @GET indica la ruta y @Query añade un parámetro después del signo ? en la URL.
// Retrofit admite suspend para esperar la respuesta desde una corrutina sin bloquear la interfaz.
interface MealApiService {
    // Ejemplo: searchMeals("chicken") solicita search.php?s=chicken.
    // La respuesta contiene una lista de recetas o meals = null si no hay coincidencias.
    @GET("search.php")
    suspend fun searchMeals(@Query("s") search: String): MealResponse

    // El id identifica una receta concreta. Esta consulta trae su preparación completa,
    // a diferencia del filtro por categoría, que solo entrega datos para las tarjetas.
    @GET("lookup.php")
    suspend fun getMealDetails(@Query("i") mealId: String): MealResponse

    // Pedimos únicamente los nombres de las categorías porque eso necesita el filtro.
    @GET("list.php?c=list")
    suspend fun getCategories(): CategoryResponse

    // Ejemplo: getMealsByCategory("Seafood") solicita filter.php?c=Seafood.
    // Para leer ingredientes después hay que consultar el detalle de la receta elegida.
    @GET("filter.php")
    suspend fun getMealsByCategory(@Query("c") category: String): MealResponse
}
