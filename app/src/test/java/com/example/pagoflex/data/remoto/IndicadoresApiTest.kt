package com.example.pagoflex.data.remoto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class IndicadoresApiTest {
    private fun indicador(codigo: String, valor: Double?) =
        IndicadorMindicador(codigo, codigo, "Pesos", "2026-12-01T03:00:00.000Z", valor)

    @Test
    fun aIndicadores_respuestaCompleta_traduceLosTresValoresYLaFecha() {
        val respuesta = RespuestaMindicador("2026-12-01T03:00:00.000Z", indicador("uf", 39_870.45), indicador("dolar", 945.12), indicador("utm", 69_265.0))

        val indicadores = respuesta.aIndicadores()

        assertEquals(LocalDate.of(2026, 12, 1), indicadores.fecha)
        assertEquals(listOf("UF", "Dólar", "UTM"), indicadores.disponibles.map { it.nombre })
        assertEquals(945.12, indicadores.dolar!!.valor, 0.0)
    }

    @Test
    fun aIndicadores_indicadorSinValor_quedaFueraDeLaLista() {
        val respuesta = RespuestaMindicador("2026-12-01T03:00:00.000Z", indicador("uf", 39_870.45), indicador("dolar", null), null)

        val indicadores = respuesta.aIndicadores()

        assertEquals(listOf("UF"), indicadores.disponibles.map { it.nombre })
    }

    @Test
    fun aIndicadores_fechaConFormatoDesconocido_quedaSinFecha() {
        val respuesta = RespuestaMindicador("01-12-2026", null, null, null)

        val indicadores = respuesta.aIndicadores()

        assertNull(indicadores.fecha)
    }
}
