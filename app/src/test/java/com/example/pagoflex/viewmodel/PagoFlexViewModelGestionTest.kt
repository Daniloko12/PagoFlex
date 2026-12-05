package com.example.pagoflex.viewmodel

import com.example.pagoflex.data.remoto.ActualizacionCompromisos
import com.example.pagoflex.data.remoto.ActualizacionReporte
import com.example.pagoflex.data.remoto.ActualizacionUsuario
import com.example.pagoflex.data.remoto.CambioEstadoRecomendacion
import com.example.pagoflex.data.remoto.NuevaClave
import com.example.pagoflex.data.remoto.RegistroAnulacion
import com.example.pagoflex.data.remoto.RegistroCompromiso
import com.example.pagoflex.data.remoto.RegistroUsuario
import com.example.pagoflex.model.CLAVE_DE_PRUEBA
import com.example.pagoflex.model.CambiosCompromiso
import com.example.pagoflex.model.DatosAnexo9
import com.example.pagoflex.model.DatosCliente
import com.example.pagoflex.model.EstadoCompromiso
import com.example.pagoflex.model.EstadoRecomendacion
import com.example.pagoflex.model.EstadoReporte
import com.example.pagoflex.model.MotivoAnulacion
import com.example.pagoflex.model.NuevoCompromiso
import com.example.pagoflex.model.PersonaNueva
import com.example.pagoflex.soporte.Compromisos
import com.example.pagoflex.soporte.Empresas
import com.example.pagoflex.soporte.Escenario
import com.example.pagoflex.soporte.Personas
import com.example.pagoflex.soporte.ReglaCorrutinas
import com.example.pagoflex.soporte.Reportes
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class PagoFlexViewModelGestionTest {
    @get:Rule
    val corrutinas = ReglaCorrutinas()

    private val comoAdministrador = Escenario(conSesionDe = Personas.ADMIN_ANDRES)
    private val comoEmpresa = Escenario(conSesionDe = Personas.EMPRESA_LOS_HALCONES)
    private val comoSoporte = Escenario(conSesionDe = Personas.SOPORTE_CAROLINA)
    private val comoCliente = Escenario(conSesionDe = Personas.CAMILA)

    private val vencimientoNoviembre = LocalDate.of(2026, 11, 30)

    private fun compromisoPara(idEmpresa: Int, idPersona: Int? = Personas.CAMILA, personaNueva: PersonaNueva? = null) =
        NuevoCompromiso(idEmpresa, idPersona, personaNueva, "Arriendo bodega", 80_000, vencimientoNoviembre, null, null)

    private val datosDeElena = DatosCliente("111111111", "Elena", "Rivas Soto", "erivas@gmail.com", "+56 9 1234 5678", 1, true)

    @Test
    fun registrarCompromiso_comoAdministrador_quedaPendienteYConQuienLoRegistro() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val resultado = viewModel.registrarCompromiso(compromisoPara(Empresas.PLAZA_ORIENTE))

        val enviado = comoAdministrador.servidor.cuerpoDe<RegistroCompromiso>("POST api/compromisos").compromiso
        assertEquals("CP-2026-0113", resultado.getOrThrow().folio)
        assertEquals(EstadoCompromiso.PENDIENTE, enviado.estado)
        assertEquals(Personas.ADMIN_ANDRES, enviado.idAdminRegistro)
    }

    @Test
    fun registrarCompromiso_conPersonaNueva_creaSuCuentaAntesDelCompromiso() = runTest {
        val viewModel = comoAdministrador.abrirApp()
        val elena = PersonaNueva("11.111.111-1", "Elena", "Rivas Soto", "erivas@gmail.com", "+56 9 1234 5678")

        val resultado = viewModel.registrarCompromiso(compromisoPara(Empresas.PLAZA_ORIENTE, idPersona = null, personaNueva = elena))

        assertEquals(listOf("POST api/usuarios", "POST api/compromisos"), comoAdministrador.servidor.rutas)
        assertEquals(17, resultado.getOrThrow().idUsuarioFinal)
    }

    @Test
    fun registrarCompromiso_sinPersona_pideElegirla() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val resultado = viewModel.registrarCompromiso(compromisoPara(Empresas.PLAZA_ORIENTE, idPersona = null))

        assertEquals("Elige a la persona a la que se le cobra", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun registrarCompromiso_conFotoDeBoleta_laEnviaAlServidor() = runTest {
        val viewModel = comoAdministrador.abrirApp()
        val foto = byteArrayOf(7, 7, 7)

        viewModel.registrarCompromiso(compromisoPara(Empresas.PLAZA_ORIENTE), foto)

        assertArrayEquals(foto, comoAdministrador.servidor.cuerpoDe<RegistroCompromiso>("POST api/compromisos").boleta)
    }

    @Test
    fun registrarCompromiso_comoCliente_noTienePermiso() = runTest {
        val viewModel = comoCliente.abrirApp()

        val resultado = viewModel.registrarCompromiso(compromisoPara(Empresas.PLAZA_ORIENTE))

        assertEquals(
            "Tu rol (Usuario) no permite: registrar compromisos de pago para cualquier cliente",
            resultado.exceptionOrNull()?.message
        )
        assertTrue(comoCliente.servidor.rutas.isEmpty())
    }

    @Test
    fun registrarCompromiso_comoEmpresaParaSuOrganizacion_seRegistra() = runTest {
        val viewModel = comoEmpresa.abrirApp()

        val resultado = viewModel.registrarCompromiso(compromisoPara(Empresas.CLUB_LOS_HALCONES))

        assertEquals(Personas.EMPRESA_LOS_HALCONES, resultado.getOrThrow().idAdminRegistro)
    }

    @Test
    fun registrarCompromiso_comoEmpresaParaOtraOrganizacion_seRechaza() = runTest {
        val viewModel = comoEmpresa.abrirApp()

        val resultado = viewModel.registrarCompromiso(compromisoPara(Empresas.PLAZA_ORIENTE))

        assertEquals("Solo puedes gestionar los compromisos de tu organización", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun registrarCompromiso_comoSoporte_noTienePermiso() = runTest {
        val viewModel = comoSoporte.abrirApp()

        val resultado = viewModel.registrarCompromiso(compromisoPara(Empresas.PLAZA_ORIENTE))

        assertEquals(
            "Tu rol (Soporte) no permite: registrar compromisos de pago para cualquier cliente",
            resultado.exceptionOrNull()?.message
        )
    }

    @Test
    fun editarCompromiso_cambiandoElMonto_enviaElCambioConSuMovimiento() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.editarCompromiso(
            Compromisos.ARRIENDO_CAMILA,
            CambiosCompromiso("Arriendo departamento octubre", 530_000, LocalDate.of(2026, 10, 10), 10, 12)
        )

        val enviado = comoAdministrador.servidor.cuerpoDe<ActualizacionCompromisos>("PUT api/compromisos")
        assertNull(error)
        assertEquals(530_000, enviado.compromisos.single().monto)
        assertTrue(enviado.movimientos.single().detalle.startsWith("Monto:"))
    }

    @Test
    fun editarCompromiso_sinCambios_avisaQueNoHayNadaQueGuardar() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.editarCompromiso(
            Compromisos.ARRIENDO_CAMILA,
            CambiosCompromiso("Arriendo departamento octubre", 520_000, LocalDate.of(2026, 10, 10), 10, 12)
        )

        assertEquals("No cambiaste ningún dato", error)
    }

    @Test
    fun editarCompromiso_conFechaYaPasada_quedaVencidoConElRecargoDeLaEmpresa() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        viewModel.editarCompromiso(
            Compromisos.ARRIENDO_CAMILA,
            CambiosCompromiso("Arriendo departamento octubre", 520_000, LocalDate.of(2026, 10, 1), 10, 12)
        )

        val editado = comoAdministrador.servidor.cuerpoDe<ActualizacionCompromisos>("PUT api/compromisos").compromisos.single()
        assertEquals(EstadoCompromiso.VENCIDO, editado.estado)
        assertEquals(7_500, editado.recargoAplicado)
    }

    @Test
    fun editarCompromiso_pagado_noSePuedeModificar() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.editarCompromiso(
            Compromisos.CREDITO_PAGADO_CAMILA,
            CambiosCompromiso("Crédito de consumo", 90_000, LocalDate.of(2026, 9, 25), 7, 24)
        )

        assertEquals("Un compromiso pagado no se modifica: su comprobante ya fue emitido", error)
    }

    @Test
    fun editarCompromiso_comoEmpresaDeOtraOrganizacion_seRechaza() = runTest {
        val viewModel = comoEmpresa.abrirApp()

        val error = viewModel.editarCompromiso(
            Compromisos.ARRIENDO_CAMILA,
            CambiosCompromiso("Arriendo departamento octubre", 530_000, LocalDate.of(2026, 10, 10), 10, 12)
        )

        assertEquals("Solo puedes gestionar los compromisos de tu organización", error)
    }

    @Test
    fun anularCompromiso_conMotivo_loDejaAnuladoSinComentarioVacio() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.anularCompromiso(Compromisos.ARRIENDO_CAMILA, MotivoAnulacion.REPACTACION, "   ")

        val enviado = comoAdministrador.servidor.cuerpoDe<RegistroAnulacion>("POST api/anulaciones")
        assertNull(error)
        assertEquals(EstadoCompromiso.ANULADO, enviado.compromiso.estado)
        assertNull(enviado.anulacion.comentario)
    }

    @Test
    fun anularCompromiso_motivoOtroSinComentario_seRechaza() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.anularCompromiso(Compromisos.ARRIENDO_CAMILA, MotivoAnulacion.OTRO, null)

        assertEquals("El comentario es obligatorio cuando el motivo es \"Otro\"", error)
    }

    @Test
    fun anularCompromiso_comoEmpresa_noTienePermiso() = runTest {
        val viewModel = comoEmpresa.abrirApp()

        val error = viewModel.anularCompromiso(Compromisos.CUOTA_SOCIAL_VENCIDA_CAMILA, MotivoAnulacion.REPACTACION, null)

        assertEquals("Tu rol (Empresa) no permite: anular compromisos indicando el motivo", error)
    }

    @Test
    fun tomarReporte_abierto_quedaEnGestionAsignadoAQuienLoToma() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.tomarReporte(Reportes.ABIERTO_BENJAMIN)

        val tomado = comoAdministrador.servidor.cuerpoDe<ActualizacionReporte>("PUT api/reportes/10").reporte
        assertNull(error)
        assertEquals(EstadoReporte.EN_GESTION, tomado.estado)
        assertEquals(Personas.ADMIN_ANDRES, tomado.idAdministrador)
    }

    @Test
    fun tomarReporte_comoSoporte_tambienPuede() = runTest {
        val viewModel = comoSoporte.abrirApp()

        viewModel.tomarReporte(Reportes.ABIERTO_BENJAMIN)

        assertEquals(
            Personas.SOPORTE_CAROLINA,
            comoSoporte.servidor.cuerpoDe<ActualizacionReporte>("PUT api/reportes/10").reporte.idAdministrador
        )
    }

    @Test
    fun tomarReporte_queYaEstaEnGestion_seRechaza() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.tomarReporte(Reportes.EN_GESTION_DE_DANIELA)

        assertEquals("Este reporte ya está en gestión", error)
    }

    @Test
    fun tomarReporte_comoCliente_noTienePermiso() = runTest {
        val viewModel = comoCliente.abrirApp()

        val error = viewModel.tomarReporte(Reportes.ABIERTO_BENJAMIN)

        assertEquals("Tu rol (Usuario) no permite: tomar y resolver los reportes de los clientes", error)
    }

    @Test
    fun resolverReporte_deQuienLoTomo_devuelveElCompromisoAVencidoConRecargo() = runTest {
        val daniela = Escenario(conSesionDe = Personas.ADMIN_DANIELA)
        val viewModel = daniela.abrirApp()

        val error = viewModel.resolverReporte(Reportes.EN_GESTION_DE_DANIELA, "  Pago confirmado con el instituto  ")

        val enviado = daniela.servidor.cuerpoDe<ActualizacionReporte>("PUT api/reportes/11")
        assertNull(error)
        assertEquals(EstadoReporte.RESUELTO, enviado.reporte.estado)
        assertEquals("Pago confirmado con el instituto", enviado.reporte.respuesta)
        assertEquals(EstadoCompromiso.VENCIDO, enviado.compromiso?.estado)
        assertEquals(6_000, enviado.compromiso?.recargoAplicado)
    }

    @Test
    fun resolverReporte_tomadoPorOtraPersona_seRechaza() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.resolverReporte(Reportes.EN_GESTION_DE_DANIELA, "Listo")

        assertEquals("Solo quien tomó el reporte puede resolverlo", error)
    }

    @Test
    fun resolverReporte_sinRespuesta_laPide() = runTest {
        val viewModel = Escenario(conSesionDe = Personas.ADMIN_DANIELA).abrirApp()

        val error = viewModel.resolverReporte(Reportes.EN_GESTION_DE_DANIELA, "   ")

        assertEquals("Escribe la respuesta para el usuario antes de resolver", error)
    }

    @Test
    fun cambiarEstadoRecomendacion_aSeUnio_entregaElReconocimientoDeEmbajador() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.cambiarEstadoRecomendacion(3, EstadoRecomendacion.SE_UNIO, null)

        val cambio = comoAdministrador.servidor.cuerpoDe<CambioEstadoRecomendacion>("PUT api/recomendaciones/3/estado")
        assertNull(error)
        assertEquals(DatosAnexo9.RECONOCIMIENTO_EMBAJADOR, cambio.reconocimiento?.idReconocimiento)
        assertEquals(5, cambio.historial.idHistorial)
    }

    @Test
    fun cambiarEstadoRecomendacion_descartarSinMotivo_loPide() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.cambiarEstadoRecomendacion(4, EstadoRecomendacion.DESCARTADA, null)

        assertEquals("Indica el motivo del descarte", error)
    }

    @Test
    fun cambiarEstadoRecomendacion_descartar_guardaElMotivoSinEspacios() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        viewModel.cambiarEstadoRecomendacion(4, EstadoRecomendacion.DESCARTADA, "  Ya es cliente  ")

        val cambio = comoAdministrador.servidor.cuerpoDe<CambioEstadoRecomendacion>("PUT api/recomendaciones/4/estado")
        assertEquals("Ya es cliente", cambio.historial.motivo)
        assertNull(cambio.reconocimiento)
    }

    @Test
    fun avanzarRecomendacion_recibida_pasaAContactada() = runTest {
        val viewModel = comoSoporte.abrirApp()

        viewModel.avanzarRecomendacion(4)

        assertEquals(
            EstadoRecomendacion.CONTACTADA,
            comoSoporte.servidor.cuerpoDe<CambioEstadoRecomendacion>("PUT api/recomendaciones/4/estado").recomendacion.estado
        )
    }

    @Test
    fun avanzarRecomendacion_queYaTermino_avisaQueTermino() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.avanzarRecomendacion(1)

        assertEquals("Esta recomendación ya terminó", error)
    }

    @Test
    fun avanzarRecomendacion_inexistente_noLaEncuentra() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.avanzarRecomendacion(99)

        assertEquals("No encontramos la recomendación", error)
    }

    @Test
    fun crearCliente_comoAdministrador_quedaConLaClaveDePrueba() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val resultado = viewModel.crearCliente(datosDeElena)

        val registro = comoAdministrador.servidor.cuerpoDe<RegistroUsuario>("POST api/usuarios")
        assertEquals(17, resultado.getOrThrow().idUsuario)
        assertEquals("11.111.111-1", registro.usuario.rut)
        assertEquals(CLAVE_DE_PRUEBA, registro.clave)
    }

    @Test
    fun crearCliente_comoEmpresa_noTienePermiso() = runTest {
        val viewModel = comoEmpresa.abrirApp()

        val resultado = viewModel.crearCliente(datosDeElena)

        assertEquals(
            "Tu rol (Empresa) no permite: crear y editar clientes y restablecer su contraseña",
            resultado.exceptionOrNull()?.message
        )
    }

    @Test
    fun editarCliente_desactivandoLaCuenta_registraElCambio() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.editarCliente(
            Personas.LUIS,
            DatosCliente("12.476.318-5", "Luis Alberto", "Muñoz Tapia", "lmunoz@correo.ejemplo", "+56 9 0000 0102", 2, false)
        )

        val enviado = comoAdministrador.servidor.cuerpoDe<ActualizacionUsuario>("PUT api/usuarios/2")
        assertNull(error)
        assertEquals(false, enviado.usuario.activo)
        assertEquals("Cuenta desactivada", enviado.movimientos.single().detalle)
    }

    @Test
    fun editarCliente_queNoEsCliente_noLoEncuentra() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.editarCliente(Personas.ADMIN_DANIELA, datosDeElena)

        assertEquals("No encontramos al cliente", error)
    }

    @Test
    fun restablecerClaveCliente_leAsignaLaClaveDePrueba() = runTest {
        val viewModel = comoAdministrador.abrirApp()

        val error = viewModel.restablecerClaveCliente(Personas.LUIS)

        val enviada = comoAdministrador.servidor.cuerpoDe<NuevaClave>("PUT api/usuarios/2/clave")
        assertNull(error)
        assertNull(enviada.claveActual)
        assertEquals(CLAVE_DE_PRUEBA, enviada.claveNueva)
    }

    @Test
    fun buscarCompromisos_comoAdministrador_filtraPorElNombreDeLaPersona() {
        val viewModel = comoAdministrador.abrirApp()

        viewModel.buscarCompromisos("luis")

        assertTrue(viewModel.compromisosEncontrados.value.all { it.idUsuarioFinal == Personas.LUIS })
        assertEquals("luis", viewModel.busqueda.value)
    }
}
