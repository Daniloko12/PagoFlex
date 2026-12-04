package com.example.pagoflex.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AjustesTest {

    @Test
    fun ajustesPredeterminados_temaEsmeraldaModoOscuroYLetraNormal() {
        val ajustes = AjustesApp()

        assertEquals(TemaColor.ESMERALDA, ajustes.tema)
        assertEquals(Apariencia.OSCURO, ajustes.apariencia)
        assertEquals(TamanoLetra.NORMAL, ajustes.tamanoLetra)
        assertTrue(ajustes.sonPredeterminados)
    }

    @Test
    fun sonPredeterminados_conOtroTema_esFalso() {
        assertFalse(AjustesApp(tema = TemaColor.OCEANO).sonPredeterminados)
    }

    @Test
    fun usaModoOscuro_aparienciaClara_siempreEsClaro() {
        val ajustes = AjustesApp(apariencia = Apariencia.CLARO)

        assertFalse(ajustes.usaModoOscuro(telefonoEnModoOscuro = true))
    }

    @Test
    fun usaModoOscuro_aparienciaOscura_siempreEsOscuro() {
        val ajustes = AjustesApp(apariencia = Apariencia.OSCURO)

        assertTrue(ajustes.usaModoOscuro(telefonoEnModoOscuro = false))
    }

    @Test
    fun usaModoOscuro_segunElTelefono_sigueAlTelefono() {
        val ajustes = AjustesApp(apariencia = Apariencia.SISTEMA)

        assertTrue(ajustes.usaModoOscuro(telefonoEnModoOscuro = true))
        assertFalse(ajustes.usaModoOscuro(telefonoEnModoOscuro = false))
    }

    @Test
    fun aparienciaPara_convierteElBotonSolLuna() {
        assertEquals(Apariencia.OSCURO, aparienciaPara(oscuro = true))
        assertEquals(Apariencia.CLARO, aparienciaPara(oscuro = false))
    }

    @Test
    fun letraGrande_esMasGrandeQueLaNormal() {
        assertEquals(1f, TamanoLetra.NORMAL.escala)
        assertTrue(TamanoLetra.GRANDE.escala > TamanoLetra.NORMAL.escala)
    }

    @Test
    fun temas_sonCincoConNombreYDescripcion() {
        assertEquals(
            listOf("Esmeralda", "Océano", "Lavanda", "Grafito", "Frambuesa"),
            TemaColor.entries.map { it.etiqueta }
        )
        assertTrue(TemaColor.entries.all { it.descripcion.isNotBlank() })
    }

    @Test
    fun porNombre_reconoceLosNombresGuardados() {
        assertEquals(TemaColor.LAVANDA, temaPorNombre("LAVANDA"))
        assertEquals(Apariencia.SISTEMA, aparienciaPorNombre("SISTEMA"))
        assertEquals(TamanoLetra.GRANDE, tamanoLetraPorNombre("GRANDE"))
    }

    @Test
    fun porNombre_nombreDesconocidoONulo_devuelveNulo() {
        assertNull(temaPorNombre("Lavanda"))
        assertNull(aparienciaPorNombre(null))
        assertNull(tamanoLetraPorNombre("ENORME"))
    }

    @Test
    fun textoVersion_conVersion_laMuestra() {
        assertEquals("Versión 1.0", AcercaDePagoFlex.textoVersion("1.0"))
    }

    @Test
    fun textoVersion_sinVersion_loIndica() {
        assertEquals("Versión sin datos", AcercaDePagoFlex.textoVersion(null))
        assertEquals("Versión sin datos", AcercaDePagoFlex.textoVersion(" "))
    }

    @Test
    fun textoEquipo_nombraALosDosIntegrantes() {
        assertEquals("José Veliz y Danilo Poblete", AcercaDePagoFlex.textoEquipo)
    }
}
