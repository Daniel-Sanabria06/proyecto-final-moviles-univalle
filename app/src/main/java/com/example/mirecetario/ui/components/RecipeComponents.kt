package com.example.mirecetario.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage

// Estos componentes se usan en varias pantallas. Reciben datos o acciones para poder
// reutilizarlos sin consultar directamente Retrofit, Room ni un ViewModel.
// Modifier permite que cada pantalla ajuste tamaño, márgenes y posición del componente.

// Encabezado común: título accesible y explicación breve del objetivo de la pantalla.
@Composable
fun ScreenIntro(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // MaterialTheme proporciona el estilo común. heading identifica el título
        // como encabezado para facilitar la navegación con ayudas de accesibilidad.
        Text(title, style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        Text(subtitle, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// Estados vacíos y errores comparten diseño. El texto explica qué hacer, además del color.
// action es opcional: sin él se muestra solo el mensaje; con él aparece un botón,
// por ejemplo Reintentar. onAction es la función que se ejecuta al pulsarlo.
@Composable
fun MessageCard(title: String, message: String, action: String? = null, onAction: () -> Unit = {}) {
    // Surface agrupa el contenido con el fondo y las esquinas definidos por el diseño.
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(message, style = MaterialTheme.typography.bodyMedium)
            // No mostramos un botón sin etiqueta cuando el mensaje no necesita una acción.
            if (action != null) OutlinedButton(onClick = onAction) { Text(action) }
        }
    }
}

// Las imágenes son remotas. Si no hay red ni caché, mostramos un reemplazo comprensible.
// Coil descarga y presenta la imagen aparte de la consulta JSON de Retrofit.
// SubcomposeAsyncImage permite definir qué dibujar durante la descarga y ante un fallo.
@Composable
fun RecipeImage(url: String, modifier: Modifier = Modifier) {
    SubcomposeAsyncImage(
        // model recibe la URL. La imagen no viene incluida como archivo dentro de la receta.
        model = url,
        contentDescription = null, // El nombre ya se anuncia en el texto que acompaña la imagen.
        modifier = modifier,
        // Crop llena el espacio de la tarjeta recortando lo necesario sin deformar la foto.
        contentScale = ContentScale.Crop,
        loading = {
            // Mientras llega la foto mostramos un indicador centrado en su propio espacio.
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.size(28.dp))
            }
        },
        error = {
            // Un fallo de imagen no elimina el nombre, ingredientes ni acciones de la receta.
            Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Box(Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
                    Text("Imagen no disponible", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    )
}

// Una misma tarjeta sirve en exploración y favoritos; toda su superficie se puede pulsar.
// onClick se define fuera de este componente: la tarjeta no decide la ruta de navegación.
@Composable
fun RecipeCard(name: String, image: String, category: String?, onClick: () -> Unit) {
    Card(onClick = onClick, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        // Reutilizamos también el tratamiento de carga y error de las imágenes.
        RecipeImage(image, Modifier.fillMaxWidth().height(150.dp))
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // Algunas respuestas omiten la categoría; en ese caso no dejamos una etiqueta vacía.
            if (!category.isNullOrBlank()) {
                Text(category, style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary)
            }
            Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Ver receta", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// El indicador siempre lleva una explicación para no depender solo de la animación.
// El mensaje cambia según la operación: buscar recetas, leer favoritos o cargar un detalle.
@Composable
fun LoadingContent(message: String) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CircularProgressIndicator()
        Text(message)
    }
}
