package com.example.mirecetario.data.model

// list.php?c=list devuelve nombres dentro de la propiedad meals, no categories.
// Por eso el contenedor conserva ese nombre, aunque cada elemento sea una categoría.
data class CategoryResponse(
    // La lista es nullable porque el servicio puede responder sin resultados.
    val meals: List<MealCategory>?
)
