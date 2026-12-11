package com.example.mirecetario.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Una receta asignada por el usuario a una fecha y a un momento de comida.
// El índice combina tres campos: solo prohíbe repetir la misma receta en la misma
// fecha y comida. Se permiten recetas diferentes en ese espacio, según la propuesta.
@Entity(
    tableName = "planned_meals",
    indices = [Index(value = ["mealId", "date", "mealTime"], unique = true)]
)
data class PlannedMeal(
    // Este id identifica la asignación local. Room lo genera al insertar si vale 0.
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    // mealId identifica la receta de TheMealDB. Una receta puede tener varios planes.
    val mealId: String,
    // Copiamos nombre e imagen para mostrar los planes sin pedirlos otra vez a la API.
    val name: String,
    val image: String,
    // La fecha se guarda como AAAA-MM-DD y mealTime como Desayuno, Almuerzo o Cena.
    val date: String,
    val mealTime: String
)

// Planificar un favorito usa sus datos locales: no hace falta consultar la API.
// También funciona con el contenido recién consultado y convertido a FavoriteMeal.
// La fecha y la comida las elige el usuario; nombre e imagen proceden de la receta.
// No asignamos id porque será un plan nuevo. La conversión por sí sola no lo guarda.
fun FavoriteMeal.toPlannedMeal(date: String, mealTime: String): PlannedMeal = PlannedMeal(
    mealId = id,
    name = name,
    image = image,
    date = date,
    mealTime = mealTime
)
