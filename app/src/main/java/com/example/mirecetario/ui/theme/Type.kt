package com.example.mirecetario.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Texto de lectura cómodo; los títulos y botones usan los tamaños de Material 3.
// Solo personalizamos bodyLarge. Los demás estilos conservan los valores de Material.
val Typography = Typography(
    bodyLarge = TextStyle(
        // Usamos la fuente del sistema, sin descargar ni incluir una familia adicional.
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        // sp tiene en cuenta la preferencia de tamaño de letra del dispositivo.
        // lineHeight separa las líneas y letterSpacing ajusta la distancia entre letras.
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)
