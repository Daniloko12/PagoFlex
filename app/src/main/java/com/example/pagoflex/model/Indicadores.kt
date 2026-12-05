package com.example.pagoflex.model

import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException

enum class Tendencia { SUBE, BAJA, IGUAL }

data class IndicadorEconomico(
    val nombre: String,
    val valor: Double,
    val valorAnterior: Double? = null,
    val fecha: LocalDate? = null
) {
    val variacion: Double?
        get() = valorAnterior?.takeIf { it != 0.0 }?.let { (valor - it) / it * 100 }

    val tendencia: Tendencia?
        get() = variacion?.let {
            val centesimas = Math.round(it * 100)
            when {
                centesimas > 0 -> Tendencia.SUBE
                centesimas < 0 -> Tendencia.BAJA
                else -> Tendencia.IGUAL
            }
        }
}

data class IndicadoresDelDia(
    val fecha: LocalDate?,
    val uf: IndicadorEconomico?,
    val dolar: IndicadorEconomico?,
    val utm: IndicadorEconomico?
) {
    val disponibles: List<IndicadorEconomico> get() = listOfNotNull(uf, dolar, utm)
}

sealed interface EstadoIndicadores {
    data object Cargando : EstadoIndicadores
    data class Listo(val indicadores: IndicadoresDelDia) : EstadoIndicadores
    data class Error(val mensaje: String) : EstadoIndicadores
}

const val MENSAJE_SIN_INDICADORES = "No se pudieron cargar los indicadores. Revisa la conexión a internet."

fun formatoValorIndicador(valor: Double): String {
    val centavos = Math.round(valor * 100)
    val enteros = formatoPesos(centavos / 100)
    val decimales = (centavos % 100).toString().padStart(2, '0')
    return "$enteros,$decimales"
}

fun fechaIndicador(texto: String?): LocalDate? = try {
    texto?.let { OffsetDateTime.parse(it).toLocalDate() }
} catch (e: DateTimeParseException) {
    null
}

fun textoVariacion(indicador: IndicadorEconomico): String? {
    val variacion = indicador.variacion ?: return null
    val centesimas = Math.abs(Math.round(variacion * 100))
    val numero = "${centesimas / 100},${(centesimas % 100).toString().padStart(2, '0')} %"
    return when (indicador.tendencia) {
        Tendencia.SUBE -> "▲ $numero"
        Tendencia.BAJA -> "▼ $numero"
        else -> "= $numero"
    }
}
