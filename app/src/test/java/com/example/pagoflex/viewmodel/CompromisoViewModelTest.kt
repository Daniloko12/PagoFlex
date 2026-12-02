package com.example.pagoflex.viewmodel

import com.example.pagoflex.model.BaseDatos
import com.example.pagoflex.model.FormularioUiState
import com.example.pagoflex.model.LecturaBoleta
import com.example.pagoflex.model.MotivoReporte
import com.example.pagoflex.model.RecomendacionUiState
import com.example.pagoflex.model.SolicitudReporte
import com.example.pagoflex.model.compromisoPorId
import com.example.pagoflex.model.empresaPorId
import com.example.pagoflex.model.motivoParaNoReportar
import com.example.pagoflex.model.recomendacionesDe
import com.example.pagoflex.soporte.Compromisos
import com.example.pagoflex.soporte.Empresas
import com.example.pagoflex.soporte.Personas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class CompromisoViewModelTest {
    private val datos = BaseDatos()
    private val viewModel = CompromisoViewModel()
    private val pieVencidoDeLuis = datos.compromisoPorId(Compromisos.PIE_VENCIDO_LUIS)!!

    private fun llenarCuotaPieDeLuis(numeroCuota: String = "16", totalCuotas: String = "36") {
        viewModel.onEmpresaSeleccionada(datos.empresaPorId(Empresas.ALTOS_DEL_MAIPO)!!)
        viewModel.onRutPersonaCambia("12.476.318-5", datos)
        viewModel.onConceptoCambia("Cuota pie departamento")
        viewModel.onMontoCambia("310000")
        viewModel.onFechaVencimientoCambia("30-11-2026")
        viewModel.onNumeroCuotaCambia(numeroCuota)
        viewModel.onTotalCuotasCambia(totalCuotas)
    }

    private fun llenarPersonaNueva(correo: String = "erivas@gmail.com") {
        viewModel.onRutPersonaCambia("11.111.111-1", datos)
        viewModel.onNombresPersonaCambia("Elena")
        viewModel.onApellidosPersonaCambia("Rivas Soto")
        viewModel.onCorreoPersonaCambia(correo)
        viewModel.onTelefonoPersonaCambia("+56 9 1234 5678")
    }

    private fun llenarRecomendacionValida() {
        viewModel.onNombreOrganizacionCambia("Taller Mecánico Sur")
        viewModel.onRubroSeleccionado(datos.rubros.last())
        viewModel.onComunaRecomendacionSeleccionada(datos.comunas.first())
    }

    @Test
    fun rutDeUnCliente_muestraSuNombre() {
        viewModel.onRutPersonaCambia("12.476.318-5", datos)

        assertEquals("Luis Alberto Muñoz Tapia", viewModel.formulario.value.personaEncontrada)
    }

    @Test
    fun rutValidoQueNoExiste_pideLosDatosDeLaPersona() {
        viewModel.onRutPersonaCambia("11.111.111-1", datos)

        assertTrue(viewModel.formulario.value.personaNoExiste)
    }

    @Test
    fun registrar_formularioVacio_marcaLosCamposObligatorios() {
        val nuevo = viewModel.onRegistrar(datos)

        val estado = viewModel.formulario.value
        assertNull(nuevo)
        assertEquals("Elige la empresa que cobra", estado.errorEmpresa)
        assertEquals("El RUT de la persona es obligatorio", estado.errorRutPersona)
        assertEquals("El concepto es obligatorio", estado.errorConcepto)
        assertEquals("El monto es obligatorio", estado.errorMonto)
        assertEquals("La fecha de vencimiento es obligatoria", estado.errorFechaVencimiento)
    }

    @Test
    fun registrar_cuotaQueYaExiste_avisaQueEstaDuplicada() {
        llenarCuotaPieDeLuis(numeroCuota = "14")

        val nuevo = viewModel.onRegistrar(datos)

        assertNull(nuevo)
        assertNotNull(viewModel.formulario.value.errorDuplicado)
    }

    @Test
    fun registrar_cuotaNueva_devuelveElCompromisoParaLaPersonaExistente() {
        llenarCuotaPieDeLuis()

        val nuevo = viewModel.onRegistrar(datos)

        assertEquals(Personas.LUIS, nuevo?.idPersona)
        assertNull(nuevo?.personaNueva)
        assertEquals(16, nuevo?.numeroCuota)
        assertEquals(LocalDate.of(2026, 11, 30), nuevo?.fechaVencimiento)
        assertTrue(viewModel.formulario.value.registroExitoso)
    }

    @Test
    fun registrar_conFechaAnteriorAHoy_seRechaza() {
        llenarCuotaPieDeLuis()
        viewModel.onFechaVencimientoCambia("01-10-2026")

        viewModel.onRegistrar(datos)

        assertEquals("La fecha no puede ser anterior a hoy (06-10-2026)", viewModel.formulario.value.errorFechaVencimiento)
    }

    @Test
    fun registrar_conFechaQueNoExiste_pideElFormatoCorrecto() {
        llenarCuotaPieDeLuis()
        viewModel.onFechaVencimientoCambia("31-02-2026")

        viewModel.onRegistrar(datos)

        assertEquals("Usa el formato DD-MM-AAAA, por ejemplo 30-11-2026", viewModel.formulario.value.errorFechaVencimiento)
    }

    @Test
    fun registrar_cuotaMayorQueElTotal_seRechaza() {
        llenarCuotaPieDeLuis(numeroCuota = "40")

        viewModel.onRegistrar(datos)

        assertEquals("La cuota no puede ser mayor que el total de cuotas", viewModel.formulario.value.errorCuota)
    }

    @Test
    fun registrar_soloConNumeroDeCuota_pideTambienElTotal() {
        llenarCuotaPieDeLuis(totalCuotas = "")

        viewModel.onRegistrar(datos)

        assertEquals("Completa el número de cuota y el total de cuotas", viewModel.formulario.value.errorCuota)
    }

    @Test
    fun registrar_sinCuotas_dejaLasCuotasVacias() {
        llenarCuotaPieDeLuis(numeroCuota = "", totalCuotas = "")
        viewModel.onConceptoCambia("Gastos notariales")

        val nuevo = viewModel.onRegistrar(datos)

        assertNull(nuevo?.numeroCuota)
        assertNull(nuevo?.totalCuotas)
    }

    @Test
    fun registrar_conRutDeUnaCuentaInterna_seRechaza() {
        llenarCuotaPieDeLuis()
        viewModel.onRutPersonaCambia("16.248.317-K", datos)

        viewModel.onRegistrar(datos)

        assertEquals("Ese RUT pertenece a una cuenta interna de PagoFlex, no a un cliente", viewModel.formulario.value.errorRutPersona)
    }

    @Test
    fun registrar_personaNuevaSinDatos_losPide() {
        llenarCuotaPieDeLuis()
        viewModel.onRutPersonaCambia("11.111.111-1", datos)

        viewModel.onRegistrar(datos)

        val estado = viewModel.formulario.value
        assertEquals("Ingresa los nombres de la persona", estado.errorNombresPersona)
        assertEquals("Ingresa los apellidos de la persona", estado.errorApellidosPersona)
        assertEquals("Ingresa un correo válido", estado.errorCorreoPersona)
        assertEquals("Ingresa un teléfono de contacto (al menos 8 dígitos)", estado.errorTelefonoPersona)
    }

    @Test
    fun registrar_personaNuevaConCorreoYaRegistrado_seRechaza() {
        llenarCuotaPieDeLuis()
        llenarPersonaNueva(correo = "crojas@correo.ejemplo")

        viewModel.onRegistrar(datos)

        assertEquals("Ese correo ya está registrado en PagoFlex", viewModel.formulario.value.errorCorreoPersona)
    }

    @Test
    fun registrar_personaNuevaCompleta_laIncluyeEnElCompromiso() {
        llenarCuotaPieDeLuis()
        llenarPersonaNueva()

        val nuevo = viewModel.onRegistrar(datos)

        assertNull(nuevo?.idPersona)
        assertEquals("erivas@gmail.com", nuevo?.personaNueva?.correo)
    }

    @Test
    fun escribirMonto_soloGuardaLosNumeros() {
        viewModel.onMontoCambia("$ 45.990")

        assertEquals("45990", viewModel.formulario.value.monto)
    }

    @Test
    fun boletaLeida_completaLosDatosSinBorrarElConceptoEscrito() {
        viewModel.onConceptoCambia("Mensualidad")
        viewModel.onLeyendoBoleta()
        val lectura = LecturaBoleta(monto = 45_990, vencimiento = LocalDate.of(2026, 11, 15), idEmpresa = 6, concepto = "Boleta de noviembre 2026")

        viewModel.onBoletaLeida(lectura, byteArrayOf(1, 2, 3), datos)

        val estado = viewModel.formulario.value
        assertFalse(estado.leyendoBoleta)
        assertTrue(estado.boletaConDatos)
        assertEquals("Mensualidad", estado.concepto)
        assertEquals("45990", estado.monto)
        assertEquals("15-11-2026", estado.fechaVencimiento)
        assertEquals(Empresas.CLUB_LOS_HALCONES, estado.empresa?.idEmpresa)
        assertNotNull(viewModel.imagenBoleta.value)
    }

    @Test
    fun boletaIlegible_avisaYConservaLoEscrito() {
        viewModel.onMontoCambia("45990")

        viewModel.onBoletaLeida(null, null, datos)

        assertEquals("No pudimos leer la foto. Completa los datos a mano.", viewModel.formulario.value.mensajeBoleta)
        assertEquals("45990", viewModel.formulario.value.monto)
    }

    @Test
    fun usarRut_conElCampoVacio_loCompleta() {
        viewModel.onUsarRut("12.476.318-5", datos)

        assertEquals("12.476.318-5", viewModel.formulario.value.rutPersona)
    }

    @Test
    fun usarRut_conUnRutYaEscrito_noLoReemplaza() {
        viewModel.onRutPersonaCambia("15.834.207-3", datos)

        viewModel.onUsarRut("12.476.318-5", datos)

        assertEquals("15.834.207-3", viewModel.formulario.value.rutPersona)
    }

    @Test
    fun limpiarFormulario_vuelveAlEstadoInicial() {
        llenarCuotaPieDeLuis()

        viewModel.onLimpiarFormulario()

        assertEquals(FormularioUiState(), viewModel.formulario.value)
    }

    @Test
    fun cargarEdicion_llenaLosCamposDelCompromiso() {
        viewModel.onCargarEdicion(pieVencidoDeLuis)

        assertEquals("30-09-2026", viewModel.edicion.value.fechaVencimiento)
        assertEquals("310000", viewModel.edicion.value.monto)
    }

    @Test
    fun cargarEdicion_porSegundaVez_noBorraLoEditado() {
        viewModel.onCargarEdicion(pieVencidoDeLuis)
        viewModel.onMontoEdicionCambia("300000")

        viewModel.onCargarEdicion(pieVencidoDeLuis)

        assertEquals("300000", viewModel.edicion.value.monto)
    }

    @Test
    fun guardarEdicion_vencidoQueConservaSuFecha_seAcepta() {
        viewModel.onCargarEdicion(pieVencidoDeLuis)
        viewModel.onMontoEdicionCambia("300000")

        val cambios = viewModel.onGuardarEdicion(pieVencidoDeLuis, datos)

        assertEquals(300_000, cambios?.monto)
    }

    @Test
    fun guardarEdicion_conUnaFechaPasadaNueva_seRechaza() {
        viewModel.onCargarEdicion(pieVencidoDeLuis)
        viewModel.onFechaEdicionCambia("01-10-2026")

        val cambios = viewModel.onGuardarEdicion(pieVencidoDeLuis, datos)

        assertNull(cambios)
        assertEquals("La nueva fecha no puede ser anterior a hoy (06-10-2026)", viewModel.edicion.value.errorFechaVencimiento)
    }

    @Test
    fun guardarEdicion_conLaCuotaDeOtroCompromiso_avisaQueEstaDuplicada() {
        viewModel.onCargarEdicion(pieVencidoDeLuis)
        viewModel.onNumeroCuotaEdicionCambia("15")

        val cambios = viewModel.onGuardarEdicion(pieVencidoDeLuis, datos)

        assertNull(cambios)
        assertNotNull(viewModel.edicion.value.errorDuplicado)
    }

    @Test
    fun guardarEdicion_deUnCompromisoPagado_muestraPorQueNoSePuede() {
        val pagado = datos.compromisoPorId(Compromisos.CREDITO_PAGADO_CAMILA)!!
        viewModel.onCargarEdicion(pagado)

        val cambios = viewModel.onGuardarEdicion(pagado, datos)

        assertNull(cambios)
        assertEquals("Un compromiso pagado no se modifica: su comprobante ya fue emitido", viewModel.edicion.value.errorEdicion)
    }

    @Test
    fun guardarEdicion_conConceptoVacioYMontoCero_marcaAmbosErrores() {
        viewModel.onCargarEdicion(pieVencidoDeLuis)
        viewModel.onConceptoEdicionCambia("  ")
        viewModel.onMontoEdicionCambia("0")

        viewModel.onGuardarEdicion(pieVencidoDeLuis, datos)

        assertEquals("El concepto es obligatorio", viewModel.edicion.value.errorConcepto)
        assertEquals("El monto debe ser un número entero mayor que cero", viewModel.edicion.value.errorMonto)
    }

    @Test
    fun guardarEdicion_sinCuotas_lasDejaVacias() {
        viewModel.onCargarEdicion(pieVencidoDeLuis)
        viewModel.onNumeroCuotaEdicionCambia("")
        viewModel.onTotalCuotasEdicionCambia("")

        val cambios = viewModel.onGuardarEdicion(pieVencidoDeLuis, datos)

        assertNull(cambios?.numeroCuota)
    }

    @Test
    fun errorDelServidorAlEditar_seMuestra() {
        viewModel.onErrorEdicion("No pudimos guardar los cambios")

        assertEquals("No pudimos guardar los cambios", viewModel.edicion.value.errorEdicion)
    }

    @Test
    fun enviarReporte_sinMotivo_loPide() {
        val solicitud = viewModel.onEnviarReporte(null)

        assertNull(solicitud)
        assertEquals("Elige el motivo del problema", viewModel.reporte.value.errorMotivo)
    }

    @Test
    fun enviarReporte_motivoOtroSinComentario_pideContarQuePaso() {
        viewModel.onMotivoReporteSeleccionado(MotivoReporte.OTRO)

        val solicitud = viewModel.onEnviarReporte(null)

        assertNull(solicitud)
        assertEquals("Cuéntanos brevemente qué pasó (obligatorio si eliges \"Otro\")", viewModel.reporte.value.errorComentario)
    }

    @Test
    fun enviarReporte_conComentarioMuyLargo_seRechaza() {
        viewModel.onMotivoReporteSeleccionado(MotivoReporte.NO_RECONOZCO)
        viewModel.onComentarioReporteCambia("a".repeat(501))

        viewModel.onEnviarReporte(null)

        assertEquals("Máximo 500 caracteres", viewModel.reporte.value.errorComentario)
    }

    @Test
    fun enviarReporte_compromisoYaReportado_muestraElBloqueo() {
        viewModel.onMotivoReporteSeleccionado(MotivoReporte.YA_PAGUE)
        val bloqueo = datos.motivoParaNoReportar(Compromisos.CUOTA_SOCIAL_EN_REVISION_BENJAMIN)

        val solicitud = viewModel.onEnviarReporte(bloqueo)

        assertNull(solicitud)
        assertEquals(bloqueo, viewModel.reporte.value.errorReporte)
    }

    @Test
    fun enviarReporte_valido_devuelveMotivoYComentarioSinEspacios() {
        viewModel.onMotivoReporteSeleccionado(MotivoReporte.OTRO)
        viewModel.onComentarioReporteCambia("  Me cobraron dos veces  ")

        val solicitud = viewModel.onEnviarReporte(datos.motivoParaNoReportar(Compromisos.PIE_VENCIDO_LUIS))

        assertEquals(SolicitudReporte(MotivoReporte.OTRO, "Me cobraron dos veces"), solicitud)
        assertTrue(viewModel.reporte.value.reporteEnviado)
    }

    @Test
    fun enviarRecomendacion_vacia_marcaLosCamposObligatorios() {
        val nueva = viewModel.onEnviarRecomendacion(emptyList(), datos.fechaHoy)

        val estado = viewModel.recomendacion.value
        assertNull(nueva)
        assertEquals("El nombre de la organización es obligatorio", estado.errorNombreOrganizacion)
        assertEquals("Elige el rubro", estado.errorRubro)
        assertEquals("Elige la comuna", estado.errorComuna)
    }

    @Test
    fun enviarRecomendacion_conRutInvalido_seRechaza() {
        llenarRecomendacionValida()
        viewModel.onRutOrganizacionCambia("76.845.213-1")

        viewModel.onEnviarRecomendacion(emptyList(), datos.fechaHoy)

        assertEquals("El RUT no es válido: revisa el dígito verificador", viewModel.recomendacion.value.errorRutOrganizacion)
    }

    @Test
    fun enviarRecomendacion_conContactoSinAutorizacion_pideConfirmarla() {
        llenarRecomendacionValida()
        viewModel.onNombreContactoCambia("Pedro Soto")

        viewModel.onEnviarRecomendacion(emptyList(), datos.fechaHoy)

        assertEquals(
            "Para guardar datos de contacto, confirma que esa persona autorizó que PagoFlex la contacte",
            viewModel.recomendacion.value.errorAutorizaContacto
        )
    }

    @Test
    fun enviarRecomendacion_contactoAutorizadoSinNombre_pideElNombre() {
        llenarRecomendacionValida()
        viewModel.onTelefonoContactoCambia("+56 9 1111 2222")
        viewModel.onCorreoContactoCambia("contacto@sinarroba")
        viewModel.onAutorizaContactoCambia(true)

        viewModel.onEnviarRecomendacion(emptyList(), datos.fechaHoy)

        assertEquals("Ingresa el nombre de la persona de contacto", viewModel.recomendacion.value.errorNombreContacto)
        assertEquals("Ingresa un correo válido", viewModel.recomendacion.value.errorCorreoContacto)
    }

    @Test
    fun enviarRecomendacion_organizacionYaRecomendada_muestraSuEstado() {
        llenarRecomendacionValida()
        viewModel.onNombreOrganizacionCambia("comunidad edificio parque los olmos")

        viewModel.onEnviarRecomendacion(datos.recomendacionesDe(Personas.CAMILA), datos.fechaHoy)

        assertEquals(
            "Ya recomendaste a Comunidad Edificio Parque Los Olmos. Su estado es: Contactada.",
            viewModel.recomendacion.value.errorRecomendacion
        )
    }

    @Test
    fun enviarRecomendacion_conCincoEnElMes_alcanzaElLimite() {
        llenarRecomendacionValida()
        val cincoDeOctubre = (1..5).map {
            datos.recomendaciones.first().copy(idRecomendacion = 20 + it, nombreOrganizacion = "Organización $it", fecha = LocalDateTime.of(2026, 10, it, 10, 0))
        }

        viewModel.onEnviarRecomendacion(cincoDeOctubre, datos.fechaHoy)

        assertEquals(
            "Puedes registrar hasta 5 recomendaciones por mes. ¡Gracias por tu entusiasmo!",
            viewModel.recomendacion.value.errorRecomendacion
        )
    }

    @Test
    fun enviarRecomendacion_valida_normalizaElRutYArmaElContacto() {
        llenarRecomendacionValida()
        viewModel.onRutOrganizacionCambia("76845213k")
        viewModel.onNombreContactoCambia("Pedro Soto")
        viewModel.onCorreoContactoCambia("psoto@taller.ejemplo")
        viewModel.onAutorizaContactoCambia(true)

        val nueva = viewModel.onEnviarRecomendacion(emptyList(), datos.fechaHoy)

        assertEquals("76.845.213-K", nueva?.rutOrganizacion)
        assertEquals("Pedro Soto", nueva?.contacto?.nombre)
        assertNull(nueva?.contacto?.telefono)
        assertTrue(viewModel.recomendacion.value.recomendacionEnviada)
    }

    @Test
    fun limpiarRecomendacion_vuelveAlEstadoInicial() {
        llenarRecomendacionValida()

        viewModel.onLimpiarRecomendacion()

        assertEquals(RecomendacionUiState(), viewModel.recomendacion.value)
    }
}
