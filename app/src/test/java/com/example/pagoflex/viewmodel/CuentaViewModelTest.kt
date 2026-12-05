package com.example.pagoflex.viewmodel

import com.example.pagoflex.model.BaseDatos
import com.example.pagoflex.model.CLAVE_DE_PRUEBA
import com.example.pagoflex.model.CambiarClaveUiState
import com.example.pagoflex.model.CambioClave
import com.example.pagoflex.model.ClaveRecuperada
import com.example.pagoflex.model.Credenciales
import com.example.pagoflex.model.DatosRecuperacion
import com.example.pagoflex.model.IngresoUiState
import com.example.pagoflex.model.PasoRecuperacion
import com.example.pagoflex.model.RecuperarClaveUiState
import com.example.pagoflex.model.RegistroUiState
import com.example.pagoflex.model.comunaPorId
import com.example.pagoflex.model.usuarioPorId
import com.example.pagoflex.soporte.Personas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CuentaViewModelTest {
    private val datos = BaseDatos()
    private val viewModel = CuentaViewModel()
    private val camila = datos.usuarioPorId(Personas.CAMILA)!!
    private val luis = datos.usuarioPorId(Personas.LUIS)!!

    private fun llenarRegistroDeElena() {
        viewModel.onRutRegistroCambia("11.111.111-1")
        viewModel.onNombresRegistroCambia(" Elena ")
        viewModel.onApellidosRegistroCambia("Rivas Soto")
        viewModel.onCorreoRegistroCambia("erivas@gmail.com")
        viewModel.onTelefonoRegistroCambia("+56 9 1234 5678")
        viewModel.onClaveRegistroCambia("Nueva#2027")
        viewModel.onConfirmacionRegistroCambia("Nueva#2027")
        viewModel.onAceptaTerminosCambia(true)
    }

    private fun llegarAlPasoClave() {
        viewModel.onCorreoRecuperacionCambia("crojas@correo.ejemplo")
        viewModel.onCodigoEnviado()
        viewModel.onCodigoCambia("123456")
        viewModel.onCodigoCorrecto()
    }

    @Test
    fun ingresar_conCamposVacios_pideCorreoYClave() {
        val credenciales = viewModel.onIngresar()

        assertNull(credenciales)
        assertEquals("Ingresa tu correo", viewModel.ingreso.value.errorCorreo)
        assertEquals("Ingresa tu contraseña", viewModel.ingreso.value.errorClave)
    }

    @Test
    fun ingresar_conCorreoSinDominio_pideUnCorreoValido() {
        viewModel.onCorreoIngresoCambia("crojas@correo")
        viewModel.onClaveIngresoCambia(CLAVE_DE_PRUEBA)

        val credenciales = viewModel.onIngresar()

        assertNull(credenciales)
        assertEquals("Ingresa un correo válido, por ejemplo nombre@gmail.com", viewModel.ingreso.value.errorCorreo)
    }

    @Test
    fun ingresar_conDatosCompletos_devuelveLasCredencialesSinEspacios() {
        viewModel.onCorreoIngresoCambia("  crojas@correo.ejemplo  ")
        viewModel.onClaveIngresoCambia(CLAVE_DE_PRUEBA)

        val credenciales = viewModel.onIngresar()

        assertEquals(Credenciales("crojas@correo.ejemplo", CLAVE_DE_PRUEBA), credenciales)
    }

    @Test
    fun claveDeIngreso_masLargaQueElMaximo_seCorta() {
        viewModel.onClaveIngresoCambia("a".repeat(25))

        assertEquals(20, viewModel.ingreso.value.clave.length)
    }

    @Test
    fun errorDeIngreso_seBorraAlVolverAEscribir() {
        viewModel.onErrorIngreso("Correo o contraseña incorrectos")

        viewModel.onCorreoIngresoCambia("crojas@correo.ejemplo")

        assertNull(viewModel.ingreso.value.errorIngreso)
    }

    @Test
    fun limpiarIngreso_dejaElFormularioVacio() {
        viewModel.onCorreoIngresoCambia("crojas@correo.ejemplo")

        viewModel.onLimpiarIngreso()

        assertEquals(IngresoUiState(), viewModel.ingreso.value)
    }

    @Test
    fun crearCuenta_conRutYaRegistrado_noSeCrea() {
        llenarRegistroDeElena()
        viewModel.onRutRegistroCambia("15.834.207-3")

        val nueva = viewModel.onCrearCuenta(datos)

        assertNull(nueva)
        assertEquals("Ya existe una cuenta con ese RUT", viewModel.registro.value.errorRut)
    }

    @Test
    fun crearCuenta_sinAceptarTerminos_noSeCrea() {
        llenarRegistroDeElena()
        viewModel.onAceptaTerminosCambia(false)

        val nueva = viewModel.onCrearCuenta(datos)

        assertNull(nueva)
        assertEquals("Debes aceptar los términos para crear tu cuenta", viewModel.registro.value.errorTerminos)
    }

    @Test
    fun crearCuenta_conClavesDistintas_avisaQueNoCoinciden() {
        llenarRegistroDeElena()
        viewModel.onConfirmacionRegistroCambia("Nueva#2028")

        val nueva = viewModel.onCrearCuenta(datos)

        assertNull(nueva)
        assertEquals("Las contraseñas no coinciden", viewModel.registro.value.errorConfirmacion)
    }

    @Test
    fun crearCuenta_conNumerosEnElNombre_noSeCrea() {
        llenarRegistroDeElena()
        viewModel.onNombresRegistroCambia("Elena2")

        val nueva = viewModel.onCrearCuenta(datos)

        assertNull(nueva)
        assertEquals("Los nombres no llevan números", viewModel.registro.value.errorNombres)
    }

    @Test
    fun crearCuenta_completa_devuelveLaCuentaSinEspaciosSobrantes() {
        llenarRegistroDeElena()

        val nueva = viewModel.onCrearCuenta(datos)

        assertEquals("Elena", nueva?.nombres)
        assertEquals("erivas@gmail.com", nueva?.correo)
        assertEquals("Nueva#2027", nueva?.clave)
    }

    @Test
    fun limpiarRegistro_borraLoEscritoYLosErrores() {
        llenarRegistroDeElena()
        viewModel.onErrorRegistro("No pudimos crear la cuenta")

        viewModel.onLimpiarRegistro()

        assertEquals(RegistroUiState(), viewModel.registro.value)
    }

    @Test
    fun cambiarClave_sinClaveActual_laPide() {
        val cambio = viewModel.onGuardarCambioClave()

        assertNull(cambio)
        assertEquals("Ingresa tu contraseña actual", viewModel.cambioClave.value.errorClaveActual)
    }

    @Test
    fun cambiarClave_igualALaActual_seRechaza() {
        viewModel.onClaveActualCambia(CLAVE_DE_PRUEBA)
        viewModel.onClaveNuevaCambia(CLAVE_DE_PRUEBA)
        viewModel.onConfirmacionClaveNuevaCambia(CLAVE_DE_PRUEBA)

        val cambio = viewModel.onGuardarCambioClave()

        assertNull(cambio)
        assertEquals("La nueva contraseña debe ser distinta a la actual", viewModel.cambioClave.value.errorClaveNueva)
    }

    @Test
    fun cambiarClave_conEspacios_seRechaza() {
        viewModel.onClaveActualCambia(CLAVE_DE_PRUEBA)
        viewModel.onClaveNuevaCambia("Pago #2027")

        viewModel.onGuardarCambioClave()

        assertEquals("La contraseña no puede tener espacios", viewModel.cambioClave.value.errorClaveNueva)
    }

    @Test
    fun cambiarClave_valida_devuelveLaClaveActualYLaNueva() {
        viewModel.onClaveActualCambia(CLAVE_DE_PRUEBA)
        viewModel.onClaveNuevaCambia("Nueva#2027")
        viewModel.onConfirmacionClaveNuevaCambia("Nueva#2027")

        val cambio = viewModel.onGuardarCambioClave()

        assertEquals(CambioClave(CLAVE_DE_PRUEBA, "Nueva#2027"), cambio)
    }

    @Test
    fun limpiarCambioClave_borraElErrorDelServidor() {
        viewModel.onErrorCambioClave("La contraseña actual no es correcta")

        viewModel.onLimpiarCambioClave()

        assertEquals(CambiarClaveUiState(), viewModel.cambioClave.value)
    }

    @Test
    fun solicitarCodigo_sinCorreo_loPide() {
        val datosRecuperacion = viewModel.onSolicitarCodigo()

        assertNull(datosRecuperacion)
        assertEquals("Ingresa el correo de tu cuenta", viewModel.recuperacion.value.errorCorreo)
    }

    @Test
    fun solicitarCodigo_conCorreoInvalido_pideUnoValido() {
        viewModel.onCorreoRecuperacionCambia("crojas")

        val datosRecuperacion = viewModel.onSolicitarCodigo()

        assertNull(datosRecuperacion)
        assertEquals("Ingresa un correo válido, por ejemplo nombre@gmail.com", viewModel.recuperacion.value.errorCorreo)
    }

    @Test
    fun solicitarCodigo_conCorreoValido_devuelveElCorreo() {
        viewModel.onCorreoRecuperacionCambia(" crojas@correo.ejemplo ")

        val datosRecuperacion = viewModel.onSolicitarCodigo()

        assertEquals(DatosRecuperacion("crojas@correo.ejemplo"), datosRecuperacion)
    }

    @Test
    fun escribirCodigo_soloGuardaSeisNumeros() {
        viewModel.onCodigoCambia("12a34567")

        assertEquals("123456", viewModel.recuperacion.value.codigo)
    }

    @Test
    fun codigoEnviado_pasaAlPasoDelCodigo() {
        viewModel.onCodigoEnviado()

        assertEquals(PasoRecuperacion.CODIGO, viewModel.recuperacion.value.paso)
    }

    @Test
    fun verificarCodigo_incompleto_avisaQueSonSeisNumeros() {
        viewModel.onCodigoEnviado()
        viewModel.onCodigoCambia("123")

        val codigo = viewModel.onVerificarCodigo()

        assertNull(codigo)
        assertEquals("El código tiene 6 números", viewModel.recuperacion.value.errorCodigo)
    }

    @Test
    fun verificarCodigo_completoEnElPasoDelCodigo_loDevuelve() {
        viewModel.onCodigoEnviado()
        viewModel.onCodigoCambia("123456")

        val codigo = viewModel.onVerificarCodigo()

        assertEquals("123456", codigo)
    }

    @Test
    fun verificarCodigo_antesDePedirlo_noLoDevuelve() {
        viewModel.onCodigoCambia("123456")

        val codigo = viewModel.onVerificarCodigo()

        assertNull(codigo)
    }

    @Test
    fun codigoCorrecto_pasaAlPasoDeLaNuevaClave() {
        llegarAlPasoClave()

        assertEquals(PasoRecuperacion.CLAVE, viewModel.recuperacion.value.paso)
    }

    @Test
    fun guardarClaveRecuperada_enElUltimoPaso_devuelveCorreoCodigoYClave() {
        llegarAlPasoClave()
        viewModel.onClaveRecuperacionCambia("Nueva#2027")
        viewModel.onConfirmacionRecuperacionCambia("Nueva#2027")

        val recuperada = viewModel.onGuardarClaveRecuperada()

        assertEquals(ClaveRecuperada("crojas@correo.ejemplo", "123456", "Nueva#2027"), recuperada)
    }

    @Test
    fun guardarClaveRecuperada_antesDeVerificarElCodigo_noLaDevuelve() {
        viewModel.onClaveRecuperacionCambia("Nueva#2027")
        viewModel.onConfirmacionRecuperacionCambia("Nueva#2027")

        val recuperada = viewModel.onGuardarClaveRecuperada()

        assertNull(recuperada)
    }

    @Test
    fun cambiarDatosRecuperacion_vuelveAlPrimerPasoYBorraElCodigo() {
        llegarAlPasoClave()

        viewModel.onCambiarDatosRecuperacion()

        assertEquals(PasoRecuperacion.DATOS, viewModel.recuperacion.value.paso)
        assertEquals("", viewModel.recuperacion.value.codigo)
    }

    @Test
    fun erroresDeRecuperacion_seMuestranYSeLimpian() {
        viewModel.onErrorCodigo("El código no es correcto. Te quedan 2 intentos.")
        viewModel.onErrorRecuperacion("No pudimos conectarnos")

        viewModel.onLimpiarRecuperacion()

        assertEquals(RecuperarClaveUiState(), viewModel.recuperacion.value)
    }

    @Test
    fun cargarPerfil_llenaLosCamposConLosDatosDelUsuario() {
        viewModel.onCargarPerfil(camila, datos)

        assertEquals("Camila Andrea", viewModel.perfil.value.nombres)
        assertEquals("Maipú", viewModel.perfil.value.comuna?.nombre)
    }

    @Test
    fun cargarPerfil_delMismoUsuario_noBorraLoQueSeEstaEditando() {
        viewModel.onCargarPerfil(camila, datos)
        viewModel.onTelefonoPerfilCambia("+56 9 8888 7777")

        viewModel.onCargarPerfil(camila, datos)

        assertEquals("+56 9 8888 7777", viewModel.perfil.value.telefono)
    }

    @Test
    fun guardarPerfil_conCorreoDeOtraPersona_seRechaza() {
        viewModel.onCargarPerfil(camila, datos)
        viewModel.onCorreoPerfilCambia("lmunoz@correo.ejemplo")

        val misDatos = viewModel.onGuardarPerfil(camila, datos)

        assertNull(misDatos)
        assertEquals("Ese correo ya está registrado en PagoFlex", viewModel.perfil.value.errorCorreo)
    }

    @Test
    fun guardarPerfil_clienteSinComuna_laPide() {
        val sinComuna = camila.copy(idComuna = null)
        viewModel.onCargarPerfil(sinComuna, datos)

        val misDatos = viewModel.onGuardarPerfil(sinComuna, datos)

        assertNull(misDatos)
        assertEquals("Elige tu comuna", viewModel.perfil.value.errorComuna)
    }

    @Test
    fun guardarPerfil_administradorSinComuna_seAcepta() {
        val administrador = datos.usuarioPorId(Personas.ADMIN_ANDRES)!!
        viewModel.onCargarPerfil(administrador, datos)

        val misDatos = viewModel.onGuardarPerfil(administrador, datos)

        assertNotNull(misDatos)
        assertNull(misDatos?.idComuna)
    }

    @Test
    fun guardarPerfil_conCambiosValidos_devuelveLosDatosLimpios() {
        viewModel.onCargarPerfil(camila, datos)
        viewModel.onNombresPerfilCambia(" Camila ")
        viewModel.onApellidosPerfilCambia("Rojas")
        viewModel.onComunaPerfilSeleccionada(datos.comunaPorId(5)!!)
        viewModel.onErrorPerfil("Error anterior")

        val misDatos = viewModel.onGuardarPerfil(camila, datos)

        assertEquals("Camila", misDatos?.nombres)
        assertEquals(5, misDatos?.idComuna)
        assertNull(viewModel.perfil.value.errorGuardar)
    }

    @Test
    fun cargarCliente_llenaElFormularioDeEdicion() {
        viewModel.onCargarCliente(luis, datos)

        assertEquals("12.476.318-5", viewModel.cliente.value.rut)
        assertEquals(Personas.LUIS, viewModel.cliente.value.idEditando)
    }

    @Test
    fun guardarCliente_nuevoSinComuna_laPide() {
        viewModel.onRutClienteCambia("11.111.111-1")
        viewModel.onNombresClienteCambia("Elena")
        viewModel.onApellidosClienteCambia("Rivas")
        viewModel.onCorreoClienteCambia("erivas@gmail.com")
        viewModel.onTelefonoClienteCambia("+56 9 1234 5678")

        val cliente = viewModel.onGuardarCliente(datos)

        assertNull(cliente)
        assertEquals("Elige la comuna", viewModel.cliente.value.errorComuna)
    }

    @Test
    fun guardarCliente_nuevoCompleto_devuelveSusDatos() {
        viewModel.onRutClienteCambia("11.111.111-1")
        viewModel.onNombresClienteCambia("Elena")
        viewModel.onApellidosClienteCambia("Rivas")
        viewModel.onCorreoClienteCambia("erivas@gmail.com")
        viewModel.onTelefonoClienteCambia("+56 9 1234 5678")
        viewModel.onComunaClienteSeleccionada(datos.comunaPorId(1)!!)

        val cliente = viewModel.onGuardarCliente(datos)

        assertEquals("11.111.111-1", cliente?.rut)
        assertEquals(1, cliente?.idComuna)
    }

    @Test
    fun guardarCliente_editandoConSuPropioRut_permiteDesactivarlo() {
        viewModel.onCargarCliente(luis, datos)
        viewModel.onActivoClienteCambia(false)

        val cliente = viewModel.onGuardarCliente(datos)

        assertEquals(false, cliente?.activo)
    }
}
