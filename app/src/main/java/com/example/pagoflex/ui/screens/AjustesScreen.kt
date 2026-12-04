package com.example.pagoflex.ui.screens

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pagoflex.R
import com.example.pagoflex.model.AcercaDePagoFlex
import com.example.pagoflex.model.AjustesApp
import com.example.pagoflex.model.Apariencia
import com.example.pagoflex.model.TamanoLetra
import com.example.pagoflex.model.TemaColor
import com.example.pagoflex.ui.components.BotonSecundario
import com.example.pagoflex.ui.components.FilaDato
import com.example.pagoflex.ui.components.GrupoRadio
import com.example.pagoflex.ui.components.SelectorSegmentado
import com.example.pagoflex.ui.components.TarjetaSeccion
import com.example.pagoflex.ui.theme.Dimens
import com.example.pagoflex.ui.theme.PagoFlexTheme
import com.example.pagoflex.ui.theme.coloresMuestra

@Composable
fun AjustesScreen(
    ajustes: AjustesApp,
    modoOscuro: Boolean,
    onCambiarTema: (TemaColor) -> Unit,
    onCambiarApariencia: (Apariencia) -> Unit,
    onCambiarTamanoLetra: (TamanoLetra) -> Unit,
    onRestablecer: () -> Unit,
    menu: MenuSesion = MenuSesion(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val context = LocalContext.current
    val version = remember { versionDeLaApp(context) }
    var confirmarRestablecer by remember { mutableStateOf(false) }

    if (confirmarRestablecer) {
        AlertDialog(
            onDismissRequest = { confirmarRestablecer = false },
            icon = { Icon(painterResource(R.drawable.ic_actualizar), contentDescription = null) },
            title = { Text("¿Restablecer ajustes?") },
            text = { Text("Vuelven el tema Esmeralda, el modo oscuro y la letra normal.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarRestablecer = false
                    onRestablecer()
                }) { Text("Restablecer") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarRestablecer = false }) {
                    Text(stringResource(R.string.dialogo_cancelar))
                }
            }
        )
    }

    PantallaPrincipal(
        titulo = stringResource(R.string.titulo_ajustes),
        menu = menu,
        snackbarHostState = snackbarHostState
    ) { innerPadding ->
        AjustesContent(
            ajustes = ajustes,
            modoOscuro = modoOscuro,
            version = version,
            onCambiarTema = onCambiarTema,
            onCambiarApariencia = onCambiarApariencia,
            onCambiarTamanoLetra = onCambiarTamanoLetra,
            onRestablecer = { confirmarRestablecer = true },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}

@Composable
fun AjustesContent(
    ajustes: AjustesApp,
    modoOscuro: Boolean,
    version: String?,
    onCambiarTema: (TemaColor) -> Unit,
    onCambiarApariencia: (Apariencia) -> Unit,
    onCambiarTamanoLetra: (TamanoLetra) -> Unit,
    onRestablecer: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(Dimens.espacioPantalla),
        verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
    ) {
        item {
            TarjetaSeccion(
                titulo = "Tema de color",
                subtitulo = "Cambia el color de botones, encabezados y tarjetas"
            ) {
                Column(modifier = Modifier.selectableGroup()) {
                    TemaColor.entries.forEach { tema ->
                        OpcionTema(
                            tema = tema,
                            seleccionado = tema == ajustes.tema,
                            modoOscuro = modoOscuro,
                            onClick = { onCambiarTema(tema) }
                        )
                    }
                }
            }
        }

        item {
            TarjetaSeccion(titulo = "Apariencia") {
                GrupoRadio(
                    opciones = Apariencia.entries,
                    seleccionada = ajustes.apariencia,
                    onSeleccionar = onCambiarApariencia,
                    textoDe = { it.etiqueta }
                )
            }
        }

        item {
            TarjetaSeccion(titulo = "Tamaño de letra") {
                SelectorSegmentado(
                    opciones = TamanoLetra.entries,
                    seleccionada = ajustes.tamanoLetra,
                    onSeleccionar = onCambiarTamanoLetra,
                    textoDe = { it.etiqueta }
                )
                Text(
                    text = "Así se ve el texto en toda la app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            TarjetaSeccion(
                titulo = "Restablecer ajustes",
                subtitulo = "Tema Esmeralda, modo oscuro y letra normal"
            ) {
                BotonSecundario(
                    texto = "Restablecer ajustes",
                    onClick = onRestablecer,
                    icono = R.drawable.ic_actualizar,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            TarjetaSeccion(
                titulo = "Acerca de PagoFlex",
                subtitulo = AcercaDePagoFlex.textoVersion(version)
            ) {
                FilaDato("Equipo", AcercaDePagoFlex.textoEquipo)
                FilaDato("Asignatura", AcercaDePagoFlex.ASIGNATURA)
                FilaDato("Institución", "${AcercaDePagoFlex.INSTITUCION} · ${AcercaDePagoFlex.ANIO}")
            }
        }
    }
}

@Composable
private fun OpcionTema(
    tema: TemaColor,
    seleccionado: Boolean,
    modoOscuro: Boolean,
    onClick: () -> Unit
) {
    val (principal, contenedor) = coloresMuestra(tema, modoOscuro)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radioCampo))
            .selectable(selected = seleccionado, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = Dimens.espacioChico, horizontal = Dimens.espacioMini),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(contenedor)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(principal)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tema.etiqueta,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (seleccionado) FontWeight.SemiBold else FontWeight.Normal
            )
            Text(
                text = tema.descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        RadioButton(selected = seleccionado, onClick = null)
    }
}

private fun versionDeLaApp(context: Context): String? = try {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName
} catch (e: PackageManager.NameNotFoundException) {
    null
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AjustesPreview() {
    PagoFlexTheme(modoOscuro = false, tema = TemaColor.OCEANO) {
        AjustesContent(
            ajustes = AjustesApp(tema = TemaColor.OCEANO, apariencia = Apariencia.CLARO),
            modoOscuro = false,
            version = "1.0",
            onCambiarTema = {},
            onCambiarApariencia = {},
            onCambiarTamanoLetra = {},
            onRestablecer = {}
        )
    }
}
