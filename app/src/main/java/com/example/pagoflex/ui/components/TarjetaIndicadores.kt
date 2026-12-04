package com.example.pagoflex.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pagoflex.model.EstadoIndicadores
import com.example.pagoflex.model.IndicadorEconomico
import com.example.pagoflex.model.IndicadoresDelDia
import com.example.pagoflex.model.Tendencia
import com.example.pagoflex.model.formatoFecha
import com.example.pagoflex.model.formatoValorIndicador
import com.example.pagoflex.model.textoVariacion
import com.example.pagoflex.ui.theme.Dimens
import com.example.pagoflex.ui.theme.PagoFlexTheme
import com.example.pagoflex.ui.theme.coloresExtra
import java.time.LocalDate

@Composable
fun TarjetaIndicadores(
    estado: EstadoIndicadores,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    TarjetaSeccion(
        titulo = "Indicadores económicos",
        subtitulo = "Fuente: mindicador.cl",
        modifier = modifier
    ) {
        AnimatedContent(targetState = estado, label = "indicadores") { actual ->
            when (actual) {
                EstadoIndicadores.Cargando -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.espacioChico)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(Dimens.tamanoIcono), strokeWidth = 2.dp)
                    Text(text = "Cargando indicadores…", style = MaterialTheme.typography.bodyMedium)
                }
                is EstadoIndicadores.Listo -> Column(verticalArrangement = Arrangement.spacedBy(Dimens.espacioChico)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        actual.indicadores.disponibles.forEach { ValorIndicador(it) }
                    }
                    actual.indicadores.fecha?.let {
                        Text(
                            text = "Valores al ${formatoFecha(it)} · variación respecto del valor anterior",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                is EstadoIndicadores.Error -> Column {
                    TarjetaMensaje(texto = actual.mensaje)
                    TextButton(onClick = onReintentar) { Text("Reintentar") }
                }
            }
        }
    }
}

@Composable
private fun ValorIndicador(indicador: IndicadorEconomico) {
    Column(modifier = Modifier.padding(end = Dimens.espacioChico)) {
        Text(
            text = indicador.nombre,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = formatoValorIndicador(indicador.valor),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        textoVariacion(indicador)?.let { variacion ->
            Text(
                text = variacion,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = when (indicador.tendencia) {
                    Tendencia.SUBE -> MaterialTheme.coloresExtra.exito
                    Tendencia.BAJA -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TarjetaIndicadoresPreview() {
    PagoFlexTheme {
        TarjetaIndicadores(
            estado = EstadoIndicadores.Listo(
                IndicadoresDelDia(
                    fecha = LocalDate.of(2026, 12, 1),
                    uf = IndicadorEconomico("UF", 41_467.45, 41_459.20),
                    dolar = IndicadorEconomico("Dólar", 1_026.10, 1_031.85),
                    utm = IndicadorEconomico("UTM", 72_802.0, 72_802.0)
                )
            ),
            onReintentar = {}
        )
    }
}
