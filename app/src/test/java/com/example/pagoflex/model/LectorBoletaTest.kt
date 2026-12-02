package com.example.pagoflex.model

import com.example.pagoflex.soporte.Empresas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LectorBoletaTest {
    private val empresas = DatosAnexo9.empresas
    private val hoy = DatosAnexo9.FECHA_HOY

    @Test
    fun montosEn_conSignoPeso_leeElMontoConPuntos() {
        assertEquals(listOf(45_990), montosEn("Total a pagar: $45.990"))
    }

    @Test
    fun montosEn_sinSignoPeso_soloLoLeeJuntoAUnaPalabraClave() {
        assertEquals(listOf(45_990), montosEn("Total 45990", conPalabraClave = true))
        assertTrue(montosEn("Total 45990").isEmpty())
    }

    @Test
    fun fechasEn_formatoNumerico_leeLaFecha() {
        assertEquals(listOf(LocalDate.of(2026, 11, 15)), fechasEn("Vence: 15/11/2026"))
    }

    @Test
    fun fechasEn_anioConDosDigitos_loCompleta() {
        assertEquals(listOf(LocalDate.of(2026, 11, 15)), fechasEn("15-11-26"))
    }

    @Test
    fun fechasEn_fechaEnPalabras_laEntiende() {
        assertEquals(listOf(LocalDate.of(2026, 11, 5)), fechasEn("Pagar hasta el 5 de noviembre de 2026"))
    }

    @Test
    fun fechasEn_fechaQueNoExiste_laDescarta() {
        assertTrue(fechasEn("31/02/2026").isEmpty())
    }

    @Test
    fun empresaEnTexto_porNombre_laReconoce() {
        assertEquals(Empresas.CLUB_LOS_HALCONES, empresaEnTexto("CLUB LOS HALCONES - Tesorería", empresas)?.idEmpresa)
    }

    @Test
    fun empresaEnTexto_porRut_laReconoce() {
        assertEquals(Empresas.CLUB_LOS_HALCONES, empresaEnTexto("RUT 65.398.412-K", empresas)?.idEmpresa)
    }

    @Test
    fun empresaEnTexto_desconocida_devuelveNull() {
        assertNull(empresaEnTexto("Ferretería El Tornillo", empresas))
    }

    @Test
    fun leerBoleta_completa_obtieneMontoVencimientoEmpresaYConcepto() {
        val texto = "Club Deportivo Los Halcones\nCuota social noviembre\nTotal a pagar: $15.000\nVencimiento: 05/11/2026"

        val lectura = leerBoleta(texto, empresas, hoy)

        assertEquals(LecturaBoleta(15_000, LocalDate.of(2026, 11, 5), Empresas.CLUB_LOS_HALCONES, "Boleta de noviembre 2026"), lectura)
    }

    @Test
    fun leerBoleta_montoEnLaLineaSiguiente_loEncuentra() {
        val lectura = leerBoleta("TOTAL A PAGAR\n$ 86.400", empresas, hoy)

        assertEquals(86_400, lectura.monto)
    }

    @Test
    fun leerBoleta_sinPalabrasClave_usaElMayorMontoYLaFechaFutura() {
        val texto = "Cuota social $15.000\nRecargo $2.000\nPeriodo 01/09/2026 al 31/10/2026"

        val lectura = leerBoleta(texto, empresas, hoy)

        assertEquals(15_000, lectura.monto)
        assertEquals(LocalDate.of(2026, 10, 31), lectura.vencimiento)
    }

    @Test
    fun leerBoleta_soloConLaEmpresa_proponeUnConceptoConSuNombre() {
        val lectura = leerBoleta("Plaza Oriente", empresas, hoy)

        assertEquals("Boleta Plaza Oriente", lectura.concepto)
    }

    @Test
    fun leerBoleta_textoVacio_noEncuentraNada() {
        assertEquals(LecturaBoleta(), leerBoleta("  \n ", empresas, hoy))
    }

    @Test
    fun mensajeLectura_sinLectura_pideCompletarAMano() {
        assertEquals("No pudimos leer la foto. Completa los datos a mano.", mensajeLectura(null, empresas))
    }

    @Test
    fun mensajeLectura_sinDatos_sugiereMasLuz() {
        assertEquals(
            "No encontramos el monto ni la fecha en la foto. Prueba con más luz o escríbelos a mano.",
            mensajeLectura(LecturaBoleta(), empresas)
        )
    }

    @Test
    fun mensajeLectura_conDatos_resumeLoQueLeyo() {
        val lectura = LecturaBoleta(45_990, LocalDate.of(2026, 11, 15), Empresas.CLUB_LOS_HALCONES)

        assertEquals(
            "Leímos monto ${formatoPesos(45_990)}, vence el 15-11-2026, Club Los Halcones. Revisa los datos antes de agregar.",
            mensajeLectura(lectura, empresas)
        )
    }
}
