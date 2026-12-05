package com.example.pagoflex.model

import com.example.pagoflex.soporte.Compromisos
import com.example.pagoflex.soporte.Personas
import com.example.pagoflex.soporte.Reportes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class MovimientoTest {
    private val datos = BaseDatos()
    private val arriendo = datos.compromisoPorId(Compromisos.ARRIENDO_CAMILA)!!
    private val camila = datos.usuarioPorId(Personas.CAMILA)!!
    private val fecha = LocalDateTime.of(2026, 10, 6, 10, 0)

    @Test
    fun movimientosIniciales_quedanOrdenadosPorFechaConIdsCorrelativos() {
        val movimientos = datos.movimientos

        assertEquals((1..movimientos.size).toList(), movimientos.map { it.idMovimiento })
        assertEquals(movimientos.sortedBy { it.fecha }, movimientos)
    }

    @Test
    fun cambiosEntre_conceptoYMonto_describeAmbosCambios() {
        val editado = arriendo.copy(concepto = "Arriendo octubre", monto = 530_000)

        val cambios = cambiosEntre(arriendo, editado)

        assertEquals(
            listOf(
                "Concepto: \"Arriendo departamento octubre\" → \"Arriendo octubre\"",
                "Monto: ${formatoPesos(520_000)} → ${formatoPesos(530_000)}"
            ),
            cambios
        )
    }

    @Test
    fun cambiosEntre_quitarCuotas_loIndica() {
        val sinCuotas = arriendo.copy(numeroCuota = null, totalCuotas = null)

        assertEquals(listOf("Cuotas: Cuota 10/12 → sin cuotas"), cambiosEntre(arriendo, sinCuotas))
    }

    @Test
    fun movimientoModificacion_juntaLosCambiosEnUnaLinea() {
        val editado = arriendo.copy(estado = EstadoCompromiso.VENCIDO, fechaVencimiento = arriendo.fechaVencimiento.minusDays(9))

        val movimiento = movimientoModificacion(arriendo, editado, Personas.ADMIN_ANDRES, fecha)

        assertEquals("Vencimiento: 10-10-2026 → 01-10-2026 · Estado: Pendiente → Vencido", movimiento.detalle)
    }

    @Test
    fun movimientoAnulacion_incluyeMotivoYComentario() {
        val anulacion = Anulacion(arriendo.idCompromiso, Personas.ADMIN_ANDRES, MotivoAnulacion.OTRO, "Cobro duplicado", fecha)

        val movimiento = movimientoAnulacion(anulacion, arriendo)

        assertEquals("\"Arriendo departamento octubre\" · Motivo: Otro · Cobro duplicado", movimiento.detalle)
    }

    @Test
    fun movimientoVencimiento_conRecargo_loMenciona() {
        val vencida = datos.compromisoPorId(Compromisos.CUOTA_SOCIAL_VENCIDA_CAMILA)!!

        assertEquals(
            "\"Cuota social octubre\" venció sin pago. Recargo de ${formatoPesos(2_000)}",
            movimientoVencimiento(vencida).detalle
        )
    }

    @Test
    fun movimientoReporteResuelto_muestraLaRespuesta() {
        val reporte = datos.reportePorId(Reportes.RESUELTO)!!
        val compromiso = datos.compromisoPorId(reporte.idCompromiso)!!

        val movimiento = movimientoReporte(TipoMovimiento.REPORTE_RESUELTO, reporte, compromiso, Personas.ADMIN_ANDRES, fecha)

        assertTrue(movimiento.detalle.endsWith("Se corrigió el concepto; el monto era correcto (30-07-2026)."))
    }

    @Test
    fun cambiosDeUsuario_sinDiferencias_loDice() {
        assertEquals("Sin cambios visibles", cambiosDeUsuario(camila, camila))
    }

    @Test
    fun cambiosDeUsuario_describeCadaCambio() {
        val editada = camila.copy(correo = "camila@gmail.com", telefono = "+56 9 1111 2222", idComuna = 5, activo = false)

        assertEquals(
            "Correo: crojas@correo.ejemplo → camila@gmail.com · Teléfono actualizado · Comuna actualizada · Cuenta desactivada",
            cambiosDeUsuario(camila, editada)
        )
    }

    @Test
    fun cambiosDeUsuario_reactivarYCambiarNombre_loDescribe() {
        val antes = camila.copy(activo = false)
        val despues = camila.copy(nombres = "Camila")

        assertEquals("Nombre: Camila Rojas Peña · Cuenta activada", cambiosDeUsuario(antes, despues))
    }
}
