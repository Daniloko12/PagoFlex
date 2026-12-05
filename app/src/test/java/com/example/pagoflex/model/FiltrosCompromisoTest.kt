package com.example.pagoflex.model

import com.example.pagoflex.soporte.Compromisos
import com.example.pagoflex.soporte.Empresas
import com.example.pagoflex.soporte.Personas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FiltrosCompromisoTest {
    private val datos = BaseDatos()
    private val hoy = datos.fechaHoy
    private val arriendo = datos.compromisoPorId(Compromisos.ARRIENDO_CAMILA)!!
    private val creditoPendiente = datos.compromisoPorId(Compromisos.CREDITO_PENDIENTE_CAMILA)!!

    @Test
    fun cantidadActivos_filtrosPorDefecto_esCero() {
        assertEquals(0, FiltrosCompromiso().cantidadActivos)
    }

    @Test
    fun cantidadActivos_conLosTresFiltrosCambiados_esTres() {
        val filtros = FiltrosCompromiso(FiltroEstado.PAGADOS, Empresas.CLUB_LOS_HALCONES, FiltroVencimiento.ESTE_MES)

        assertEquals(3, filtros.cantidadActivos)
    }

    @Test
    fun cumpleVencimiento_proximos7Dias_incluyeSoloLaSemanaQueViene() {
        assertTrue(cumpleVencimiento(arriendo, FiltroVencimiento.PROXIMOS_7_DIAS, hoy))
        assertFalse(cumpleVencimiento(creditoPendiente, FiltroVencimiento.PROXIMOS_7_DIAS, hoy))
    }

    @Test
    fun cumpleVencimiento_yaVencio_soloFechasAnterioresAHoy() {
        val cuotaVencida = datos.compromisoPorId(Compromisos.CUOTA_SOCIAL_VENCIDA_CAMILA)!!

        assertTrue(cumpleVencimiento(cuotaVencida, FiltroVencimiento.YA_VENCIO, hoy))
        assertFalse(cumpleVencimiento(arriendo, FiltroVencimiento.YA_VENCIO, hoy))
    }

    @Test
    fun cumpleVencimiento_esteMesYProximoMes_comparanElMes() {
        val deNoviembre = arriendo.copy(fechaVencimiento = LocalDate.of(2026, 11, 10))

        assertTrue(cumpleVencimiento(creditoPendiente, FiltroVencimiento.ESTE_MES, hoy))
        assertTrue(cumpleVencimiento(deNoviembre, FiltroVencimiento.PROXIMO_MES, hoy))
        assertTrue(cumpleVencimiento(deNoviembre, FiltroVencimiento.CUALQUIERA, hoy))
    }

    @Test
    fun compromisosFiltrados_porDefecto_muestraLoQueFaltaPagarOrdenado() {
        val filtrados = datos.compromisosFiltrados(Personas.CAMILA, FiltrosCompromiso())

        assertEquals(listOf(102, 101, 103, 105), filtrados.map { it.idCompromiso })
    }

    @Test
    fun compromisosFiltrados_pagadosDeUnaEmpresa_soloEsos() {
        val filtros = FiltrosCompromiso(estado = FiltroEstado.PAGADOS, idEmpresa = Empresas.CLUB_LOS_HALCONES)

        val filtrados = datos.compromisosFiltrados(Personas.CAMILA, filtros)

        assertEquals(listOf(64, 90), filtrados.map { it.idCompromiso })
    }
}
