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

    @Test
    fun tendencia_valorMayorQueElAnterior_sube() {
        val uf = IndicadorEconomico("UF", 41_467.45, 41_459.20)

        assertEquals(Tendencia.SUBE, uf.tendencia)
        assertEquals("▲ 0,02 %", textoVariacion(uf))
    }

    @Test
    fun tendencia_valorMenorQueElAnterior_baja() {
        val dolar = IndicadorEconomico("Dólar", 1_026.10, 1_031.85)

        assertEquals(Tendencia.BAJA, dolar.tendencia)
        assertEquals("▼ 0,56 %", textoVariacion(dolar))
    }

    @Test
    fun tendencia_mismoValor_quedaIgual() {
        val utm = IndicadorEconomico("UTM", 72_802.0, 72_802.0)

        assertEquals(Tendencia.IGUAL, utm.tendencia)
        assertEquals("= 0,00 %", textoVariacion(utm))
    }

    @Test
    fun variacion_sinValorAnterior_noSeMuestra() {
        val utm = IndicadorEconomico("UTM", 72_802.0)

        assertNull(utm.tendencia)
        assertNull(textoVariacion(utm))
    }
}
