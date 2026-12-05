package com.example.pagoflex.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pagoflex.R
import com.example.pagoflex.model.fechaDesdeMilisUtc
import com.example.pagoflex.model.formatoFecha
import com.example.pagoflex.model.milisUtcDe
import com.example.pagoflex.model.parsearFecha
import com.example.pagoflex.ui.styles.EstilosCampo
import com.example.pagoflex.ui.theme.Dimens
import com.example.pagoflex.ui.theme.PagoFlexTheme
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoFecha(
    valor: String,
    onValorCambia: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    ayuda: String? = null,
    fechaMinima: LocalDate? = null
) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    val interaccion = remember { MutableInteractionSource() }

    LaunchedEffect(interaccion) {
        interaccion.interactions.collect { if (it is PressInteraction.Release) abierto = true }
    }

    OutlinedTextField(
        value = valor,
        onValueChange = {},
        readOnly = true,
        modifier = modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        leadingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.ic_calendario),
                contentDescription = null,
                modifier = Modifier.size(Dimens.tamanoIcono)
            )
        },
        trailingIcon = {
            IconButton(onClick = { abierto = true }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_editar),
                    contentDescription = "Elegir fecha",
                    modifier = Modifier.size(Dimens.tamanoIcono)
                )
            }
        },
        isError = error != null,
        supportingText = { if (error != null) Text(error) else if (ayuda != null) Text(ayuda) },
        singleLine = true,
        interactionSource = interaccion,
        shape = EstilosCampo.forma,
        colors = EstilosCampo.colores()
    )

    if (abierto) {
        val minimo = fechaMinima?.let { milisUtcDe(it) }
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = parsearFecha(valor)?.let { milisUtcDe(it) } ?: minimo,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = minimo == null || utcTimeMillis >= minimo
                override fun isSelectableYear(year: Int): Boolean = fechaMinima == null || year >= fechaMinima.year
            }
        )
        DatePickerDialog(
            onDismissRequest = { abierto = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        estado.selectedDateMillis?.let { onValorCambia(formatoFecha(fechaDesdeMilisUtc(it))) }
                        abierto = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { abierto = false }) { Text("Cancelar") } }
        ) {
            DatePicker(state = estado)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CampoFechaPreview() {
    PagoFlexTheme {
        CampoFecha(
            valor = "30-11-2026",
            onValorCambia = {},
            etiqueta = "Vencimiento *",
            ayuda = "Toca para elegir la fecha en el calendario",
            modifier = Modifier.padding(16.dp)
        )
    }
}
