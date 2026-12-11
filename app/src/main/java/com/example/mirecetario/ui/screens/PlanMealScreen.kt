package com.example.mirecetario.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.mirecetario.ui.components.ScreenIntro
import com.example.mirecetario.util.isValidDate
import com.example.mirecetario.util.mealTimes
import com.example.mirecetario.util.readableDate

// Un formulario para crear y editar. rememberSaveable conserva los campos al rotar.
// Los valores initial se usan al abrirlo. onFieldChange limpia avisos anteriores y
// onSave entrega la fecha y la comida al ViewModel, donde se valida y se escribe en Room.
@Composable
fun PlanMealScreen(
    mealName: String, initialDate: String, initialMealTime: String, isEditing: Boolean,
    isSaving: Boolean, error: String?, onFieldChange: () -> Unit, onSave: (String, String) -> Unit
) {
    // El formulario mantiene sus campos mientras se editan, sin guardar cada pulsación
    // en la base de datos. rememberSaveable permite recuperar estos valores al recrear
    // la pantalla; no sustituye a Room para conservar las decisiones de forma permanente.
    var date by rememberSaveable { mutableStateOf(initialDate) }
    var mealTime by rememberSaveable { mutableStateOf(initialMealTime) }

    // El desplazamiento permite llegar a Guardar con teclado abierto o letras grandes.
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Mostramos el nombre de la receta para saber a qué preparación se asignará la fecha.
        ScreenIntro(if (isEditing) "Ajusta tu planificación" else "Un lugar en tu agenda", mealName)
        // onValueChange conserva lo escrito y retira el error del intento anterior.
        // Mientras se guarda no se permite cambiar los datos enviados.
        OutlinedTextField(
            value = date, onValueChange = { date = it; onFieldChange() }, enabled = !isSaving,
            modifier = Modifier.fillMaxWidth(), label = { Text("Fecha (AAAA-MM-DD)") },
            // La comprobación visual ayuda mientras se escribe; el ViewModel vuelve a
            // validar antes de guardar. No confiamos únicamente en el campo de la interfaz.
            singleLine = true, isError = date.isNotBlank() && !isValidDate(date),
            supportingText = { Text(if (isValidDate(date)) readableDate(date) else "Ejemplo: 2026-12-01") }
        )
        Text("Momento de comida", style = MaterialTheme.typography.titleMedium)
        // Toda la fila es seleccionable y anuncia su etiqueta, rol y estado.
        // selectableGroup comunica que las tres opciones forman un único grupo de elección.
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            mealTimes.forEach { option ->
                // El fondo destaca la selección, y el botón de radio la expresa también
                // con una marca. Así la información no depende exclusivamente del color.
                Surface(color = if (mealTime == option) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerLow, shape = MaterialTheme.shapes.large) {
                    Row(Modifier.fillMaxWidth().selectable(selected = mealTime == option, enabled = !isSaving,
                        role = Role.RadioButton, onClick = { mealTime = option; onFieldChange() }).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        // El clic lo atiende la fila completa. Por eso RadioButton no
                        // necesita otro onClick y la zona para tocar resulta más cómoda.
                        RadioButton(selected = mealTime == option, onClick = null, enabled = !isSaving)
                        Spacer(Modifier.width(12.dp))
                        Text(option)
                    }
                }
            }
        }
        // El aviso permanece cerca del botón para corregirlo. liveRegion permite que
        // TalkBack anuncie el mensaje cuando aparece sin interrumpir bruscamente la lectura.
        if (error != null) Text("No se guardó: $error", color = MaterialTheme.colorScheme.error,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        // Entregamos ambos valores juntos. El botón se desactiva durante la operación
        // y cambia su texto para que se entienda qué está ocurriendo.
        Button(onClick = { onSave(date, mealTime) }, enabled = !isSaving, modifier = Modifier.fillMaxWidth()) {
            Text(if (isSaving) "Guardando…" else if (isEditing) "Actualizar planificación" else "Guardar planificación")
        }
        // Explicamos la regla antes del intento, además de informar si Room detecta un duplicado.
        Text("La misma receta no se puede repetir en la misma fecha y momento. Puedes elegir cualquier fecha válida.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
