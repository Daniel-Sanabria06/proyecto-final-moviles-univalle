package com.example.mirecetario.data.model

import com.google.gson.annotations.SerializedName

// Categoría mínima devuelta por TheMealDB para poblar el filtro.
// Solo necesitamos su nombre; no es obligatorio modelar todas las propiedades de una API.
data class MealCategory(
    // Gson lee strCategory del JSON y lo coloca en name, por ejemplo "Seafood".
    @SerializedName("strCategory")
    val name: String
)
