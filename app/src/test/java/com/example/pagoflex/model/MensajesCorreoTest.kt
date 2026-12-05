package com.example.pagoflex.model

import com.example.pagoflex.soporte.Compromisos
import com.example.pagoflex.soporte.Empresas
import com.example.pagoflex.soporte.Personas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MensajesCorreoTest {
    private val datos = BaseDatos()
    private val camila = datos.usuarioPorId(Personas.CAMILA)!!
    private val arriendo = datos.compromisoPorId(Compromisos.ARRIENDO_CAMILA)!!
    private val plazaOriente = datos.empresaPorId(Empresas.PLAZA_ORIENTE)!!

    @Test
    fun correoParaEmpresa_vaALaEmpresaConElFolioEnElAsunto() {
        val correo = correoParaEmpresa(plazaOriente, arriendo, camila)

        assertEquals("cobranza@plazaoriente.ejemplo", correo.para)
        assertEquals("Consulta por Arriendo departamento octubre (CP-2026-0101)", correo.asunto)
        assertTrue(correo.mensaje.contains("- Folio: CP-2026-0101"))
        assertTrue(correo.mensaje.endsWith("Camila Andrea Rojas Peña\ncrojas@correo.ejemplo"))
    }

    @Test
    fun correoParaCliente_conEmpresa_laNombraEnElMensaje() {
        val correo = correoParaCliente(camila, arriendo, plazaOriente)

        assertEquals("crojas@correo.ejemplo", correo.para)
        assertTrue(correo.mensaje.startsWith("Hola, Camila:"))
        assertTrue(correo.mensaje.contains("por este pago de Plaza Oriente:"))
    }

    @Test
    fun correoParaCliente_sinEmpresa_noLaMenciona() {
        val correo = correoParaCliente(camila, arriendo, null)

        assertTrue(correo.mensaje.contains("por este pago:"))
    }

    @Test
    fun correoParaSoporte_sinSesion_preguntaPorElIngreso() {
        val correo = correoParaSoporte(null)

        assertEquals(CORREO_SOPORTE, correo.para)
        assertEquals("No puedo entrar a PagoFlex", correo.asunto)
        assertFalse(correo.mensaje.contains("Mis datos"))
    }

    @Test
    fun correoParaSoporte_sinSesionPeroConCorreo_loIncluye() {
        val correo = correoParaSoporte(null, " crojas@correo.ejemplo ")

        assertTrue(correo.mensaje.contains("- Correo de la cuenta: crojas@correo.ejemplo"))
    }

    @Test
    fun correoParaSoporte_conSesion_incluyeNombreYRol() {
        val correo = correoParaSoporte(camila)

        assertEquals("Ayuda con PagoFlex", correo.asunto)
        assertTrue(correo.mensaje.contains("- Nombre: Camila Andrea Rojas Peña"))
        assertTrue(correo.mensaje.contains("- Rol: Usuario"))
    }
}
