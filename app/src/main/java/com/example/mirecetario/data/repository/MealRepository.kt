package com.example.mirecetario.data.repository

import android.content.Context
import com.example.mirecetario.data.local.FavoriteMeal
import com.example.mirecetario.data.local.MealDatabase
import com.example.mirecetario.data.local.PlannedMeal
import com.example.mirecetario.data.local.toFavoriteMeal
import com.example.mirecetario.data.remote.RetrofitInstance

// El ViewModel pide los datos aquí, sin tener que conocer las consultas SQL ni las URL.
// El repositorio reúne dos fuentes: la API para descubrir recetas y Room para conservar
// las decisiones de la persona. Tener un repositorio por sí solo no guarda información.
class MealRepository(context: Context) {
    // Los DAO son los objetos que nos permiten leer y escribir las tablas de Room.
    // getDatabase reutiliza la misma base de datos en toda la aplicación.
    private val database = MealDatabase.getDatabase(context)
    private val favorites = database.favoriteMealDao()
    private val plans = database.plannedMealDao()
    // Este servicio contiene las funciones suspend definidas para la API.
    private val api = RetrofitInstance.api

    // TheMealDB devuelve meals = null cuando no encuentra coincidencias.
    // orEmpty transforma ese null en una lista vacía, que la pantalla puede mostrar.
    suspend fun searchMeals(query: String) = api.searchMeals(query).meals.orEmpty()
    // Los nombres obtenidos aquí se convierten en las opciones del filtro.
    suspend fun getCategories() = api.getCategories().meals.orEmpty()
    // Esta búsqueda usa la categoría seleccionada en lugar del texto del buscador.
    suspend fun getMealsByCategory(category: String) = api.getMealsByCategory(category).meals.orEmpty()

    // Buscamos por identificador, nunca por la posición de la tarjeta.
    // Si es un favorito, sus ingredientes y preparación se leen de Room.
    suspend fun getRecipe(id: String): FavoriteMeal? {
        // Primero intentamos recuperar una receta guardada, sin depender de Internet.
        val saved = favorites.getById(id)
        if (saved != null) return saved
        // Si no está guardada, pedimos el detalle remoto. firstOrNull toma la primera
        // receta o devuelve null. ?. solo continúa si existe un resultado.
        // La conversión unifica el contenido que usamos para mostrar, guardar y compartir;
        // todavía no lo inserta en Room. Eso ocurre cuando la persona guarda el favorito.
        return api.getMealDetails(id).meals?.firstOrNull()?.toFavoriteMeal()
    }

    // Flow emite otra lista cuando Room cambia; el ViewModel la muestra en Compose.
    fun getFavoriteMeals() = favorites.getAll()
    // La planificación se observa de la misma manera para reflejar altas, cambios y bajas.
    fun getPlannedMeals() = plans.getAll()
    // Consultamos si el id ya existe para decidir entre agregar y quitar el favorito.
    suspend fun isFavorite(id: String) = favorites.isFavorite(id)
    // Guardamos los datos completos necesarios para consultar el favorito sin conexión.
    suspend fun saveFavorite(meal: FavoriteMeal) = favorites.insert(meal)
    // Quitar el favorito no borra las asignaciones de esa receta en la planificación.
    suspend fun removeFavorite(id: String) = favorites.delete(id)
    // El id recibido aquí es el del plan local, no el id de la receta de TheMealDB.
    suspend fun removePlan(id: Long) = plans.delete(id)

    // id = 0 representa un registro nuevo; los demás ids corresponden a planes guardados.
    // El índice único impide repetir receta, fecha y comida tanto al crear como al editar.
    suspend fun savePlan(plan: PlannedMeal): Boolean {
        // Insertar devuelve -1 si hay conflicto; actualizar devuelve 0 si no cambió filas.
        // Convertimos ambos resultados en true o false para que el ViewModel pueda informar.
        return if (plan.id == 0L) plans.insert(plan) != -1L
        else plans.update(plan) > 0
    }
}
