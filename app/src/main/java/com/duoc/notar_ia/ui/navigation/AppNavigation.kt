package com.duoc.notar_ia.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.duoc.notar_ia.repository.ChatbotRepository
import com.duoc.notar_ia.repository.NotariaRepository
import com.duoc.notar_ia.repository.TramiteRepository
import com.duoc.notar_ia.repository.UsuarioRepository
import com.duoc.notar_ia.ui.screens.AntecedentesLegalesScreen
import com.duoc.notar_ia.ui.screens.CargarDocumentoScreen
import com.duoc.notar_ia.ui.screens.ChatbotConversacionScreen
import com.duoc.notar_ia.ui.screens.CrearTramiteAsistenteScreen
import com.duoc.notar_ia.ui.screens.DetalleNotariaScreen
import com.duoc.notar_ia.ui.screens.DetalleTramiteScreen
import com.duoc.notar_ia.ui.screens.FaceCaptureScreen
import com.duoc.notar_ia.ui.screens.HomeScreen
import com.duoc.notar_ia.ui.screens.LoginScreen
import com.duoc.notar_ia.ui.screens.MisTramitesScreen
import com.duoc.notar_ia.ui.screens.NotariasDisponiblesScreen
import com.duoc.notar_ia.ui.screens.PagoIdentidadScreen
import com.duoc.notar_ia.ui.screens.PerfilScreen
import com.duoc.notar_ia.ui.screens.RegistroScreen
import com.duoc.notar_ia.ui.screens.TipoFirmaMetodoScreen
import com.duoc.notar_ia.utils.SessionManager
import com.duoc.notar_ia.viewmodel.ChatbotViewModelFactory
import com.duoc.notar_ia.viewmodel.DetalleNotariaViewModelFactory
import com.duoc.notar_ia.viewmodel.DetalleTramiteViewModelFactory
import com.duoc.notar_ia.viewmodel.LoginViewModelFactory
import com.duoc.notar_ia.viewmodel.MisTramitesViewModelFactory
import com.duoc.notar_ia.viewmodel.NotariasViewModelFactory
import com.duoc.notar_ia.viewmodel.PerfilViewModelFactory
import com.duoc.notar_ia.viewmodel.RegistroViewModelFactory

object Routes {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val HOME = "home"
    const val PERFIL = "perfil"
    const val CREAR_TRAMITE = "crear_tramite"
    const val CARGAR_DOCUMENTO = "cargar_documento"
    const val TIPO_FIRMA = "tipo_firma"
    const val ANTECEDENTES_LEGALES = "antecedentes_legales"
    const val PAGO_IDENTIDAD = "pago_identidad"
    const val FACE_CAPTURE = "face_capture"
    const val NOTARIAS_DISPONIBLES = "notarias_disponibles"
    const val DETALLE_NOTARIA = "detalle_notaria/{id}"
    const val MIS_TRAMITES = "mis_tramites"
    const val DETALLE_TRAMITE = "detalle_tramite/{id}"
    const val CHATBOT = "chatbot"

    fun detalleNotaria(id: Int) = "detalle_notaria/$id"
    fun detalleTramite(id: Int) = "detalle_tramite/$id"
}

@Composable
fun AppNavigation(
    usuarioRepository: UsuarioRepository,
    sessionManager: SessionManager,
    notariaRepository: NotariaRepository,
    tramiteRepository: TramiteRepository,
    chatbotRepository: ChatbotRepository
) {
    val navController = rememberNavController()

    // Trámite que se está creando. Se mantiene mientras se recorre el flujo
    // documento → firma → antecedentes → pago.
    var tramiteSeleccionado by rememberSaveable { mutableStateOf("") }
    var firmaSeleccionada by rememberSaveable { mutableStateOf("") }
    var metodoSeleccionado by rememberSaveable { mutableStateOf("") }

    val iniciarTramite: (String) -> Unit = { nombre ->
        tramiteSeleccionado = nombre
        firmaSeleccionada = ""
        metodoSeleccionado = ""
        navController.navigate(Routes.CARGAR_DOCUMENTO)
    }

    val startDestination = if (sessionManager.isLoggedIn()) Routes.HOME else Routes.LOGIN

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = viewModel(
                    factory = LoginViewModelFactory(usuarioRepository, sessionManager)
                ),
                onNavigateToRegistro = { navController.navigate(Routes.REGISTRO) },
                onLoginExitoso = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REGISTRO) {
            RegistroScreen(
                viewModel = viewModel(factory = RegistroViewModelFactory(usuarioRepository)),
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onTramiteClick = iniciarTramite,
                onVerNotarias = { navController.navigate(Routes.NOTARIAS_DISPONIBLES) },
                onVerMisTramites = { navController.navigate(Routes.MIS_TRAMITES) },
                onNavegar = { destino ->
                    when (destino) {
                        "Inicio" -> navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }

                        "Trámite" -> navController.navigate(Routes.CREAR_TRAMITE)
                        "Firmas" -> {
                            tramiteSeleccionado = ""
                            firmaSeleccionada = ""
                            metodoSeleccionado = ""
                            navController.navigate(Routes.TIPO_FIRMA)
                        }
                        "Agente virtual" -> navController.navigate(Routes.CHATBOT)
                        "Perfil" -> navController.navigate(Routes.PERFIL)
                    }
                }
            )
        }

        composable(Routes.PERFIL) {
            PerfilScreen(
                viewModel = viewModel(
                    factory = PerfilViewModelFactory(usuarioRepository, sessionManager)
                ),
                onEditarPerfil = { /* Endpoint de actualización no disponible todavía */ },
                onCerrarSesion = {
                    sessionManager.clearSession()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.CREAR_TRAMITE) {
            CrearTramiteAsistenteScreen(
                onContinuar = iniciarTramite,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.CARGAR_DOCUMENTO) {
            CargarDocumentoScreen(
                tramite = tramiteSeleccionado,
                onContinuar = { navController.navigate(Routes.TIPO_FIRMA) }
            )
        }

        composable(Routes.TIPO_FIRMA) {
            TipoFirmaMetodoScreen(
                tramite = tramiteSeleccionado,
                onContinuar = { firma, metodo ->
                    firmaSeleccionada = firma
                    metodoSeleccionado = metodo
                    navController.navigate(Routes.ANTECEDENTES_LEGALES)
                }
            )
        }

        composable(Routes.ANTECEDENTES_LEGALES) {
            AntecedentesLegalesScreen(
                onContinuarPago = { navController.navigate(Routes.PAGO_IDENTIDAD) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.PAGO_IDENTIDAD) { backStackEntry ->
            val identidadVerificada by backStackEntry
                .savedStateHandle
                .getStateFlow("identidadVerificada", false)
                .collectAsState()

            PagoIdentidadScreen(
                tramite = tramiteSeleccionado.ifBlank { "No especificado" },
                firma = firmaSeleccionada.ifBlank { "Por confirmar" },
                metodo = metodoSeleccionado.ifBlank { "Por confirmar" },
                identidadVerificada = identidadVerificada,
                onVerificarIdentidad = { navController.navigate(Routes.FACE_CAPTURE) },
                onPagar = {
                    navController.navigate(Routes.MIS_TRAMITES) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                }
            )
        }

        composable(Routes.FACE_CAPTURE) {
            FaceCaptureScreen(
                onRostroDetectado = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("identidadVerificada", true)
                    navController.popBackStack()
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.NOTARIAS_DISPONIBLES) {
            NotariasDisponiblesScreen(
                viewModel = viewModel(
                    factory = NotariasViewModelFactory(notariaRepository)
                ),
                onSeleccionar = { id ->
                    navController.navigate(Routes.detalleNotaria(id))
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DETALLE_NOTARIA,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            DetalleNotariaScreen(
                viewModel = viewModel(
                    factory = DetalleNotariaViewModelFactory(notariaRepository, id)
                ),
                onSeleccionar = { navController.popBackStack() },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.MIS_TRAMITES) {
            MisTramitesScreen(
                viewModel = viewModel(
                    factory = MisTramitesViewModelFactory(tramiteRepository)
                ),
                onAbrir = { id -> navController.navigate(Routes.detalleTramite(id)) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DETALLE_TRAMITE,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            DetalleTramiteScreen(
                viewModel = viewModel(
                    factory = DetalleTramiteViewModelFactory(tramiteRepository, id)
                ),
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.CHATBOT) {
            ChatbotConversacionScreen(
                viewModel = viewModel(
                    factory = ChatbotViewModelFactory(chatbotRepository)
                ),
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
