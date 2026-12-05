package com.example.pagoflex.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DireccionServidorTest {
    @Test
    fun normalizarServidor_soloIp_agregaHttpYElPuertoDelGateway() {
        assertEquals("http://192.168.1.20:8080", normalizarServidor(" 192.168.1.20 "))
    }

    @Test
    fun normalizarServidor_urlDeVsCode_quitaLaBarraFinalSinAgregarPuerto() {
        assertEquals("https://abc-8080.brs.devtunnels.ms", normalizarServidor("https://abc-8080.brs.devtunnels.ms/"))
    }

    @Test
    fun normalizarServidor_conPuertoPropio_loRespeta() {
        assertEquals("http://10.0.2.2:9090", normalizarServidor("http://10.0.2.2:9090"))
    }

    @Test
    fun normalizarServidor_vacio_quedaVacio() {
        assertEquals("", normalizarServidor("   "))
    }

    @Test
    fun errorDireccionServidor_vacia_pideLaIp() {
        assertEquals("Escribe la IP del PC con los microservicios o la URL de VS Code", errorDireccionServidor(""))
    }

    @Test
    fun errorDireccionServidor_ipConTresNumeros_explicaElFormato() {
        assertEquals("Una IP tiene 4 números separados por puntos, por ejemplo 192.168.1.20", errorDireccionServidor("192.168.1"))
    }

    @Test
    fun errorDireccionServidor_numeroMayorA255_seRechaza() {
        assertEquals("Revisa la IP: cada número va de 0 a 255", errorDireccionServidor("192.168.1.300"))
    }

    @Test
    fun errorDireccionServidor_textoConEspacios_seRechaza() {
        assertEquals("Escribe una IP como 192.168.1.20 o una URL como https://…devtunnels.ms", errorDireccionServidor("mi servidor"))
    }

    @Test
    fun errorDireccionServidor_ipYDominioValidos_seAceptan() {
        assertNull(errorDireccionServidor("172.20.10.4"))
        assertNull(errorDireccionServidor("https://abc-8080.brs.devtunnels.ms"))
    }
}
