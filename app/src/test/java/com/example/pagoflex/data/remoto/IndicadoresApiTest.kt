package com.example.pagoflex.data.remoto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class IndicadoresApiTest {
    private fun indicador(codigo: String, fecha: String, valor: Double?) =
        IndicadorMindicador(codigo, codigo, "Pesos", fecha, valor)

    private fun serie(codigo: String, vararg valores: Pair<String, Double?>) =
        SerieMindicador(codigo, codigo, valores.map { (fecha, valor) -> ValorSerie(fecha, valor) })

    private val deHoy = RespuestaMindicador(
        "2026-12-04T15:00:00.000Z",
        indicador("uf", "2026-12-04T03:00:00.000Z", 41_467.45),
        indicador("dolar", "2026-12-04T03:00:00.000Z", 1_026.10),
        indicador("utm", "2026-12-01T03:00:00.000Z", 72_802.0)
    )

    private val serieUf = serie(
        "uf",
        "2026-12-09T03:00:00.000Z" to 41_490.10,
        "2026-12-04T03:00:00.000Z" to 41_467.45,
        "2026-12-03T03:00:00.000Z" to 41_459.20
    )

    @Test
    fun aIndicadores_muestraLosTresValoresConSuFechaYSinVariacion() {
        val indicadores = deHoy.aIndicadores()

        assertEquals(LocalDate.of(2026, 12, 4), indicadores.fecha)
        assertEquals(listOf("UF", "Dólar", "UTM"), indicadores.disponibles.map { it.nombre })
        assertEquals(LocalDate.of(2026, 12, 1), indicadores.utm!!.fecha)
        assertNull(indicadores.uf!!.valorAnterior)
    }

    @Test
    fun conValoresAnteriores_conSerie_usaElValorAnteriorAlDeHoy() {
        val indicadores = deHoy.aIndicadores().conValoresAnteriores(mapOf("uf" to serieUf))

        assertEquals(41_459.20, indicadores.uf!!.valorAnterior!!, 0.0)
    }

    @Test
    fun conValoresAnteriores_unaSerieQueNoLlego_dejaEseIndicadorSinVariacion() {
        val indicadores = deHoy.aIndicadores().conValoresAnteriores(mapOf("uf" to serieUf, "dolar" to null))

        val dolar = indicadores.dolar!!
        assertEquals(1_026.10, dolar.valor, 0.0)
        assertNull(dolar.valorAnterior)
    }

    @Test
    fun aIndicadores_indicadorSinValor_quedaFueraDeLaLista() {
        val sinDolar = RespuestaMindicador("2026-12-04T15:00:00.000Z", deHoy.uf, indicador("dolar", "2026-12-04T03:00:00.000Z", null), null)

        assertEquals(listOf("UF"), sinDolar.aIndicadores().disponibles.map { it.nombre })
    }

    @Test
    fun valorAnteriorA_ignoraFechasFuturasYElMismoDia() {
        val anterior = serieUf.valorAnteriorA(LocalDate.of(2026, 12, 4))

        assertEquals(41_459.20, anterior!!, 0.0)
    }

    @Test
    fun valorAnteriorA_utmMensual_tomaElMesAnterior() {
        val serieUtm = serie("utm", "2026-12-01T03:00:00.000Z" to 72_802.0, "2026-11-01T03:00:00.000Z" to 72_440.0)

        assertEquals(72_440.0, serieUtm.valorAnteriorA(LocalDate.of(2026, 12, 1))!!, 0.0)
    }

    @Test
    fun valorAnteriorA_sinSerieOSinFecha_devuelveNull() {
        assertNull((null as SerieMindicador?).valorAnteriorA(LocalDate.of(2026, 12, 4)))
        assertNull(serieUf.valorAnteriorA(null))
        assertNull(serie("uf", "2026-12-05T03:00:00.000Z" to 41_470.0).valorAnteriorA(LocalDate.of(2026, 12, 4)))
    }
}
