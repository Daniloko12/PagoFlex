package com.example.pagoflex.model

enum class Accion(val descripcion: String) {
    VER_MIS_COMPROMISOS("Ver sus compromisos, su avance y su historial"),
    PAGAR_COMPROMISO("Pagar sus propios compromisos"),
    REPORTAR_COBRO("Reportar un cobro que no reconoce"),
    RECOMENDAR_ORGANIZACION("Recomendar una organización"),
    VER_TODOS_LOS_COMPROMISOS("Buscar y ver los compromisos de todos los clientes"),
    VER_COMPROMISOS_DE_SU_EMPRESA("Ver los compromisos y pagos de su organización"),
    CREAR_COMPROMISO("Registrar compromisos de pago para cualquier cliente"),
    EDITAR_COMPROMISO("Modificar concepto, monto, vencimiento y cuotas"),
    ANULAR_COMPROMISO("Anular compromisos indicando el motivo"),
    GESTIONAR_REPORTES("Tomar y resolver los reportes de los clientes"),
    GESTIONAR_CLIENTES("Crear y editar clientes y restablecer su contraseña"),
    GESTIONAR_RECOMENDACIONES("Avanzar o descartar recomendaciones"),
    VER_MOVIMIENTOS("Ver el historial de movimientos de toda la app")
}

private val accionesUsuario = setOf(
    Accion.VER_MIS_COMPROMISOS,
    Accion.PAGAR_COMPROMISO,
    Accion.REPORTAR_COBRO,
    Accion.RECOMENDAR_ORGANIZACION
)

private val accionesAdministrador = setOf(
    Accion.VER_TODOS_LOS_COMPROMISOS,
    Accion.CREAR_COMPROMISO,
    Accion.EDITAR_COMPROMISO,
    Accion.ANULAR_COMPROMISO,
    Accion.GESTIONAR_REPORTES,
    Accion.GESTIONAR_CLIENTES,
    Accion.GESTIONAR_RECOMENDACIONES,
    Accion.VER_MOVIMIENTOS
)

private val accionesEmpresa = setOf(
    Accion.VER_COMPROMISOS_DE_SU_EMPRESA,
    Accion.CREAR_COMPROMISO,
    Accion.EDITAR_COMPROMISO
)

private val accionesSoporte = setOf(
    Accion.VER_TODOS_LOS_COMPROMISOS,
    Accion.GESTIONAR_REPORTES,
    Accion.GESTIONAR_RECOMENDACIONES
)

fun accionesDe(rol: Rol): Set<Accion> = when (rol) {
    Rol.USUARIO_FINAL -> accionesUsuario
    Rol.ADMINISTRADOR -> accionesAdministrador
    Rol.EMPRESA -> accionesEmpresa
    Rol.SOPORTE -> accionesSoporte
}

fun puede(usuario: Usuario?, accion: Accion): Boolean =
    usuario != null && usuario.activo && accion in accionesDe(usuario.rol)

fun motivoSinPermiso(usuario: Usuario?, accion: Accion): String? = when {
    usuario == null -> "Inicia sesión para continuar"
    !usuario.activo -> "Esta cuenta no está activa. Consulta con PagoFlex."
    !puede(usuario, accion) -> "Tu rol (${usuario.rol.etiqueta}) no permite: ${accion.descripcion.lowercase()}"
    else -> null
}

fun puedeVerCompromiso(usuario: Usuario?, compromiso: Compromiso): Boolean = when {
    puede(usuario, Accion.VER_TODOS_LOS_COMPROMISOS) -> true
    puede(usuario, Accion.VER_COMPROMISOS_DE_SU_EMPRESA) -> compromiso.idEmpresa == usuario?.idEmpresa
    puede(usuario, Accion.VER_MIS_COMPROMISOS) -> compromiso.idUsuarioFinal == usuario?.idUsuario
    else -> false
}

fun puedeVerCompromisosDeEmpresas(usuario: Usuario?): Boolean =
    puede(usuario, Accion.VER_TODOS_LOS_COMPROMISOS) || puede(usuario, Accion.VER_COMPROMISOS_DE_SU_EMPRESA)

fun motivoParaNoGestionarEmpresa(usuario: Usuario?, idEmpresa: Int?): String? = when {
    usuario?.rol == Rol.EMPRESA && usuario.idEmpresa != idEmpresa -> "Solo puedes gestionar los compromisos de tu organización"
    else -> null
}

fun BaseDatos.vistaPara(usuario: Usuario?): BaseDatos {
    if (usuario == null || usuario.rol != Rol.EMPRESA) return this
    val propios = compromisos.filter { it.idEmpresa == usuario.idEmpresa }
    val ids = propios.map { it.idCompromiso }.toSet()
    return copy(
        empresas = empresas.filter { it.idEmpresa == usuario.idEmpresa },
        compromisos = propios,
        pagos = pagos.filter { it.idCompromiso in ids },
        anulaciones = anulaciones.filter { it.idCompromiso in ids },
        reportes = reportes.filter { it.idCompromiso in ids },
        movimientos = movimientos.filter { it.idCompromiso in ids }
    )
}
