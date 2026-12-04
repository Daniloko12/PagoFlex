package com.example.pagoflex.model

enum class TemaColor(val etiqueta: String, val descripcion: String) {
    ESMERALDA("Esmeralda", "El verde de PagoFlex"),
    OCEANO("Océano", "Azul sobrio"),
    LAVANDA("Lavanda", "Violeta suave"),
    GRAFITO("Grafito", "Blanco y negro"),
    FRAMBUESA("Frambuesa", "Rosa intenso")
}

enum class Apariencia(val etiqueta: String) {
    CLARO("Claro"),
    OSCURO("Oscuro"),
    SISTEMA("Según el teléfono")
}

enum class TamanoLetra(val etiqueta: String, val escala: Float) {
    NORMAL("Normal", 1f),
    GRANDE("Grande", 1.15f)
}

data class AjustesApp(
    val tema: TemaColor = TemaColor.ESMERALDA,
    val apariencia: Apariencia = Apariencia.OSCURO,
    val tamanoLetra: TamanoLetra = TamanoLetra.NORMAL
) {
    val sonPredeterminados: Boolean get() = this == AjustesApp()

    fun usaModoOscuro(telefonoEnModoOscuro: Boolean): Boolean = when (apariencia) {
        Apariencia.CLARO -> false
        Apariencia.OSCURO -> true
        Apariencia.SISTEMA -> telefonoEnModoOscuro
    }
}

fun aparienciaPara(oscuro: Boolean): Apariencia = if (oscuro) Apariencia.OSCURO else Apariencia.CLARO

fun temaPorNombre(nombre: String?): TemaColor? = TemaColor.entries.firstOrNull { it.name == nombre }

fun aparienciaPorNombre(nombre: String?): Apariencia? = Apariencia.entries.firstOrNull { it.name == nombre }

fun tamanoLetraPorNombre(nombre: String?): TamanoLetra? = TamanoLetra.entries.firstOrNull { it.name == nombre }

object AcercaDePagoFlex {
    val equipo = listOf("José Veliz", "Danilo Poblete")
    const val ASIGNATURA = "DSY1105 Desarrollo de Aplicaciones Móviles"
    const val INSTITUCION = "Duoc UC"
    const val ANIO = 2026

    fun textoVersion(version: String?): String = version?.takeIf { it.isNotBlank() }?.let { "Versión $it" } ?: "Versión sin datos"

    val textoEquipo: String get() = equipo.joinToString(" y ")
}
