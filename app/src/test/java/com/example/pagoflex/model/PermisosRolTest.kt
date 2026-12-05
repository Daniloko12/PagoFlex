package com.example.pagoflex.model

import com.example.pagoflex.soporte.Compromisos
import com.example.pagoflex.soporte.Empresas
import com.example.pagoflex.soporte.Personas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class PermisosRolTest {
    private val datos = BaseDatos()
    private val camila = datos.usuarioPorId(Personas.CAMILA)!!
    private val administrador = datos.usuarioPorId(Personas.ADMIN_ANDRES)!!
    private val administradorInactivo = datos.usuarioPorId(Personas.ADMIN_INACTIVO)!!
    private val empresa = datos.usuarioPorId(Personas.EMPRESA_LOS_HALCONES)!!
    private val soporte = datos.usuarioPorId(Personas.SOPORTE_CAROLINA)!!
    private val arriendoDePlazaOriente = datos.compromisoPorId(Compromisos.ARRIENDO_CAMILA)!!
    private val cuotaDeLosHalcones = datos.compromisoPorId(Compromisos.CUOTA_SOCIAL_VENCIDA_CAMILA)!!

    @Test
    fun cliente_puedePagarPeroNoRegistrarCompromisos() {
        assertTrue(puede(camila, Accion.PAGAR_COMPROMISO))
        assertFalse(puede(camila, Accion.CREAR_COMPROMISO))
    }

    @Test
    fun administrador_puedeAnularYGestionarClientes() {
        assertTrue(puede(administrador, Accion.ANULAR_COMPROMISO))
        assertTrue(puede(administrador, Accion.GESTIONAR_CLIENTES))
    }

    @Test
    fun empresa_puedeCrearYEditarPeroNoAnular() {
        assertTrue(puede(empresa, Accion.CREAR_COMPROMISO))
        assertTrue(puede(empresa, Accion.EDITAR_COMPROMISO))
        assertFalse(puede(empresa, Accion.ANULAR_COMPROMISO))
    }

    @Test
    fun soporte_atiendeReportesYRecomendacionesPeroNoCreaCompromisos() {
        assertTrue(puede(soporte, Accion.GESTIONAR_REPORTES))
        assertTrue(puede(soporte, Accion.GESTIONAR_RECOMENDACIONES))
        assertFalse(puede(soporte, Accion.CREAR_COMPROMISO))
    }

    @Test
    fun cuentaInactiva_noPuedeHacerNada() {
        assertFalse(puede(administradorInactivo, Accion.VER_TODOS_LOS_COMPROMISOS))
    }

    @Test
    fun motivoSinPermiso_sinSesion_pideIniciarSesion() {
        assertEquals("Inicia sesión para continuar", motivoSinPermiso(null, Accion.PAGAR_COMPROMISO))
    }

    @Test
    fun motivoSinPermiso_cuentaInactiva_avisaQueNoEstaActiva() {
        assertEquals("Esta cuenta no está activa. Consulta con PagoFlex.", motivoSinPermiso(administradorInactivo, Accion.ANULAR_COMPROMISO))
    }

    @Test
    fun motivoSinPermiso_conPermiso_noHayMotivo() {
        assertNull(motivoSinPermiso(camila, Accion.PAGAR_COMPROMISO))
    }

    @Test
    fun puedeVerCompromiso_empresa_soloLosDeSuOrganizacion() {
        assertTrue(puedeVerCompromiso(empresa, cuotaDeLosHalcones))
        assertFalse(puedeVerCompromiso(empresa, arriendoDePlazaOriente))
    }

    @Test
    fun puedeVerCompromiso_cliente_soloLosPropios() {
        val deLuis = datos.compromisoPorId(Compromisos.PIE_VENCIDO_LUIS)!!

        assertTrue(puedeVerCompromiso(camila, arriendoDePlazaOriente))
        assertFalse(puedeVerCompromiso(camila, deLuis))
    }

    @Test
    fun puedeVerCompromiso_sinSesion_noVeNada() {
        assertFalse(puedeVerCompromiso(null, arriendoDePlazaOriente))
    }

    @Test
    fun puedeVerCompromisosDeEmpresas_soloRolesInternos() {
        assertTrue(puedeVerCompromisosDeEmpresas(empresa))
        assertTrue(puedeVerCompromisosDeEmpresas(soporte))
        assertFalse(puedeVerCompromisosDeEmpresas(camila))
    }

    @Test
    fun motivoParaNoGestionarEmpresa_empresaConOtraOrganizacion_loImpide() {
        assertEquals(
            "Solo puedes gestionar los compromisos de tu organización",
            motivoParaNoGestionarEmpresa(empresa, Empresas.PLAZA_ORIENTE)
        )
        assertNull(motivoParaNoGestionarEmpresa(empresa, Empresas.CLUB_LOS_HALCONES))
    }

    @Test
    fun motivoParaNoGestionarEmpresa_administrador_gestionaCualquiera() {
        assertNull(motivoParaNoGestionarEmpresa(administrador, Empresas.PLAZA_ORIENTE))
    }

    @Test
    fun vistaPara_empresa_soloIncluyeLoDeSuOrganizacion() {
        val vista = datos.vistaPara(empresa)

        val idsPropios = vista.compromisos.map { it.idCompromiso }.toSet()
        assertTrue(vista.compromisos.all { it.idEmpresa == Empresas.CLUB_LOS_HALCONES })
        assertEquals(listOf(Empresas.CLUB_LOS_HALCONES), vista.empresas.map { it.idEmpresa })
        assertTrue(vista.pagos.all { it.idCompromiso in idsPropios })
        assertTrue(vista.reportes.all { it.idCompromiso in idsPropios })
        assertTrue(vista.movimientos.all { it.idCompromiso in idsPropios })
    }

    @Test
    fun vistaPara_administrador_veTodosLosDatos() {
        assertSame(datos, datos.vistaPara(administrador))
    }

    @Test
    fun accionesDe_cadaRolTieneSuPropioConjunto() {
        assertEquals(4, Rol.entries.map { accionesDe(it) }.distinct().size)
    }
}
