package com.example.pagoflex.ui.screens

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pagoflex.R
import com.example.pagoflex.data.ConvertidorImagen
import com.example.pagoflex.escaner.EscanerBoleta
import com.example.pagoflex.model.BaseDatos
import com.example.pagoflex.model.EmpresaCliente
import com.example.pagoflex.model.FormularioUiState
import com.example.pagoflex.model.NuevoCompromiso
import com.example.pagoflex.model.detalleMonto
import com.example.pagoflex.model.etiquetaMonto
import com.example.pagoflex.model.formatoFecha
import com.example.pagoflex.model.leerBoleta
import com.example.pagoflex.permisos.Permisos
import com.example.pagoflex.ui.components.BarraSuperior
import com.example.pagoflex.ui.components.BotonPrincipal
import com.example.pagoflex.ui.components.BotonSecundario
import com.example.pagoflex.ui.components.CampoFecha
import com.example.pagoflex.ui.components.CampoTexto
import com.example.pagoflex.ui.components.ListaDesplegable
import com.example.pagoflex.ui.components.MensajeAnimado
import com.example.pagoflex.ui.components.TarjetaMensaje
import com.example.pagoflex.ui.components.TarjetaSeccion
import com.example.pagoflex.ui.theme.Dimens
import com.example.pagoflex.ui.theme.PagoFlexTheme
import com.example.pagoflex.viewmodel.CompromisoViewModel
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun RegistrarCompromisoScreen(
    datos: BaseDatos,
    onRegistroExitoso: (NuevoCompromiso, ByteArray?) -> Unit,
    onVolver: () -> Unit,
    snackbarHostState: SnackbarHostState,
    rutInicial: String? = null,
    viewModel: CompromisoViewModel = viewModel()
) {
    val uiState by viewModel.formulario.collectAsStateWithLifecycle()
    val imagenBoleta by viewModel.imagenBoleta.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val empresas = datos.empresas.filter { it.activa }
    var uriFoto by rememberSaveable { mutableStateOf<Uri?>(null) }
    val textoCamaraDenegada = stringResource(R.string.permiso_camara_denegado)
    val textoAjustes = stringResource(R.string.btn_ajustes)

    LaunchedEffect(rutInicial) {
        if (rutInicial != null) viewModel.onUsarRut(rutInicial, datos)
    }

    LaunchedEffect(empresas.size) {
        if (empresas.size == 1 && viewModel.formulario.value.empresa == null) viewModel.onEmpresaSeleccionada(empresas.first())
    }

    fun procesarBoleta(uri: Uri) {
        viewModel.onLeyendoBoleta()
        scope.launch {
            val imagen = withContext(Dispatchers.Default) {
                ConvertidorImagen.desdeUri(context, uri, ConvertidorImagen.LADO_BOLETA)
                    ?.let { ConvertidorImagen.aBytes(it, ConvertidorImagen.LADO_BOLETA) }
            }
            EscanerBoleta.leerTexto(context, uri) { texto ->
                val lectura = texto?.let { leerBoleta(it, empresas, datos.fechaHoy) }
                viewModel.onBoletaLeida(lectura, imagen, datos)
            }
        }
    }

    val lanzadorCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { guardada: Boolean ->
        val uri = uriFoto
        if (guardada && uri != null) procesarBoleta(uri)
    }

    fun abrirCamara() {
        val uri = EscanerBoleta.nuevaUriParaFoto(context)
        uriFoto = uri
        try {
            lanzadorCamara.launch(uri)
        } catch (e: ActivityNotFoundException) {
            scope.launch { snackbarHostState.showSnackbar("No encontramos una app de cámara en este teléfono.") }
        }
    }

    val pedirPermisoCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido: Boolean ->
        if (concedido) {
            abrirCamara()
        } else {
            scope.launch {
                val resultado = snackbarHostState.showSnackbar(
                    message = textoCamaraDenegada,
                    actionLabel = textoAjustes,
                    duration = SnackbarDuration.Long
                )
                if (resultado == SnackbarResult.ActionPerformed) Permisos.abrirAjustes(context)
            }
        }
    }

    val lanzadorGaleria = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) procesarBoleta(uri)
    }

    RegistrarCompromisoContent(
        uiState = uiState,
        empresas = empresas,
        hoy = datos.fechaHoy,
        imagenBoleta = fotoDe(imagenBoleta),
        onTomarFotoBoleta = {
            if (Permisos.tiene(context, Permisos.CAMARA)) abrirCamara()
            else pedirPermisoCamara.launch(Permisos.CAMARA)
        },
        onElegirFotoBoleta = {
            lanzadorGaleria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onEmpresaSeleccionada = viewModel::onEmpresaSeleccionada,
        onRutPersonaCambia = { viewModel.onRutPersonaCambia(it, datos) },
        onNombresPersonaCambia = viewModel::onNombresPersonaCambia,
        onApellidosPersonaCambia = viewModel::onApellidosPersonaCambia,
        onCorreoPersonaCambia = viewModel::onCorreoPersonaCambia,
        onTelefonoPersonaCambia = viewModel::onTelefonoPersonaCambia,
        onConceptoCambia = viewModel::onConceptoCambia,
        onMontoCambia = viewModel::onMontoCambia,
        onFechaVencimientoCambia = viewModel::onFechaVencimientoCambia,
        onNumeroCuotaCambia = viewModel::onNumeroCuotaCambia,
        onTotalCuotasCambia = viewModel::onTotalCuotasCambia,
        onRegistrar = { viewModel.onRegistrar(datos)?.let { nuevo -> onRegistroExitoso(nuevo, viewModel.imagenBoleta.value) } },
        onLimpiar = viewModel::onLimpiarFormulario,
        onVolver = onVolver,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun RegistrarCompromisoContent(
    uiState: FormularioUiState,
    empresas: List<EmpresaCliente>,
    hoy: LocalDate,
    imagenBoleta: ImageBitmap? = null,
    onTomarFotoBoleta: () -> Unit = {},
    onElegirFotoBoleta: () -> Unit = {},
    onEmpresaSeleccionada: (EmpresaCliente) -> Unit,
    onRutPersonaCambia: (String) -> Unit,
    onNombresPersonaCambia: (String) -> Unit,
    onApellidosPersonaCambia: (String) -> Unit,
    onCorreoPersonaCambia: (String) -> Unit,
    onTelefonoPersonaCambia: (String) -> Unit,
    onConceptoCambia: (String) -> Unit,
    onMontoCambia: (String) -> Unit,
    onFechaVencimientoCambia: (String) -> Unit,
    onNumeroCuotaCambia: (String) -> Unit,
    onTotalCuotasCambia: (String) -> Unit,
    onRegistrar: () -> Unit,
    onLimpiar: () -> Unit,
    onVolver: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val totalCuotasEscrito = uiState.totalCuotas.toIntOrNull()

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(R.string.titulo_registrar),
                subtitulo = uiState.empresa?.nombreFantasia,
                icono = R.drawable.ic_volver,
                descripcionIcono = stringResource(R.string.cd_volver),
                onIconoClick = onVolver
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(Dimens.espacioPantalla),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
        ) {
            TarjetaSeccion(
                titulo = "Escanear boleta",
                subtitulo = "Saca una foto a la boleta y llenamos el monto, el vencimiento y la empresa. También puedes escribirlos abajo."
            ) {
                if (imagenBoleta != null) {
                    Image(
                        bitmap = imagenBoleta,
                        contentDescription = "Foto de la boleta",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .clip(RoundedCornerShape(Dimens.radioCampo))
                    )
                }
                if (uiState.leyendoBoleta) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.espacioChico)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(Dimens.tamanoIcono), strokeWidth = 2.dp)
                        Text(text = "Leyendo la boleta…", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                MensajeAnimado(texto = uiState.mensajeBoleta, exito = uiState.boletaConDatos, error = false)
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.espacioChico)) {
                    BotonSecundario(
                        texto = "Tomar foto",
                        onClick = onTomarFotoBoleta,
                        habilitado = !uiState.leyendoBoleta,
                        modifier = Modifier.weight(1f)
                    )
                    BotonSecundario(
                        texto = "Elegir foto",
                        onClick = onElegirFotoBoleta,
                        habilitado = !uiState.leyendoBoleta,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            TarjetaSeccion(
                titulo = "Empresa que cobra",
                subtitulo = "El compromiso aparecerá con el nombre de esta empresa."
            ) {
                ListaDesplegable(
                    etiqueta = "Empresa *",
                    opciones = empresas,
                    seleccionada = uiState.empresa,
                    onSeleccionar = onEmpresaSeleccionada,
                    textoDe = { it.nombreFantasia },
                    icono = R.drawable.ic_empresa,
                    error = uiState.errorEmpresa
                )
            }

            TarjetaSeccion(
                titulo = "Persona que debe pagar",
                subtitulo = "Búscala por RUT. Si aún no está en PagoFlex, ingresa sus datos básicos."
            ) {
                CampoTexto(
                    valor = uiState.rutPersona,
                    onValorCambia = onRutPersonaCambia,
                    etiqueta = "RUT de la persona *",
                    icono = R.drawable.ic_persona,
                    error = uiState.errorRutPersona,
                    ayuda = uiState.personaEncontrada?.let { "Persona encontrada: $it" } ?: "Ej: 12.476.318-5"
                )
                if (uiState.personaNoExiste) {
                    TarjetaMensaje(texto = "Esta persona aún no está en PagoFlex. Ingresa sus datos básicos.")
                    CampoTexto(
                        valor = uiState.nombresPersona,
                        onValorCambia = onNombresPersonaCambia,
                        etiqueta = "Nombres *",
                        icono = R.drawable.ic_persona,
                        error = uiState.errorNombresPersona
                    )
                    CampoTexto(
                        valor = uiState.apellidosPersona,
                        onValorCambia = onApellidosPersonaCambia,
                        etiqueta = "Apellidos *",
                        icono = R.drawable.ic_persona,
                        error = uiState.errorApellidosPersona
                    )
                    CampoTexto(
                        valor = uiState.correoPersona,
                        onValorCambia = onCorreoPersonaCambia,
                        etiqueta = "Correo *",
                        icono = R.drawable.ic_correo,
                        error = uiState.errorCorreoPersona,
                        tipoTeclado = KeyboardType.Email
                    )
                    CampoTexto(
                        valor = uiState.telefonoPersona,
                        onValorCambia = onTelefonoPersonaCambia,
                        etiqueta = "Teléfono *",
                        icono = R.drawable.ic_telefono,
                        error = uiState.errorTelefonoPersona,
                        tipoTeclado = KeyboardType.Phone
                    )
                }
            }

            TarjetaSeccion(
                titulo = "Compromiso",
                subtitulo = "Queda Pendiente y la persona lo verá en su app."
            ) {
                CampoTexto(
                    valor = uiState.concepto,
                    onValorCambia = onConceptoCambia,
                    etiqueta = "Concepto *",
                    icono = R.drawable.ic_editar,
                    error = uiState.errorConcepto,
                    ayuda = "Ej: Cuota pie departamento"
                )
                CampoFecha(
                    valor = uiState.fechaVencimiento,
                    onValorCambia = onFechaVencimientoCambia,
                    etiqueta = "Vencimiento *",
                    error = uiState.errorFechaVencimiento,
                    ayuda = "Toca para elegir en el calendario. Desde hoy (${formatoFecha(hoy)})",
                    fechaMinima = hoy
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.espacioChico)) {
                    CampoTexto(
                        valor = uiState.numeroCuota,
                        onValorCambia = onNumeroCuotaCambia,
                        etiqueta = "Cuota N°",
                        icono = R.drawable.ic_numero,
                        ayuda = "Opcional",
                        tipoTeclado = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    CampoTexto(
                        valor = uiState.totalCuotas,
                        onValorCambia = onTotalCuotasCambia,
                        etiqueta = "Total cuotas",
                        icono = R.drawable.ic_numero,
                        ayuda = "Opcional",
                        tipoTeclado = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }
                uiState.errorCuota?.let { TarjetaMensaje(texto = it, error = true) }
                CampoTexto(
                    valor = uiState.monto,
                    onValorCambia = onMontoCambia,
                    etiqueta = "${etiquetaMonto(totalCuotasEscrito)} en pesos *",
                    icono = R.drawable.ic_dinero,
                    error = uiState.errorMonto,
                    ayuda = detalleMonto(uiState.monto.toIntOrNull(), totalCuotasEscrito)
                        ?: "Solo números, sin puntos. Si hay cuotas, escribe el valor de una cuota",
                    tipoTeclado = KeyboardType.Number
                )
            }

            uiState.errorDuplicado?.let { TarjetaMensaje(texto = it, error = true) }

            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)) {
                BotonSecundario(
                    texto = stringResource(R.string.btn_limpiar),
                    onClick = onLimpiar,
                    modifier = Modifier.weight(1f)
                )
                BotonPrincipal(
                    texto = stringResource(R.string.btn_registrar),
                    onClick = onRegistrar,
                    icono = R.drawable.ic_agregar,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RegistrarVacioPreview() {
    PagoFlexTheme {
        RegistrarCompromisoContent(
            uiState = FormularioUiState(),
            empresas = BaseDatos().empresas,
            hoy = LocalDate.of(2026, 10, 6),
            onEmpresaSeleccionada = {}, onRutPersonaCambia = {}, onNombresPersonaCambia = {}, onApellidosPersonaCambia = {},
            onCorreoPersonaCambia = {}, onTelefonoPersonaCambia = {}, onConceptoCambia = {},
            onMontoCambia = {}, onFechaVencimientoCambia = {}, onNumeroCuotaCambia = {},
            onTotalCuotasCambia = {}, onRegistrar = {}, onLimpiar = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 1500, name = "Persona nueva con errores")
@Composable
private fun RegistrarConErroresPreview() {
    PagoFlexTheme(modoOscuro = false) {
        RegistrarCompromisoContent(
            uiState = FormularioUiState(
                rutPersona = "11.111.111-1",
                personaNoExiste = true,
                monto = "abc",
                errorNombresPersona = "Ingresa los nombres de la persona",
                errorCorreoPersona = "Ingresa un correo válido",
                errorConcepto = "El concepto es obligatorio",
                errorMonto = "El monto es obligatorio",
                errorFechaVencimiento = "Usa el formato DD-MM-AAAA, por ejemplo 30-11-2026",
                errorCuota = "La cuota no puede ser mayor que el total de cuotas"
            ),
            empresas = BaseDatos().empresas,
            hoy = LocalDate.of(2026, 10, 6),
            onEmpresaSeleccionada = {}, onRutPersonaCambia = {}, onNombresPersonaCambia = {}, onApellidosPersonaCambia = {},
            onCorreoPersonaCambia = {}, onTelefonoPersonaCambia = {}, onConceptoCambia = {},
            onMontoCambia = {}, onFechaVencimientoCambia = {}, onNumeroCuotaCambia = {},
            onTotalCuotasCambia = {}, onRegistrar = {}, onLimpiar = {}
        )
    }
}
