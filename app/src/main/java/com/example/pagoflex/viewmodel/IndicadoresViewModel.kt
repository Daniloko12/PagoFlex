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
    private val obtenerIndicadores: suspend () -> IndicadoresDelDia = { ServicioIndicadores.obtener() }
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoIndicadores>(EstadoIndicadores.Cargando)
    val estado: StateFlow<EstadoIndicadores> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.value = EstadoIndicadores.Cargando
        viewModelScope.launch {
            _estado.value = try {
                val indicadores = obtenerIndicadores()
                if (indicadores.disponibles.isEmpty()) EstadoIndicadores.Error(MENSAJE_SIN_INDICADORES)
                else EstadoIndicadores.Listo(indicadores)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                EstadoIndicadores.Error(MENSAJE_SIN_INDICADORES)
            }
        }
    }
}
