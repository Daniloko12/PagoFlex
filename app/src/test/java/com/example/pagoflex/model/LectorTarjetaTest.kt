package com.example.pagoflex.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.YearMonth

class LectorTarjetaTest {
    private val frenteDeTarjeta = """
        BANCO ESTADO
        DEBIT
        5555 5555 5555 4444
        VALID FROM 08/24 VALID THRU 11/29
        CAMILA ROJAS PEÑA
        mastercard
    """.trimIndent()

    @Test
    fun numeroEnTarjeta_gruposDeCuatro_juntaLosDigitos() {
        assertEquals("5555555555554444", numeroEnTarjeta(frenteDeTarjeta))
    }

    @Test
    fun numeroEnTarjeta_numeroQueNoPasaLuhn_seDescarta() {
        assertNull(numeroEnTarjeta("4111 1111 1111 1112"))
    }

    @Test
    fun vencimientoEnTarjeta_conFechaDesdeYHasta_tomaLaMasLejana() {
        assertEquals(YearMonth.of(2029, 11), vencimientoEnTarjeta(frenteDeTarjeta))
    }

    @Test
    fun vencimientoEnTarjeta_anioConCuatroDigitos_loEntiende() {
        assertEquals(YearMonth.of(2028, 8), vencimientoEnTarjeta("VENCE 08/2028"))
    }

    @Test
    fun titularEnTarjeta_ignoraBancoYTextosDeLaTarjeta() {
        assertEquals("CAMILA ROJAS PEÑA", titularEnTarjeta(frenteDeTarjeta))
    }

    @Test
    fun titularEnTarjeta_sinNombre_devuelveNull() {
        assertNull(titularEnTarjeta("VISA\nDEBIT\n4111 1111 1111 1111"))
    }

    @Test
    fun leerTarjeta_frenteCompleto_leeLosTresDatos() {
        val lectura = leerTarjeta(frenteDeTarjeta)

        assertEquals(LecturaTarjeta("5555555555554444", YearMonth.of(2029, 11), "CAMILA ROJAS PEÑA"), lectura)
    }

    @Test
    fun leerTarjeta_textoSinDatos_noEncuentraNada() {
        assertFalse(leerTarjeta("Foto borrosa").tieneDatos)
    }

    @Test
    fun mensajeLecturaTarjeta_segunLoQueSeLeyo() {
        assertEquals("No pudimos leer la foto. Completa los datos a mano.", mensajeLecturaTarjeta(null))
        assertEquals(
            "No encontramos los datos de la tarjeta. Prueba con más luz o escríbelos a mano.",
            mensajeLecturaTarjeta(LecturaTarjeta())
        )
        assertEquals(
            "Leímos el número terminado en 4444, el vencimiento 11/29 y el titular. Revisa los datos y escribe el código de seguridad.",
            mensajeLecturaTarjeta(leerTarjeta(frenteDeTarjeta))
        )
        assertEquals(
            "Leímos el número terminado en 4444. Revisa los datos y escribe el código de seguridad.",
            mensajeLecturaTarjeta(LecturaTarjeta(numero = "5555555555554444"))
        )
    }
}
