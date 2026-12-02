package com.example.pagoflex.data

import com.example.pagoflex.model.SERVIDOR_EMULADOR
import com.example.pagoflex.soporte.PreferenciasEnMemoria
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class SesionPreferenciasTest {
    private val sesion = SesionPreferencias(PreferenciasEnMemoria())

    @Test
    fun leer_sinSesionGuardada_devuelveMenosUno() {
        assertEquals(-1, sesion.leer())
    }

    @Test
    fun guardar_luegoLeer_devuelveElMismoId() {
        sesion.guardar(7)

        assertEquals(7, sesion.leer())
    }

    @Test
    fun borrar_eliminaLaSesionGuardada() {
        sesion.guardar(7)

        sesion.borrar()

        assertEquals(-1, sesion.leer())
    }

    @Test
    fun valoresPorDefecto_modoOscuroYConConexion() {
        assertTrue(sesion.leerModoOscuro())
        assertFalse(sesion.leerSinConexion())
        assertNull(sesion.leerUltimaActualizacion())
    }

    @Test
    fun guardarUltimaActualizacion_seLeeIgual() {
        val fecha = LocalDateTime.of(2026, 10, 6, 8, 30)

        sesion.guardarUltimaActualizacion(fecha)

        assertEquals(fecha, sesion.leerUltimaActualizacion())
    }

    @Test
    fun leerServidor_sinGuardar_usaElDelEmulador() {
        assertEquals(SERVIDOR_EMULADOR, sesion.leerServidor())
    }

    @Test
    fun guardarServidor_soloConIp_agregaEsquemaYPuerto() {
        sesion.guardarServidor("172.20.10.4")

        assertEquals("http://172.20.10.4:8080", sesion.leerServidor())
    }
}
