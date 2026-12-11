# Mi Recetario

Proyecto individual Daniel Sanabria, 2459442-2724, Aplicaciones Móviles,
Universidad del Valle, 2026-2.

Permite buscar recetas de TheMealDB, guardar favoritas, planificar comidas y compartir
su preparación. Ayuda a personas que quieren reunir sus recetas y organizar qué cocinar.

### Recorrido y rutas

```text
inicio → explorar → detalle/{id} → planificar/{id}
       → favoritos → detalle/{id}
       → planificacion → editar/{planId}
```

Volver y Atrás retiran la pantalla actual mediante la pila de Navigation Compose.
El guardado regresa al detalle o a planificación, según el origen. Navigation conserva
las rutas y argumentos al recrear la actividad; el formulario usa `rememberSaveable`.

Se usa un inicio con tres botones, listas sencillas y planificación agrupada por fecha.
Para planificar una semana se asignan las fechas correspondientes a sus días.


## Datos externos y locales

Documentación: <https://www.themealdb.com/api.php>.
Base: `https://www.themealdb.com/api/json/v1/1/` (clave pública educativa `1`).

| Ruta | Uso |
|---|---|
| `search.php?s=nombre` | Buscar por nombre |
| `lookup.php?i=id` | Consultar preparación e ingredientes |
| `list.php?c=list` | Obtener nombres de categorías |
| `filter.php?c=categoria` | Filtrar recetas |

`meals: null` se interpreta como lista vacía. Las categorías devuelven datos parciales;
el detalle obtiene ingredientes y cantidades. El contenido puede estar en inglés.
Los errores de conexión o HTTP muestran un mensaje con reintento. Una consulta nueva
cancela la anterior para que una respuesta antigua no reemplace la selección actual.

**Room guarda:** favoritos con nombre, imagen, categoría, procedencia, ingredientes e
instrucciones; planes con id de receta, nombre, imagen, fecha y momento de comida.

Los favoritos se pueden leer, planificar y compartir sin consultar la API. También se
pueden consultar, editar y eliminar planes sin conexión. Las imágenes son URLs y
dependen de Internet o de la caché de Coil; ante un fallo se informa que faltan.

## Acciones y reglas

- Agregar o quitar favoritos.
- Crear, modificar o eliminar planificaciones.
- Compartir nombre, ingredientes, preparación y enlace con el selector nativo de Android.

No se permite repetir **la misma receta + fecha + momento de comida**. El índice único
de Room impide el duplicado al crear y editar; se explica el rechazo sin modificar el
registro original. La fecha debe existir y tener formato `AAAA-MM-DD`. Solo se aceptan
Desayuno, Almuerzo y Cena. Durante el guardado se desactiva el envío repetido.
