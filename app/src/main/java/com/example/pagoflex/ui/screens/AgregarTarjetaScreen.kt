package com.example.pagoflex.ui.screens

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pagoflex.R
import com.example.pagoflex.escaner.EscanerTexto
import com.example.pagoflex.model.MedioPago
import com.example.pagoflex.model.TarjetaNueva
import com.example.pagoflex.model.TarjetaUiState
import com.example.pagoflex.model.leerTarjeta
import com.example.pagoflex.permisos.Permisos
import com.example.pagoflex.ui.components.BarraSuperior
import com.example.pagoflex.ui.components.BotonPrincipal
import com.example.pagoflex.ui.components.BotonSecundario
import com.example.pagoflex.ui.components.CamposTarjeta
import com.example.pagoflex.ui.components.MensajeAnimado
import com.example.pagoflex.ui.components.SelectorSegmentado
import com.example.pagoflex.ui.components.TarjetaSeccion
import com.example.pagoflex.ui.theme.Dimens
import com.example.pagoflex.ui.theme.PagoFlexTheme
import com.example.pagoflex.viewmodel.PagoViewModel
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun AgregarTarjetaScreen(
    hoy: LocalDate,
    onTarjetaValida: (TarjetaNueva) -> Boolean,
    onVolver: () -> Unit,
    snackbarHostState: SnackbarHostState,
    viewModel: PagoViewModel = viewModel()
) {
    val uiState by viewModel.tarjeta.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var uriFoto by rememberSaveable { mutableStateOf<Uri?>(null) }
    val textoCamaraDenegada = stringResource(R.string.permiso_camara_denegado)
    val textoAjustes = stringResource(R.string.btn_ajustes)

    fun procesarFoto(uri: Uri, borrarAlTerminar: Boolean) {
        viewModel.onLeyendoTarjeta()
        EscanerTexto.leerTexto(context, uri) { texto ->
            if (borrarAlTerminar) EscanerTexto.borrar(context, uri)
            viewModel.onTarjetaLeida(texto?.let { leerTarjeta(it) })
        }
    }

    val lanzadorCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { guardada: Boolean ->
        val uri = uriFoto
        if (uri != null) {
            if (guardada) procesarFoto(uri, borrarAlTerminar = true) else EscanerTexto.borrar(context, uri)
        }
    }

    fun abrirCamara() {
        val uri = EscanerTexto.nuevaUriParaTarjeta(context)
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
        if (uri != null) procesarFoto(uri, borrarAlTerminar = false)
    }

    AgregarTarjetaContent(
        uiState = uiState,
        onEscanear = {
            if (Permisos.tiene(context, Permisos.CAMARA)) abrirCamara()
            else pedirPermisoCamara.launch(Permisos.CAMARA)
        },
        onElegirFoto = {
            lanzadorGaleria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onMedioPagoSeleccionado = viewModel::onMedioTarjetaSeleccionado,
        onNumeroCambia = viewModel::onNumeroTarjetaNuevaCambia,
        onTitularCambia = viewModel::onTitularTarjetaNuevaCambia,
        onVencimientoCambia = viewModel::onVencimientoTarjetaNuevaCambia,
        onCvvCambia = viewModel::onCvvTarjetaNuevaCambia,
        onGuardar = {
            viewModel.onAgregarTarjeta(hoy)?.let { nueva ->
                if (!onTarjetaValida(nueva)) viewModel.onTarjetaRepetida()
            }
        },
        onVolver = onVolver,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun AgregarTarjetaContent(
    uiState: TarjetaUiState,
    onMedioPagoSeleccionado: (MedioPago) -> Unit,
    onNumeroCambia: (String) -> Unit,
    onTitularCambia: (String) -> Unit,
    onVencimientoCambia: (String) -> Unit,
    onCvvCambia: (String) -> Unit,
    onGuardar: () -> Unit,
    onVolver: () -> Unit = {},
    onEscanear: () -> Unit = {},
    onElegirFoto: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(R.string.titulo_agregar_tarjeta),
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
                titulo = "Escanear tarjeta",
                subtitulo = "Una foto del frente completa el número, el vencimiento y el titular. La foto no se guarda."
            ) {
                if (uiState.leyendoTarjeta) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.espacioChico)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(Dimens.tamanoIcono), strokeWidth = 2.dp)
                        Text(text = "Leyendo la tarjeta…", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                MensajeAnimado(texto = uiState.mensajeLectura, exito = uiState.lecturaConDatos, error = false)
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.espacioChico)) {
                    BotonSecundario(
                        texto = "Tomar foto",
                        onClick = onEscanear,
                        habilitado = !uiState.leyendoTarjeta,
                        modifier = Modifier.weight(1f)
                    )
                    BotonSecundario(
                        texto = "Elegir foto",
                        onClick = onElegirFoto,
                        habilitado = !uiState.leyendoTarjeta,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            TarjetaSeccion(
                titulo = "Datos de la tarjeta",
                subtitulo = "Solo guardamos la marca y los 4 últimos números. Nunca el número completo ni el código de seguridad."
            ) {
                SelectorSegmentado(
                    opciones = listOf(MedioPago.DEBITO, MedioPago.CREDITO),
                    seleccionada = uiState.medioPago,
                    onSeleccionar = onMedioPagoSeleccionado,
                    textoDe = { if (it == MedioPago.CREDITO) "Crédito" else "Débito" }
                )
                CamposTarjeta(
                    numero = uiState.numero,
                    onNumeroCambia = onNumeroCambia,
                    titular = uiState.titular,
                    onTitularCambia = onTitularCambia,
                    vencimiento = uiState.vencimiento,
                    onVencimientoCambia = onVencimientoCambia,
                    cvv = uiState.cvv,
                    onCvvCambia = onCvvCambia,
                    errorNumero = uiState.errorNumero,
                    errorTitular = uiState.errorTitular,
                    errorVencimiento = uiState.errorVencimiento,
                    errorCvv = uiState.errorCvv
                )
            }
            MensajeAnimado(texto = uiState.errorTarjeta)

            BotonPrincipal(
                texto = stringResource(R.string.btn_guardar_tarjeta),
                onClick = onGuardar,
                icono = R.drawable.ic_check,
                modifier = Modifier.fillMaxWidth()
            )
            BotonSecundario(
                texto = stringResource(R.string.btn_cancelar),
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AgregarTarjetaPreview() {
    PagoFlexTheme(modoOscuro = false) {
        AgregarTarjetaContent(
            uiState = TarjetaUiState(numero = "5555555555554444", titular = "Camila Rojas", vencimiento = "1129"),
            onMedioPagoSeleccionado = {}, onNumeroCambia = {}, onTitularCambia = {},
            onVencimientoCambia = {}, onCvvCambia = {}, onGuardar = {}
        )
    }
}
