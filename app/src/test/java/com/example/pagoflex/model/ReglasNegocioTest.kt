package com.example.pagoflex.model

import com.example.pagoflex.soporte.Compromisos
import com.example.pagoflex.soporte.Reportes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

class ReglasNegocioTest {
    private val datos = BaseDatos()
    private val hoy = datos.fechaHoy
    private val arriendoEnCuotas = datos.compromisoPorId(Compromisos.ARRIENDO_CAMILA)!!
    private val aporteSinCuotas = datos.compromisoPorId(Compromisos.APORTE_SIN_CUOTAS_CAMILA)!!
    private val cuotaVencida = datos.compromisoPorId(Compromisos.CUOTA_SOCIAL_VENCIDA_CAMILA)!!

    @Test
    fun formatoPesos_separaLosMilesConPunto() {
        assertEquals("$ 1.234.567", formatoPesos(1_234_567))
    }

    @Test
    fun formatoPesosCorto_abreviaMillonesYMiles() {
        assertEquals("$1,5 M", formatoPesosCorto(1_500_000))
        assertEquals("$2 M", formatoPesosCorto(2_000_000))
        assertEquals("$46 mil", formatoPesosCorto(45_990))
        assertEquals("$900", formatoPesosCorto(900))
    }

    @Test
    fun formatoFechaHora_usaDiaMesAnioYHora() {
        assertEquals("06-10-2026 08:30", formatoFechaHora(LocalDateTime.of(2026, 10, 6, 8, 30)))
    }

    @Test
    fun milisUtc_idaYVuelta_devuelveLaMismaFecha() {
        val fecha = LocalDate.of(2026, 12, 6)

        assertEquals(fecha, fechaDesdeMilisUtc(milisUtcDe(fecha)))
    }

    @Test
    fun etiquetaMonto_enCuotas_diceMontoDeCadaCuota() {
        assertEquals("Monto de cada cuota", etiquetaMonto(arriendoEnCuotas))
    }

    @Test
    fun etiquetaMonto_sinCuotasOUnaSola_diceMontoTotal() {
        assertEquals("Monto total", etiquetaMonto(aporteSinCuotas))
        assertEquals("Monto total", etiquetaMonto(1))
    }

    @Test
    fun montoTotalCompromiso_enCuotas_multiplicaPorElTotalDeCuotas() {
        assertEquals(6_240_000L, montoTotalCompromiso(arriendoEnCuotas))
        assertEquals(10_000L, montoTotalCompromiso(aporteSinCuotas))
    }

    @Test
    fun detalleMonto_enCuotas_muestraCuotaYTotal() {
        assertEquals(
            "${formatoPesos(310_000)} por cuota · ${formatoPesos(11_160_000)} en total (36 cuotas)",
            detalleMonto(310_000, 36)
        )
    }

    @Test
    fun detalleMonto_unSoloPago_loDice() {
        assertEquals("${formatoPesos(45_990)} en un solo pago", detalleMonto(45_990, null))
    }

    @Test
    fun detalleMonto_sinMonto_noMuestraNada() {
        assertNull(detalleMonto(null, 12))
        assertNull(detalleMonto(0, 12))
    }

    @Test
    fun parsearFecha_formatoChileno_laLee() {
        assertEquals(LocalDate.of(2026, 11, 30), parsearFecha(" 30-11-2026 "))
    }

    @Test
    fun parsearFecha_diaQueNoExiste_devuelveNull() {
        assertNull(parsearFecha("31-02-2026"))
    }

    @Test
    fun etiquetasDeMes_usanElNombreEnEspanol() {
        assertEquals("Octubre 2026", etiquetaMes(YearMonth.of(2026, 10)))
        assertEquals("Oct", etiquetaMesCorta(YearMonth.of(2026, 10)))
    }

    @Test
    fun conceptoSiguiente_cambiaElMesRespetandoMayusculas() {
        assertEquals("Cuota social enero", conceptoSiguiente("Cuota social diciembre"))
        assertEquals("Arriendo Noviembre", conceptoSiguiente("Arriendo Octubre"))
    }

    @Test
    fun conceptoSiguiente_sinMes_quedaIgual() {
        assertEquals("Crédito de consumo", conceptoSiguiente("Crédito de consumo"))
    }

    @Test
    fun formatoPorcentaje_usaComaDecimal() {
        assertEquals("91,7%", formatoPorcentaje(91.66))
    }

    @Test
    fun validarRut_conDigitoVerificadorCorrecto_esValido() {
        assertTrue(validarRut("15.834.207-3"))
        assertTrue(validarRut("16248317k"))
    }

    @Test
    fun validarRut_incorrectoOMalFormado_noEsValido() {
        assertFalse(validarRut("15.834.207-4"))
        assertFalse(validarRut("1"))
        assertFalse(validarRut("123.456.789-0"))
    }

    @Test
    fun normalizarRut_agregaPuntosYGuion() {
        assertEquals("15.834.207-3", normalizarRut("158342073"))
        assertEquals("1", normalizarRut(" 1 "))
    }

    @Test
    fun ocultarRut_soloMuestraElPrimerGrupoYElDigito() {
        assertEquals("15.•••.•••-3", ocultarRut("15.834.207-3"))
    }

    @Test
    fun requisitosPendientes_claveDebil_listaLoQueFalta() {
        assertEquals(
            listOf(RequisitoClave.LARGO, RequisitoClave.MAYUSCULA, RequisitoClave.NUMERO, RequisitoClave.ESPECIAL),
            requisitosPendientes("abc")
        )
    }

    @Test
    fun claveValida_conEspacios_noEsValida() {
        assertTrue(claveValida(CLAVE_DE_PRUEBA))
        assertFalse(claveValida("Pago 2026#"))
    }

    @Test
    fun errorClaveNueva_explicaElProblemaConcreto() {
        assertEquals("Crea tu contraseña", errorClaveNueva(""))
        assertEquals("Máximo 20 caracteres", errorClaveNueva("Pago#2026" + "a".repeat(12)))
        assertEquals("Te falta: un carácter especial, por ejemplo # ! . * @", errorClaveNueva("Pagoo2026"))
        assertEquals("Te faltan 4 de los 5 requisitos de seguridad", errorClaveNueva("abc"))
        assertNull(errorClaveNueva(CLAVE_DE_PRUEBA))
    }

    @Test
    fun errorConfirmacionClave_vacia_pideRepetirla() {
        assertEquals("Repite tu contraseña", errorConfirmacionClave(CLAVE_DE_PRUEBA, " "))
    }

    @Test
    fun sha256_deUnTextoConocido_daElHashEsperado() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", sha256("abc"))
    }

    @Test
    fun hashClave_mismoRutEscritoDistinto_daElMismoHash() {
        assertEquals(hashClave("158342073", CLAVE_DE_PRUEBA), hashClave("15.834.207-3", CLAVE_DE_PRUEBA))
    }

    @Test
    fun correoValido_revisaArrobaPuntoYEspacios() {
        assertTrue(correoValido("a@b.cl"))
        assertFalse(correoValido("a@b"))
        assertFalse(correoValido("a@.cl"))
        assertFalse(correoValido("a b@c.cl"))
        assertFalse(correoValido("a@b.cl."))
    }

    @Test
    fun telefonoValido_necesitaOchoDigitos() {
        assertTrue(telefonoValido("+56 9 1234 5678"))
        assertFalse(telefonoValido("1234-567"))
    }

    @Test
    fun textoCuota_soloSiTieneCuotas() {
        assertEquals("Cuota 10/12", textoCuota(arriendoEnCuotas))
        assertNull(textoCuota(aporteSinCuotas))
    }

    @Test
    fun diasAtraso_cuentaDesdeElVencimiento() {
        assertEquals(1, diasAtraso(cuotaVencida, hoy))
        assertEquals(0, diasAtraso(arriendoEnCuotas, hoy))
    }

    @Test
    fun totalAPagar_vencido_sumaElRecargo() {
        assertEquals(17_000, totalAPagar(cuotaVencida))
        assertEquals(520_000, totalAPagar(arriendoEnCuotas))
    }

    @Test
    fun pagoATiempo_pagoDespuesDelVencimiento_noEsATiempo() {
        val pago = datos.pagos.first { it.idCompromiso == 72 }
        val compromiso = datos.compromisoPorId(72)!!

        assertFalse(pagoATiempo(pago, compromiso))
        assertEquals(2, diasAtrasoDelPago(pago, compromiso))
    }

    @Test
    fun diasHabilesEntre_noCuentaSabadoNiDomingo() {
        assertEquals(1, diasHabilesEntre(LocalDate.of(2026, 10, 2), LocalDate.of(2026, 10, 5)))
    }

    @Test
    fun reporteAtrasado_abiertoMasDeDosDiasHabiles_estaAtrasado() {
        assertTrue(reporteAtrasado(datos.reportePorId(Reportes.ABIERTO_BENJAMIN)!!, hoy))
        assertFalse(reporteAtrasado(datos.reportePorId(Reportes.EN_GESTION_DE_DANIELA)!!, hoy))
    }

    @Test
    fun calcularIndicador_conMenosDeTresCompromisos_noSeCalcula() {
        assertNull(calcularIndicador(2, 2))
        assertEquals(91.7, calcularIndicador(36, 33)!!, 0.0)
    }

    @Test
    fun categoriaCumplimiento_segunElPorcentaje() {
        assertEquals(CategoriaCumplimiento.EJEMPLAR, categoriaCumplimiento(95.0))
        assertEquals(CategoriaCumplimiento.AL_DIA, categoriaCumplimiento(80.0))
        assertEquals(CategoriaCumplimiento.EN_CAMINO, categoriaCumplimiento(79.9))
        assertEquals(CategoriaCumplimiento.INSUFICIENTE, categoriaCumplimiento(null))
    }

    @Test
    fun mensajeCategoria_cadaCategoriaTieneSuMensaje() {
        val mensajes = CategoriaCumplimiento.entries.map { mensajeCategoria(it) }

        assertEquals(CategoriaCumplimiento.entries.size, mensajes.distinct().size)
        assertEquals("La mayoría de tus pagos llegan a tiempo.", mensajeCategoria(CategoriaCumplimiento.AL_DIA))
    }

    @Test
    fun tasaCobranza_descuentaLosAnulados() {
        assertEquals(92.7, tasaCobranza(89, 96, 0)!!, 0.0)
        assertNull(tasaCobranza(5, 10, 10))
    }

    @Test
    fun ajustarHorarioAviso_noAvisaDeNoche() {
        val dia = LocalDate.of(2026, 10, 6)

        assertEquals(dia.atTime(8, 0), ajustarHorarioAviso(dia.atTime(7, 30)))
        assertEquals(dia.plusDays(1).atTime(8, 0), ajustarHorarioAviso(dia.atTime(22, 15)))
        assertEquals(dia.atTime(13, 0), ajustarHorarioAviso(dia.atTime(13, 0)))
    }

    @Test
    fun actualizarVencimientos_pendienteYaVencido_pasaAVencidoConRecargo() {
        val actualizado = actualizarVencimientos(listOf(arriendoEnCuotas), datos.empresas, LocalDate.of(2026, 10, 11)).single()

        assertEquals(EstadoCompromiso.VENCIDO, actualizado.estado)
        assertEquals(7_500, actualizado.recargoAplicado)
        assertEquals(LocalDateTime.of(2026, 10, 11, 0, 0), actualizado.fechaCambioEstado)
    }

    @Test
    fun actualizarVencimientos_pendienteAlDia_quedaIgual() {
        assertEquals(listOf(arriendoEnCuotas), actualizarVencimientos(listOf(arriendoEnCuotas), datos.empresas, hoy))
    }

    @Test
    fun luhnValido_reconoceNumerosDeTarjetaReales() {
        assertTrue(luhnValido("4111 1111 1111 1111"))
        assertFalse(luhnValido("4111 1111 1111 1112"))
        assertFalse(luhnValido("4111"))
    }

    @Test
    fun marcaDe_reconoceLaMarcaPorLosPrimerosDigitos() {
        assertEquals(MarcaTarjeta.VISA, marcaDe("4111111111111111"))
        assertEquals(MarcaTarjeta.MASTERCARD, marcaDe("5555555555554444"))
        assertEquals(MarcaTarjeta.MASTERCARD, marcaDe("2221000000000009"))
        assertEquals(MarcaTarjeta.AMEX, marcaDe("378282246310005"))
        assertEquals(MarcaTarjeta.OTRA, marcaDe("6011111111111117"))
    }

    @Test
    fun parsearVencimientoTarjeta_aceptaSoloMesAnioValidos() {
        assertEquals(YearMonth.of(2028, 8), parsearVencimientoTarjeta("08/28"))
        assertNull(parsearVencimientoTarjeta("13/28"))
        assertNull(parsearVencimientoTarjeta("8/28"))
    }

    @Test
    fun formatosDeTarjeta_muestranLoJustoYNecesario() {
        assertEquals("08/28", formatoVencimiento(YearMonth.of(2028, 8)))
        assertEquals("4111 1111 1111 1111", formatoNumeroTarjeta("4111111111111111"))
        assertEquals("Visa •••• 4821", textoTarjeta(datos.tarjetaPorId(1)!!))
    }

    @Test
    fun validarTarjeta_detectaCadaErrorDelFormulario() {
        val errores = validarTarjeta("4111 1111 1111 1112", "Ana 2", "1328", "12", hoy)

        assertEquals("Revisa el número: no corresponde a una tarjeta válida", errores.numero)
        assertEquals("El nombre no lleva números", errores.titular)
        assertEquals("Usa el formato MM/AA, por ejemplo 08/28", errores.vencimiento)
        assertEquals("Son 3 dígitos, al reverso de la tarjeta", errores.cvv)
        assertTrue(errores.hayErrores)
    }

    @Test
    fun validarTarjeta_nombreMuyCorto_pideElNombreCompleto() {
        assertEquals("Escribe el nombre completo", validarTarjeta("4111111111111111", "Al", "08/28", "123", hoy).titular)
    }

    @Test
    fun validarTarjeta_completa_noTieneErrores() {
        assertFalse(validarTarjeta("4111111111111111", "Ana Pérez", "08/28", "123", hoy).hayErrores)
    }

    @Test
    fun tarjetaNuevaDe_conDatosIncompletos_noSeArma() {
        assertNull(tarjetaNuevaDe(MedioPago.DEBITO, "4111111111111111", "Ana", "13/28"))
        assertNull(tarjetaNuevaDe(MedioPago.DEBITO, "41", "Ana", "08/28"))
    }
}
