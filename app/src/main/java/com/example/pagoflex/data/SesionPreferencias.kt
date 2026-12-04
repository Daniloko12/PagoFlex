package com.example.pagoflex.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.pagoflex.model.AjustesApp
import com.example.pagoflex.model.SERVIDOR_EMULADOR
import com.example.pagoflex.model.aparienciaPara
import com.example.pagoflex.model.aparienciaPorNombre
import com.example.pagoflex.model.tamanoLetraPorNombre
import com.example.pagoflex.model.temaPorNombre
import com.example.pagoflex.model.normalizarServidor
import java.time.LocalDateTime

class SesionPreferencias(private val prefs: SharedPreferences) {
    constructor(context: Context) : this(context.getSharedPreferences(NOMBRE_ARCHIVO, Context.MODE_PRIVATE))

    companion object {
        const val NOMBRE_ARCHIVO = "sesion"
        private const val CLAVE_ID_USUARIO = "id_usuario"
        private const val CLAVE_ULTIMA_ACTUALIZACION = "ultima_actualizacion"
        private const val CLAVE_MODO_OSCURO = "modo_oscuro"
        private const val CLAVE_SERVIDOR = "servidor"
        private const val CLAVE_TEMA = "tema"
        private const val CLAVE_APARIENCIA = "apariencia"
        private const val CLAVE_TAMANO_LETRA = "tamano_letra"
        private const val SIN_SESION = -1
    }

    fun guardar(idUsuario: Int) {
        prefs.edit { putInt(CLAVE_ID_USUARIO, idUsuario) }
    }

    fun leer(): Int = prefs.getInt(CLAVE_ID_USUARIO, SIN_SESION)

    fun borrar() {
        prefs.edit { remove(CLAVE_ID_USUARIO) }
    }

    fun guardarUltimaActualizacion(fechaHora: LocalDateTime) {
        prefs.edit { putString(CLAVE_ULTIMA_ACTUALIZACION, fechaHora.toString()) }
    }

    fun leerUltimaActualizacion(): LocalDateTime? =
        prefs.getString(CLAVE_ULTIMA_ACTUALIZACION, null)?.let { LocalDateTime.parse(it) }

    fun guardarAjustes(ajustes: AjustesApp) {
        prefs.edit {
            putString(CLAVE_TEMA, ajustes.tema.name)
            putString(CLAVE_APARIENCIA, ajustes.apariencia.name)
            putString(CLAVE_TAMANO_LETRA, ajustes.tamanoLetra.name)
            remove(CLAVE_MODO_OSCURO)
        }
    }

    fun leerAjustes(): AjustesApp {
        val predeterminados = AjustesApp()
        return AjustesApp(
            tema = temaPorNombre(prefs.getString(CLAVE_TEMA, null)) ?: predeterminados.tema,
            apariencia = aparienciaPorNombre(prefs.getString(CLAVE_APARIENCIA, null))
                ?: aparienciaGuardadaAntes()
                ?: predeterminados.apariencia,
            tamanoLetra = tamanoLetraPorNombre(prefs.getString(CLAVE_TAMANO_LETRA, null)) ?: predeterminados.tamanoLetra
        )
    }

    private fun aparienciaGuardadaAntes() =
        if (prefs.contains(CLAVE_MODO_OSCURO)) aparienciaPara(prefs.getBoolean(CLAVE_MODO_OSCURO, true)) else null

    fun guardarServidor(direccion: String) {
        prefs.edit { putString(CLAVE_SERVIDOR, direccion) }
    }

    fun leerServidor(): String = normalizarServidor(prefs.getString(CLAVE_SERVIDOR, null) ?: SERVIDOR_EMULADOR)
}
