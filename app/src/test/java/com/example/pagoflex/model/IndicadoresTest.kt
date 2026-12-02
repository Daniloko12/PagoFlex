package com.example.pagoflex.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class IndicadoresTest {
    @Test
    fun formatoValorIndicador_usaPuntosDeMilesYDosDecimales() {
        assertEquals("${formatoPesos(39_870)},45", formatoValorIndicador(39_870.45))
    }

    @Test
    fun formatoValorIndicador_completaElSegundoDecimal() {
        assertEquals("${formatoPesos(945)},10", formatoValorIndicador(945.1))
    }

    @Test
    fun fechaIndicador_formatoIsoDeLaApi_devuelveElDia() {
        assertEquals(LocalDate.of(2026, 12, 1), fechaIndicador("2026-12-01T03:00:00.000Z"))
    }

    @Test
    fun fechaIndicador_sinFechaOMalEscrita_devuelveNull() {
        assertNull(fechaIndicador(null))
        assertNull(fechaIndicador("ayer"))
    }

    @Test
    fun disponibles_omiteLosIndicadoresQueNoLlegaron() {
        val indicadores = IndicadoresDelDia(null, IndicadorEconomico("UF", 39_870.45), null, IndicadorEconomico("UTM", 69_265.0))

        assertEquals(listOf("UF", "UTM"), indicadores.disponibles.map { it.nombre })
    }
}
