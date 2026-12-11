package com.example.mirecetario.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Room trabaja sobre una base SQLite guardada en el dispositivo. Aquí registramos
// las dos tablas. La versión cambia cuando cambia su estructura, no por cada receta.
// exportSchema = false indica que no se exportan archivos JSON del esquema al compilar.
@Database(
    entities = [FavoriteMeal::class, PlannedMeal::class],
    version = 3,
    exportSchema = false
)
abstract class MealDatabase : RoomDatabase() {

    // Room genera la base concreta y devuelve los DAO que utiliza el repositorio.
    abstract fun favoriteMealDao(): FavoriteMealDao
    abstract fun plannedMealDao(): PlannedMealDao

    // Este bloque pertenece a la clase: permite llamar MealDatabase.getDatabase(context).
    companion object {
        // Compartimos una instancia mientras vive el proceso. @Volatile permite que
        // los hilos vean el valor actualizado cuando otro hilo termina de crearla.
        @Volatile
        private var instance: MealDatabase? = null

        // Visibles dentro del módulo para probar la actualización de instalaciones antiguas.
        // La versión 1 solo tenía favoritos. Al pasar a la 2 añadimos planificación
        // sin eliminar lo que el usuario ya había guardado.
        internal val migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Creamos la tabla con las mismas columnas que declara PlannedMeal.
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS planned_meals (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "mealId TEXT NOT NULL, name TEXT NOT NULL, image TEXT NOT NULL, " +
                        "date TEXT NOT NULL, mealTime TEXT NOT NULL)"
                )
                // También creamos el índice que hace cumplir la regla de no duplicados.
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_planned_meals_mealId_date_mealTime " +
                        "ON planned_meals (mealId, date, mealTime)"
                )
            }
        }

        // Amplía favoritos ya creados para conservar ingredientes de forma local.
        // Los favoritos antiguos reciben texto vacío en la columna nueva; no inventamos
        // ingredientes. Para completarlos hay que consultar y guardar de nuevo la receta.
        internal val migration2To3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE favorite_meals ADD COLUMN ingredients TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        // Crea una única base de datos. Las migraciones conservan los datos existentes.
        fun getDatabase(context: Context): MealDatabase {
            // ?: devuelve la instancia si existe. Si no existe, synchronized permite
            // que solo un hilo la cree a la vez. Dentro comprobamos de nuevo por si
            // otro hilo la creó mientras esperábamos.
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    // El contexto de la aplicación no depende de una pantalla concreta.
                    context.applicationContext,
                    MealDatabase::class.java,
                    // Este es el nombre del archivo local donde se guardan las tablas.
                    "meal_database"
                    // Room aplica los pasos necesarios si encuentra una instalación anterior.
                ).addMigrations(migration1To2, migration2To3)
                    .build()
                    // also guarda la base recién creada antes de devolverla al repositorio.
                    .also { instance = it }
            }
        }
    }
}
