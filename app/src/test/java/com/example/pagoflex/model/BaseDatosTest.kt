package com.example.pagoflex.model

import com.example.pagoflex.soporte.Compromisos
import com.example.pagoflex.soporte.Empresas
import com.example.pagoflex.soporte.Personas
import com.example.pagoflex.soporte.Reportes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth

class BaseDatosTest {
    private val datos = BaseDatos()
    private val camila = datos.usuarioPorId(Personas.CAMILA)!!
    private val administrador = datos.usuarioPorId(Personas.ADMIN_ANDRES)!!
    private val daniela = datos.usuarioPorId(Personas.ADMIN_DANIELA)!!
    private val arriendo = datos.compromisoPorId(Compromisos.ARRIENDO_CAMILA)!!
    private val octubre2026 = YearMonth.of(2026, 10)

    @Test
    fun usuarioPorRut_sinPuntosNiGuion_loEncuentra() {
        assertEquals(Personas.CAMILA, datos.usuarioPorRut("158342073")?.idUsuario)
    }

    @Test
    fun usuarioPorCorreo_ignoraMayusculasYEspacios() {
        assertEquals(Personas.CAMILA, datos.usuarioPorCorreo("  CROJAS@correo.ejemplo ")?.idUsuario)
    }

    @Test
    fun usuariosDelRol_omiteLasCuentasInactivas() {
        assertEquals(listOf(9, 10, 12, 13), datos.usuariosDelRol(Rol.ADMINISTRADOR).map { it.idUsuario })
    }

    @Test
    fun busquedasPorId_encuentranCadaRegistro() {
        assertEquals(112, datos.pagoPorComprobante("CPR-000453")?.idCompromiso)
        assertEquals(MotivoAnulacion.REPACTACION, datos.anulacionDe(Compromisos.CREDITO_ANULADO_HECTOR)?.motivo)
        assertEquals("Inmobiliaria", datos.rubroPorId(1)?.nombre)
        assertEquals("Maipú", datos.comunaPorId(1)?.nombre)
        assertEquals(Reportes.RESUELTO, datos.ultimoReporteDe(64)?.idReporte)
    }

    @Test
    fun reporteActivoDe_soloDevuelveReportesSinResolver() {
        assertEquals(Reportes.ABIERTO_BENJAMIN, datos.reporteActivoDe(Compromisos.CUOTA_SOCIAL_EN_REVISION_BENJAMIN)?.idReporte)
        assertNull(datos.reporteActivoDe(64))
    }

    @Test
    fun compromisosVigentes_ordenadosPorVencimiento() {
        assertEquals(listOf(102, 101, 103, 105), datos.compromisosVigentes(Personas.CAMILA).map { it.idCompromiso })
    }

    @Test
    fun resumenSituacion_sumaLoVencidoYLoQueVenceEsteMes() {
        val resumen = datos.resumenSituacion(Personas.CAMILA)

        assertEquals(633_400, resumen.totalPorPagar)
        assertEquals(Compromisos.ARRIENDO_CAMILA, resumen.proximoVencimiento?.idCompromiso)
        assertEquals(1, resumen.cantidadVencidos)
        assertEquals(0, resumen.cantidadEnRevision)
    }

    @Test
    fun motivoParaNoPagar_cuotaPosteriorConUnaAnteriorPendiente_pidePagarPrimeroLaAnterior() {
        assertEquals(
            "Primero paga la cuota 14/36 de Altos del Maipo, que vence el 30-09-2026. Así tus cuotas quedan en orden.",
            datos.motivoParaNoPagar(Compromisos.PIE_PENDIENTE_LUIS)
        )
    }

    @Test
    fun motivoParaNoPagar_segunElEstadoDelCompromiso() {
        assertTrue(datos.motivoParaNoPagar(Compromisos.CREDITO_PAGADO_CAMILA)!!.startsWith("Este compromiso ya está pagado"))
        assertEquals("La empresa anuló este compromiso, así que no necesitas pagarlo.", datos.motivoParaNoPagar(Compromisos.CREDITO_ANULADO_HECTOR))
        assertEquals(
            "Este compromiso está en revisión por un reporte. Podrás pagarlo cuando se resuelva.",
            datos.motivoParaNoPagar(Compromisos.ARANCEL_EN_REVISION_MATIAS)
        )
        assertEquals("No encontramos este compromiso", datos.motivoParaNoPagar(999))
    }

    @Test
    fun empresasDelUsuario_soloLasQueLeCobran() {
        assertEquals(setOf(3, 5, 6, 8), datos.empresasDelUsuario(Personas.CAMILA).map { it.idEmpresa }.toSet())
    }

    @Test
    fun pagosYAnulaciones_incluyeAmbosDelMasNuevoAlMasAntiguo() {
        val historialDeHector = datos.pagosYAnulaciones(6)
        val historialDeCamila = datos.pagosYAnulaciones(Personas.CAMILA)

        assertEquals(MotivoAnulacion.REPACTACION, historialDeHector.single().anulacion?.motivo)
        assertEquals(5, historialDeCamila.size)
        assertEquals(Compromisos.CREDITO_PAGADO_CAMILA, historialDeCamila.first().compromiso.idCompromiso)
    }

    @Test
    fun historialFiltrado_porEmpresaYMes() {
        assertEquals(listOf(90, 64), datos.historialFiltrado(Personas.CAMILA, Empresas.CLUB_LOS_HALCONES, null, null).map { it.compromiso.idCompromiso })
        assertEquals(listOf(90), datos.historialFiltrado(Personas.CAMILA, Empresas.CLUB_LOS_HALCONES, 2026, 9).map { it.compromiso.idCompromiso })
        assertEquals(listOf(2026), datos.aniosHistorial(Personas.CAMILA))
    }

    @Test
    fun registradoPorElCliente_soloSiElMismoClienteLoRegistro() {
        val aporte = datos.compromisoPorId(Compromisos.APORTE_SIN_CUOTAS_CAMILA)!!
        val registradoPorCamila = datos.copy(movimientos = listOf(movimientoRegistro(aporte, Personas.CAMILA, aporte.fechaRegistro)))

        assertTrue(registradoPorCamila.registradoPorElCliente(aporte))
        assertFalse(datos.registradoPorElCliente(aporte))
        assertFalse(datos.registradoPorElCliente(arriendo))
    }

    @Test
    fun movimientosDe_unGrupo_soloEseGrupoDelMasNuevoAlMasAntiguo() {
        val pagos = datos.movimientosDe(Personas.CAMILA, GrupoMovimiento.PAGOS)

        assertTrue(pagos.all { it.tipo == TipoMovimiento.PAGO_REGISTRADO })
        assertEquals(pagos.sortedByDescending { it.fecha }, pagos)
    }

    @Test
    fun movimientosDelCompromiso_enOrdenCronologico() {
        val tipos = datos.movimientosDelCompromiso(Compromisos.CUOTA_SOCIAL_VENCIDA_CAMILA).map { it.tipo }

        assertEquals(listOf(TipoMovimiento.COMPROMISO_REGISTRADO, TipoMovimiento.COMPROMISO_VENCIDO), tipos)
    }

    @Test
    fun movimientosFiltrados_porNombreDeLaPersona() {
        val deBenjamin = datos.movimientosFiltrados(GrupoMovimiento.REPORTES, "benjamín")

        assertTrue(deBenjamin.isNotEmpty())
        assertTrue(deBenjamin.all { it.idUsuario == Personas.BENJAMIN })
    }

    @Test
    fun autorDe_distingueSistemaTitularYAdministrador() {
        val automatico = movimientoVencimiento(arriendo)
        val delTitular = movimientoCuenta(TipoMovimiento.CLAVE_CAMBIADA, Personas.CAMILA, Personas.CAMILA, LocalDateTime.now(), "")
        val delAdministrador = movimientoRegistro(arriendo, Personas.ADMIN_ANDRES, LocalDateTime.now())

        assertEquals("PagoFlex (automático)", datos.autorDe(automatico))
        assertEquals("Camila Andrea Rojas Peña (titular)", datos.autorDe(delTitular))
        assertEquals("Andrés Felipe Lagos Meza (administrador)", datos.autorDe(delAdministrador))
    }

    @Test
    fun indicadorDe_calculaPorcentajeYCategoria() {
        val deCamila = indicadorDe(Personas.CAMILA)
        val deBenjamin = indicadorDe(Personas.BENJAMIN)

        assertEquals(91.7, deCamila.porcentaje!!, 0.0)
        assertEquals(CategoriaCumplimiento.AL_DIA, deCamila.categoria)
        assertEquals(CategoriaCumplimiento.INSUFICIENTE, deBenjamin.categoria)
        assertEquals(0, indicadorDe(99).considerados)
    }

    @Test
    fun reconocimientosYRecomendacionesDeUnUsuario() {
        assertEquals(1, datos.reconocimientosDe(Personas.CAMILA).size)
        assertEquals(listOf("REC-0002", "REC-0001"), datos.recomendacionesDe(Personas.CAMILA).map { it.numero })
    }

    @Test
    fun tarjetasGuardadas_masRecientePrimeroYFiltradasPorMedio() {
        assertEquals(listOf(2, 1), datos.tarjetasGuardadas(Personas.CAMILA).map { it.idTarjeta })
        assertEquals(listOf(1), datos.tarjetasGuardadas(Personas.CAMILA, MedioPago.DEBITO).map { it.idTarjeta })
    }

    @Test
    fun avisosProgramados_desactivados_noProgramaNada() {
        assertTrue(datos.avisosProgramados(camila, false, DiasAnticipacion.TRES).isEmpty())
    }

    @Test
    fun avisosProgramados_vencidoHoyYPendientesConAnticipacion() {
        val avisos = datos.avisosProgramados(camila, true, DiasAnticipacion.TRES)

        assertEquals(listOf(102, 101, 103, 105), avisos.map { it.compromiso.idCompromiso })
        assertEquals(LocalDateTime.of(2026, 10, 6, 9, 0), avisos[0].fechaEntrega)
        assertEquals(
            "Camila, te falta \"Cuota social octubre\" de Club Los Halcones para quedar al día. Puedes dejarlo listo en un minuto.",
            avisos[0].mensaje
        )
        assertEquals(LocalDateTime.of(2026, 10, 7, 9, 0), avisos[1].fechaEntrega)
        assertEquals("Camila, \"Arriendo departamento octubre\" de Plaza Oriente vence el 10-10-2026. ¡Vas bien!", avisos[1].mensaje)
    }

    @Test
    fun avisosProgramados_elDiaDelVencimiento_avisaQueEsElUltimoDia() {
        val diezDeOctubre = datos.copy(fechaHoy = LocalDate.of(2026, 10, 10))

        val aviso = diezDeOctubre.avisosProgramados(camila, true, DiasAnticipacion.TRES, LocalTime.of(15, 0))
            .first { it.compromiso.idCompromiso == Compromisos.ARRIENDO_CAMILA }

        assertEquals("Hoy es el último día sin recargo para \"Arriendo departamento octubre\" de Plaza Oriente.", aviso.mensaje)
        assertEquals(LocalDateTime.of(2026, 10, 10, 15, 0), aviso.fechaEntrega)
    }

    @Test
    fun avisosDelUsuario_soloClientesConAvisosActivos() {
        val matias = datos.usuarioPorId(Personas.MATIAS)!!

        assertTrue(datos.avisosDelUsuario(administrador).isEmpty())
        assertTrue(datos.avisosDelUsuario(matias).isEmpty())
        assertEquals(Compromisos.CUOTA_SOCIAL_VENCIDA_CAMILA, datos.proximoRecordatorio(camila)?.compromiso?.idCompromiso)
        assertEquals(1, datos.recordatoriosDeHoy(camila).size)
    }

    @Test
    fun reportesOrdenados_losAtrasadosVanPrimero() {
        assertEquals(Reportes.ABIERTO_BENJAMIN, datos.reportesOrdenados(null).first().idReporte)
        assertEquals(3, datos.reportesOrdenados(EstadoReporte.RESUELTO).size)
        assertEquals(1, datos.cantidadReportesAtrasados())
        assertEquals(Personas.BENJAMIN, datos.usuarioDeReporte(datos.reportePorId(Reportes.ABIERTO_BENJAMIN)!!)?.idUsuario)
    }

    @Test
    fun recomendaciones_ordenadasPorEtapaYFecha() {
        assertEquals("REC-0004", datos.recomendacionesOrdenadas().first().numero)
        assertEquals(1, datos.historialDe(1).size)
        assertEquals("Paula Herrera", datos.contactoDe(1)?.nombre)
        assertNull(datos.contactoDe(2))
    }

    @Test
    fun clientes_sinTexto_todosLosUsuariosFinalesPorApellido() {
        val clientes = datos.clientes()

        assertEquals(8, clientes.size)
        assertEquals("Araya Fuentes", clientes.first().apellidos)
    }

    @Test
    fun clientes_buscaPorRutONombre() {
        assertEquals(listOf(Personas.CAMILA), datos.clientes("15834").map { it.idUsuario })
        assertEquals(listOf(Personas.LUIS), datos.clientes("muñoz").map { it.idUsuario })
    }

    @Test
    fun deudaDe_sumaPendientesYVencidosConRecargo() {
        assertEquals(633_400, datos.deudaDe(Personas.CAMILA))
    }

    @Test
    fun mesesDeVencimientoYCobranza() {
        assertEquals(listOf(YearMonth.of(2026, 8), YearMonth.of(2026, 9), octubre2026), datos.mesesVencimiento(Empresas.CLUB_LOS_HALCONES))
        assertEquals(listOf(YearMonth.of(2026, 9), octubre2026), datos.mesesCobranza(Empresas.MANOS_ABIERTAS))
    }

    @Test
    fun resumenCobranza_mesDelAnexo_usaLaCifraAgregada() {
        val resumen = datos.resumenCobranza(Empresas.CLUB_LOS_HALCONES, YearMonth.of(2026, 9))

        assertTrue(resumen.esCifraAgregada)
        assertEquals(96, resumen.total)
        assertEquals(92.7, resumen.tasa!!, 0.0)
    }

    @Test
    fun resumenCobranza_mesActual_cuentaLosCompromisosDelMes() {
        val resumen = datos.resumenCobranza(Empresas.CLUB_LOS_HALCONES, octubre2026)

        assertFalse(resumen.esCifraAgregada)
        assertEquals(3, resumen.total)
        assertEquals(1, resumen.pagados)
        assertEquals(1, resumen.vencidos)
        assertEquals(1, resumen.enRevision)
        assertEquals(15_000L, resumen.montoRecaudado)
    }

    @Test
    fun vencidosEmpresa_soloLosVencidos() {
        assertEquals(listOf(Compromisos.PIE_VENCIDO_LUIS), datos.vencidosEmpresa(Empresas.ALTOS_DEL_MAIPO).map { it.idCompromiso })
    }

    @Test
    fun motivoParaNoReportar_segunElCompromiso() {
        assertEquals(
            "Ya enviaste un reporte por este cobro y está abierto. Te avisaremos cuando se resuelva.",
            datos.motivoParaNoReportar(Compromisos.CUOTA_SOCIAL_EN_REVISION_BENJAMIN)
        )
        assertNull(datos.motivoParaNoReportar(Compromisos.ARRIENDO_CAMILA))
        assertEquals("No encontramos este compromiso", datos.motivoParaNoReportar(999))
    }

    @Test
    fun motivoParaNoTomar_segunElReporteYQuienLoToma() {
        assertNull(datos.motivoParaNoTomar(Reportes.ABIERTO_BENJAMIN, administrador))
        assertEquals("Inicia sesión como administrador o soporte", datos.motivoParaNoTomar(Reportes.ABIERTO_BENJAMIN, camila))
        assertEquals("No encontramos el reporte", datos.motivoParaNoTomar(99, administrador))
    }

    @Test
    fun motivoParaNoResolver_segunElEstadoDelReporte() {
        assertEquals("Primero debes tomar el reporte", datos.motivoParaNoResolver(Reportes.ABIERTO_BENJAMIN, administrador, "Listo"))
        assertEquals("Este reporte ya está resuelto", datos.motivoParaNoResolver(Reportes.RESUELTO, administrador, "Listo"))
        assertEquals("Máximo 500 caracteres", datos.motivoParaNoResolver(Reportes.EN_GESTION_DE_DANIELA, daniela, "a".repeat(501)))
        assertEquals("Inicia sesión como administrador o soporte", datos.motivoParaNoResolver(Reportes.EN_GESTION_DE_DANIELA, null, "Listo"))
        assertEquals("No encontramos el reporte", datos.motivoParaNoResolver(99, daniela, "Listo"))
    }

    @Test
    fun motivoParaNoCambiarEstado_respetaLasEtapas() {
        assertEquals("Esta recomendación ya terminó (Se unió)", datos.motivoParaNoCambiarEstado(1, EstadoRecomendacion.CONTACTADA, null))
        assertEquals("La recomendación ya está en ese estado", datos.motivoParaNoCambiarEstado(2, EstadoRecomendacion.CONTACTADA, null))
        assertEquals(
            "No se pueden saltar etapas. El siguiente paso es \"Contactada\"",
            datos.motivoParaNoCambiarEstado(4, EstadoRecomendacion.SE_UNIO, null)
        )
        assertEquals("No encontramos la recomendación", datos.motivoParaNoCambiarEstado(99, EstadoRecomendacion.CONTACTADA, null))
    }

    @Test
    fun motivoParaNoAnular_segunElRolYElEstado() {
        assertEquals("Solo un administrador puede anular compromisos", datos.motivoParaNoAnular(camila, Compromisos.ARRIENDO_CAMILA, MotivoAnulacion.REPACTACION, null))
        assertEquals("Un compromiso pagado no se puede anular", datos.motivoParaNoAnular(administrador, Compromisos.CREDITO_PAGADO_CAMILA, MotivoAnulacion.REPACTACION, null))
        assertEquals("Este compromiso ya está anulado", datos.motivoParaNoAnular(administrador, Compromisos.CREDITO_ANULADO_HECTOR, MotivoAnulacion.REPACTACION, null))
        assertEquals("Máximo 255 caracteres", datos.motivoParaNoAnular(administrador, Compromisos.ARRIENDO_CAMILA, MotivoAnulacion.OTRO, "a".repeat(256)))
        assertEquals("No encontramos el compromiso", datos.motivoParaNoAnular(administrador, 999, MotivoAnulacion.OTRO, null))
    }

    @Test
    fun motivoParaNoEditar_anuladoOEnRevision_noSeEditan() {
        assertEquals("Un compromiso anulado no se modifica", datos.motivoParaNoEditar(Compromisos.CREDITO_ANULADO_HECTOR))
        assertEquals("Tiene un reporte abierto: resuélvelo primero en \"Reportes\"", datos.motivoParaNoEditar(Compromisos.ARANCEL_EN_REVISION_MATIAS))
        assertNull(datos.motivoParaNoEditar(Compromisos.ARRIENDO_CAMILA))
        assertEquals("No encontramos el compromiso", datos.motivoParaNoEditar(999))
    }

    @Test
    fun validarPersona_camposVacios_marcaCadaUno() {
        val errores = datos.validarPersona("", "", "", "", "")

        assertEquals("El RUT es obligatorio", errores.rut)
        assertEquals("Ingresa los nombres", errores.nombres)
        assertEquals("Ingresa los apellidos", errores.apellidos)
        assertEquals("Ingresa el correo", errores.correo)
        assertEquals("Ingresa un teléfono de al menos 8 dígitos", errores.telefono)
        assertTrue(errores.hayErrores)
    }

    @Test
    fun validarPersona_datosMalEscritos_explicaCadaError() {
        val errores = datos.validarPersona("11.111.111-2", "Ana", "Pérez 2", "ana@", "+56 9 1234 5678")

        assertEquals("El RUT no es válido: revisa el dígito verificador", errores.rut)
        assertEquals("Los apellidos no llevan números", errores.apellidos)
        assertEquals("Ingresa un correo válido, por ejemplo nombre@gmail.com", errores.correo)
    }

    @Test
    fun validarPersona_datosCorrectos_noTieneErrores() {
        assertFalse(datos.validarPersona("11.111.111-1", "Ana", "Pérez", "ana@gmail.com", "+56 9 1234 5678").hayErrores)
    }

    @Test
    fun cuentaParaRecuperar_cuentaInactiva_noSeRecupera() {
        assertNull(datos.cuentaParaRecuperar("rsalinas@pagoflex.ejemplo"))
        assertEquals(Personas.CAMILA, datos.cuentaParaRecuperar("crojas@correo.ejemplo")?.idUsuario)
    }

    @Test
    fun siguienteCuota_ultimaSinCuotasOYaGenerada_noCreaOtra() {
        val ultimaCuota = arriendo.copy(numeroCuota = 12)
        val aporte = datos.compromisoPorId(Compromisos.APORTE_SIN_CUOTAS_CAMILA)!!
        val pieVencido = datos.compromisoPorId(Compromisos.PIE_VENCIDO_LUIS)!!

        assertNull(datos.siguienteCuota(ultimaCuota, LocalDateTime.now()))
        assertNull(datos.siguienteCuota(aporte, LocalDateTime.now()))
        assertNull(datos.siguienteCuota(pieVencido, LocalDateTime.now()))
    }

    @Test
    fun avancePorEmpresa_ordenaPorLaCuotaQueVenceAntes() {
        val avance = datos.avancePorEmpresa(Personas.CAMILA)

        assertEquals(listOf(6, 8, 5, 3), avance.map { it.empresa.idEmpresa })
        assertEquals(90, avance.first().ultimoPagado?.idCompromiso)
        assertFalse(avance.first().alDia)
    }

    @Test
    fun avancePorEmpresa_sinNadaPendiente_quedaAlDia() {
        val avanceDeRosa = datos.avancePorEmpresa(Personas.ROSA).single()

        assertTrue(avanceDeRosa.alDia)
        assertEquals(Compromisos.SEGURO_PAGADO_ROSA, avanceDeRosa.ultimoPagado?.idCompromiso)
    }

    @Test
    fun resumenPanel_entregaLasCifrasDelMes() {
        val panel = datos.resumenPanel()

        assertEquals(2, panel.cantidadVencidos)
        assertEquals(335_500L, panel.montoVencido)
        assertEquals(1, panel.pagosMes)
        assertEquals(15_000L, panel.recaudadoMes)
        assertEquals(8, panel.clientesActivos)
        assertEquals(2, panel.reportesAbiertos)
        assertEquals(4, panel.recomendacionesEnCurso)
        assertEquals(octubre2026, panel.recaudacionPorMes.last().mes)
        assertEquals(Compromisos.PIE_VENCIDO_LUIS, panel.vencidosAntiguos.first().idCompromiso)
        assertEquals(listOf(101, 110), panel.proximosVencimientos.map { it.idCompromiso })
        assertEquals(Empresas.ALTOS_DEL_MAIPO, panel.deudaPorEmpresa.first().empresa.idEmpresa)
    }

    @Test
    fun compromisosQueCoinciden_porEmpresaOPorRut() {
        assertTrue(datos.compromisosQueCoinciden("Club Los Halcones").all { it.idEmpresa == Empresas.CLUB_LOS_HALCONES })
        assertTrue(datos.compromisosQueCoinciden("15.834.207-3").all { it.idUsuarioFinal == Personas.CAMILA })
    }

    @Test
    fun baseDatosVacia_noTieneRegistros() {
        val vacia = baseDatosVacia()

        assertTrue(vacia.compromisos.isEmpty())
        assertTrue(vacia.usuarios.isEmpty())
        assertEquals(DatosAnexo9.FECHA_HOY, vacia.fechaHoy)
    }
}
