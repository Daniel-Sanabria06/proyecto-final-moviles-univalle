package com.example.mirecetario.viewmodel

import android.app.Application
import android.database.sqlite.SQLiteException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mirecetario.data.local.FavoriteMeal
import com.example.mirecetario.data.local.PlannedMeal
import com.example.mirecetario.data.model.Meal
import com.example.mirecetario.data.model.MealCategory
import com.example.mirecetario.data.repository.MealRepository
import com.example.mirecetario.util.planValidationError
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException

// Como en la clase 7, una consulta solo puede estar cargando, tener éxito o fallar.
// Una lista vacía es una respuesta exitosa sin coincidencias.
// sealed interface limita las variantes posibles para que la pantalla pueda atenderlas
// con when. object representa un estado sin datos; Exito lleva la lista recibida.
sealed interface ListaEstado {
    object Cargando : ListaEstado
    data class Exito(val recetas: List<Meal>) : ListaEstado
    object Error : ListaEstado
}

// El detalle maneja una sola receta. NoEncontrado significa que no existe el resultado;
// Error significa que no pudimos consultarlo. Son situaciones diferentes para el usuario.
sealed interface DetalleEstado {
    object Cargando : DetalleEstado
    data class Exito(val receta: FavoriteMeal) : DetalleEstado
    object NoEncontrado : DetalleEstado
    object Error : DetalleEstado
}

// Organiza datos y acciones. La navegación se define en MealScreen, no aquí.
// AndroidViewModel nos da el contexto de la aplicación para crear el repositorio con Room.
// Su instancia se conserva durante una rotación; los datos permanentes se guardan en Room.
class MealViewModel(application: Application) : AndroidViewModel(application) {
    // Todas las lecturas y escrituras pasan por este único punto de acceso a datos.
    private val repository = MealRepository(application)
    // Job recuerda una consulta en curso para cancelarla al iniciar otra más reciente.
    // Las consultas de lista y detalle se controlan por separado.
    private var searchJob: Job? = null
    private var detailJob: Job? = null
    // Conservamos la última búsqueda ejecutada, aunque la persona cambie después el campo.
    // De ese modo Reintentar repite la consulta que falló y no un texto todavía sin enviar.
    private var lastQuery = "chicken"

    // mutableStateOf hace observable el valor: Compose actualiza la parte de la interfaz
    // que lo lee cuando cambia. "by" permite usar la propiedad sin escribir .value.
    // private set deja leer el estado a las pantallas, pero solo este ViewModel lo modifica.
    var searchQuery by mutableStateOf("chicken")
        private set
    // Estos dos estados representan consultas distintas: resultados y receta seleccionada.
    var lista by mutableStateOf<ListaEstado>(ListaEstado.Cargando)
        private set
    var detalle by mutableStateOf<DetalleEstado>(DetalleEstado.Cargando)
        private set
    // El filtro conserva las categorías y su selección. null significa buscar por nombre.
    var categories by mutableStateOf<List<MealCategory>>(emptyList())
        private set
    var selectedCategory by mutableStateOf<String?>(null)
        private set
    // La carga de categorías tiene su propio aviso para no bloquear el buscador si falla.
    var categoryError by mutableStateOf<String?>(null)
        private set
    var isCategoriesLoading by mutableStateOf(false)
        private set

    // Room mantiene las colecciones personales al cerrar y volver a abrir la app.
    // Estas listas son una copia en memoria para dibujar la interfaz, no el almacenamiento.
    var favoriteMeals by mutableStateOf<List<FavoriteMeal>>(emptyList())
        private set
    var plannedMeals by mutableStateOf<List<PlannedMeal>>(emptyList())
        private set
    // Empiezan en true porque una lista todavía sin leer no significa que esté vacía.
    var isFavoritesLoading by mutableStateOf(true)
        private set
    var isPlansLoading by mutableStateOf(true)
        private set
    // null indica que no hay un error local que mostrar.
    var favoritesError by mutableStateOf<String?>(null)
        private set
    var plansError by mutableStateOf<String?>(null)
        private set
    // Estas banderas desactivan los botones mientras se escribe y evitan envíos repetidos.
    var isFavoriteSaving by mutableStateOf(false)
        private set
    var isPlanSaving by mutableStateOf(false)
        private set
    // El error del formulario permanece visible para poder corregir los datos.
    var planningError by mutableStateOf<String?>(null)
        private set
    // Un aviso es temporal: MealScreen lo presenta en el Snackbar y después lo limpia.
    var notice by mutableStateOf<String?>(null)
        private set

    // init se ejecuta al crear el ViewModel, no cada vez que Compose redibuja una pantalla.
    init {
        // Preparamos una búsqueda inicial y las opciones disponibles del filtro.
        searchMeals(searchQuery)
        loadCategories()
        // collect recibe la lista inicial y las actualizaciones tras guardar o eliminar.
        // launch inicia una corrutina. viewModelScope cancela su trabajo cuando se
        // destruye definitivamente el ViewModel, para no dejar observadores activos.
        viewModelScope.launch {
            try {
                repository.getFavoriteMeals().collect {
                    // it es la lista que Room acaba de emitir. Al asignarla al estado,
                    // la pantalla de favoritos se actualiza sin pulsar un botón de recarga.
                    favoriteMeals = it
                    isFavoritesLoading = false
                }
            } catch (e: SQLiteException) {
                // Si falla la lectura local, dejamos de mostrar carga y explicamos el fallo.
                isFavoritesLoading = false
                favoritesError = "No se pudieron leer los favoritos. Vuelve a abrir la app."
            }
        }
        // Observamos los planes en otra corrutina: ambas colecciones pueden cambiar
        // de forma independiente y ninguna debe esperar a que termine la otra.
        viewModelScope.launch {
            try {
                repository.getPlannedMeals().collect {
                    plannedMeals = it
                    isPlansLoading = false
                }
            } catch (e: SQLiteException) {
                isPlansLoading = false
                plansError = "No se pudo leer la planificación. Vuelve a abrir la app."
            }
        }
    }

    // Un fallo de categorías no impide buscar por nombre.
    fun loadCategories() {
        // Ignoramos una segunda solicitud mientras la primera sigue en curso.
        if (isCategoriesLoading) return
        // Limpiamos el fallo anterior antes de mostrar el intento actual.
        isCategoriesLoading = true
        categoryError = null
        viewModelScope.launch {
            try {
                categories = repository.getCategories()
            } catch (e: IOException) {
                // No se pudo completar la comunicación, por ejemplo por falta de conexión.
                categoryError = "Revisa tu conexión e intenta de nuevo."
            } catch (e: HttpException) {
                // El servidor respondió con un código HTTP de error.
                categoryError = "El servicio no pudo entregar las categorías."
            } catch (e: JsonParseException) {
                // Llegó una respuesta, pero Gson no pudo interpretarla con nuestros modelos.
                categoryError = "El servicio entregó categorías con un formato inesperado."
            } finally {
                // finally se ejecuta al terminar el intento, también cuando hubo un error.
                isCategoriesLoading = false
            }
        }
    }

    // Escribir cambia el campo, pero la consulta se hace al pulsar Buscar recetas.
    fun changeSearchQuery(value: String) { searchQuery = value }

    // Iniciamos una búsqueda por nombre y dejamos de aplicar el filtro por categoría.
    fun searchMeals(query: String) {
        // isBlank detecta un campo vacío o compuesto solo por espacios.
        if (query.isBlank()) return
        lastQuery = query.trim()
        selectedCategory = null
        retrySearch()
    }

    // Al tocar una categoría usamos el mismo proceso de carga con un criterio diferente.
    fun filterByCategory(category: String) {
        selectedCategory = category
        retrySearch()
    }

    // Cancelamos la consulta anterior, como en clase, para conservar la última elección.
    fun retrySearch() {
        // ?. llama a cancel solo si existe un trabajo anterior. La cancelación no se
        // captura como error de red: los catch de abajo atienden fallos concretos.
        searchJob?.cancel()
        // La pantalla mostrará el indicador mientras esperamos la nueva respuesta.
        lista = ListaEstado.Cargando
        // Tomamos la categoría de este intento antes de iniciar la corrutina.
        val category = selectedCategory
        searchJob = viewModelScope.launch {
            try {
                // Sin categoría consultamos el nombre; con categoría usamos el filtro remoto.
                val recipes = if (category == null) repository.searchMeals(lastQuery)
                else repository.getMealsByCategory(category)
                // También publicamos Exito si la lista está vacía; la pantalla lo explica.
                lista = ListaEstado.Exito(recipes)
            } catch (e: IOException) {
                lista = ListaEstado.Error
            } catch (e: HttpException) {
                lista = ListaEstado.Error
            } catch (e: JsonParseException) {
                lista = ListaEstado.Error
            }
        }
    }

    // La pantalla recibe un id desde la ruta y pide únicamente ese detalle.
    fun loadDetail(id: String) {
        // Cambiar de receta cancela la consulta anterior y retira su contenido de la pantalla.
        detailJob?.cancel()
        detalle = DetalleEstado.Cargando
        // Sin identificador no hay una receta que consultar; ofrecemos volver a la lista.
        if (id.isBlank()) {
            detalle = DetalleEstado.NoEncontrado
            return
        }
        detailJob = viewModelScope.launch {
            try {
                // El repositorio decide si puede leer de Room o si necesita consultar la API.
                val recipe = repository.getRecipe(id)
                detalle = if (recipe == null) DetalleEstado.NoEncontrado else DetalleEstado.Exito(recipe)
            } catch (e: IOException) {
                detalle = DetalleEstado.Error
            } catch (e: HttpException) {
                detalle = DetalleEstado.Error
            } catch (e: JsonParseException) {
                // TheMealDB puede responder con texto en meals ante un id inválido.
                detalle = DetalleEstado.Error
            } catch (e: SQLiteException) {
                // El detalle también puede fallar al intentar leer un favorito de Room.
                detalle = DetalleEstado.Error
            }
        }
    }

    // any responde si alguna receta guardada tiene este id. Se usa para el texto del botón.
    fun isFavorite(id: String) = favoriteMeals.any { it.id == id }

    // La decisión del usuario se guarda en Room y collect actualiza la lista.
    fun toggleFavorite(meal: FavoriteMeal) {
        // Esperamos a que la colección se pueda leer y a que termine un guardado anterior.
        if (isFavoriteSaving || isFavoritesLoading || favoritesError != null) return
        isFavoriteSaving = true
        viewModelScope.launch {
            try {
                // Consultamos Room para tomar la decisión con el dato que realmente está guardado.
                if (repository.isFavorite(meal.id)) repository.removeFavorite(meal.id)
                else repository.saveFavorite(meal)
                showNotice("Favoritos actualizados.")
            } catch (e: SQLiteException) {
                showNotice("No se pudo cambiar el favorito. Intenta de nuevo.")
            } finally {
                // Tanto si se guardó como si falló, permitimos que la persona vuelva a intentarlo.
                isFavoriteSaving = false
            }
        }
    }

    // Al cambiar un campo o abrir otro formulario quitamos el mensaje de un intento anterior.
    fun clearPlanningError() { planningError = null }

    // Validamos antes de escribir. Room rechaza receta + fecha + comida repetidas.
    // onSaved avisa a la pantalla para que ella decida cómo regresar.
    fun savePlan(plan: PlannedMeal, onSaved: () -> Unit) {
        // El bloqueo empieza antes de lanzar la corrutina, para evitar dos pulsaciones seguidas.
        if (isPlanSaving) return
        // copy crea otro plan con la fecha limpia; no modifica el objeto que muestra la lista.
        val cleanPlan = plan.copy(date = plan.date.trim())
        // Primero validamos fecha y momento. Si hay un mensaje, salimos sin escribir en Room.
        planningError = planValidationError(cleanPlan.date, cleanPlan.mealTime)
        if (planningError != null) return
        isPlanSaving = true
        viewModelScope.launch {
            try {
                // El repositorio elige insertar o actualizar según el id local del plan.
                if (repository.savePlan(cleanPlan)) {
                    showNotice("Planificación guardada.")
                    // Esta función se recibió desde la navegación. Solo se ejecuta al guardar
                    // correctamente; ante un duplicado seguimos en el formulario para corregirlo.
                    onSaved()
                } else planningError = "Esta receta ya está planificada para esa fecha y momento."
            } catch (e: SQLiteException) {
                planningError = "No se pudo guardar la planificación. Intenta de nuevo."
            } finally {
                // Dejamos de indicar guardado incluso si la escritura falló.
                isPlanSaving = false
            }
        }
    }

    // Eliminamos únicamente la asignación elegida. Room emitirá la nueva lista de planes.
    fun removePlan(plan: PlannedMeal) {
        viewModelScope.launch {
            try {
                repository.removePlan(plan.id)
                showNotice("Planificación eliminada.")
            } catch (e: SQLiteException) {
                showNotice("No se pudo eliminar la planificación.")
            }
        }
    }

    // El contenedor muestra y luego limpia este aviso breve.
    // Separar el mensaje de su presentación permite usar el mismo Snackbar desde varias acciones.
    fun showNotice(message: String) { notice = message }
    fun clearNotice() { notice = null }
}
