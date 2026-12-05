package com.example.pagoflex.soporte

import com.example.pagoflex.data.PagoFlexRepositorio
import com.example.pagoflex.data.SesionPreferencias
import com.example.pagoflex.model.BaseDatos
import com.example.pagoflex.viewmodel.PagoFlexViewModel
import java.io.IOException

object Personas {
    const val CAMILA = 1
    const val LUIS = 2
    const val ROSA = 3
    const val MATIAS = 4
    const val FERNANDA = 5
    const val JAVIERA = 7
    const val BENJAMIN = 8
    const val ADMIN_ANDRES = 9
    const val ADMIN_DANIELA = 10
    const val ADMIN_INACTIVO = 11
    const val EMPRESA_LOS_HALCONES = 14
    const val EMPRESA_PLAZA_ORIENTE = 15
    const val SOPORTE_CAROLINA = 16
}

object Empresas {
    const val ALTOS_DEL_MAIPO = 1
    const val COLEGIO_BOSQUE_NATIVO = 2
    const val CREDITO_ANDINO = 3
    const val MANOS_ABIERTAS = 5
    const val CLUB_LOS_HALCONES = 6
    const val PLAZA_ORIENTE = 8
}

object Compromisos {
    const val ARRIENDO_CAMILA = 101
    const val CUOTA_SOCIAL_VENCIDA_CAMILA = 102
    const val APORTE_SIN_CUOTAS_CAMILA = 103
    const val CREDITO_PAGADO_CAMILA = 104
    const val CREDITO_PENDIENTE_CAMILA = 105
    const val PIE_VENCIDO_LUIS = 106
    const val PIE_PENDIENTE_LUIS = 107
    const val SEGURO_PAGADO_ROSA = 108
    const val ARANCEL_EN_REVISION_MATIAS = 109
    const val CREDITO_ANULADO_HECTOR = 111
    const val CUOTA_SOCIAL_EN_REVISION_BENJAMIN = 95
}

object Reportes {
    const val RESUELTO = 5
    const val ABIERTO_BENJAMIN = 10
    const val EN_GESTION_DE_DANIELA = 11
}

class Escenario(conSesionDe: Int? = null, var base: BaseDatos = BaseDatos()) {
    val preferencias = PreferenciasEnMemoria()
    val sesion = SesionPreferencias(preferencias)
    val servidor = ServidorFalso()
    val archivos = mutableMapOf<String, ByteArray>()
    var servidorApagado = false

    init {
        conSesionDe?.let { sesion.guardar(it) }
    }

    fun repositorio() = PagoFlexRepositorio(
        sesion = sesion,
        cargarDatos = { if (servidorApagado) throw IOException("Servidor apagado") else base },
        conexion = servidor,
        descargar = { url -> archivos[url] }
    )

    fun abrirApp() = PagoFlexViewModel(repositorio()) { null }
}
