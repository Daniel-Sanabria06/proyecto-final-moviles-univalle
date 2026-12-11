package com.example.mirecetario.data.model

// TheMealDB entrega hasta 20 pares de ingrediente y cantidad, algunos vacíos.
// Esta función los limpia una sola vez para guardar, mostrar y compartir lo mismo.
// Es una función de extensión: podemos llamarla como meal.ingredientsText().
// No cambia la receta original; devuelve un texto con un ingrediente por línea.
fun Meal.ingredientsText(): String {
    // "to" forma un par. first será el ingrediente y second, su cantidad.
    // Al escribir todos los pares mantenemos la relación entre campos con el mismo número.
    val ingredients = listOf(
        ingredient1 to measure1, ingredient2 to measure2, ingredient3 to measure3,
        ingredient4 to measure4, ingredient5 to measure5, ingredient6 to measure6,
        ingredient7 to measure7, ingredient8 to measure8, ingredient9 to measure9,
        ingredient10 to measure10, ingredient11 to measure11, ingredient12 to measure12,
        ingredient13 to measure13, ingredient14 to measure14, ingredient15 to measure15,
        ingredient16 to measure16, ingredient17 to measure17, ingredient18 to measure18,
        ingredient19 to measure19, ingredient20 to measure20
    )
    // Descartamos ingredientes nulos, vacíos o que solo tengan espacios.
    // it se refiere al par que estamos revisando en ese momento.
    return ingredients.filter { !it.first.isNullOrBlank() }
        // Separamos las líneas con \n y damos un nombre a cada parte del par.
        .joinToString("\n") { (ingredient, measure) ->
            // orEmpty evita imprimir "null" y trim quita espacios al inicio y al final.
            listOf(measure.orEmpty().trim(), ingredient.orEmpty().trim())
                // Si no hay cantidad, conservamos el ingrediente sin dejar un espacio sobrante.
                .filter { it.isNotEmpty() }
                .joinToString(" ")
        }
}
