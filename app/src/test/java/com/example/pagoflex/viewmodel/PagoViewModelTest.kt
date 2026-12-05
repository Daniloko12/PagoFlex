package com.example.pagoflex.viewmodel

import com.example.pagoflex.model.BaseDatos
import com.example.pagoflex.model.LecturaTarjeta
import com.example.pagoflex.model.MarcaTarjeta
import com.example.pagoflex.model.MedioPago
import com.example.pagoflex.model.motivoParaNoPagar
import com.example.pagoflex.model.tarjetasGuardadas
import com.example.pagoflex.soporte.Compromisos
import com.example.pagoflex.soporte.Personas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class PagoViewModelTest {
    private val datos = BaseDatos()
    private val hoy = datos.fechaHoy
    private val debitosDeCamila = datos.tarjetasGuardadas(Personas.CAMILA, MedioPago.DEBITO)
    private val viewModel = PagoViewModel()

    private fun escribirTarjetaNueva(numero: String = "5555 5555 5555 4444", vencimiento: String = "11/29") {
        viewModel.onNumeroTarjetaCambia(numero)
        viewModel.onTitularTarjetaCambia("Rosa Contreras")
        viewModel.onVencimientoTarjetaCambia(vencimiento)
        viewModel.onCvvCambia("123")
    }

    @Test
    fun pagar_sinElegirMedioDePago_loPide() {
        val solicitud = viewModel.onPagar(null, emptyList(), hoy)

        assertNull(solicitud)
        assertEquals("Elige cómo quieres pagar", viewModel.pago.value.errorMedioPago)
    }

    @Test
    fun pagar_conUnBloqueo_muestraElMotivoYNoPaga() {
        viewModel.onMedioPagoSeleccionado(MedioPago.SIMULADO)
        val bloqueo = datos.motivoParaNoPagar(Compromisos.ARRIENDO_CAMILA, sinConexion = true)

        val solicitud = viewModel.onPagar(bloqueo, emptyList(), hoy)

        assertNull(solicitud)
        assertEquals(bloqueo, viewModel.pago.value.errorPago)
        assertFalse(viewModel.pago.value.pagoExitoso)
    }

    @Test
    fun elegirMedio_conTarjetasGuardadas_seleccionaLaPrimera() {
        viewModel.onMedioPagoSeleccionado(MedioPago.DEBITO, debitosDeCamila)

        assertEquals(1, viewModel.pago.value.idTarjeta)
        assertFalse(viewModel.pago.value.usarTarjetaNueva)
    }

    @Test
    fun elegirMedio_sinTarjetasGuardadas_pideUnaTarjetaNueva() {
        viewModel.onMedioPagoSeleccionado(MedioPago.CREDITO, emptyList())

        assertTrue(viewModel.pago.value.usarTarjetaNueva)
    }

    @Test
    fun pagar_conTarjetaGuardada_enviaSoloSuId() {
        viewModel.onMedioPagoSeleccionado(MedioPago.DEBITO, debitosDeCamila)

        val solicitud = viewModel.onPagar(null, debitosDeCamila, hoy)

        assertEquals(1, solicitud?.idTarjeta)
        assertNull(solicitud?.tarjetaNueva)
        assertTrue(viewModel.pago.value.pagoExitoso)
    }

    @Test
    fun pagar_conUnaTarjetaQueNoEstaEntreLasGuardadas_pideElegirOtra() {
        viewModel.onMedioPagoSeleccionado(MedioPago.DEBITO, debitosDeCamila)
        viewModel.onTarjetaSeleccionada(99)

        val solicitud = viewModel.onPagar(null, debitosDeCamila, hoy)

        assertNull(solicitud)
        assertEquals("Elige una de tus tarjetas o usa otra", viewModel.pago.value.errorTarjeta)
    }

    @Test
    fun quitarTarjetaSeleccionada_pasaAUsarUnaTarjetaNueva() {
        viewModel.onMedioPagoSeleccionado(MedioPago.DEBITO, debitosDeCamila)

        viewModel.onTarjetaSeleccionada(null)

        assertTrue(viewModel.pago.value.usarTarjetaNueva)
    }

    @Test
    fun pagar_conTarjetaNuevaIncompleta_marcaElErrorDeCadaCampo() {
        viewModel.onMedioPagoSeleccionado(MedioPago.CREDITO)
        viewModel.onNumeroTarjetaCambia("4111")

        val solicitud = viewModel.onPagar(null, emptyList(), hoy)

        assertNull(solicitud)
        assertEquals("El número está incompleto", viewModel.pago.value.errorNumeroTarjeta)
        assertEquals("Ingresa el nombre tal como aparece en la tarjeta", viewModel.pago.value.errorTitularTarjeta)
        assertEquals("Ingresa el vencimiento", viewModel.pago.value.errorVencimientoTarjeta)
        assertEquals("Ingresa el código de seguridad", viewModel.pago.value.errorCvv)
    }

    @Test
    fun pagar_conTarjetaNueva_soloViajanMarcaYUltimosCuatroDigitos() {
        viewModel.onMedioPagoSeleccionado(MedioPago.CREDITO)
        escribirTarjetaNueva()
        viewModel.onGuardarTarjetaCambia(true)

        val solicitud = viewModel.onPagar(null, emptyList(), hoy)

        assertEquals("4444", solicitud?.tarjetaNueva?.ultimos4)
        assertEquals(MarcaTarjeta.MASTERCARD, solicitud?.tarjetaNueva?.marca)
        assertFalse(solicitud.toString().contains("555555555555"))
        assertTrue(solicitud?.guardarTarjeta == true)
    }

    @Test
    fun pagar_conPagoSimulado_noPideTarjeta() {
        viewModel.onMedioPagoSeleccionado(MedioPago.SIMULADO)

        val solicitud = viewModel.onPagar(null, emptyList(), hoy)

        assertEquals(MedioPago.SIMULADO, solicitud?.medioPago)
        assertNull(solicitud?.tarjetaNueva)
    }

    @Test
    fun cvv_deAmericanExpress_aceptaCuatroDigitos() {
        viewModel.onNumeroTarjetaCambia("3782 822463 10005")

        viewModel.onCvvCambia("12345")

        assertEquals("1234", viewModel.pago.value.cvv)
    }

    @Test
    fun agregarTarjeta_vencida_noSeGuarda() {
        viewModel.onMedioTarjetaSeleccionado(MedioPago.CREDITO)
        viewModel.onNumeroTarjetaNuevaCambia("5555-5555-5555-4444")
        viewModel.onTitularTarjetaNuevaCambia("Rosa Contreras")
        viewModel.onVencimientoTarjetaNuevaCambia("09/25")
        viewModel.onCvvTarjetaNuevaCambia("123")

        val nueva = viewModel.onAgregarTarjeta(hoy)

        assertNull(nueva)
        assertEquals("Esta tarjeta está vencida", viewModel.tarjeta.value.errorVencimiento)
    }

    @Test
    fun agregarTarjeta_valida_devuelveLaTarjetaSinElNumeroCompleto() {
        viewModel.onMedioTarjetaSeleccionado(MedioPago.CREDITO)
        viewModel.onNumeroTarjetaNuevaCambia("5555-5555-5555-4444")
        viewModel.onTitularTarjetaNuevaCambia("Rosa Contreras")
        viewModel.onVencimientoTarjetaNuevaCambia("11/29")
        viewModel.onCvvTarjetaNuevaCambia("123")

        val nueva = viewModel.onAgregarTarjeta(hoy)

        assertEquals(MarcaTarjeta.MASTERCARD, nueva?.marca)
        assertEquals("4444", nueva?.ultimos4)
        assertEquals("ROSA CONTRERAS", nueva?.titular)
        assertEquals(YearMonth.of(2029, 11), nueva?.vencimiento)
    }

    @Test
    fun tarjetaRepetida_muestraElAviso() {
        viewModel.onTarjetaRepetida()

        assertEquals("Ya tienes guardada esta tarjeta", viewModel.tarjeta.value.errorTarjeta)
    }

    @Test
    fun tarjetaLeida_completaNumeroVencimientoYTitular() {
        viewModel.onLeyendoTarjeta()

        viewModel.onTarjetaLeida(LecturaTarjeta("5555555555554444", YearMonth.of(2029, 11), "CAMILA ROJAS"))

        val estado = viewModel.tarjeta.value
        assertEquals("5555555555554444", estado.numero)
        assertEquals("1129", estado.vencimiento)
        assertEquals("CAMILA ROJAS", estado.titular)
        assertFalse(estado.leyendoTarjeta)
        assertTrue(estado.lecturaConDatos)
    }

    @Test
    fun tarjetaLeida_soloConNumero_conservaLoQueYaSeEscribio() {
        viewModel.onTitularTarjetaNuevaCambia("Rosa Contreras")
        viewModel.onVencimientoTarjetaNuevaCambia("08/28")

        viewModel.onTarjetaLeida(LecturaTarjeta(numero = "4111111111111111"))

        assertEquals("Rosa Contreras", viewModel.tarjeta.value.titular)
        assertEquals("0828", viewModel.tarjeta.value.vencimiento)
    }

    @Test
    fun tarjetaIlegible_avisaYNoBorraNada() {
        viewModel.onNumeroTarjetaNuevaCambia("4111")

        viewModel.onTarjetaLeida(null)

        assertEquals("4111", viewModel.tarjeta.value.numero)
        assertEquals("No pudimos leer la foto. Completa los datos a mano.", viewModel.tarjeta.value.mensajeLectura)
        assertFalse(viewModel.tarjeta.value.lecturaConDatos)
    }

    @Test
    fun tarjetaLeida_deAmericanExpress_ajustaElLargoDelCvv() {
        viewModel.onCvvTarjetaNuevaCambia("123")

        viewModel.onTarjetaLeida(LecturaTarjeta(numero = "378282246310005"))

        assertEquals("123", viewModel.tarjeta.value.cvv)
    }
}
