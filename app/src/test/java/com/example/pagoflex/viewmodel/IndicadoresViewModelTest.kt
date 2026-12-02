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
        fecha = LocalDate.of(2026, 12, 1),
        uf = IndicadorEconomico("UF", 39_870.45),
        dolar = IndicadorEconomico("Dólar", 945.12),
        utm = IndicadorEconomico("UTM", 69_265.0)
    )

    @Test
    fun alCrearse_conRespuestaDeLaApi_quedaListoConLosTresIndicadores() {
        val viewModel = IndicadoresViewModel { indicadoresDeHoy }

        assertEquals(EstadoIndicadores.Listo(indicadoresDeHoy), viewModel.estado.value)
    }

    @Test
    fun alCrearse_sinInternet_muestraElMensajeDeError() {
        val viewModel = IndicadoresViewModel { throw IOException("Sin internet") }

        assertEquals(EstadoIndicadores.Error(MENSAJE_SIN_INDICADORES), viewModel.estado.value)
    }

    @Test
    fun alCrearse_conRespuestaSinValores_muestraElMensajeDeError() {
        val viewModel = IndicadoresViewModel { IndicadoresDelDia(null, null, null, null) }

        assertEquals(EstadoIndicadores.Error(MENSAJE_SIN_INDICADORES), viewModel.estado.value)
    }

    @Test
    fun cargar_despuesDeUnError_reintentaYQuedaListo() {
        var intentos = 0
        val viewModel = IndicadoresViewModel {
            intentos++
            if (intentos == 1) throw IOException("Sin internet") else indicadoresDeHoy
        }

        viewModel.cargar()

        assertEquals(2, intentos)
        assertEquals(EstadoIndicadores.Listo(indicadoresDeHoy), viewModel.estado.value)
    }
}
