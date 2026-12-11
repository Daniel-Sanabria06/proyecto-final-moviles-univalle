package com.example.mirecetario.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mirecetario.data.local.FavoriteMeal
import com.example.mirecetario.ui.components.*

// La lista y los detalles de favoritos proceden de Room y están disponibles sin conexión.
// Esta pantalla recibe datos ya preparados. No necesita saber cómo se abre la base de datos.
// Las imágenes son la excepción: su archivo puede requerir conexión si Coil no lo tiene en caché.
@Composable
fun FavoriteMealsScreen(
    meals: List<FavoriteMeal>, isLoading: Boolean, error: String?, onMealClick: (String) -> Unit
) {
    // Reutilizamos RecipeCard para que una receta se vea igual aquí y en el buscador.
    LazyColumn(
        modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ScreenIntro("Tus favoritos", "Tu colección para volver a cocinar. ${meals.size} recetas guardadas.")
        }
        // Primero atendemos carga y errores. Solo después interpretamos una lista vacía
        // como "todavía no hay favoritos", para no mostrar ese mensaje antes de leer Room.
        when {
            isLoading -> item { LoadingContent("Leyendo tus favoritos…") }
            error != null -> item { MessageCard("No se pudieron leer los favoritos", error) }
            meals.isEmpty() -> item {
                MessageCard("Tu colección empieza aquí", "Busca una receta en Explorar y pulsa Guardar en favoritos. Podrás leerla, planificarla y compartirla sin consultar la API.")
            }
            // Al pulsar la tarjeta devolvemos su id. La navegación y la recuperación del
            // detalle siguen el mismo recorrido que al abrir una receta desde Explorar.
            else -> items(meals, key = { it.id }) { meal ->
                RecipeCard(meal.name, meal.image, meal.category) { onMealClick(meal.id) }
            }
        }
    }
}
