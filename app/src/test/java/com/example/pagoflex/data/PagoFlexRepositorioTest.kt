package com.example.pagoflex.data

import com.example.pagoflex.data.remoto.ErrorServidor
import com.example.pagoflex.data.remoto.Ingreso
import com.example.pagoflex.data.remoto.MENSAJE_SIN_SERVIDOR
import com.example.pagoflex.data.remoto.RegistroCompromiso
import com.example.pagoflex.data.remoto.RegistroUsuario
import com.example.pagoflex.model.AjustesApp
import com.example.pagoflex.model.Apariencia
import com.example.pagoflex.model.BaseDatos
import com.example.pagoflex.model.CLAVE_DE_PRUEBA
import com.example.pagoflex.model.DatosAnexo9
import com.example.pagoflex.model.TamanoLetra
import com.example.pagoflex.model.TemaColor
import com.example.pagoflex.model.TipoMovimiento
import com.example.pagoflex.model.compromisoPorId
import com.example.pagoflex.model.movimientoCuenta
import com.example.pagoflex.model.movimientoRegistro
import com.example.pagoflex.model.usuarioPorId
import com.example.pagoflex.soporte.Compromisos
import com.example.pagoflex.soporte.Empresas
import com.example.pagoflex.soporte.Escenario
import com.example.pagoflex.soporte.Personas
import java.io.IOException
import java.time.LocalDateTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PagoFlexRepositorioTest {
    private val escenario = Escenario()
    private val repositorio = escenario.repositorio()
    private val camila = escenario.base.usuarioPorId(Personas.CAMILA)!!
    private val arriendo = escenario.base.compromisoPorId(Compromisos.ARRIENDO_CAMILA)!!
    private val fecha = LocalDateTime.of(2026, 10, 6, 10, 0)

    @Test
    fun alCrearse_conectaConElServidorGuardadoEnLaSesion() {
        val conServidorGuardado = Escenario()
        conServidorGuardado.sesion.guardarServidor("192.168.1.20")

        conServidorGuardado.repositorio()

        assertEquals("http://192.168.1.20:8080", conServidorGuardado.servidor.direccionConfigurada)
    }

    @Test
    fun refrescar_conServidorEncendido_cargaLosDatosYQuedaLista() = runTest {
        val cargo = repositorio.refrescar()

        assertTrue(cargo)
        assertEquals(EstadoCarga.LISTA, repositorio.cargaInicial.value)
        assertEquals(escenario.base, repositorio.datos.value)
    }

    @Test
    fun refrescar_conSesionGuardada_recuperaAlUsuario() = runTest {
        val conSesion = Escenario(conSesionDe = Personas.CAMILA).repositorio()

        conSesion.refrescar()

        assertEquals("Camila Andrea", conSesion.usuarioActual.value?.nombres)
    }

    @Test
    fun refrescar_conServidorApagado_quedaFallidaYSinServidor() = runTest {
        escenario.servidorApagado = true

        val cargo = repositorio.refrescar()

        assertFalse(cargo)
        assertEquals(EstadoCarga.FALLIDA, repositorio.cargaInicial.value)
        assertFalse(repositorio.servidorDisponible.value)
    }

    @Test
    fun refrescar_fallaDespuesDeUnaCargaExitosa_conservaLosDatosAnteriores() = runTest {
        repositorio.refrescar()
        escenario.servidorApagado = true

        repositorio.refrescar()

        assertEquals(EstadoCarga.LISTA, repositorio.cargaInicial.value)
        assertEquals(escenario.base.compromisos, repositorio.datos.value.compromisos)
    }

    @Test
    fun reintentarConexion_cuandoElServidorVuelve_quedaLista() = runTest {
        escenario.servidorApagado = true
        repositorio.refrescar()
        escenario.servidorApagado = false

        val conecto = repositorio.reintentarConexion()

        assertTrue(conecto)
        assertTrue(repositorio.servidorDisponible.value)
        assertEquals(EstadoCarga.LISTA, repositorio.cargaInicial.value)
    }

    @Test
    fun cambiarServidor_guardaLaDireccionYVuelveACargar() = runTest {
        repositorio.cambiarServidor("http://10.0.0.5:8080")

        assertEquals("http://10.0.0.5:8080", escenario.sesion.leerServidor())
        assertEquals("http://10.0.0.5:8080", escenario.servidor.direccionConfigurada)
        assertEquals(EstadoCarga.LISTA, repositorio.cargaInicial.value)
    }

    @Test
    fun validarCredenciales_correctas_enviaElCorreoSinEspaciosYDevuelveElUsuario() = runTest {
        escenario.servidor.usuarioQueIngresa = camila

        val resultado = repositorio.validarCredenciales("  crojas@correo.ejemplo ", CLAVE_DE_PRUEBA)

        assertEquals(camila, resultado.getOrNull())
        assertEquals(Ingreso("crojas@correo.ejemplo", CLAVE_DE_PRUEBA), escenario.servidor.cuerpoDe<Ingreso>("POST api/usuarios/login"))
    }

    @Test
    fun validarCredenciales_incorrectas_devuelveElMensajeDelServidor() = runTest {
        val resultado = repositorio.validarCredenciales("crojas@correo.ejemplo", "Otra#2026")

        assertEquals("Correo o contraseña incorrectos", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun validarCredenciales_sinRed_avisaQueNoHayConexionConElServidor() = runTest {
        escenario.servidor.falla = IOException("timeout")

        val resultado = repositorio.validarCredenciales("crojas@correo.ejemplo", CLAVE_DE_PRUEBA)

        assertEquals(MENSAJE_SIN_SERVIDOR, resultado.exceptionOrNull()?.message)
    }

    @Test
    fun validarCredenciales_errorInesperado_muestraUnMensajeGenerico() = runTest {
        escenario.servidor.falla = IllegalStateException("respuesta rara")

        val resultado = repositorio.validarCredenciales("crojas@correo.ejemplo", CLAVE_DE_PRUEBA)

        assertEquals("Ocurrió un error inesperado. Inténtalo de nuevo.", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun iniciarSesion_guardaAlUsuarioEnLaSesion() {
        repositorio.iniciarSesion(camila)

        assertEquals(camila, repositorio.usuarioActual.value)
        assertEquals(Personas.CAMILA, escenario.sesion.leer())
    }

    @Test
    fun cerrarSesion_borraUsuarioBusquedaYSesionGuardada() = runTest {
        repositorio.refrescar()
        repositorio.iniciarSesion(escenario.base.usuarioPorId(Personas.ADMIN_ANDRES)!!)
        repositorio.buscarCompromisos("camila")

        repositorio.cerrarSesion()

        assertNull(repositorio.usuarioActual.value)
        assertEquals("", repositorio.busqueda.value)
        assertTrue(repositorio.compromisosEncontrados.value.isEmpty())
        assertEquals(-1, escenario.sesion.leer())
    }

    @Test
    fun buscarCompromisos_comoCliente_noDevuelveResultados() = runTest {
        repositorio.refrescar()
        repositorio.iniciarSesion(camila)

        repositorio.buscarCompromisos("")

        assertTrue(repositorio.compromisosEncontrados.value.isEmpty())
    }

    @Test
    fun buscarCompromisos_comoAdministrador_encuentraLosDeLaPersonaBuscada() = runTest {
        repositorio.refrescar()
        repositorio.iniciarSesion(escenario.base.usuarioPorId(Personas.ADMIN_ANDRES)!!)

        repositorio.buscarCompromisos("camila")

        assertTrue(repositorio.compromisosEncontrados.value.isNotEmpty())
        assertTrue(repositorio.compromisosEncontrados.value.all { it.idUsuarioFinal == Personas.CAMILA })
    }

    @Test
    fun buscarCompromisos_comoEmpresa_soloEncuentraLosDeSuOrganizacion() = runTest {
        repositorio.refrescar()
        repositorio.iniciarSesion(escenario.base.usuarioPorId(Personas.EMPRESA_LOS_HALCONES)!!)

        repositorio.buscarCompromisos("")

        assertTrue(repositorio.compromisosEncontrados.value.isNotEmpty())
        assertTrue(repositorio.compromisosEncontrados.value.all { it.idEmpresa == Empresas.CLUB_LOS_HALCONES })
    }

    @Test
    fun buscarCompromisos_comoSoporte_encuentraLosDeTodasLasEmpresas() = runTest {
        repositorio.refrescar()
        repositorio.iniciarSesion(escenario.base.usuarioPorId(Personas.SOPORTE_CAROLINA)!!)

        repositorio.buscarCompromisos("")

        assertEquals(escenario.base.compromisos.size, repositorio.compromisosEncontrados.value.size)
    }

    @Test
    fun guardarAjustes_quedanGuardadosEnLaSesion() {
        val ajustes = AjustesApp(TemaColor.OCEANO, Apariencia.CLARO, TamanoLetra.GRANDE)

        repositorio.guardarAjustes(ajustes)

        assertEquals(ajustes, repositorio.ajustes.value)
        assertEquals(ajustes, escenario.sesion.leerAjustes())
    }

    @Test
    fun cambiarConexion_soloDuraMientrasLaAppEstaAbierta() {
        repositorio.cambiarConexion(true)

        val alVolverAAbrir = escenario.repositorio()

        assertTrue(repositorio.sinConexion.value)
        assertFalse(alVolverAAbrir.sinConexion.value)
    }

    @Test
    fun registrarActualizacion_quedaGuardadaEnLaSesion() {
        repositorio.registrarActualizacion(fecha)

        assertEquals(fecha, repositorio.ultimaActualizacion.value)
        assertEquals(fecha, escenario.sesion.leerUltimaActualizacion())
    }

    @Test
    fun operacionExitosa_vuelveACargarLosDatosDelServidor() = runTest {
        repositorio.refrescar()
        escenario.base = BaseDatos(tarjetas = emptyList())

        val error = repositorio.quitarTarjeta(1)

        assertNull(error)
        assertTrue(repositorio.datos.value.tarjetas.isEmpty())
    }

    @Test
    fun operacionRechazada_devuelveElMensajeYNoRecarga() = runTest {
        repositorio.refrescar()
        escenario.base = BaseDatos(tarjetas = emptyList())
        escenario.servidor.falla = ErrorServidor("No encontramos esa tarjeta")

        val error = repositorio.quitarTarjeta(1)

        assertEquals("No encontramos esa tarjeta", error)
        assertEquals(DatosAnexo9.tarjetas, repositorio.datos.value.tarjetas)
    }

    @Test
    fun restablecerDatos_reiniciaLosCuatroMicroserviciosYVuelveEnLinea() = runTest {
        repositorio.cambiarConexion(true)

        val error = repositorio.restablecerDatos()

        assertNull(error)
        assertEquals(
            listOf(
                "POST api/admin/movimientos/restablecer",
                "POST api/admin/usuarios/restablecer",
                "POST api/admin/compromisos/restablecer",
                "POST api/admin/pagos/restablecer"
            ),
            escenario.servidor.rutas
        )
        assertFalse(repositorio.sinConexion.value)
        assertEquals(DatosAnexo9.ULTIMA_ACTUALIZACION, repositorio.ultimaActualizacion.value)
    }

    @Test
    fun registrarCompromiso_conPersonaNueva_creaPrimeroLaCuentaConLaClaveDePrueba() = runTest {
        val persona = camila.copy(idUsuario = 17)
        val registroPersona = movimientoCuenta(TipoMovimiento.CUENTA_CREADA, 17, Personas.ADMIN_ANDRES, fecha, "Cuenta nueva")

        repositorio.registrarCompromiso(arriendo, persona, registroPersona, movimientoRegistro(arriendo, Personas.ADMIN_ANDRES, fecha))

        assertEquals(listOf("POST api/usuarios", "POST api/compromisos"), escenario.servidor.rutas)
        assertEquals(CLAVE_DE_PRUEBA, escenario.servidor.cuerpoDe<RegistroUsuario>("POST api/usuarios").clave)
    }

    @Test
    fun registrarCompromiso_conFotoDeBoleta_laEnviaJuntoAlCompromiso() = runTest {
        val foto = byteArrayOf(1, 2, 3)

        repositorio.registrarCompromiso(arriendo, null, null, movimientoRegistro(arriendo, Personas.ADMIN_ANDRES, fecha), foto)

        assertEquals(listOf("POST api/compromisos"), escenario.servidor.rutas)
        assertArrayEquals(foto, escenario.servidor.cuerpoDe<RegistroCompromiso>("POST api/compromisos").boleta)
    }

    @Test
    fun boletaDe_descargaLaFotoDesdeLaUrlGuardadaEnLaBaseDeDatos() = runTest {
        val foto = byteArrayOf(9, 8, 7)
        escenario.archivos["/api/archivos/boletas/compromiso-101.jpg"] = foto

        val descargada = repositorio.boletaDe(Compromisos.ARRIENDO_CAMILA)

        assertArrayEquals(foto, descargada)
    }

    @Test
    fun boletaDe_servidorSinRespuesta_devuelveNull() = runTest {
        escenario.servidor.falla = IOException("timeout")

        val descargada = repositorio.boletaDe(Compromisos.ARRIENDO_CAMILA)

        assertNull(descargada)
    }
}
