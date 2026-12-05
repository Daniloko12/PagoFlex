package com.example.pagoflex.viewmodel

import com.example.pagoflex.data.remoto.ActualizacionCompromisos
import com.example.pagoflex.data.remoto.ErrorServidor
import com.example.pagoflex.data.remoto.RegistroPago
import com.example.pagoflex.data.remoto.RegistroRecomendacion
import com.example.pagoflex.data.remoto.RegistroReporte
import com.example.pagoflex.model.BaseDatos
import com.example.pagoflex.model.Canal
import com.example.pagoflex.model.ContactoNuevo
import com.example.pagoflex.model.EstadoCompromiso
import com.example.pagoflex.model.MarcaTarjeta
import com.example.pagoflex.model.MedioPago
import com.example.pagoflex.model.MotivoReporte
import com.example.pagoflex.model.NuevaRecomendacion
import com.example.pagoflex.model.SolicitudPago
import com.example.pagoflex.model.SolicitudReporte
import com.example.pagoflex.model.TarjetaNueva
import com.example.pagoflex.model.TipoMovimiento
import com.example.pagoflex.soporte.Compromisos
import com.example.pagoflex.soporte.Escenario
import com.example.pagoflex.soporte.Personas
import com.example.pagoflex.soporte.ReglaCorrutinas
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class PagoFlexViewModelPagosTest {
    @get:Rule
    val corrutinas = ReglaCorrutinas()

    private val escenario = Escenario(conSesionDe = Personas.CAMILA)
    private lateinit var viewModel: PagoFlexViewModel

    private val tarjetaNuevaDeCredito = TarjetaNueva(MedioPago.CREDITO, MarcaTarjeta.MASTERCARD, "4444", "CAMILA ROJAS", YearMonth.of(2029, 11))

    @Before
    fun abrirLaAppComoCamila() {
        viewModel = escenario.abrirApp()
    }

    private fun pagoEnviado(): RegistroPago = escenario.servidor.cuerpoDe("POST api/pagos")

    @Test
    fun motivoParaNoPagar_compromisoPropioPendiente_permitePagar() {
        val motivo = viewModel.motivoParaNoPagar(Compromisos.ARRIENDO_CAMILA)

        assertNull(motivo)
    }

    @Test
    fun motivoParaNoPagar_compromisoDeOtraPersona_loBloquea() {
        val motivo = viewModel.motivoParaNoPagar(Compromisos.SEGURO_PAGADO_ROSA)

        assertEquals("Este compromiso no está a tu nombre", motivo)
    }

    @Test
    fun motivoParaNoPagar_enModoSinConexion_explicaQueNoSeCobro() = runTest {
        viewModel.cambiarConexion(true)
        viewModel.sinConexion.first { it }

        val motivo = viewModel.motivoParaNoPagar(Compromisos.ARRIENDO_CAMILA)

        assertEquals(
            "No pudimos confirmar el pago porque no hay conexión. No se hizo ningún cobro y tu compromiso sigue igual.",
            motivo
        )
    }

    @Test
    fun motivoParaNoPagar_comoAdministrador_explicaQueSuRolNoPaga() {
        val administrador = Escenario(conSesionDe = Personas.ADMIN_ANDRES).abrirApp()

        val motivo = administrador.motivoParaNoPagar(Compromisos.ARRIENDO_CAMILA)

        assertEquals("Tu rol (Administrador) no permite: pagar sus propios compromisos", motivo)
    }

    @Test
    fun pagar_conPagoSimulado_registraElPagoPorElMontoTotal() = runTest {
        val resultado = viewModel.pagar(Compromisos.ARRIENDO_CAMILA, SolicitudPago(MedioPago.SIMULADO))

        assertTrue(resultado.isSuccess)
        assertEquals(520_000, pagoEnviado().pago.montoPagado)
        assertEquals(Canal.APP, pagoEnviado().pago.canal)
        assertEquals("CPR-000454", pagoEnviado().pago.numeroComprobante)
        assertEquals(EstadoCompromiso.PAGADO, pagoEnviado().compromiso.estado)
    }

    @Test
    fun pagar_unaCuotaQueNoEsLaUltima_generaLaCuotaDelMesSiguiente() = runTest {
        val resultado = viewModel.pagar(Compromisos.ARRIENDO_CAMILA, SolicitudPago(MedioPago.SIMULADO))

        val siguiente = resultado.getOrThrow().siguienteCuota
        assertEquals("Arriendo departamento noviembre", siguiente?.concepto)
        assertEquals(11, siguiente?.numeroCuota)
        assertEquals(LocalDate.of(2026, 11, 10), siguiente?.fechaVencimiento)
        assertEquals(TipoMovimiento.CUOTA_GENERADA, pagoEnviado().movimientos.last().tipo)
    }

    @Test
    fun pagar_elUnicoVencidoPorPrimeraVezEnLaApp_entregaDosReconocimientos() = runTest {
        val resultado = viewModel.pagar(Compromisos.CUOTA_SOCIAL_VENCIDA_CAMILA, SolicitudPago(MedioPago.SIMULADO))

        assertEquals(listOf("Primer pago desde la app", "¡Te pusiste al día!"), resultado.getOrThrow().reconocimientos)
        assertEquals(17_000, pagoEnviado().pago.montoPagado)
    }

    @Test
    fun pagar_conTarjetaGuardada_usaEsaTarjeta() = runTest {
        viewModel.pagar(Compromisos.ARRIENDO_CAMILA, SolicitudPago(MedioPago.DEBITO, idTarjeta = 1))

        assertEquals(1, pagoEnviado().pago.idTarjeta)
        assertNull(pagoEnviado().tarjetaNueva)
    }

    @Test
    fun pagar_conTarjetaDeOtroMedioDePago_noSePaga() = runTest {
        val resultado = viewModel.pagar(Compromisos.ARRIENDO_CAMILA, SolicitudPago(MedioPago.CREDITO, idTarjeta = 1))

        assertEquals(PagoFlexViewModel.MENSAJE_PAGO_FALLIDO, resultado.exceptionOrNull()?.message)
        assertTrue(escenario.servidor.rutas.isEmpty())
    }

    @Test
    fun pagar_conDebitoSinTarjeta_noSePaga() = runTest {
        val resultado = viewModel.pagar(Compromisos.ARRIENDO_CAMILA, SolicitudPago(MedioPago.DEBITO))

        assertEquals(PagoFlexViewModel.MENSAJE_PAGO_FALLIDO, resultado.exceptionOrNull()?.message)
    }

    @Test
    fun pagar_conTarjetaNuevaQueSeGuarda_laRegistraJuntoAlPago() = runTest {
        viewModel.pagar(
            Compromisos.ARRIENDO_CAMILA,
            SolicitudPago(MedioPago.CREDITO, tarjetaNueva = tarjetaNuevaDeCredito, guardarTarjeta = true)
        )

        assertEquals(4, pagoEnviado().tarjetaNueva?.idTarjeta)
        assertTrue(pagoEnviado().tarjetaNueva?.guardada == true)
        assertEquals(4, pagoEnviado().pago.idTarjeta)
    }

    @Test
    fun pagar_compromisoDeOtraPersona_noSePaga() = runTest {
        val resultado = viewModel.pagar(Compromisos.SEGURO_PAGADO_ROSA, SolicitudPago(MedioPago.SIMULADO))

        assertEquals("Este compromiso no está a tu nombre", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun pagar_comoAdministrador_noTienePermiso() = runTest {
        val administrador = Escenario(conSesionDe = Personas.ADMIN_ANDRES).abrirApp()

        val resultado = administrador.pagar(Compromisos.ARRIENDO_CAMILA, SolicitudPago(MedioPago.SIMULADO))

        assertEquals("Tu rol (Administrador) no permite: pagar sus propios compromisos", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun pagar_servidorRechazaElPago_devuelveSuMensaje() = runTest {
        escenario.servidor.falla = ErrorServidor("El compromiso ya fue pagado")

        val resultado = viewModel.pagar(Compromisos.ARRIENDO_CAMILA, SolicitudPago(MedioPago.SIMULADO))

        assertEquals("El compromiso ya fue pagado", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun tarjetaRepetida_mismaMarcaUltimos4YMedio_esVerdadero() {
        val repetida = TarjetaNueva(MedioPago.DEBITO, MarcaTarjeta.VISA, "4821", "CAMILA ROJAS", YearMonth.of(2028, 8))

        assertTrue(viewModel.tarjetaRepetida(repetida))
    }

    @Test
    fun agregarTarjeta_nueva_seGuardaEnElServidor() = runTest {
        val resultado = viewModel.agregarTarjeta(tarjetaNuevaDeCredito)

        assertEquals(4, resultado.getOrThrow().idTarjeta)
        assertEquals(listOf("POST api/tarjetas"), escenario.servidor.rutas)
    }

    @Test
    fun agregarTarjeta_repetida_seRechaza() = runTest {
        val repetida = TarjetaNueva(MedioPago.CREDITO, MarcaTarjeta.MASTERCARD, "1934", "CAMILA ROJAS", YearMonth.of(2027, 11))

        val resultado = viewModel.agregarTarjeta(repetida)

        assertEquals("Ya tienes guardada esa tarjeta", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun quitarTarjeta_propia_laQuitaDelServidor() = runTest {
        val error = viewModel.quitarTarjeta(1)

        assertNull(error)
        assertEquals(listOf("DELETE api/tarjetas/1"), escenario.servidor.rutas)
    }

    @Test
    fun quitarTarjeta_deOtraPersona_noLaEncuentra() = runTest {
        val error = viewModel.quitarTarjeta(3)

        assertEquals("No encontramos esa tarjeta", error)
    }

    @Test
    fun reportar_compromisoPendiente_loDejaEnRevision() = runTest {
        val resultado = viewModel.reportar(Compromisos.ARRIENDO_CAMILA, SolicitudReporte(MotivoReporte.NO_RECONOZCO, null))

        val enviado = escenario.servidor.cuerpoDe<RegistroReporte>("POST api/reportes")
        assertEquals("REP-0012", resultado.getOrThrow().numero)
        assertEquals(EstadoCompromiso.EN_REVISION, enviado.compromiso.estado)
    }

    @Test
    fun reportar_compromisoPagado_noSePermite() = runTest {
        val resultado = viewModel.reportar(Compromisos.CREDITO_PAGADO_CAMILA, SolicitudReporte(MotivoReporte.YA_PAGUE, null))

        assertEquals("Solo puedes reportar compromisos pendientes o vencidos", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun registrarRecomendacion_conContacto_loGuardaComoAutorizado() = runTest {
        val nueva = NuevaRecomendacion("Taller Mecánico Sur", null, 14, 1, ContactoNuevo("Pedro Soto", "psoto@taller.ejemplo", null))

        val resultado = viewModel.registrarRecomendacion(nueva)

        val enviada = escenario.servidor.cuerpoDe<RegistroRecomendacion>("POST api/recomendaciones")
        assertEquals("REC-0007", resultado.getOrThrow().numero)
        assertTrue(enviada.contacto?.autorizaContacto == true)
    }

    @Test
    fun registrarRecomendacion_comoSoporte_noTienePermiso() = runTest {
        val soporte = Escenario(conSesionDe = Personas.SOPORTE_CAROLINA).abrirApp()

        val resultado = soporte.registrarRecomendacion(NuevaRecomendacion("Taller Mecánico Sur", null, 14, 1, null))

        assertEquals("Tu rol (Soporte) no permite: recomendar una organización", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun sincronizar_conCompromisosQueVencieron_losMarcaVencidosEnElServidor() = runTest {
        escenario.base = BaseDatos(fechaHoy = LocalDate.of(2026, 10, 11))

        val sincronizo = viewModel.sincronizar()

        val enviados = escenario.servidor.cuerpoDe<ActualizacionCompromisos>("PUT api/compromisos")
        assertTrue(sincronizo)
        assertTrue(enviados.compromisos.all { it.estado == EstadoCompromiso.VENCIDO })
        assertTrue(enviados.movimientos.all { it.tipo == TipoMovimiento.COMPROMISO_VENCIDO })
    }

    @Test
    fun sincronizar_sinCambios_noEnviaNadaAlServidor() = runTest {
        val sincronizo = viewModel.sincronizar()

        assertTrue(sincronizo)
        assertTrue(escenario.servidor.rutas.isEmpty())
    }

    @Test
    fun sincronizar_enModoSinConexion_noSincroniza() = runTest {
        viewModel.cambiarConexion(true)

        val sincronizo = viewModel.sincronizar()

        assertFalse(sincronizo)
    }

    @Test
    fun sincronizar_conElServidorApagado_noSincroniza() = runTest {
        escenario.servidorApagado = true

        val sincronizo = viewModel.sincronizar()

        assertFalse(sincronizo)
    }

    @Test
    fun cambiarConexion_alVolverEnLinea_sincronizaLosVencimientos() {
        viewModel.cambiarConexion(true)
        escenario.base = BaseDatos(fechaHoy = LocalDate.of(2026, 10, 11))

        viewModel.cambiarConexion(false)

        assertTrue("PUT api/compromisos" in escenario.servidor.rutas)
    }

    @Test
    fun boletaDe_compromisoPropio_descargaLaFoto() = runTest {
        val foto = byteArrayOf(4, 5, 6)
        escenario.archivos["/api/archivos/boletas/compromiso-101.jpg"] = foto

        val descargada = viewModel.boletaDe(Compromisos.ARRIENDO_CAMILA)

        assertArrayEquals(foto, descargada)
    }

    @Test
    fun boletaDe_compromisoDeOtraPersona_noSeMuestra() = runTest {
        escenario.archivos["/api/archivos/boletas/compromiso-108.jpg"] = byteArrayOf(1)

        val descargada = viewModel.boletaDe(Compromisos.SEGURO_PAGADO_ROSA)

        assertNull(descargada)
    }
}
