package com.example.pagoflex.escaner

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.io.IOException

object EscanerTexto {
    private const val CARPETA_BOLETAS = "boletas"
    private const val CARPETA_TARJETAS = "tarjetas"

    private fun nuevaUri(context: Context, carpeta: String, prefijo: String): Uri {
        val directorio = File(context.cacheDir, carpeta).apply { mkdirs() }
        val archivo = File(directorio, "${prefijo}_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.archivos", archivo)
    }

    fun nuevaUriParaFoto(context: Context): Uri = nuevaUri(context, CARPETA_BOLETAS, "boleta")

    fun nuevaUriParaTarjeta(context: Context): Uri = nuevaUri(context, CARPETA_TARJETAS, "tarjeta")

    fun borrar(context: Context, uri: Uri) {
        try {
            context.contentResolver.delete(uri, null, null)
        } catch (e: SecurityException) {
            return
        } catch (e: IllegalArgumentException) {
            return
        }
    }

    fun leerTexto(context: Context, uri: Uri, alTerminar: (String?) -> Unit) {
        val imagen = try {
            InputImage.fromFilePath(context, uri)
        } catch (e: IOException) {
            alTerminar(null)
            return
        }
        val lector = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        lector.process(imagen)
            .addOnSuccessListener { resultado -> alTerminar(resultado.text) }
            .addOnFailureListener { alTerminar(null) }
            .addOnCompleteListener { lector.close() }
    }
}
