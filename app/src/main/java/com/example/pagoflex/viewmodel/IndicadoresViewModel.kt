package com.example.pagoflex.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pagoflex.data.remoto.ServicioIndicadores
import com.example.pagoflex.model.EstadoIndicadores
import com.example.pagoflex.model.IndicadoresDelDia
import com.example.pagoflex.model.MENSAJE_SIN_INDICADORES
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class IndicadoresViewModel(
    private val obtenerIndicadores: suspend () -> IndicadoresDelDia = { ServicioIndicadores.obtener() },
    private val agregarVariacion: suspend (IndicadoresDelDia) -> IndicadoresDelDia = { ServicioIndicadores.conVariacion(it) }
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoIndicadores>(EstadoIndicadores.Cargando)
    val estado: StateFlow<EstadoIndicadores> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.value = EstadoIndicadores.Cargando
        viewModelScope.launch {
            val deHoy = intentar { obtenerIndicadores() }
            if (deHoy == null || deHoy.disponibles.isEmpty()) {
                _estado.value = EstadoIndicadores.Error(MENSAJE_SIN_INDICADORES)
                return@launch
            }
            _estado.value = EstadoIndicadores.Listo(deHoy)
            _estado.value = EstadoIndicadores.Listo(intentar { agregarVariacion(deHoy) } ?: deHoy)
        }
    }

    private suspend fun <T> intentar(accion: suspend () -> T): T? = try {
        accion()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
}
