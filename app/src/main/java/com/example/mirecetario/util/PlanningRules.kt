package com.example.mirecetario.util

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Centraliza las opciones del formulario para no repetir textos ni aceptar otras comidas.
// La misma lista se utiliza para dibujar las opciones y validar lo que se va a guardar.
val mealTimes = listOf("Desayuno", "Almuerzo", "Cena")

// Room guarda fechas ISO porque permiten ordenar los registros como texto.
// Locale.US mantiene el formato técnico estable; la fecha mostrada al usuario se
// transforma después con readableDate. Aquí usamos la fecha actual del dispositivo.
fun todayDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

// Comprueba formato y calendario real: por ejemplo, rechaza el 30 de febrero.
fun isValidDate(date: String): Boolean {
    // Primero exigimos cuatro cifras de año, dos de mes y dos de día, con sus guiones.
    if (!date.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) return false
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    // Sin este ajuste, el conversor podría corregir automáticamente fechas imposibles.
    // Queremos rechazarlas, no convertir el 30 de febrero en un día de marzo.
    formatter.isLenient = false
    // ParsePosition permite comprobar que se leyó todo el texto y no solo una parte.
    val position = ParsePosition(0)
    return formatter.parse(date, position) != null && position.index == date.length
}

// El ViewModel valida también las opciones recibidas, aunque la interfaz solo ofrezca tres.
// Devolvemos un mensaje cuando hay un problema y null cuando se puede continuar.
// La regla de duplicados se verifica aparte, al escribir en Room mediante su índice único.
fun planValidationError(date: String, mealTime: String): String? {
    if (!isValidDate(date)) return "Escribe una fecha válida con el formato AAAA-MM-DD."
    if (mealTime !in mealTimes) return "Selecciona desayuno, almuerzo o cena."
    return null
}

// Convierte la fecha guardada en un encabezado fácil de leer sin cambiar el dato en Room.
fun readableDate(date: String): String {
    // Si el valor no se puede interpretar, devolvemos el original en lugar de fallar.
    if (!isValidDate(date)) return date
    val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date) ?: return date
    // EEEE muestra el día de la semana y MMMM el mes completo, ambos en español.
    return SimpleDateFormat("EEEE d 'de' MMMM, yyyy", Locale.forLanguageTag("es")).format(parsed)
}
