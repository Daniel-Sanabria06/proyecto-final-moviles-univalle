package com.example.mirecetario.data.model

import com.google.gson.annotations.SerializedName

// Modelo que representa la respuesta completa
// que devuelve TheMealDB al realizar una búsqueda.
// El JSON tiene un objeto exterior con la propiedad meals; dentro están las recetas Meal.
// También se usa para el detalle y el filtro, porque comparten esa estructura exterior.

data class MealResponse(

    // Lista de recetas recibidas desde la API.
    // Puede ser null si no se encuentran resultados.
    // El repositorio decide cómo interpretar esa ausencia antes de enviarla al ViewModel.
    @SerializedName("meals")
    val meals: List<Meal>?
)
