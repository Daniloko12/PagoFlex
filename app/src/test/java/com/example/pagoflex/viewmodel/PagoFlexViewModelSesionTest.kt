package com.example.pagoflex.viewmodel

import com.example.pagoflex.data.EstadoCarga
import com.example.pagoflex.data.remoto.ActualizacionUsuario
import com.example.pagoflex.data.remoto.NuevaClave
import com.example.pagoflex.data.remoto.RecuperacionClave
import com.example.pagoflex.data.remoto.RegistroUsuario
import com.example.pagoflex.data.remoto.ResultadoVerificacion
import com.example.pagoflex.data.remoto.SolicitudCodigo
import com.example.pagoflex.model.AjustesApp
import com.example.pagoflex.model.Apariencia
import com.example.pagoflex.model.CLAVE_DE_PRUEBA
import com.example.pagoflex.model.CambioClave
import com.example.pagoflex.model.ClaveRecuperada
import com.example.pagoflex.model.Credenciales
import com.example.pagoflex.model.DatosRecuperacion
import com.example.pagoflex.model.DiasAnticipacion
import com.example.pagoflex.model.MisDatos
import com.example.pagoflex.model.NuevaCuenta
import com.example.pagoflex.model.ResultadoCodigo
import com.example.pagoflex.model.Rol
import com.example.pagoflex.model.SERVIDOR_EMULADOR
import com.example.pagoflex.model.TamanoLetra
import com.example.pagoflex.model.TemaColor
import com.example.pagoflex.model.TipoMovimiento
import com.example.pagoflex.model.usuarioPorId
import com.example.pagoflex.soporte.Escenario
import com.example.pagoflex.soporte.Personas
import com.example.pagoflex.soporte.ReglaCorrutinas
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PagoFlexViewModelSesionTest {
    @get:Rule
    val corrutinas = ReglaCorrutinas()

    private val camilaConSesion = Escenario(conSesionDe = Personas.CAMILA)
    private val sinSesion = Escenario()
    private val camila = sinSesion.base.usuarioPorId(Personas.CAMILA)!!

    @Test
    fun alAbrir_cargaLosDatosYRecuperaLaSesionGuardada() {
        val viewModel = camilaConSesion.abrirApp()

        assertEquals(EstadoCarga.LISTA, viewModel.cargaInicial.value)
        assertEquals("Camila Andrea", viewModel.usuarioActual.value?.nombres)
    }

    @Test
    fun alAbrir_conElServidorApagado_quedaSinConexion() = runTest {
        sinSesion.servidorApagado = true

        val viewModel = sinSesion.abrirApp()

        assertEquals(EstadoCarga.FALLIDA, viewModel.cargaInicial.value)
        assertTrue(viewModel.sinConexion.first { it })
    }

    @Test
    fun reintentarConexion_cuandoElServidorVuelve_quedaLista() {
        sinSesion.servidorApagado = true
        val viewModel = sinSesion.abrirApp()
        sinSesion.servidorApagado = false

        viewModel.reintentarConexion()

        assertEquals(EstadoCarga.LISTA, viewModel.cargaInicial.value)
    }

    @Test
    fun cambiarServidor_conUnaIp_guardaLaDireccionCompleta() {
        val viewModel = sinSesion.abrirApp()

        viewModel.cambiarServidor("192.168.1.20")

        assertEquals("http://192.168.1.20:8080", viewModel.servidor.value)
    }

    @Test
    fun cambiarServidor_conUnaIpInvalida_noLaGuarda() {
        val viewModel = sinSesion.abrirApp()

        viewModel.cambiarServidor("300.1.1.1")

        assertEquals(SERVIDOR_EMULADOR, viewModel.servidor.value)
    }

    @Test
    fun iniciarSesion_credencialesCorrectas_abreLaSesion() = runTest {
        sinSesion.servidor.usuarioQueIngresa = camila
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.iniciarSesion(Credenciales("crojas@correo.ejemplo", CLAVE_DE_PRUEBA))

        assertNull(error)
        assertEquals(Personas.CAMILA, viewModel.usuarioActual.value?.idUsuario)
    }

    @Test
    fun iniciarSesion_credencialesIncorrectas_devuelveElMensajeDelServidor() = runTest {
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.iniciarSesion(Credenciales("crojas@correo.ejemplo", "Otra#2026"))

        assertEquals("Correo o contraseña incorrectos", error)
        assertNull(viewModel.usuarioActual.value)
    }

    @Test
    fun iniciarSesion_cuentaInactiva_noDejaEntrar() = runTest {
        sinSesion.servidor.usuarioQueIngresa = sinSesion.base.usuarioPorId(Personas.ADMIN_INACTIVO)
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.iniciarSesion(Credenciales("rsalinas@pagoflex.ejemplo", CLAVE_DE_PRUEBA))

        assertEquals("Esta cuenta no está activa. Consulta con PagoFlex.", error)
        assertNull(viewModel.usuarioActual.value)
    }

    @Test
    fun crearCuenta_conClaveInsegura_noLlegaAlServidor() = runTest {
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.crearCuenta(NuevaCuenta("11.111.111-1", "Elena", "Rivas", "erivas@gmail.com", "+56 9 1234 5678", "12345"))

        assertEquals(PagoFlexViewModel.MENSAJE_CLAVE_INSEGURA, error)
        assertTrue(sinSesion.servidor.rutas.isEmpty())
    }

    @Test
    fun crearCuenta_valida_registraUnUsuarioFinalSinAbrirSesion() = runTest {
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.crearCuenta(NuevaCuenta("111111111", "Elena", "Rivas Soto", "erivas@gmail.com", "+56 9 1234 5678", "Nueva#2027"))

        val registro = sinSesion.servidor.cuerpoDe<RegistroUsuario>("POST api/usuarios")
        assertNull(error)
        assertEquals("11.111.111-1", registro.usuario.rut)
        assertEquals(Rol.USUARIO_FINAL, registro.usuario.rol)
        assertEquals(TipoMovimiento.CUENTA_CREADA, registro.movimientos.single().tipo)
        assertNull(viewModel.usuarioActual.value)
    }

    @Test
    fun solicitarCodigo_correoRegistrado_devuelveUnCodigoDeSeisNumeros() = runTest {
        val viewModel = sinSesion.abrirApp()

        val codigo = viewModel.solicitarCodigo(DatosRecuperacion("crojas@correo.ejemplo"))

        assertEquals(6, codigo?.length)
        assertEquals(codigo, sinSesion.servidor.cuerpoDe<SolicitudCodigo>("POST api/recuperacion/codigos").codigo)
    }

    @Test
    fun solicitarCodigo_correoQueNoExiste_noEnviaNada() = runTest {
        val viewModel = sinSesion.abrirApp()

        val codigo = viewModel.solicitarCodigo(DatosRecuperacion("nadie@correo.ejemplo"))

        assertNull(codigo)
        assertTrue(sinSesion.servidor.rutas.isEmpty())
    }

    @Test
    fun verificarCodigo_correcto_noDevuelveError() = runTest {
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.verificarCodigo(DatosRecuperacion("crojas@correo.ejemplo"), "123456")

        assertNull(error)
    }

    @Test
    fun verificarCodigo_incorrecto_avisaLosIntentosQueQuedan() = runTest {
        sinSesion.servidor.verificacion = ResultadoVerificacion(ResultadoCodigo.INCORRECTO, 2)
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.verificarCodigo(DatosRecuperacion("crojas@correo.ejemplo"), "000000")

        assertEquals("El código no es correcto. Te quedan 2 intentos.", error)
    }

    @Test
    fun verificarCodigo_correoQueNoExiste_pideUnCodigoNuevo() = runTest {
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.verificarCodigo(DatosRecuperacion("nadie@correo.ejemplo"), "123456")

        assertEquals("El código no es correcto o ya no es válido. Solicita uno nuevo.", error)
    }

    @Test
    fun recuperarClave_conClaveInsegura_noLlegaAlServidor() = runTest {
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.recuperarClave(ClaveRecuperada("crojas@correo.ejemplo", "123456", "abc"))

        assertEquals(PagoFlexViewModel.MENSAJE_CLAVE_INSEGURA, error)
        assertTrue(sinSesion.servidor.rutas.isEmpty())
    }

    @Test
    fun recuperarClave_valida_enviaLaClaveConSuMovimiento() = runTest {
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.recuperarClave(ClaveRecuperada("crojas@correo.ejemplo", "123456", "Nueva#2027"))

        val enviada = sinSesion.servidor.cuerpoDe<RecuperacionClave>("POST api/recuperacion/clave")
        assertNull(error)
        assertEquals("Nueva#2027", enviada.claveNueva)
        assertEquals(TipoMovimiento.CLAVE_RECUPERADA, enviada.movimientos.single().tipo)
    }

    @Test
    fun actualizarMisDatos_sinSesion_pideIniciarSesion() = runTest {
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.actualizarMisDatos(MisDatos("Camila", "Rojas", "crojas@correo.ejemplo", "+56 9 0000 0101", 1))

        assertEquals("Inicia sesión", error)
    }

    @Test
    fun actualizarMisDatos_sinCambios_avisaQueNoHayNadaQueGuardar() = runTest {
        val viewModel = camilaConSesion.abrirApp()

        val error = viewModel.actualizarMisDatos(MisDatos(camila.nombres, camila.apellidos, camila.correo, camila.telefono!!, camila.idComuna))

        assertEquals("No cambiaste ningún dato", error)
    }

    @Test
    fun actualizarMisDatos_conCambios_enviaElUsuarioEditado() = runTest {
        val viewModel = camilaConSesion.abrirApp()

        val error = viewModel.actualizarMisDatos(MisDatos(camila.nombres, camila.apellidos, "camila.rojas@gmail.com", camila.telefono!!, null))

        val enviado = camilaConSesion.servidor.cuerpoDe<ActualizacionUsuario>("PUT api/usuarios/1")
        assertNull(error)
        assertEquals("camila.rojas@gmail.com", enviado.usuario.correo)
        assertEquals(camila.idComuna, enviado.usuario.idComuna)
    }

    @Test
    fun cambiarMiClave_sinSesion_pideIniciarSesion() = runTest {
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.cambiarMiClave(CambioClave(CLAVE_DE_PRUEBA, "Nueva#2027"))

        assertEquals("Inicia sesión", error)
    }

    @Test
    fun cambiarMiClave_claveInsegura_noLlegaAlServidor() = runTest {
        val viewModel = camilaConSesion.abrirApp()

        val error = viewModel.cambiarMiClave(CambioClave(CLAVE_DE_PRUEBA, "12345"))

        assertEquals(PagoFlexViewModel.MENSAJE_CLAVE_INSEGURA, error)
        assertTrue(camilaConSesion.servidor.rutas.isEmpty())
    }

    @Test
    fun cambiarMiClave_valida_enviaLaClaveActualYLaNueva() = runTest {
        val viewModel = camilaConSesion.abrirApp()

        val error = viewModel.cambiarMiClave(CambioClave(CLAVE_DE_PRUEBA, "Nueva#2027"))

        val enviada = camilaConSesion.servidor.cuerpoDe<NuevaClave>("PUT api/usuarios/1/clave")
        assertNull(error)
        assertEquals(CLAVE_DE_PRUEBA, enviada.claveActual)
        assertEquals("Nueva#2027", enviada.claveNueva)
    }

    @Test
    fun guardarAvisos_cambiaLaAnticipacionDelUsuario() = runTest {
        val viewModel = camilaConSesion.abrirApp()

        val error = viewModel.guardarAvisos(activos = true, anticipacion = DiasAnticipacion.CINCO)

        assertNull(error)
        assertEquals(5, camilaConSesion.servidor.cuerpoDe<ActualizacionUsuario>("PUT api/usuarios/1").usuario.diasAnticipacion)
    }

    @Test
    fun guardarAvisos_sinSesion_pideIniciarSesion() = runTest {
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.guardarAvisos(activos = false, anticipacion = DiasAnticipacion.UNO)

        assertEquals("Inicia sesión", error)
    }

    @Test
    fun cambiarModoOscuro_false_dejaLaAparienciaClara() {
        val viewModel = sinSesion.abrirApp()

        viewModel.cambiarModoOscuro(false)

        assertEquals(Apariencia.CLARO, viewModel.ajustes.value.apariencia)
    }

    @Test
    fun cambiarTema_cambiaSoloElTema() {
        val viewModel = sinSesion.abrirApp()

        viewModel.cambiarTema(TemaColor.GRAFITO)

        assertEquals(AjustesApp(tema = TemaColor.GRAFITO), viewModel.ajustes.value)
    }

    @Test
    fun cambiarApariencia_segunElTelefono_quedaGuardada() {
        val viewModel = sinSesion.abrirApp()

        viewModel.cambiarApariencia(Apariencia.SISTEMA)

        assertEquals(Apariencia.SISTEMA, sinSesion.sesion.leerAjustes().apariencia)
    }

    @Test
    fun cambiarTamanoLetra_grande_quedaGuardado() {
        val viewModel = sinSesion.abrirApp()

        viewModel.cambiarTamanoLetra(TamanoLetra.GRANDE)

        assertEquals(TamanoLetra.GRANDE, viewModel.ajustes.value.tamanoLetra)
    }

    @Test
    fun restablecerAjustes_vuelveALosPredeterminados() {
        val viewModel = sinSesion.abrirApp()
        viewModel.cambiarTema(TemaColor.FRAMBUESA)
        viewModel.cambiarApariencia(Apariencia.CLARO)
        viewModel.cambiarTamanoLetra(TamanoLetra.GRANDE)

        viewModel.restablecerAjustes()

        assertTrue(viewModel.ajustes.value.sonPredeterminados)
    }

    @Test
    fun cerrarSesion_borraAlUsuarioYLaSesionGuardada() {
        val viewModel = camilaConSesion.abrirApp()

        viewModel.cerrarSesion()

        assertNull(viewModel.usuarioActual.value)
        assertEquals(-1, camilaConSesion.sesion.leer())
    }

    @Test
    fun restablecerDatos_llamaAlServidor() = runTest {
        val viewModel = sinSesion.abrirApp()

        val error = viewModel.restablecerDatos()

        assertNull(error)
        assertEquals(4, sinSesion.servidor.rutas.size)
    }
}
