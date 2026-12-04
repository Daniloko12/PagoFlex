package com.example.pagoflex.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pagoflex.R
import com.example.pagoflex.contacto.Correo
import com.example.pagoflex.data.EstadoCarga
import com.example.pagoflex.model.Accion
import com.example.pagoflex.model.CLAVE_DE_PRUEBA
import com.example.pagoflex.model.CorreoArmado
import com.example.pagoflex.model.EstadoRecomendacion
import com.example.pagoflex.model.Rol
import com.example.pagoflex.model.compromisoPorId
import com.example.pagoflex.model.correoParaCliente
import com.example.pagoflex.model.correoParaEmpresa
import com.example.pagoflex.model.correoParaSoporte
import com.example.pagoflex.model.empresaPorId
import com.example.pagoflex.model.formatoFecha
import com.example.pagoflex.model.nombreCompleto
import com.example.pagoflex.model.pagoPorComprobante
import com.example.pagoflex.model.primerNombre
import com.example.pagoflex.model.puede
import com.example.pagoflex.model.puedeVerCompromiso
import com.example.pagoflex.model.puedeVerCompromisosDeEmpresas
import com.example.pagoflex.model.recomendacionPorId
import com.example.pagoflex.model.recomendacionesDe
import com.example.pagoflex.model.reporteActivoDe
import com.example.pagoflex.model.reportePorId
import com.example.pagoflex.model.textoTarjeta
import com.example.pagoflex.model.usuarioDeReporte
import com.example.pagoflex.model.usuarioPorId
import com.example.pagoflex.model.vistaPara
import com.example.pagoflex.notificaciones.ProgramadorRecordatorios
import com.example.pagoflex.ui.screens.AgregarTarjetaScreen
import com.example.pagoflex.ui.screens.AjustesScreen
import com.example.pagoflex.ui.screens.AvanceScreen
import com.example.pagoflex.ui.screens.AvisosScreen
import com.example.pagoflex.ui.screens.CambiarClaveScreen
import com.example.pagoflex.ui.screens.ClienteFormScreen
import com.example.pagoflex.ui.screens.ClientesScreen
import com.example.pagoflex.ui.screens.CobranzaScreen
import com.example.pagoflex.ui.screens.ComprobanteScreen
import com.example.pagoflex.ui.screens.CompromisosEmpresaScreen
import com.example.pagoflex.ui.screens.ConexionScreen
import com.example.pagoflex.ui.screens.DetalleClienteScreen
import com.example.pagoflex.ui.screens.DetalleCompromisoEmpresaScreen
import com.example.pagoflex.ui.screens.DetalleCompromisoScreen
import com.example.pagoflex.ui.screens.DetalleRecomendacionScreen
import com.example.pagoflex.ui.screens.DetalleReporteScreen
import com.example.pagoflex.ui.screens.EditarCompromisoScreen
import com.example.pagoflex.ui.screens.EditarPerfilScreen
import com.example.pagoflex.ui.screens.HistorialScreen
import com.example.pagoflex.ui.screens.IngresoScreen
import com.example.pagoflex.ui.screens.InicioScreen
import com.example.pagoflex.ui.screens.MenuSesion
import com.example.pagoflex.ui.screens.MovimientosScreen
import com.example.pagoflex.ui.screens.OpcionMenu
import com.example.pagoflex.ui.screens.PagoScreen
import com.example.pagoflex.ui.screens.PanelScreen
import com.example.pagoflex.ui.screens.PerfilScreen
import com.example.pagoflex.ui.screens.RecomendacionesScreen
import com.example.pagoflex.ui.screens.RecomendarScreen
import com.example.pagoflex.ui.screens.RecuperarClaveScreen
import com.example.pagoflex.ui.screens.RegistrarCompromisoScreen
import com.example.pagoflex.ui.screens.RegistroScreen
import com.example.pagoflex.ui.screens.ReporteScreen
import com.example.pagoflex.ui.screens.ReportesScreen
import com.example.pagoflex.ui.screens.TarjetasScreen
import com.example.pagoflex.ui.screens.detalleSesion
import com.example.pagoflex.ui.screens.nombreCorto
import com.example.pagoflex.viewmodel.IndicadoresViewModel
import com.example.pagoflex.viewmodel.PagoFlexViewModel
import kotlinx.coroutines.launch

@Composable
fun AppNavegacion(
    pagoFlexViewModel: PagoFlexViewModel = viewModel(factory = PagoFlexViewModel.Factory)
) {
    val navController = rememberNavController()

    val datos by pagoFlexViewModel.datos.collectAsStateWithLifecycle()
    val usuarioActual by pagoFlexViewModel.usuarioActual.collectAsStateWithLifecycle()
    val sinConexion by pagoFlexViewModel.sinConexion.collectAsStateWithLifecycle()
    val ultimaActualizacion by pagoFlexViewModel.ultimaActualizacion.collectAsStateWithLifecycle()
    val ajustes by pagoFlexViewModel.ajustes.collectAsStateWithLifecycle()
    val modoOscuro = ajustes.usaModoOscuro(isSystemInDarkTheme())
    val busqueda by pagoFlexViewModel.busqueda.collectAsStateWithLifecycle()
    val compromisosEncontrados by pagoFlexViewModel.compromisosEncontrados.collectAsStateWithLifecycle()
    val cargaInicial by pagoFlexViewModel.cargaInicial.collectAsStateWithLifecycle()
    val servidor by pagoFlexViewModel.servidor.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var mensajeIngreso by rememberSaveable { mutableStateOf<String?>(null) }
    val textoSesionCerrada = stringResource(R.string.snackbar_sesion_cerrada)
    val textoDatosRestablecidos = stringResource(R.string.snackbar_datos_restablecidos)
    val textoFotoActualizada = stringResource(R.string.snackbar_foto_actualizada)

    fun avisar(texto: String) {
        scope.launch { snackbarHostState.showSnackbar(texto) }
    }

    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    fun irAlIngreso() {
        navController.navigate(Ruta.Ingreso.ruta) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    fun irAPrincipal(ruta: String) {
        val inicio = usuarioActual?.let { rutaInicialDe(it.rol) } ?: return
        navController.navigate(ruta) {
            popUpTo(inicio.ruta)
            launchSingleTop = true
        }
    }

    fun cerrarSesion() {
        pagoFlexViewModel.cerrarSesion()
        irAlIngreso()
        avisar(textoSesionCerrada)
    }

    fun menuEn(ruta: Ruta) = MenuSesion(
        usuario = usuarioActual,
        detalle = usuarioActual?.let { detalleSesion(it) } ?: "",
        opciones = usuarioActual?.let { opcionesMenu(it.rol) } ?: emptyList(),
        rutaActual = ruta.ruta,
        onIrA = { irAPrincipal(it) },
        onCerrarSesion = { cerrarSesion() },
        modoOscuro = modoOscuro,
        onCambiarModo = pagoFlexViewModel::cambiarModoOscuro
    )

    LaunchedEffect(usuarioActual, rutaActual) {
        val ruta = navController.currentDestination?.route
        if (usuarioActual == null && rutaActual != null &&
            ruta != Ruta.Ingreso.ruta && ruta != Ruta.Registro.ruta && ruta != Ruta.RecuperarClave.ruta
        ) irAlIngreso()
    }

    val context = LocalContext.current

    fun escribirCorreo(correo: CorreoArmado) {
        if (!Correo.escribir(context, correo)) avisar("No encontramos una app de correo. Escribe a ${correo.para}.")
    }

    if (cargaInicial != EstadoCarga.LISTA) {
        ConexionScreen(
            cargando = cargaInicial == EstadoCarga.CARGANDO,
            servidor = servidor,
            onReintentar = pagoFlexViewModel::reintentarConexion,
            onCambiarServidor = pagoFlexViewModel::cambiarServidor
        )
        return
    }

    LaunchedEffect(usuarioActual?.idUsuario, usuarioActual?.avisosActivos) {
        val usuario = usuarioActual
        if (usuario != null && usuario.rol == Rol.USUARIO_FINAL && usuario.avisosActivos != false) {
            ProgramadorRecordatorios.programar(context)
        } else {
            ProgramadorRecordatorios.cancelar(context)
        }
    }

    val pantallaInicial = remember { usuarioActual?.let { rutaInicialDe(it.rol).ruta } ?: Ruta.Ingreso.ruta }

    NavHost(navController = navController, startDestination = pantallaInicial) {
        composable(Ruta.Ingreso.ruta) {
            IngresoScreen(
                datos = datos,
                onIngresar = { credenciales ->
                    val error = pagoFlexViewModel.iniciarSesion(credenciales)
                    val usuario = pagoFlexViewModel.usuarioActual.value
                    if (error == null && usuario != null) {
                        mensajeIngreso = null
                        navController.navigate(rutaInicialDe(usuario.rol).ruta) {
                            popUpTo(Ruta.Ingreso.ruta) { inclusive = true }
                        }
                        avisar("Hola, ${primerNombre(usuario)}. Ingresaste como ${usuario.rol.etiqueta}.")
                    }
                    error
                },
                onRestablecer = {
                    scope.launch { avisar(pagoFlexViewModel.restablecerDatos() ?: textoDatosRestablecidos) }
                },
                onCrearCuenta = {
                    mensajeIngreso = null
                    navController.navigate(Ruta.Registro.ruta)
                },
                onRecuperarClave = { navController.navigate(Ruta.RecuperarClave.ruta) },
                modoOscuro = modoOscuro,
                onCambiarModo = pagoFlexViewModel::cambiarModoOscuro,
                snackbarHostState = snackbarHostState,
                servidor = servidor,
                onCambiarServidor = pagoFlexViewModel::cambiarServidor,
                mensajeExito = mensajeIngreso
            )
        }

        composable(Ruta.Registro.ruta) {
            RegistroScreen(
                datos = datos,
                onCuentaValida = { nueva ->
                    val error = pagoFlexViewModel.crearCuenta(nueva)
                    if (error == null) {
                        mensajeIngreso = "Cuenta creada con éxito. Ingresa con tu correo y contraseña."
                        if (!navController.popBackStack(Ruta.Ingreso.ruta, inclusive = false)) {
                            navController.navigate(Ruta.Ingreso.ruta)
                        }
                    }
                    error
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.RecuperarClave.ruta) {
            RecuperarClaveScreen(
                datos = datos,
                onSolicitarCodigo = pagoFlexViewModel::solicitarCodigo,
                onVerificarCodigo = pagoFlexViewModel::verificarCodigo,
                onClaveValida = { recuperada ->
                    val error = pagoFlexViewModel.recuperarClave(recuperada)
                    if (error == null) {
                        navController.navigateUp()
                        avisar("Contraseña actualizada. Ya puedes ingresar.")
                    }
                    error
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState,
                onPedirAyuda = { correo -> escribirCorreo(correoParaSoporte(null, correo)) }
            )
        }

        composable(Ruta.EditarPerfil.ruta) {
            val usuario = usuarioActual ?: return@composable
            EditarPerfilScreen(
                datos = datos,
                usuario = usuario,
                onDatosValidos = { misDatos ->
                    val error = pagoFlexViewModel.actualizarMisDatos(misDatos)
                    if (error == null) {
                        navController.navigateUp()
                        avisar("Datos actualizados.")
                    }
                    error
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.CambiarClave.ruta) {
            if (usuarioActual == null) return@composable
            CambiarClaveScreen(
                onCambioValido = { cambio ->
                    val error = pagoFlexViewModel.cambiarMiClave(cambio)
                    if (error == null) {
                        navController.navigateUp()
                        avisar("Contraseña actualizada.")
                    }
                    error
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Perfil.ruta) {
            val usuario = usuarioActual ?: return@composable
            PerfilScreen(
                datos = datos,
                usuario = usuario,
                onFotoTomada = { foto ->
                    scope.launch { avisar(pagoFlexViewModel.cambiarAvatarDesdeCamara(foto) ?: textoFotoActualizada) }
                },
                onImagenElegida = { uri ->
                    scope.launch { avisar(pagoFlexViewModel.cambiarAvatarDesdeGaleria(uri) ?: textoFotoActualizada) }
                },
                onEditarDatos = { navController.navigate(Ruta.EditarPerfil.ruta) },
                onCambiarClave = { navController.navigate(Ruta.CambiarClave.ruta) },
                onEscribirSoporte = { escribirCorreo(correoParaSoporte(usuario)) },
                menu = menuEn(Ruta.Perfil),
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Inicio.ruta) {
            val usuario = usuarioActual ?: return@composable
            val indicadoresViewModel: IndicadoresViewModel = viewModel()
            val indicadores by indicadoresViewModel.estado.collectAsStateWithLifecycle()
            InicioScreen(
                datos = datos,
                usuario = usuario,
                sinConexion = sinConexion,
                ultimaActualizacion = ultimaActualizacion,
                onVerCompromiso = { id -> navController.navigate(Ruta.DetalleCompromiso.crear(id)) },
                onVerAvance = { irAPrincipal(Ruta.Avance.ruta) },
                indicadores = indicadores,
                onReintentarIndicadores = indicadoresViewModel::cargar,
                menu = menuEn(Ruta.Inicio),
                snackbarHostState = snackbarHostState
            )
        }

        composable(
            route = Ruta.DetalleCompromiso.ruta,
            arguments = listOf(navArgument("idCompromiso") { type = NavType.IntType })
        ) { entrada ->
            val idCompromiso = entrada.arguments?.getInt("idCompromiso") ?: 0
            val usuario = usuarioActual ?: return@composable
            val compromiso = datos.compromisoPorId(idCompromiso)
                ?.takeIf { it.idUsuarioFinal == usuario.idUsuario } ?: return@composable
            DetalleCompromisoScreen(
                datos = datos,
                compromiso = compromiso,
                motivoNoPagar = pagoFlexViewModel.motivoParaNoPagar(idCompromiso, revisarConexion = false),
                puedeReportar = pagoFlexViewModel.motivoParaNoReportar(idCompromiso) == null,
                onVolver = { navController.navigateUp() },
                onPagar = { navController.navigate(Ruta.Pagar.crear(idCompromiso)) },
                onReportar = { navController.navigate(Ruta.Reportar.crear(idCompromiso)) },
                onVerComprobante = { numero -> navController.navigate(Ruta.Comprobante.crear(numero)) },
                fotoBoleta = produceState<ByteArray?>(null, idCompromiso) {
                    value = pagoFlexViewModel.boletaDe(idCompromiso)
                }.value,
                onEscribirEmpresa = {
                    datos.empresaPorId(compromiso.idEmpresa)?.let { empresa ->
                        escribirCorreo(correoParaEmpresa(empresa, compromiso, usuario))
                    }
                },
                snackbarHostState = snackbarHostState
            )
        }

        composable(
            route = Ruta.Pagar.ruta,
            arguments = listOf(navArgument("idCompromiso") { type = NavType.IntType })
        ) { entrada ->
            val idCompromiso = entrada.arguments?.getInt("idCompromiso") ?: 0
            val usuario = usuarioActual ?: return@composable
            val compromiso = datos.compromisoPorId(idCompromiso)
                ?.takeIf { it.idUsuarioFinal == usuario.idUsuario } ?: return@composable
            PagoScreen(
                datos = datos,
                compromiso = compromiso,
                motivoNoPagar = { pagoFlexViewModel.motivoParaNoPagar(idCompromiso) },
                onPagoValido = { solicitud ->
                    scope.launch {
                        pagoFlexViewModel.pagar(idCompromiso, solicitud)
                            .onSuccess { resultado ->
                                navController.navigate(Ruta.Comprobante.crear(resultado.pago.numeroComprobante)) {
                                    popUpTo(Ruta.Inicio.ruta)
                                }
                                val siguiente = resultado.siguienteCuota
                                val textoSiguiente = when {
                                    siguiente != null ->
                                        " Tu cuota ${siguiente.numeroCuota} de ${siguiente.totalCuotas} vence el ${formatoFecha(siguiente.fechaVencimiento)}."
                                    compromiso.numeroCuota != null && compromiso.numeroCuota == compromiso.totalCuotas ->
                                        " Pagaste todas las cuotas."
                                    else -> ""
                                }
                                avisar(
                                    if (resultado.reconocimientos.isEmpty()) "Pago confirmado.$textoSiguiente"
                                    else "Pago confirmado.$textoSiguiente Nuevo reconocimiento: ${resultado.reconocimientos.joinToString(", ")}"
                                )
                            }
                            .onFailure { avisar(it.message ?: PagoFlexViewModel.MENSAJE_PAGO_FALLIDO) }
                    }
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(
            route = Ruta.Reportar.ruta,
            arguments = listOf(navArgument("idCompromiso") { type = NavType.IntType })
        ) { entrada ->
            val idCompromiso = entrada.arguments?.getInt("idCompromiso") ?: 0
            val usuario = usuarioActual ?: return@composable
            val compromiso = datos.compromisoPorId(idCompromiso)
                ?.takeIf { it.idUsuarioFinal == usuario.idUsuario } ?: return@composable
            ReporteScreen(
                datos = datos,
                compromiso = compromiso,
                motivoNoReportar = { pagoFlexViewModel.motivoParaNoReportar(idCompromiso) },
                onReporteValido = { solicitud ->
                    scope.launch {
                        pagoFlexViewModel.reportar(idCompromiso, solicitud)
                            .onSuccess {
                                navController.navigateUp()
                                avisar("Recibimos tu reporte. Mientras lo revisamos, este cobro no suma días de atraso.")
                            }
                            .onFailure { avisar(it.message ?: "No pudimos enviar el reporte. Inténtalo de nuevo.") }
                    }
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(
            route = Ruta.Comprobante.ruta,
            arguments = listOf(navArgument("numero") { type = NavType.StringType })
        ) { entrada ->
            val numero = entrada.arguments?.getString("numero") ?: ""
            val usuario = usuarioActual ?: return@composable
            val pago = datos.pagoPorComprobante(numero) ?: return@composable
            if (datos.compromisoPorId(pago.idCompromiso)?.idUsuarioFinal != usuario.idUsuario) return@composable
            ComprobanteScreen(
                datos = datos,
                pago = pago,
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Historial.ruta) {
            val usuario = usuarioActual ?: return@composable
            HistorialScreen(
                datos = datos,
                usuario = usuario,
                onVerComprobante = { numero -> navController.navigate(Ruta.Comprobante.crear(numero)) },
                menu = menuEn(Ruta.Historial),
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Avance.ruta) {
            val usuario = usuarioActual ?: return@composable
            AvanceScreen(
                datos = datos,
                usuario = usuario,
                onRecomendar = { navController.navigate(Ruta.Recomendar.ruta) },
                onVerCompromiso = { id -> navController.navigate(Ruta.DetalleCompromiso.crear(id)) },
                menu = menuEn(Ruta.Avance),
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Tarjetas.ruta) {
            val usuario = usuarioActual?.takeIf { it.rol == Rol.USUARIO_FINAL } ?: return@composable
            TarjetasScreen(
                datos = datos,
                idUsuario = usuario.idUsuario,
                onAgregar = { navController.navigate(Ruta.AgregarTarjeta.ruta) },
                onQuitar = { idTarjeta ->
                    scope.launch {
                        avisar(pagoFlexViewModel.quitarTarjeta(idTarjeta) ?: "Tarjeta eliminada.")
                    }
                },
                menu = menuEn(Ruta.Tarjetas),
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.AgregarTarjeta.ruta) {
            if (usuarioActual?.rol != Rol.USUARIO_FINAL) return@composable
            AgregarTarjetaScreen(
                hoy = datos.fechaHoy,
                onTarjetaValida = { nueva ->
                    if (pagoFlexViewModel.tarjetaRepetida(nueva)) {
                        false
                    } else {
                        scope.launch {
                            pagoFlexViewModel.agregarTarjeta(nueva)
                                .onSuccess { tarjeta ->
                                    navController.navigateUp()
                                    avisar("Tarjeta ${textoTarjeta(tarjeta)} guardada.")
                                }
                                .onFailure { avisar(it.message ?: "No pudimos guardar la tarjeta. Inténtalo de nuevo.") }
                        }
                        true
                    }
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Recomendar.ruta) {
            val usuario = usuarioActual ?: return@composable
            RecomendarScreen(
                rubros = datos.rubros,
                comunas = datos.comunas,
                propias = datos.recomendacionesDe(usuario.idUsuario),
                hoy = datos.fechaHoy,
                onRecomendacionValida = { nueva ->
                    scope.launch {
                        pagoFlexViewModel.registrarRecomendacion(nueva)
                            .onSuccess { recomendacion ->
                                navController.navigateUp()
                                avisar("Recomendación de ${recomendacion.nombreOrganizacion} registrada.")
                            }
                            .onFailure { avisar(it.message ?: "No pudimos registrar la recomendación. Inténtalo de nuevo.") }
                    }
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Avisos.ruta) {
            val usuario = usuarioActual ?: return@composable
            AvisosScreen(
                datos = datos,
                usuario = usuario,
                sinConexion = sinConexion,
                onGuardar = { activos, anticipacion ->
                    scope.launch {
                        avisar(pagoFlexViewModel.guardarAvisos(activos, anticipacion) ?: "Preferencias de avisos guardadas.")
                    }
                },
                onCambiarConexion = { sinSenal ->
                    pagoFlexViewModel.cambiarConexion(sinSenal)
                    avisar(if (sinSenal) "Modo sin conexión activado" else "Conexión restablecida: datos actualizados")
                },
                menu = menuEn(Ruta.Avisos),
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Ajustes.ruta) {
            usuarioActual ?: return@composable
            AjustesScreen(
                ajustes = ajustes,
                modoOscuro = modoOscuro,
                onCambiarTema = pagoFlexViewModel::cambiarTema,
                onCambiarApariencia = pagoFlexViewModel::cambiarApariencia,
                onCambiarTamanoLetra = pagoFlexViewModel::cambiarTamanoLetra,
                onRestablecer = {
                    pagoFlexViewModel.restablecerAjustes()
                    avisar("Ajustes restablecidos.")
                },
                menu = menuEn(Ruta.Ajustes),
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Panel.ruta) {
            val admin = usuarioActual?.takeIf { it.rol == Rol.ADMINISTRADOR } ?: return@composable
            PanelScreen(
                datos = datos,
                usuario = admin,
                onVerCompromiso = { id -> navController.navigate(Ruta.DetalleCompromisoEmpresa.crear(id)) },
                onVerCompromisos = { irAPrincipal(Ruta.CompromisosEmpresa.ruta) },
                onVerClientes = { irAPrincipal(Ruta.Clientes.ruta) },
                onVerReportes = { irAPrincipal(Ruta.Reportes.ruta) },
                onVerRecomendaciones = { irAPrincipal(Ruta.Recomendaciones.ruta) },
                onRegistrar = { navController.navigate(Ruta.RegistrarCompromiso.crear()) },
                onNuevoCliente = { navController.navigate(Ruta.NuevoCliente.ruta) },
                menu = menuEn(Ruta.Panel),
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.CompromisosEmpresa.ruta) {
            if (!puedeVerCompromisosDeEmpresas(usuarioActual)) return@composable
            CompromisosEmpresaScreen(
                datos = datos.vistaPara(usuarioActual),
                encontrados = compromisosEncontrados.filter { puedeVerCompromiso(usuarioActual, it) },
                busqueda = busqueda,
                onBuscar = pagoFlexViewModel::buscarCompromisos,
                onVerCompromiso = { id -> navController.navigate(Ruta.DetalleCompromisoEmpresa.crear(id)) },
                onRegistrar = { navController.navigate(Ruta.RegistrarCompromiso.crear()) },
                puedeRegistrar = puede(usuarioActual, Accion.CREAR_COMPROMISO),
                menu = menuEn(Ruta.CompromisosEmpresa),
                snackbarHostState = snackbarHostState
            )
        }

        composable(
            route = Ruta.DetalleCompromisoEmpresa.ruta,
            arguments = listOf(navArgument("idCompromiso") { type = NavType.IntType })
        ) { entrada ->
            val idCompromiso = entrada.arguments?.getInt("idCompromiso") ?: 0
            if (!puedeVerCompromisosDeEmpresas(usuarioActual)) return@composable
            val compromiso = datos.compromisoPorId(idCompromiso)
                ?.takeIf { puedeVerCompromiso(usuarioActual, it) } ?: return@composable
            DetalleCompromisoEmpresaScreen(
                datos = datos.vistaPara(usuarioActual),
                compromiso = compromiso,
                puedeEditar = puede(usuarioActual, Accion.EDITAR_COMPROMISO),
                puedeAnular = puede(usuarioActual, Accion.ANULAR_COMPROMISO),
                puedeVerCliente = puede(usuarioActual, Accion.GESTIONAR_CLIENTES),
                onAnular = { motivo, comentario ->
                    val tieneReporte = datos.reporteActivoDe(idCompromiso) != null
                    val persona = datos.usuarioPorId(compromiso.idUsuarioFinal)?.let { nombreCompleto(it) } ?: "la persona"
                    scope.launch {
                        val error = pagoFlexViewModel.anularCompromiso(idCompromiso, motivo, comentario)
                        avisar(
                            error ?: ("Se anuló \"${compromiso.concepto}\" de $persona." +
                                if (tieneReporte) " Recuerda responder su reporte en \"Reportes\"." else "")
                        )
                    }
                },
                onEditar = { navController.navigate(Ruta.EditarCompromiso.crear(idCompromiso)) },
                onVerCliente = { idUsuario -> navController.navigate(Ruta.DetalleCliente.crear(idUsuario)) },
                onVolver = { navController.navigateUp() },
                fotoBoleta = produceState<ByteArray?>(null, idCompromiso) {
                    value = pagoFlexViewModel.boletaDe(idCompromiso)
                }.value,
                onEscribirCliente = {
                    datos.usuarioPorId(compromiso.idUsuarioFinal)?.let { persona ->
                        escribirCorreo(correoParaCliente(persona, compromiso, datos.empresaPorId(compromiso.idEmpresa)))
                    }
                },
                snackbarHostState = snackbarHostState
            )
        }

        composable(
            route = Ruta.RegistrarCompromiso.ruta,
            arguments = listOf(navArgument("rut") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { entrada ->
            if (!puede(usuarioActual, Accion.CREAR_COMPROMISO)) return@composable
            RegistrarCompromisoScreen(
                datos = datos.vistaPara(usuarioActual),
                rutInicial = entrada.arguments?.getString("rut"),
                onRegistroExitoso = { nuevo, fotoBoleta ->
                    scope.launch {
                        pagoFlexViewModel.registrarCompromiso(nuevo, fotoBoleta)
                            .onSuccess { compromiso ->
                                val persona = pagoFlexViewModel.datos.value.usuarioPorId(compromiso.idUsuarioFinal)
                                navController.navigateUp()
                                avisar(
                                    "Compromiso \"${compromiso.concepto}\" registrado para " +
                                        "${persona?.let { nombreCorto(it) } ?: "la persona"}."
                                )
                            }
                            .onFailure { avisar(it.message ?: "No pudimos registrar el compromiso. Inténtalo de nuevo.") }
                    }
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(
            route = Ruta.EditarCompromiso.ruta,
            arguments = listOf(navArgument("idCompromiso") { type = NavType.IntType })
        ) { entrada ->
            val idCompromiso = entrada.arguments?.getInt("idCompromiso") ?: 0
            if (!puede(usuarioActual, Accion.EDITAR_COMPROMISO)) return@composable
            val compromiso = datos.compromisoPorId(idCompromiso) ?: return@composable
            EditarCompromisoScreen(
                datos = datos,
                compromiso = compromiso,
                onCambiosValidos = { cambios ->
                    val error = pagoFlexViewModel.editarCompromiso(idCompromiso, cambios)
                    if (error == null) {
                        navController.navigateUp()
                        avisar("Cambios guardados en \"${cambios.concepto}\".")
                    }
                    error
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Cobranza.ruta) {
            if (usuarioActual?.rol != Rol.ADMINISTRADOR && usuarioActual?.rol != Rol.EMPRESA) return@composable
            CobranzaScreen(
                datos = datos.vistaPara(usuarioActual),
                onVerCompromiso = { id -> navController.navigate(Ruta.DetalleCompromisoEmpresa.crear(id)) },
                menu = menuEn(Ruta.Cobranza),
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Clientes.ruta) {
            if (usuarioActual?.rol != Rol.ADMINISTRADOR) return@composable
            ClientesScreen(
                datos = datos,
                onVerCliente = { id -> navController.navigate(Ruta.DetalleCliente.crear(id)) },
                onNuevoCliente = { navController.navigate(Ruta.NuevoCliente.ruta) },
                menu = menuEn(Ruta.Clientes),
                snackbarHostState = snackbarHostState
            )
        }

        composable(
            route = Ruta.DetalleCliente.ruta,
            arguments = listOf(navArgument("idUsuario") { type = NavType.IntType })
        ) { entrada ->
            val idUsuario = entrada.arguments?.getInt("idUsuario") ?: 0
            if (usuarioActual?.rol != Rol.ADMINISTRADOR) return@composable
            val cliente = datos.usuarioPorId(idUsuario)?.takeIf { it.rol == Rol.USUARIO_FINAL } ?: return@composable
            DetalleClienteScreen(
                datos = datos,
                cliente = cliente,
                onVerCompromiso = { id -> navController.navigate(Ruta.DetalleCompromisoEmpresa.crear(id)) },
                onNuevoCompromiso = { navController.navigate(Ruta.RegistrarCompromiso.crear(cliente.rut)) },
                onEditar = { navController.navigate(Ruta.EditarCliente.crear(idUsuario)) },
                onRestablecerClave = {
                    scope.launch {
                        avisar(
                            pagoFlexViewModel.restablecerClaveCliente(idUsuario)
                                ?: "La contraseña de ${primerNombre(cliente)} volvió a ser $CLAVE_DE_PRUEBA."
                        )
                    }
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.NuevoCliente.ruta) {
            if (usuarioActual?.rol != Rol.ADMINISTRADOR) return@composable
            ClienteFormScreen(
                datos = datos,
                cliente = null,
                onClienteValido = { datosCliente ->
                    scope.launch {
                        pagoFlexViewModel.crearCliente(datosCliente)
                            .onSuccess { nuevo ->
                                navController.navigate(Ruta.DetalleCliente.crear(nuevo.idUsuario)) {
                                    popUpTo(Ruta.Clientes.ruta)
                                }
                                avisar("Cliente creado. Ingresa con ${nuevo.correo} y la contraseña $CLAVE_DE_PRUEBA.")
                            }
                            .onFailure { avisar(it.message ?: "No pudimos crear el cliente. Inténtalo de nuevo.") }
                    }
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(
            route = Ruta.EditarCliente.ruta,
            arguments = listOf(navArgument("idUsuario") { type = NavType.IntType })
        ) { entrada ->
            val idUsuario = entrada.arguments?.getInt("idUsuario") ?: 0
            if (usuarioActual?.rol != Rol.ADMINISTRADOR) return@composable
            val cliente = datos.usuarioPorId(idUsuario)?.takeIf { it.rol == Rol.USUARIO_FINAL } ?: return@composable
            ClienteFormScreen(
                datos = datos,
                cliente = cliente,
                onClienteValido = { datosCliente ->
                    scope.launch {
                        val error = pagoFlexViewModel.editarCliente(idUsuario, datosCliente)
                        if (error == null) {
                            navController.navigateUp()
                            avisar("Guardamos los datos de ${datosCliente.nombres.substringBefore(" ")}.")
                        } else {
                            avisar(error)
                        }
                    }
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Movimientos.ruta) {
            if (!puede(usuarioActual, Accion.VER_MOVIMIENTOS)) return@composable
            MovimientosScreen(
                datos = datos,
                menu = menuEn(Ruta.Movimientos),
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Reportes.ruta) {
            if (!puede(usuarioActual, Accion.GESTIONAR_REPORTES)) return@composable
            ReportesScreen(
                datos = datos,
                onVerReporte = { id -> navController.navigate(Ruta.DetalleReporte.crear(id)) },
                menu = menuEn(Ruta.Reportes),
                snackbarHostState = snackbarHostState
            )
        }

        composable(
            route = Ruta.DetalleReporte.ruta,
            arguments = listOf(navArgument("idReporte") { type = NavType.IntType })
        ) { entrada ->
            val idReporte = entrada.arguments?.getInt("idReporte") ?: 0
            val admin = usuarioActual?.takeIf { puede(it, Accion.GESTIONAR_REPORTES) } ?: return@composable
            val reporte = datos.reportePorId(idReporte) ?: return@composable
            val persona = datos.usuarioDeReporte(reporte)?.let { nombreCorto(it) } ?: "la persona"
            DetalleReporteScreen(
                datos = datos,
                reporte = reporte,
                admin = admin,
                onTomar = {
                    scope.launch {
                        avisar(pagoFlexViewModel.tomarReporte(idReporte) ?: "Reporte de $persona asignado a ti.")
                    }
                },
                onResolver = { respuesta ->
                    scope.launch {
                        val error = pagoFlexViewModel.resolverReporte(idReporte, respuesta)
                        if (error != null) {
                            avisar(error)
                        } else {
                            navController.navigateUp()
                            avisar("Reporte resuelto. $persona ya puede ver tu respuesta.")
                        }
                    }
                },
                onVerCompromiso = { navController.navigate(Ruta.DetalleCompromisoEmpresa.crear(reporte.idCompromiso)) },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }

        composable(Ruta.Recomendaciones.ruta) {
            if (!puede(usuarioActual, Accion.GESTIONAR_RECOMENDACIONES)) return@composable
            RecomendacionesScreen(
                datos = datos,
                onVerRecomendacion = { id -> navController.navigate(Ruta.DetalleRecomendacion.crear(id)) },
                menu = menuEn(Ruta.Recomendaciones),
                snackbarHostState = snackbarHostState
            )
        }

        composable(
            route = Ruta.DetalleRecomendacion.ruta,
            arguments = listOf(navArgument("idRecomendacion") { type = NavType.IntType })
        ) { entrada ->
            val idRecomendacion = entrada.arguments?.getInt("idRecomendacion") ?: 0
            if (!puede(usuarioActual, Accion.GESTIONAR_RECOMENDACIONES)) return@composable
            val recomendacion = datos.recomendacionPorId(idRecomendacion) ?: return@composable
            val quien = datos.usuarioPorId(recomendacion.idUsuarioFinal)?.let { nombreCorto(it) } ?: "Quien la recomendó"
            DetalleRecomendacionScreen(
                datos = datos,
                recomendacion = recomendacion,
                onAvanzar = {
                    scope.launch {
                        val reconocimientosAntes = pagoFlexViewModel.datos.value.reconocimientosObtenidos.size
                        val error = pagoFlexViewModel.avanzarRecomendacion(idRecomendacion)
                        if (error != null) {
                            avisar(error)
                        } else {
                            val actual = pagoFlexViewModel.datos.value
                            val nuevoEstado = actual.recomendacionPorId(idRecomendacion)?.estado
                            val reconocimiento = if (nuevoEstado == EstadoRecomendacion.SE_UNIO &&
                                actual.reconocimientosObtenidos.size > reconocimientosAntes
                            ) " $quien recibió el reconocimiento de embajador PagoFlex." else ""
                            avisar("${recomendacion.nombreOrganizacion} pasó a \"${nuevoEstado?.etiqueta ?: ""}\".$reconocimiento")
                        }
                    }
                },
                onDescartar = { motivo ->
                    scope.launch {
                        val error = pagoFlexViewModel.cambiarEstadoRecomendacion(idRecomendacion, EstadoRecomendacion.DESCARTADA, motivo)
                        if (error != null) {
                            avisar(error)
                        } else {
                            navController.navigateUp()
                            avisar("Se descartó la recomendación de ${recomendacion.nombreOrganizacion}.")
                        }
                    }
                },
                onVolver = { navController.navigateUp() },
                snackbarHostState = snackbarHostState
            )
        }
    }
}

fun rutaInicialDe(rol: Rol): Ruta = when (rol) {
    Rol.USUARIO_FINAL -> Ruta.Inicio
    Rol.ADMINISTRADOR -> Ruta.Panel
    Rol.EMPRESA -> Ruta.CompromisosEmpresa
    Rol.SOPORTE -> Ruta.Reportes
}

private fun opcionesMenu(rol: Rol): List<OpcionMenu> = when (rol) {
    Rol.USUARIO_FINAL -> listOf(
        OpcionMenu(Ruta.Inicio.ruta, R.string.menu_inicio, R.drawable.ic_inicio),
        OpcionMenu(Ruta.Historial.ruta, R.string.menu_historial, R.drawable.ic_historial),
        OpcionMenu(Ruta.Avance.ruta, R.string.menu_avance, R.drawable.ic_estrella),
        OpcionMenu(Ruta.Tarjetas.ruta, R.string.menu_tarjetas, R.drawable.ic_tarjeta),
        OpcionMenu(Ruta.Avisos.ruta, R.string.menu_avisos, R.drawable.ic_campana),
        OpcionMenu(Ruta.Perfil.ruta, R.string.menu_perfil, R.drawable.ic_persona),
        OpcionMenu(Ruta.Ajustes.ruta, R.string.menu_ajustes, R.drawable.ic_ajustes)
    )
    Rol.ADMINISTRADOR -> listOf(
        OpcionMenu(Ruta.Panel.ruta, R.string.menu_panel, R.drawable.ic_inicio),
        OpcionMenu(Ruta.CompromisosEmpresa.ruta, R.string.menu_compromisos, R.drawable.ic_lista),
        OpcionMenu(Ruta.Clientes.ruta, R.string.menu_clientes, R.drawable.ic_clientes),
        OpcionMenu(Ruta.Cobranza.ruta, R.string.menu_cobranza, R.drawable.ic_grafico),
        OpcionMenu(Ruta.Reportes.ruta, R.string.menu_reportes, R.drawable.ic_reporte),
        OpcionMenu(Ruta.Recomendaciones.ruta, R.string.menu_recomendaciones, R.drawable.ic_recomendar),
        OpcionMenu(Ruta.Movimientos.ruta, R.string.menu_movimientos, R.drawable.ic_historial),
        OpcionMenu(Ruta.Perfil.ruta, R.string.menu_perfil, R.drawable.ic_persona),
        OpcionMenu(Ruta.Ajustes.ruta, R.string.menu_ajustes, R.drawable.ic_ajustes)
    )
    Rol.EMPRESA -> listOf(
        OpcionMenu(Ruta.CompromisosEmpresa.ruta, R.string.menu_compromisos, R.drawable.ic_lista),
        OpcionMenu(Ruta.Cobranza.ruta, R.string.menu_cobranza, R.drawable.ic_grafico),
        OpcionMenu(Ruta.Perfil.ruta, R.string.menu_perfil, R.drawable.ic_persona),
        OpcionMenu(Ruta.Ajustes.ruta, R.string.menu_ajustes, R.drawable.ic_ajustes)
    )
    Rol.SOPORTE -> listOf(
        OpcionMenu(Ruta.Reportes.ruta, R.string.menu_reportes, R.drawable.ic_reporte),
        OpcionMenu(Ruta.Recomendaciones.ruta, R.string.menu_recomendaciones, R.drawable.ic_recomendar),
        OpcionMenu(Ruta.CompromisosEmpresa.ruta, R.string.menu_compromisos, R.drawable.ic_lista),
        OpcionMenu(Ruta.Perfil.ruta, R.string.menu_perfil, R.drawable.ic_persona),
        OpcionMenu(Ruta.Ajustes.ruta, R.string.menu_ajustes, R.drawable.ic_ajustes)
    )
}
