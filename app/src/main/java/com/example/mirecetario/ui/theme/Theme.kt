package com.example.mirecetario.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Material completa los demás colores con pares de texto y fondo apropiados.
// primary destaca acciones; background y surface son fondos. Un color on... se usa
// sobre el fondo con el mismo nombre, por ejemplo onPrimaryContainer sobre primaryContainer.
// Declaramos los esquemas una vez para que todas las pantallas compartan la misma apariencia.
private val LightColors = lightColorScheme(
    primary = KitchenGreen, secondary = KitchenGreen, tertiary = Clay,
    background = WarmCream, surface = WarmCream,
    primaryContainer = Color(0xFFBCECCE),
    onPrimaryContainer = Color(0xFF0D3824),
    secondaryContainer = Color(0xFFDBE9DC),
    onSecondaryContainer = Color(0xFF203528)
)

// En modo oscuro usamos un fondo oscuro y acentos más claros para que sigan siendo visibles.
private val DarkColors = darkColorScheme(
    primary = KitchenGreenLight, secondary = KitchenGreenLight, tertiary = ClayLight,
    background = NightGreen, surface = NightGreen,
    primaryContainer = Color(0xFF1A4D34),
    onPrimaryContainer = Color(0xFFBCECCE),
    secondaryContainer = Color(0xFF344C3C),
    onSecondaryContainer = Color(0xFFD3E8D7)
)

// Respeta el modo claro/oscuro del sistema y conserva la identidad de Mi Recetario.
// content representa la interfaz que colocamos dentro del tema desde MainActivity.
// MaterialTheme permite que los componentes internos lean colores y tipografía sin
// tener que recibirlos como parámetros en cada pantalla.
@Composable
fun MiRecetarioTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    // Elegimos el esquema según el sistema y aplicamos los estilos de texto de Type.kt.
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography, content = content)
}
