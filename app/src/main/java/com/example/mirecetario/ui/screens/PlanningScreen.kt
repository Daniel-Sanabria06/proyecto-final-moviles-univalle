package com.example.mirecetario.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mirecetario.data.local.PlannedMeal
import com.example.mirecetario.ui.components.*
import com.example.mirecetario.util.readableDate

// Room ya entrega los planes ordenados. Aquí solo los agrupamos por día.
// onEdit y onDelete son acciones recibidas: esta pantalla muestra la lista y comunica
// qué asignación se eligió, mientras el contenedor navega y el ViewModel escribe en Room.
@Composable
fun PlanningScreen(
    plans: List<PlannedMeal>, isLoading: Boolean, error: String?,
    onEdit: (PlannedMeal) -> Unit, onDelete: (PlannedMeal) -> Unit
) {
    // La lista puede contener planes de varias fechas; LazyColumn permite recorrerlos.
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ScreenIntro("Tu planificación", "Organiza tus comidas por fecha. Tus decisiones se guardan en este dispositivo.")
        }
        // Leer, no tener registros y fallar son situaciones distintas y tienen su propio texto.
        when {
            isLoading -> item { LoadingContent("Leyendo tu planificación…") }
            error != null -> item { MessageCard("No se pudo leer la planificación", error) }
            plans.isEmpty() -> item {
                MessageCard("Sin comidas planificadas", "Abre una receta y pulsa Planificar receta para empezar.")
            }
            // groupBy reúne los planes que comparten fecha. forEach recibe esa fecha
            // y la lista de comidas del día. La agrupación es visual: no cambia lo guardado.
            else -> plans.groupBy { it.date }.forEach { (date, dayPlans) ->
                // El prefijo day- diferencia la clave del encabezado de los ids de los planes.
                item(key = "day-$date") {
                    // Convertimos la fecha técnica a un día y mes legibles en español.
                    // heading marca cada día como encabezado para los lectores de pantalla.
                    Text(readableDate(date), style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
                }
                // Usamos el id del plan porque una misma receta puede aparecer en varios días.
                items(dayPlans, key = { it.id }) { plan ->
                    Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // El momento se escribe como texto; no se identifica solo por color.
                            Text(plan.mealTime, style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary)
                            Text(plan.name, style = MaterialTheme.typography.titleLarge)
                            // Editar abre el formulario con sus valores. Eliminar borra solo
                            // esta asignación y Room avisa del cambio a la lista observada.
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onEdit(plan) }) { Text("Editar") }
                                TextButton(onClick = { onDelete(plan) }) { Text("Eliminar") }
                            }
                        }
                    }
                }
            }
        }
    }
}
