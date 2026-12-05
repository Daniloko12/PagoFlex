package com.example.pagoflex.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class CodigoRecuperacionTest {
    private val ahora = LocalDateTime.of(2026, 10, 6, 10, 0)
    private val codigo = nuevoCodigoRecuperacion(idUsuario = 1, codigo = "123456", ahora = ahora)

    @Test
    fun generarCodigo_siempreTieneSeisNumeros() {
        val generados = (1..50).map { generarCodigoRecuperacion() }

        assertTrue(generados.all { it.length == 6 && it.all(Char::isDigit) })
    }

    @Test
    fun nuevoCodigo_venceEnDiezMinutosYNoGuardaElCodigoEnClaro() {
        assertEquals(ahora.plusMinutes(10), codigo.fechaExpiracion)
        assertFalse(codigo.codigoHash.contains("123456"))
    }

    @Test
    fun revisarCodigo_correctoYVigente_esCorrecto() {
        assertEquals(ResultadoCodigo.CORRECTO, revisarCodigo(codigo, "123456", ahora.plusMinutes(5)))
    }

    @Test
    fun revisarCodigo_distinto_esIncorrecto() {
        assertEquals(ResultadoCodigo.INCORRECTO, revisarCodigo(codigo, "654321", ahora))
    }

    @Test
    fun revisarCodigo_despuesDeDiezMinutos_estaVencido() {
        assertEquals(ResultadoCodigo.VENCIDO, revisarCodigo(codigo, "123456", ahora.plusMinutes(11)))
    }

    @Test
    fun revisarCodigo_conTresIntentosFallidos_yaNoTieneIntentos() {
        assertEquals(ResultadoCodigo.SIN_INTENTOS, revisarCodigo(codigo.copy(intentos = 3), "123456", ahora))
    }

    @Test
    fun revisarCodigo_usadoOInexistente_noHayCodigo() {
        assertEquals(ResultadoCodigo.SIN_CODIGO, revisarCodigo(codigo.copy(usado = true), "123456", ahora))
        assertEquals(ResultadoCodigo.SIN_CODIGO, revisarCodigo(null, "123456", ahora))
    }

    @Test
    fun mensajeCodigo_correcto_noMuestraMensaje() {
        assertNull(mensajeCodigo(ResultadoCodigo.CORRECTO))
    }

    @Test
    fun mensajeCodigo_incorrecto_cuentaLosIntentosQueQuedan() {
        assertEquals("El código no es correcto. Te quedan 2 intentos.", mensajeCodigo(ResultadoCodigo.INCORRECTO, 2))
        assertEquals("El código no es correcto. Te queda 1 intento.", mensajeCodigo(ResultadoCodigo.INCORRECTO, 1))
        assertEquals(
            "El código no es correcto y ya no te quedan intentos. Solicita un código nuevo.",
            mensajeCodigo(ResultadoCodigo.INCORRECTO, 0)
        )
    }

    @Test
    fun mensajeCodigo_vencidoOSinIntentos_pideUnCodigoNuevo() {
        assertEquals("El código venció: dura 10 minutos. Solicita uno nuevo.", mensajeCodigo(ResultadoCodigo.VENCIDO))
        assertEquals("Superaste los 3 intentos. Solicita un código nuevo.", mensajeCodigo(ResultadoCodigo.SIN_INTENTOS))
    }

    @Test
    fun errorFormatoCodigo_vacio_loPide() {
        assertEquals("Ingresa el código que te enviamos", errorFormatoCodigo(""))
    }

    @Test
    fun errorFormatoCodigo_conLetras_avisaQueSonSeisNumeros() {
        assertEquals("El código tiene 6 números", errorFormatoCodigo("12a456"))
    }

    @Test
    fun errorFormatoCodigo_seisNumeros_esValido() {
        assertNull(errorFormatoCodigo("123456"))
    }
}
