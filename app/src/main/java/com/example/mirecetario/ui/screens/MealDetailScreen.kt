package com.example.mirecetario.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.mirecetario.data.local.FavoriteMeal
import com.example.mirecetario.ui.components.*
import com.example.mirecetario.viewmodel.DetalleEstado
import com.example.mirecetario.viewmodel.MealViewModel

// Clase 7: al entrar pedimos el detalle correspondiente al identificador recibido.
// El ViewModel proporciona la receta y las acciones de favoritos. Planificar y compartir
// se comunican al contenedor mediante funciones recibidas como parámetros.
@Composable
fun MealDetailScreen(
    id: String, vm: MealViewModel, onPlanClick: () -> Unit, onShareClick: (FavoriteMeal) -> Unit
) {
    // LaunchedEffect se ejecuta al entrar en la composición y si cambia el id.
    // No repetimos la consulta solo porque se actualice un texto o el botón de favorito.
    LaunchedEffect(id) { vm.loadDetail(id) }
    // Ingredientes e instrucciones pueden ser largos; el contenido se puede desplazar.
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Cada estado define qué ve la persona mientras espera o si algo no está disponible.
        when (val estado = vm.detalle) {
            DetalleEstado.Cargando -> LoadingContent("Cargando receta…")
            DetalleEstado.Error -> MessageCard("No se pudo cargar la receta", "Revisa tu conexión.",
                "Reintentar", { vm.loadDetail(id) })
            DetalleEstado.NoEncontrado -> MessageCard("Receta no disponible", "No encontramos esta receta. Pulsa Volver y elige otra.")
            is DetalleEstado.Exito -> {
                // Solo Exito contiene una receta que podamos mostrar y utilizar en las acciones.
                val meal = estado.receta
                // Evita mostrar por un instante el detalle anterior al cambiar de id.
                if (meal.id != id) LoadingContent("Cargando receta…")
                else {
                    // Coil descarga la imagen desde su URL; los demás datos ya están en el estado.
                    RecipeImage(meal.image, Modifier.fillMaxWidth().height(220.dp))
                    ScreenIntro(meal.name, "${meal.category.orEmpty()} · ${meal.area.orEmpty()}")
                    // La navegación abrirá el formulario usando el id de esta misma receta.
                    Button(onClick = onPlanClick, modifier = Modifier.fillMaxWidth()) { Text("Planificar receta") }
                    // Desactivamos el cambio si Room aún se está leyendo, falló la lectura
                    // o hay una escritura en curso. Así evitamos actuar con un estado incompleto.
                    OutlinedButton(onClick = { vm.toggleFavorite(meal) },
                        enabled = !vm.isFavoriteSaving && !vm.isFavoritesLoading && vm.favoritesError == null,
                        modifier = Modifier.fillMaxWidth()) {
                        // El texto expresa el resultado de pulsar; no dependemos de un color o icono.
                        Text(if (vm.isFavorite(meal.id)) "Quitar de favoritos" else "Guardar en favoritos")
                    }
                    if (vm.favoritesError != null) Text(vm.favoritesError.orEmpty())
                    // Entregamos el contenido que ya tenemos; compartir un favorito no pide la API.
                    OutlinedButton(onClick = { onShareClick(meal) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Compartir receta")
                    }
                    // Los textos alternativos explican campos ausentes sin imprimir "null".
                    DetailSection("Ingredientes", meal.ingredients.ifBlank { "No hay ingredientes disponibles." })
                    DetailSection("Preparación", meal.instructions.orEmpty().ifBlank { "No hay instrucciones disponibles." })
                 }
            }
        }
    }
}

// Reutilizamos el bloque para ingredientes y preparación; el título es accesible.
// private indica que este pequeño componente solo se necesita dentro de este archivo.
@Composable
private fun DetailSection(title: String, content: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // heading permite que un lector de pantalla reconozca el título como encabezado.
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Text(content)
        }
    }
}
