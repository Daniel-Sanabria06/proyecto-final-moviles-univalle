package com.example.mirecetario.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// Estas son las operaciones de la tabla de planificación. Las funciones suspend
// se llaman desde corrutinas y Flow permite observar los cambios de la colección.
@Dao
interface PlannedMealDao {

    // Las fechas ISO se ordenan cronológicamente; las comidas tienen un orden propio.
    // CASE asigna 0 a desayuno, 1 a almuerzo y 2 a cena. Así no quedan en orden alfabético.
    // El último criterio, name, ordena las recetas que comparten fecha y momento.
    @Query("SELECT * FROM planned_meals ORDER BY date, CASE mealTime WHEN 'Desayuno' THEN 0 WHEN 'Almuerzo' THEN 1 ELSE 2 END, name")
    fun getAll(): Flow<List<PlannedMeal>>

    // Devuelve -1 si ya existe la misma receta para la fecha y momento elegidos.
    // IGNORE rechaza ese intento sin borrar el registro anterior ni reemplazarlo.
    // Si se inserta correctamente, devuelve el id que Room generó para el nuevo plan.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(meal: PlannedMeal): Long

    // Si choca con el índice único, devuelve 0 y no modifica la planificación.
    // @Update identifica la fila por su clave primaria. Un resultado mayor que cero
    // indica que se actualizó; el ViewModel usa ese resultado para mostrar la confirmación.
    @Update(onConflict = OnConflictStrategy.IGNORE)
    suspend fun update(meal: PlannedMeal): Int

    // Se elimina una asignación concreta, no todos los planes de esa receta.
    @Query("DELETE FROM planned_meals WHERE id = :planId")
    suspend fun delete(planId: Long)
}
