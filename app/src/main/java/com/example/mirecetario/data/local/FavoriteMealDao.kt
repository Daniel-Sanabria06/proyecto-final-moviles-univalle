package com.example.mirecetario.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// DAO significa objeto de acceso a datos. Declaramos las operaciones de favoritos y
// Room genera su implementación a partir de las anotaciones y las consultas SQL.
@Dao
interface FavoriteMealDao {

    // Flow avisa al ViewModel cuando cambia la colección guardada.
    // SELECT * recupera todos los campos y ORDER BY name ordena los favoritos por nombre.
    @Query("SELECT * FROM favorite_meals ORDER BY name")
    fun getAll(): Flow<List<FavoriteMeal>>

    // El detalle recibe un id y busca la receta guardada, incluso sin conexión.
    // :mealId toma el valor del parámetro. Si no hay una fila con ese id, devuelve null.
    // suspend permite que Room haga la lectura sin bloquear el hilo de la interfaz.
    @Query("SELECT * FROM favorite_meals WHERE id = :mealId")
    suspend fun getById(mealId: String): FavoriteMeal?

    // El identificador es único: guardar otra vez actualiza, no duplica la receta.
    // REPLACE sustituye el registro que tenga la misma clave primaria.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meal: FavoriteMeal)

    // Borramos solamente el favorito seleccionado. Las demás recetas se conservan.
    @Query("DELETE FROM favorite_meals WHERE id = :mealId")
    suspend fun delete(mealId: String)

    // EXISTS responde si la fila existe. Room convierte ese resultado a Boolean.
    // Se usa al pulsar el botón para decidir si debemos guardar o quitar la receta.
    @Query("SELECT EXISTS(SELECT 1 FROM favorite_meals WHERE id = :mealId)")
    suspend fun isFavorite(mealId: String): Boolean
}
