package com.example.mirecetario.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mirecetario.ui.components.ScreenIntro

// Inicio sencillo: cada botón explica a qué sección vamos.
// Los parámetros son funciones sin argumentos ni resultado útil: () -> Unit.
// MealScreen decide qué ruta abrir; aquí solo ejecutamos la acción del botón elegido.
@Composable
fun HomeScreen(onExplore: () -> Unit, onFavorites: () -> Unit, onPlanning: () -> Unit) {
    // Column coloca los elementos uno debajo del otro. verticalScroll permite recorrerlos
    // en pantallas pequeñas o con texto grande; padding deja espacio alrededor.
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Reutilizamos el mismo encabezado que en otras secciones para mantener el estilo.
        ScreenIntro("¿Qué vas a cocinar?", "Busca recetas, guarda tus favoritas y organiza tus comidas.")
        // onClick recibe la acción, pero la ejecuta únicamente cuando se pulsa el botón.
        Button(onClick = onExplore, modifier = Modifier.fillMaxWidth()) { Text("Explorar recetas") }
        Button(onClick = onFavorites, modifier = Modifier.fillMaxWidth()) { Text("Ver favoritos") }
        Button(onClick = onPlanning, modifier = Modifier.fillMaxWidth()) { Text("Ver planificación") }
        Text("Tus favoritos y tu planificación se guardan en este dispositivo.")
    }
}
