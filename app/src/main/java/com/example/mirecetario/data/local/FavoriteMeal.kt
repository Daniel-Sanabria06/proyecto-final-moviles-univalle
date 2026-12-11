package com.example.mirecetario.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.mirecetario.data.model.Meal
import com.example.mirecetario.data.model.ingredientsText

// Datos necesarios para mostrar una receta guardada sin consultar Internet.
// @Entity indica que Room debe crear una tabla con estos campos.
// Cada objeto representa una fila; guardar el favorito es una decisión de la persona.
@Entity(tableName = "favorite_meals")
data class FavoriteMeal(
    // Reutilizamos el id de TheMealDB como clave primaria para no duplicar favoritos.
    @PrimaryKey val id: String,
    val name: String,
    // Guardamos la URL, no el archivo de imagen. La foto necesita red o caché de Coil.
    val image: String,
    // Estos campos permiten null porque algunas respuestas no incluyen toda la información.
    val category: String?,
    val area: String?,
    val instructions: String?,
    // Texto listo para mostrar los ingredientes aun si no hay conexión.
    val ingredients: String
)

// Usamos el mismo contenido para el detalle remoto y el detalle guardado en Room.
// Esta extensión convierte Meal a FavoriteMeal, pero no escribe en la base de datos.
// Así se puede leer o compartir una receta antes de decidir si se guarda como favorita.
fun Meal.toFavoriteMeal(): FavoriteMeal = FavoriteMeal(
    id = id,
    name = name,
    image = image,
    category = category,
    area = area,
    instructions = instructions,
    // Transformamos los veinte pares del JSON en texto que Room puede guardar directamente.
    ingredients = ingredientsText()
)
