package com.example.pagoflex.model

import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException

data class IndicadorEconomico(
    val nombre: String,
    val valor: Double
)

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

const val MENSAJE_SIN_INDICADORES = "No pudimos traer los indicadores del día. Revisa tu conexión a internet."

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
