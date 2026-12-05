package com.example.pagoflex.viewmodel

import com.example.pagoflex.model.EstadoIndicadores
import com.example.pagoflex.model.IndicadorEconomico
import com.example.pagoflex.model.IndicadoresDelDia
import com.example.pagoflex.model.MENSAJE_SIN_INDICADORES
import com.example.pagoflex.soporte.ReglaCorrutinas
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import java.time.LocalDate

class IndicadoresViewModelTest {
    @get:Rule
    val corrutinas = ReglaCorrutinas()

    private val indicadoresDeHoy = IndicadoresDelDia(
        fecha = LocalDate.of(2026, 12, 4),
        uf = IndicadorEconomico("UF", 41_467.45),
        dolar = IndicadorEconomico("Dólar", 1_026.10),
        utm = IndicadorEconomico("UTM", 72_802.0)
    )

    private val conVariacion = indicadoresDeHoy.copy(uf = indicadoresDeHoy.uf!!.copy(valorAnterior = 41_459.20))

    private val sinVariacion: suspend (IndicadoresDelDia) -> IndicadoresDelDia = { it }

    @Test
    fun alCrearse_conRespuestaDeLaApi_quedaListoConLosTresIndicadores() {
        val viewModel = IndicadoresViewModel(obtenerIndicadores = { indicadoresDeHoy }, agregarVariacion = sinVariacion)

        assertEquals(EstadoIndicadores.Listo(indicadoresDeHoy), viewModel.estado.value)
    }

    @Test
    fun alCrearse_conVariacionDisponible_laAgregaALosValores() {
        val viewModel = IndicadoresViewModel(obtenerIndicadores = { indicadoresDeHoy }, agregarVariacion = { conVariacion })

        assertEquals(EstadoIndicadores.Listo(conVariacion), viewModel.estado.value)
    }

    @Test
    fun alCrearse_siLaVariacionFalla_igualMuestraLosValores() {
        val viewModel = IndicadoresViewModel(
            obtenerIndicadores = { indicadoresDeHoy },
            agregarVariacion = { throw IOException("Demasiadas consultas") }
        )

        assertEquals(EstadoIndicadores.Listo(indicadoresDeHoy), viewModel.estado.value)
    }

    @Test
    fun alCrearse_sinInternet_muestraElMensajeDeError() {
        val viewModel = IndicadoresViewModel(obtenerIndicadores = { throw IOException("Sin internet") }, agregarVariacion = sinVariacion)

        assertEquals(EstadoIndicadores.Error(MENSAJE_SIN_INDICADORES), viewModel.estado.value)
    }

    @Test
    fun alCrearse_conRespuestaSinValores_muestraElMensajeDeError() {
        val viewModel = IndicadoresViewModel(obtenerIndicadores = { IndicadoresDelDia(null, null, null, null) }, agregarVariacion = sinVariacion)

        assertEquals(EstadoIndicadores.Error(MENSAJE_SIN_INDICADORES), viewModel.estado.value)
    }

    @Test
    fun cargar_despuesDeUnError_reintentaYQuedaListo() {
        var intentos = 0
        val viewModel = IndicadoresViewModel(
            obtenerIndicadores = {
                intentos++
                if (intentos == 1) throw IOException("Sin internet") else indicadoresDeHoy
            },
            agregarVariacion = sinVariacion
        )

        viewModel.cargar()

        assertEquals(2, intentos)
        assertEquals(EstadoIndicadores.Listo(indicadoresDeHoy), viewModel.estado.value)
    }
}
