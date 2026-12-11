package com.example.mirecetario.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mirecetario.ui.components.*
import com.example.mirecetario.viewmodel.ListaEstado
import com.example.mirecetario.viewmodel.MealViewModel

// La pantalla dibuja el estado del ViewModel; no hace solicitudes de red.
// onMealClick recibe el id de la receta elegida y permite que MealScreen abra el detalle.
@Composable
fun ExploreScreen(vm: MealViewModel, onMealClick: (String) -> Unit) {
    // LazyColumn permite desplazar buscador, filtros y resultados en una sola lista.
    // Solo mantiene compuestos los elementos necesarios para la zona visible.
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            // Mostramos el texto del estado y avisamos al ViewModel cada vez que se escribe.
            // vm::changeSearchQuery pasa la función que recibe ese nuevo texto.
            OutlinedTextField(value = vm.searchQuery, onValueChange = vm::changeSearchQuery,
                label = { Text("Nombre de la receta") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                supportingText = { Text("Busca en inglés: chicken o pasta.") })
        }
        item {
            // Solo consultamos al pulsar Buscar. El botón queda desactivado si no hay texto útil.
            Button(onClick = { vm.searchMeals(vm.searchQuery) }, enabled = vm.searchQuery.isNotBlank(),
                modifier = Modifier.fillMaxWidth()) { Text("Buscar recetas") }
        }
        item {
            // El filtro tiene sus propios mensajes: si falla, todavía se puede buscar por nombre.
            if (vm.isCategoriesLoading) Text("Cargando categorías…")
            if (vm.categoryError != null) MessageCard("Categorías no disponibles", vm.categoryError.orEmpty(),
                "Reintentar categorías", vm::loadCategories)
            // Las categorías se recorren horizontalmente para no ocupar toda la pantalla.
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(vm.categories) { category ->
                    // El chip comunica qué categoría está seleccionada y permite cambiarla.
                    FilterChip(selected = vm.selectedCategory == category.name,
                        onClick = { vm.filterByCategory(category.name) }, label = { Text(category.name) })
                }
            }
        }
        // Igual que ListaScreen de la clase 7, se representa cada resultado con when.
        when (val estado = vm.lista) {
            ListaEstado.Cargando -> item { LoadingContent("Buscando recetas…") }
            ListaEstado.Error -> item {
                // Reintentar repite el criterio que falló, ya fuera un nombre o una categoría.
                MessageCard("No pudimos cargar las recetas", "Revisa tu conexión. Tus favoritos siguen disponibles.",
                    "Reintentar", vm::retrySearch)
            }
            is ListaEstado.Exito -> {
                // Una consulta válida puede no tener coincidencias. No lo tratamos como error de red.
                if (estado.recetas.isEmpty()) item {
                    MessageCard("Sin resultados", "Prueba otro nombre en inglés o elige una categoría.")
                }
                // La clave estable es el id, no el índice visual. Compose puede reconocer
                // cada tarjeta aunque cambie su posición dentro de los resultados.
                items(estado.recetas, key = { it.id }) { meal ->
                    // El filtro remoto puede omitir la categoría; ?: usa la selección actual.
                    RecipeCard(meal.name, meal.image, meal.category ?: vm.selectedCategory) { onMealClick(meal.id) }
                }
            }
        }
    }
}
