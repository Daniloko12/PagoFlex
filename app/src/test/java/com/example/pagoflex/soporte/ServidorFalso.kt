package com.example.pagoflex.soporte

import com.example.pagoflex.data.remoto.ActualizacionCompromisos
import com.example.pagoflex.data.remoto.ActualizacionReporte
import com.example.pagoflex.data.remoto.ActualizacionUsuario
import com.example.pagoflex.data.remoto.BoletaGuardada
import com.example.pagoflex.data.remoto.CambioEstadoRecomendacion
import com.example.pagoflex.data.remoto.CodigoCreado
import com.example.pagoflex.data.remoto.CompromisosApi
import com.example.pagoflex.data.remoto.ConexionServidor
import com.example.pagoflex.data.remoto.ErrorServidor
import com.example.pagoflex.data.remoto.Ingreso
import com.example.pagoflex.data.remoto.MovimientosApi
import com.example.pagoflex.data.remoto.NuevaClave
import com.example.pagoflex.data.remoto.NuevaFoto
import com.example.pagoflex.data.remoto.PagosApi
import com.example.pagoflex.data.remoto.RecuperacionClave
import com.example.pagoflex.data.remoto.RegistroAnulacion
import com.example.pagoflex.data.remoto.RegistroCompromiso
import com.example.pagoflex.data.remoto.RegistroPago
import com.example.pagoflex.data.remoto.RegistroRecomendacion
import com.example.pagoflex.data.remoto.RegistroReporte
import com.example.pagoflex.data.remoto.RegistroUsuario
import com.example.pagoflex.data.remoto.ResultadoVerificacion
import com.example.pagoflex.data.remoto.SolicitudCodigo
import com.example.pagoflex.data.remoto.UsuariosApi
import com.example.pagoflex.data.remoto.VerificacionCodigo
import com.example.pagoflex.model.Anulacion
import com.example.pagoflex.model.Comuna
import com.example.pagoflex.model.Compromiso
import com.example.pagoflex.model.ContactoRecomendacion
import com.example.pagoflex.model.DatosAnexo9
import com.example.pagoflex.model.EmpresaCliente
import com.example.pagoflex.model.HistorialRecomendacion
import com.example.pagoflex.model.Movimiento
import com.example.pagoflex.model.Pago
import com.example.pagoflex.model.Recomendacion
import com.example.pagoflex.model.Reconocimiento
import com.example.pagoflex.model.Reporte
import com.example.pagoflex.model.ResultadoCodigo
import com.example.pagoflex.model.Rubro
import com.example.pagoflex.model.Tarjeta
import com.example.pagoflex.model.Usuario
import com.example.pagoflex.model.UsuarioReconocimiento

data class Peticion(val ruta: String, val cuerpo: Any?)

class ServidorFalso : ConexionServidor {
    val peticiones = mutableListOf<Peticion>()
    var falla: Exception? = null
    var direccionConfigurada: String? = null
    var usuarioQueIngresa: Usuario? = null
    var verificacion = ResultadoVerificacion(ResultadoCodigo.CORRECTO, 3)

    val rutas: List<String> get() = peticiones.map { it.ruta }

    inline fun <reified T> cuerpoDe(ruta: String): T = peticiones.last { it.ruta == ruta }.cuerpo as T

    override fun configurar(direccion: String) {
        direccionConfigurada = direccion
    }

    private fun <T> responder(ruta: String, cuerpo: Any?, respuesta: () -> T): T {
        falla?.let { throw it }
        peticiones += Peticion(ruta, cuerpo)
        return respuesta()
    }

    private fun usuarioDeRelleno(idUsuario: Int): Usuario = DatosAnexo9.usuarios.first().copy(idUsuario = idUsuario)

    override val usuarios: UsuariosApi = object : UsuariosApi {
        override suspend fun usuarios(): List<Usuario> = responder("GET api/usuarios", null) { emptyList() }

        override suspend fun iniciarSesion(ingreso: Ingreso): Usuario = responder("POST api/usuarios/login", ingreso) {
            usuarioQueIngresa ?: throw ErrorServidor("Correo o contraseña incorrectos")
        }

        override suspend fun registrar(registro: RegistroUsuario): Usuario =
            responder("POST api/usuarios", registro) { registro.usuario }

        override suspend fun actualizar(idUsuario: Int, actualizacion: ActualizacionUsuario): Usuario =
            responder("PUT api/usuarios/$idUsuario", actualizacion) { actualizacion.usuario }

        override suspend fun cambiarAvatar(idUsuario: Int, foto: NuevaFoto): Usuario =
            responder("PUT api/usuarios/$idUsuario/avatar", foto) { usuarioDeRelleno(idUsuario) }

        override suspend fun cambiarClave(idUsuario: Int, clave: NuevaClave): Usuario =
            responder("PUT api/usuarios/$idUsuario/clave", clave) { usuarioDeRelleno(idUsuario) }

        override suspend fun comunas(): List<Comuna> = responder("GET api/comunas", null) { emptyList() }

        override suspend fun reconocimientos(): List<Reconocimiento> = responder("GET api/reconocimientos", null) { emptyList() }

        override suspend fun reconocimientosObtenidos(): List<UsuarioReconocimiento> =
            responder("GET api/reconocimientos/obtenidos", null) { emptyList() }

        override suspend fun solicitarCodigo(solicitud: SolicitudCodigo): CodigoCreado =
            responder("POST api/recuperacion/codigos", solicitud) { CodigoCreado(1, solicitud.ahora.plusMinutes(10)) }

        override suspend fun verificarCodigo(verificacion: VerificacionCodigo): ResultadoVerificacion =
            responder("POST api/recuperacion/verificar", verificacion) { this@ServidorFalso.verificacion }

        override suspend fun recuperarClave(recuperacion: RecuperacionClave): ResultadoVerificacion =
            responder("POST api/recuperacion/clave", recuperacion) { verificacion }

        override suspend fun restablecer(): Map<String, String> =
            responder("POST api/admin/usuarios/restablecer", null) { mapOf("estado" to "ok") }
    }

    override val compromisos: CompromisosApi = object : CompromisosApi {
        override suspend fun empresas(): List<EmpresaCliente> = responder("GET api/empresas", null) { emptyList() }

        override suspend fun rubros(): List<Rubro> = responder("GET api/rubros", null) { emptyList() }

        override suspend fun compromisos(): List<Compromiso> = responder("GET api/compromisos", null) { emptyList() }

        override suspend fun registrar(registro: RegistroCompromiso): Compromiso =
            responder("POST api/compromisos", registro) { registro.compromiso }

        override suspend fun actualizar(actualizacion: ActualizacionCompromisos): List<Compromiso> =
            responder("PUT api/compromisos", actualizacion) { actualizacion.compromisos }

        override suspend fun boleta(idCompromiso: Int): BoletaGuardada = responder("GET api/compromisos/$idCompromiso/boleta", null) {
            BoletaGuardada(idCompromiso, "/api/archivos/boletas/compromiso-$idCompromiso.jpg", DatosAnexo9.ULTIMA_ACTUALIZACION)
        }

        override suspend fun anulaciones(): List<Anulacion> = responder("GET api/anulaciones", null) { emptyList() }

        override suspend fun anular(registro: RegistroAnulacion): Anulacion =
            responder("POST api/anulaciones", registro) { registro.anulacion }

        override suspend fun reportes(): List<Reporte> = responder("GET api/reportes", null) { emptyList() }

        override suspend fun registrarReporte(registro: RegistroReporte): Reporte =
            responder("POST api/reportes", registro) { registro.reporte }

        override suspend fun actualizarReporte(idReporte: Int, actualizacion: ActualizacionReporte): Reporte =
            responder("PUT api/reportes/$idReporte", actualizacion) { actualizacion.reporte }

        override suspend fun recomendaciones(): List<Recomendacion> = responder("GET api/recomendaciones", null) { emptyList() }

        override suspend fun contactos(): List<ContactoRecomendacion> =
            responder("GET api/recomendaciones/contactos", null) { emptyList() }

        override suspend fun historial(): List<HistorialRecomendacion> =
            responder("GET api/recomendaciones/historial", null) { emptyList() }

        override suspend fun registrarRecomendacion(registro: RegistroRecomendacion): Recomendacion =
            responder("POST api/recomendaciones", registro) { registro.recomendacion }

        override suspend fun cambiarEstadoRecomendacion(idRecomendacion: Int, cambio: CambioEstadoRecomendacion): Recomendacion =
            responder("PUT api/recomendaciones/$idRecomendacion/estado", cambio) { cambio.recomendacion }

        override suspend fun restablecer(): Map<String, String> =
            responder("POST api/admin/compromisos/restablecer", null) { mapOf("estado" to "ok") }
    }

    override val pagos: PagosApi = object : PagosApi {
        override suspend fun pagos(): List<Pago> = responder("GET api/pagos", null) { emptyList() }

        override suspend fun registrarPago(registro: RegistroPago): Pago = responder("POST api/pagos", registro) { registro.pago }

        override suspend fun tarjetas(): List<Tarjeta> = responder("GET api/tarjetas", null) { emptyList() }

        override suspend fun registrarTarjeta(tarjeta: Tarjeta): Tarjeta = responder("POST api/tarjetas", tarjeta) { tarjeta }

        override suspend fun quitarTarjeta(idTarjeta: Int): Tarjeta = responder("DELETE api/tarjetas/$idTarjeta", null) {
            DatosAnexo9.tarjetas.first().copy(idTarjeta = idTarjeta, guardada = false)
        }

        override suspend fun restablecer(): Map<String, String> =
            responder("POST api/admin/pagos/restablecer", null) { mapOf("estado" to "ok") }
    }

    override val movimientos: MovimientosApi = object : MovimientosApi {
        override suspend fun movimientos(): List<Movimiento> = responder("GET api/movimientos", null) { emptyList() }

        override suspend fun restablecer(): Map<String, String> =
            responder("POST api/admin/movimientos/restablecer", null) { mapOf("estado" to "ok") }
    }
}
