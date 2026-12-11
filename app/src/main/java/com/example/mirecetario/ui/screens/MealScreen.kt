package com.example.mirecetario.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.mirecetario.data.local.toPlannedMeal
import com.example.mirecetario.ui.components.LoadingContent
import com.example.mirecetario.ui.components.MessageCard
import com.example.mirecetario.util.shareRecipe
import com.example.mirecetario.util.todayDate
import com.example.mirecetario.viewmodel.DetalleEstado
import com.example.mirecetario.viewmodel.MealViewModel

// El controlador navega y NavHost registra los destinos.
// Recorrido principal: inicio -> explorar o favoritos -> detalle -> planificar.
// La planificación también permite abrir un formulario para editar un plan existente.
// @OptIn permite usar TopAppBar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealScreen(
    vm: MealViewModel = viewModel(),
    // rememberNavController conserva el controlador entre las actualizaciones de Compose.
    navegador: NavHostController = rememberNavController()
) {
    // Observamos la entrada actual para actualizar el título al cambiar de destino.
    // ?. accede solo si la entrada existe; ?: usa "inicio" cuando todavía no hay una ruta.
        val entrada by navegador.currentBackStackEntryAsState()
    val ruta = entrada?.destination?.route ?: "inicio"
    // Compartir necesita el contexto de Android para abrir el selector de aplicaciones.
    val context = LocalContext.current
    // remember evita crear un estado nuevo del Snackbar cada vez que se redibuja el contenedor.
    val snackbar = remember { SnackbarHostState() }

    // El efecto se ejecuta al cambiar el aviso, no por cada actualización visual.
    // let entra al bloque solo si hay mensaje; it representa ese mensaje.
    LaunchedEffect(vm.notice) {
        vm.notice?.let {
            snackbar.showSnackbar(it)
            // showSnackbar espera a que termine de mostrarse; después consumimos el aviso.
            vm.clearNotice()
        }
    }

    // Scaffold organiza la barra superior, los avisos y el espacio disponible para el contenido.
    Scaffold(
        topBar = {
            TopAppBar(
                // Comparamos con el patrón registrado, como detalle/{id}, no con detalle/52772.
                title = { Text(when (ruta) {
                    "explorar" -> "Explorar recetas"
                    "favoritos" -> "Favoritos"
                    "planificacion" -> "Planificación"
                    "detalle/{id}" -> "Detalle de receta"
                    "planificar/{id}" -> "Planificar receta"
                    "editar/{planId}" -> "Editar planificación"
                    else -> "Mi Recetario"
                }) },
                navigationIcon = {
                    // Retirar el destino conserva la pantalla anterior, igual que Atrás.
                    // En inicio no mostramos Volver porque es el primer destino.
                    if (ruta != "inicio") TextButton(onClick = { navegador.popBackStack() }) {
                        Text("Volver")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        // NavHost muestra un destino a la vez y Navigation Compose administra la pila de regreso.
        // Aplicamos los márgenes de Scaffold y el del teclado para que no tapen el contenido.
        NavHost(
            navController = navegador,
            startDestination = "inicio",
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()
        ) {
            // Inicio entrega acciones a los botones. Las funciones se ejecutan al pulsarlos,
            // no al dibujar la pantalla. navigate añade el destino a la pila.
            composable("inicio") {
                HomeScreen(
                    onExplore = { navegador.navigate("explorar") },
                    onFavorites = { navegador.navigate("favoritos") },
                    onPlanning = { navegador.navigate("planificacion") }
                )
            }
            // La lista comunica el id elegido. Uri.encode lo prepara para usarlo en la URL
            // de navegación; no mandamos la receta completa ni su posición en la lista.
            composable("explorar") {
                ExploreScreen(vm) { id -> navegador.navigate("detalle/" + Uri.encode(id)) }
            }
            // Los favoritos usan la misma ruta de detalle que los resultados remotos.
            // El repositorio encontrará su contenido en Room para poder abrirlos sin conexión.
            composable("favoritos") {
                FavoriteMealsScreen(vm.favoriteMeals, vm.isFavoritesLoading, vm.favoritesError) { id ->
                    navegador.navigate("detalle/" + Uri.encode(id))
                }
            }
            // Para editar enviamos el id del plan local. Para eliminar llamamos al ViewModel;
            // vm::removePlan es una referencia a esa función, que la pantalla ejecutará después.
            composable("planificacion") {
                PlanningScreen(vm.plannedMeals, vm.isPlansLoading, vm.plansError,
                    onEdit = { plan -> navegador.navigate("editar/${plan.id}") }, onDelete = vm::removePlan)
            }
            // {id} es un argumento variable. Lo declaramos String porque así llega de la API.
            // Por ejemplo, detalle/52772 abre este destino y permite leer "52772" en arguments.
            composable("detalle/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                // orEmpty evita un valor nulo; el ViewModel ya contempla un id vacío.
                val id = entry.arguments?.getString("id").orEmpty()
                MealDetailScreen(id, vm,
                    onPlanClick = { navegador.navigate("planificar/" + Uri.encode(id)) },
                    onShareClick = { recipe ->
                        // La utilidad abre el selector; si Android no puede hacerlo mostramos un aviso.
                        if (!shareRecipe(context, recipe)) vm.showNotice("No hay una app disponible para compartir.")
                    })
            }
            // Crear un plan necesita el id de la receta. El formulario reúne fecha y comida.
            composable("planificar/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                PlanDestination(vm, recipeId = entry.arguments?.getString("id").orEmpty()) {
                    // Si la persona ya salió durante el guardado, no retiramos otra pantalla.
                    if (navegador.currentBackStackEntry == entry) navegador.popBackStack()
                }
            }
            // El id del plan es Long porque Room lo genera como número entero.
            // Al guardar correctamente retiramos el formulario y reaparece la planificación.
            composable("editar/{planId}", arguments = listOf(navArgument("planId") { type = NavType.LongType })) { entry ->
                PlanDestination(vm, planId = entry.arguments?.getLong("planId")) {
                    if (navegador.currentBackStackEntry == entry) navegador.popBackStack()
                }
            }
        }
    }
}

// Crear y editar usan el mismo formulario. Al editar buscamos el id local del plan.
// recipeId se usa al crear; planId se usa al editar. onSaved comunica que ya se puede volver.
@Composable
private fun PlanDestination(
    vm: MealViewModel, recipeId: String? = null, planId: Long? = null, onSaved: () -> Unit
) {
    // La presencia de planId indica que estamos modificando un registro existente.
    val editing = planId != null
    val detail = vm.detalle
    // as? intenta leer el estado como Exito. Si es otro estado, devuelve null sin fallar.
    val recipe = (detail as? DetalleEstado.Exito)?.receta
    // El efecto prepara un formulario nuevo al cambiar alguno de los identificadores.
    LaunchedEffect(recipeId, planId) {
        vm.clearPlanningError()
        // Normalmente el detalle ya está cargado. Tras recrear la app lo recuperamos por id.
        if (!editing && recipe?.id != recipeId) vm.loadDetail(recipeId.orEmpty())
    }
    // find busca por id y devuelve null si el plan ya no existe.
    // Al crear, takeIf exige que la receta cargada sea la que llegó en la ruta. Después
    // proponemos hoy y Desayuno como valores iniciales, que la persona puede cambiar.
    val plan = if (editing) vm.plannedMeals.find { it.id == planId }
    else recipe?.takeIf { it.id == recipeId }?.toPlannedMeal(todayDate(), "Desayuno")

    // No dibujamos el formulario hasta tener los datos. Carga, fallo y ausencia de un
    // registro tienen mensajes diferentes y siempre se puede volver con la barra superior.
    when {
        editing && vm.isPlansLoading -> LoadingContent("Leyendo planificación…")
        editing && vm.plansError != null -> MessageCard("No se pudo leer la planificación", vm.plansError.orEmpty())
        plan != null -> PlanMealScreen(
            mealName = plan.name, initialDate = plan.date, initialMealTime = plan.mealTime,
            isEditing = editing, isSaving = vm.isPlanSaving, error = vm.planningError,
            onFieldChange = vm::clearPlanningError,
            // Conservamos la identidad y los datos de la receta; solo cambiamos la asignación.
            onSave = { date, time -> vm.savePlan(plan.copy(date = date, mealTime = time), onSaved) }
        )
        !editing && detail == DetalleEstado.Error -> MessageCard(
            "No se pudo cargar la receta", "Revisa tu conexión.", "Reintentar",
            { vm.loadDetail(recipeId.orEmpty()) })
        editing || detail == DetalleEstado.NoEncontrado -> MessageCard(
            "Registro no disponible", "No encontramos este registro. Pulsa Volver para regresar.")
        else -> LoadingContent("Cargando receta…")
    }
}
