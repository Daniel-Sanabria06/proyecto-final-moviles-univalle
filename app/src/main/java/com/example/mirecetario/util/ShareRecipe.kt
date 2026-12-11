package com.example.mirecetario.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import com.example.mirecetario.data.local.FavoriteMeal

// Construye texto útil incluso si la API no entrega alguno de los campos.
// Esta función solo prepara el mensaje: no abre otra app ni envía información.
// Al recibir FavoriteMeal puede usar tanto un detalle remoto como un favorito local.
fun recipeShareText(meal: FavoriteMeal): String {
    // \n crea saltos de línea. ifBlank ofrece una explicación si falta contenido y
    // orEmpty convierte unas instrucciones nulas en texto vacío antes de revisarlas.
    return "${meal.name}\n\nIngredientes\n" +
        meal.ingredients.ifBlank { "No hay ingredientes disponibles." } +
        "\n\nPreparación\n" +
        meal.instructions.orEmpty().ifBlank { "No hay instrucciones disponibles." } +
        "\n\nCompartido desde Mi Recetario · TheMealDB\n" +
        "https://www.themealdb.com/meal/${meal.id}"
}

// Abre el selector nativo de Android. Compartir texto no requiere permisos.
// Devuelve false si el dispositivo no tiene una aplicación que pueda recibirlo.
// Esta es la capacidad del dispositivo integrada en el proyecto: comunicar la receta
// a otras aplicaciones mediante el mecanismo de compartir que ofrece Android.
fun shareRecipe(context: Context, meal: FavoriteMeal): Boolean {
    // Un Intent describe una acción. ACTION_SEND indica que queremos compartir contenido.
    // apply permite configurar el mismo objeto sin repetir el nombre de la variable.
    val intent = Intent(Intent.ACTION_SEND).apply {
        // Indicamos que enviamos texto, no una imagen ni un archivo adjunto.
        type = "text/plain"
        // El asunto y el cuerpo quedan disponibles para la aplicación que elija la persona.
        putExtra(Intent.EXTRA_SUBJECT, meal.name)
        putExtra(Intent.EXTRA_TEXT, recipeShareText(meal))
    }
    return try {
        // createChooser muestra las aplicaciones compatibles. La persona decide el destino
        // y completa el envío allí; abrir el selector no significa que ya se haya enviado.
        context.startActivity(Intent.createChooser(intent, "Compartir receta"))
        true
    } catch (exception: ActivityNotFoundException) {
        // La pantalla utiliza false para mostrar un aviso comprensible y seguir funcionando.
        false
    }
}
