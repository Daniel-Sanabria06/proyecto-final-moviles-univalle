package com.example.mirecetario.data.model

import com.google.gson.annotations.SerializedName

// Representa una receta recibida de TheMealDB. data class agrupa sus datos y ofrece
// funciones como copy para obtener una copia con algunos valores distintos.
// @SerializedName relaciona el nombre original del JSON con un nombre corto en Kotlin.
// El filtro por categoría solo entrega id, nombre e imagen; el resto puede ser null.
// El signo ? permite esa ausencia. Un valor por defecto facilita crear datos de prueba.
data class Meal(
    // Guardamos el id original para abrir siempre la receta elegida, aunque cambie el orden.
    @SerializedName("idMeal") val id: String,
    // Estos dos valores se usan en las tarjetas del buscador y de favoritos.
    @SerializedName("strMeal") val name: String,
    @SerializedName("strMealThumb") val image: String,
    // La categoría clasifica la comida y area indica su procedencia culinaria, no una ubicación GPS.
    @SerializedName("strCategory") val category: String? = null,
    @SerializedName("strArea") val area: String? = null,
    // La preparación llega como texto; no la traducimos automáticamente.
    @SerializedName("strInstructions") val instructions: String? = null,

    // La API usa hasta veinte campos numerados, no una lista de ingredientes.
    // Conservamos esa estructura para que Gson pueda leerla. Después ingredientsText()
    // reúne los campos que tienen contenido y elimina los que vienen vacíos.
    @SerializedName("strIngredient1") val ingredient1: String? = null,
    @SerializedName("strIngredient2") val ingredient2: String? = null,
    @SerializedName("strIngredient3") val ingredient3: String? = null,
    @SerializedName("strIngredient4") val ingredient4: String? = null,
    @SerializedName("strIngredient5") val ingredient5: String? = null,
    @SerializedName("strIngredient6") val ingredient6: String? = null,
    @SerializedName("strIngredient7") val ingredient7: String? = null,
    @SerializedName("strIngredient8") val ingredient8: String? = null,
    @SerializedName("strIngredient9") val ingredient9: String? = null,
    @SerializedName("strIngredient10") val ingredient10: String? = null,
    @SerializedName("strIngredient11") val ingredient11: String? = null,
    @SerializedName("strIngredient12") val ingredient12: String? = null,
    @SerializedName("strIngredient13") val ingredient13: String? = null,
    @SerializedName("strIngredient14") val ingredient14: String? = null,
    @SerializedName("strIngredient15") val ingredient15: String? = null,
    @SerializedName("strIngredient16") val ingredient16: String? = null,
    @SerializedName("strIngredient17") val ingredient17: String? = null,
    @SerializedName("strIngredient18") val ingredient18: String? = null,
    @SerializedName("strIngredient19") val ingredient19: String? = null,
    @SerializedName("strIngredient20") val ingredient20: String? = null,

    // Cada cantidad corresponde al ingrediente con el mismo número: measure1 acompaña
    // a ingredient1. La cantidad puede incluir una unidad, como "1 taza" o "2 cucharadas".
    @SerializedName("strMeasure1") val measure1: String? = null,
    @SerializedName("strMeasure2") val measure2: String? = null,
    @SerializedName("strMeasure3") val measure3: String? = null,
    @SerializedName("strMeasure4") val measure4: String? = null,
    @SerializedName("strMeasure5") val measure5: String? = null,
    @SerializedName("strMeasure6") val measure6: String? = null,
    @SerializedName("strMeasure7") val measure7: String? = null,
    @SerializedName("strMeasure8") val measure8: String? = null,
    @SerializedName("strMeasure9") val measure9: String? = null,
    @SerializedName("strMeasure10") val measure10: String? = null,
    @SerializedName("strMeasure11") val measure11: String? = null,
    @SerializedName("strMeasure12") val measure12: String? = null,
    @SerializedName("strMeasure13") val measure13: String? = null,
    @SerializedName("strMeasure14") val measure14: String? = null,
    @SerializedName("strMeasure15") val measure15: String? = null,
    @SerializedName("strMeasure16") val measure16: String? = null,
    @SerializedName("strMeasure17") val measure17: String? = null,
    @SerializedName("strMeasure18") val measure18: String? = null,
    @SerializedName("strMeasure19") val measure19: String? = null,
    @SerializedName("strMeasure20") val measure20: String? = null
)
