package com.example.pagoflex.data.remoto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class IndicadoresApiTest {
    private fun serie(codigo: String, vararg valores: Pair<String, Double?>) =
        SerieMindicador(codigo, codigo, valores.map { (fecha, valor) -> ValorSerie(fecha, valor) })

    private val uf = serie("uf", "2026-12-04T03:00:00.000Z" to 41_467.45, "2026-12-03T03:00:00.000Z" to 41_459.20)
    private val dolar = serie("dolar", "2026-12-03T03:00:00.000Z" to 1_031.85, "2026-12-04T03:00:00.000Z" to 1_026.10)
    private val utm = serie("utm", "2026-12-01T03:00:00.000Z" to 72_802.0)

    @Test
    fun aIndicador_tomaElValorMasRecienteYElAnterior() {
        val indicador = uf.aIndicador("UF")

        assertEquals(41_467.45, indicador!!.valor, 0.0)
        assertEquals(41_459.20, indicador.valorAnterior!!, 0.0)
    }

    @Test
    fun aIndicador_serieDesordenada_laOrdenaPorFecha() {
        val indicador = dolar.aIndicador("Dólar")

        assertEquals(1_026.10, indicador!!.valor, 0.0)
        assertEquals(1_031.85, indicador.valorAnterior!!, 0.0)
    }

    @Test
    fun aIndicador_conUnSoloValor_quedaSinValorAnterior() {
        assertNull(utm.aIndicador("UTM")!!.valorAnterior)
    }

    @Test
    fun aIndicador_serieVaciaOSinValores_noHayIndicador() {
        assertNull(SerieMindicador("uf", "UF", null).aIndicador("UF"))
        assertNull(serie("uf", "2026-12-04T03:00:00.000Z" to null).aIndicador("UF"))
    }

    @Test
    fun indicadoresDesde_lasTresSeries_armaLosIndicadoresConLaFechaMasReciente() {
        val indicadores = indicadoresDesde(uf, dolar, utm)

        assertEquals(LocalDate.of(2026, 12, 4), indicadores.fecha)
        assertEquals(listOf("UF", "Dólar", "UTM"), indicadores.disponibles.map { it.nombre })
    }

    @Test
    fun indicadoresDesde_unaSerieQueNoLlego_quedaFuera() {
        val indicadores = indicadoresDesde(uf, null, utm)

        assertEquals(listOf("UF", "UTM"), indicadores.disponibles.map { it.nombre })
    }

    @Test
    fun indicadoresDesde_ningunaSerie_noTieneFechaNiIndicadores() {
        val indicadores = indicadoresDesde(null, null, null)

        assertNull(indicadores.fecha)
        assertEquals(0, indicadores.disponibles.size)
    }
}
