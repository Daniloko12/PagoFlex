package com.example.pagoflex.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.pagoflex.model.TemaColor

@Immutable
data class ColoresExtra(
    val pendiente: Color,
    val vencido: Color,
    val pagado: Color,
    val enRevision: Color,
    val anulado: Color,
    val exito: Color,
    val exitoFondo: Color,
    val informacion: Color,
    val informacionFondo: Color,
    val advertencia: Color,
    val advertenciaFondo: Color,
    val errorFondo: Color,
    val deshabilitado: Color,
    val avatares: List<Color>,
    val encabezado: List<Color>,
    val encabezadoMenu: List<Color>,
    val textoEncabezado: Color,
    val textoEncabezadoSuave: Color,
    val tarjetaVisual: List<Color>,
    val tarjetaVisualTexto: Color
)

@Immutable
private data class TonoOscuro(
    val primario: Color,
    val secundario: Color,
    val contenedor: Color,
    val sobreContenedor: Color,
    val tarjeta: Color,
    val elevado: Color,
    val maximo: Color,
    val borde: Color,
    val textoSuave: Color,
    val contorno: Color,
    val deshabilitado: Color,
    val informacionFondo: Color,
    val avatarExtra: Color
)

@Immutable
private data class TonoClaro(
    val primario: Color,
    val secundario: Color,
    val contenedor: Color,
    val sobreContenedor: Color,
    val brote: Color,
    val profundo: Color,
    val informacion: Color,
    val informacionFondo: Color,
    val tarjeta: Color,
    val elevado: Color,
    val maximo: Color,
    val borde: Color,
    val texto: Color,
    val textoSuave: Color,
    val contorno: Color,
    val deshabilitado: Color,
    val snackbar: Color,
    val avatarExtra: Color
)

private data class Paleta(val oscuro: TonoOscuro, val claro: TonoClaro)

private val PaletaEsmeralda = Paleta(
    oscuro = TonoOscuro(
        primario = Primario, secundario = Secundario, contenedor = PrimarioOscuro, sobreContenedor = PrimarioClaro,
        tarjeta = NegroTarjeta, elevado = NegroElevado, maximo = NegroMaximo, borde = NegroBorde,
        textoSuave = GrisTexto, contorno = GrisContorno, deshabilitado = GrisDeshabilitado,
        informacionFondo = InformacionFondo, avatarExtra = VerdeLima
    ),
    claro = TonoClaro(
        primario = VerdeIntenso, secundario = VerdeHoja, contenedor = VerdeNieve, sobreContenedor = VerdeNoche,
        brote = VerdeBrote, profundo = VerdeProfundo, informacion = InformacionClaro, informacionFondo = InformacionFondoClaro,
        tarjeta = BlancoTarjeta, elevado = BlancoElevado, maximo = BlancoMaximo, borde = BlancoBorde,
        texto = TextoPrincipalClaro, textoSuave = GrisTextoOscuro, contorno = GrisContornoClaro,
        deshabilitado = GrisDeshabilitadoClaro, snackbar = NegroSnackbar, avatarExtra = VerdeOliva
    )
)

private val PaletaOceano = Paleta(
    oscuro = TonoOscuro(
        primario = Color(0xFF4DA3FF), secundario = Color(0xFF8EC5FF), contenedor = Color(0xFF0B2A4A), sobreContenedor = Color(0xFFB5D8FF),
        tarjeta = Color(0xFF10151C), elevado = Color(0xFF171E28), maximo = Color(0xFF202936), borde = Color(0xFF283241),
        textoSuave = Color(0xFFA5B4C6), contorno = Color(0xFF5E6B7C), deshabilitado = Color(0xFF323C4A),
        informacionFondo = Color(0xFF111E2C), avatarExtra = Color(0xFF9FE7F5)
    ),
    claro = TonoClaro(
        primario = Color(0xFF1565C0), secundario = Color(0xFF2B6CB0), contenedor = Color(0xFFDCEBFF), sobreContenedor = Color(0xFF062B57),
        brote = Color(0xFFC2DCFF), profundo = Color(0xFF0D4F9E), informacion = Color(0xFF0D4A8A), informacionFondo = Color(0xFFE8F1FC),
        tarjeta = Color(0xFFF3F6FA), elevado = Color(0xFFE8EEF6), maximo = Color(0xFFDCE4EE), borde = Color(0xFFD3DCE7),
        texto = Color(0xFF0D1520), textoSuave = Color(0xFF4A5868), contorno = Color(0xFF8794A6),
        deshabilitado = Color(0xFFE0E6EE), snackbar = Color(0xFF18202B), avatarExtra = Color(0xFF0E7490)
    )
)

private val PaletaLavanda = Paleta(
    oscuro = TonoOscuro(
        primario = Color(0xFFA78BFA), secundario = Color(0xFFC4B5FD), contenedor = Color(0xFF2E2357), sobreContenedor = Color(0xFFDDD3FF),
        tarjeta = Color(0xFF14121B), elevado = Color(0xFF1C1926), maximo = Color(0xFF252134), borde = Color(0xFF2F2A3E),
        textoSuave = Color(0xFFB2ABC4), contorno = Color(0xFF6B6480), deshabilitado = Color(0xFF393347),
        informacionFondo = Color(0xFF1B1730), avatarExtra = Color(0xFFF0ABFC)
    ),
    claro = TonoClaro(
        primario = Color(0xFF6D4AE0), secundario = Color(0xFF7C5CD6), contenedor = Color(0xFFEBE5FF), sobreContenedor = Color(0xFF24124F),
        brote = Color(0xFFDCD2FF), profundo = Color(0xFF5536C2), informacion = Color(0xFF4B2FA8), informacionFondo = Color(0xFFF1EDFF),
        tarjeta = Color(0xFFF6F4FB), elevado = Color(0xFFEEEAF7), maximo = Color(0xFFE3DEF0), borde = Color(0xFFDAD4E8),
        texto = Color(0xFF15121D), textoSuave = Color(0xFF575066), contorno = Color(0xFF958FA6),
        deshabilitado = Color(0xFFE6E2EE), snackbar = Color(0xFF1E1A29), avatarExtra = Color(0xFFA21CAF)
    )
)

private val PaletaGrafito = Paleta(
    oscuro = TonoOscuro(
        primario = Color(0xFFE6E6E6), secundario = Color(0xFFBDBDBD), contenedor = Color(0xFF2B2B2B), sobreContenedor = Color(0xFFF2F2F2),
        tarjeta = Color(0xFF131313), elevado = Color(0xFF1C1C1C), maximo = Color(0xFF262626), borde = Color(0xFF303030),
        textoSuave = Color(0xFFABABAB), contorno = Color(0xFF6B6B6B), deshabilitado = Color(0xFF3A3A3A),
        informacionFondo = Color(0xFF1E1E1E), avatarExtra = Color(0xFF9E9E9E)
    ),
    claro = TonoClaro(
        primario = Color(0xFF1F2937), secundario = Color(0xFF374151), contenedor = Color(0xFFE5E7EB), sobreContenedor = Color(0xFF111827),
        brote = Color(0xFFD1D5DB), profundo = Color(0xFF374151), informacion = Color(0xFF1F2937), informacionFondo = Color(0xFFF3F4F6),
        tarjeta = Color(0xFFF5F5F5), elevado = Color(0xFFECECEC), maximo = Color(0xFFE0E0E0), borde = Color(0xFFD6D6D6),
        texto = Color(0xFF111111), textoSuave = Color(0xFF555555), contorno = Color(0xFF8F8F8F),
        deshabilitado = Color(0xFFE6E6E6), snackbar = Color(0xFF1F1F1F), avatarExtra = Color(0xFF6B7280)
    )
)

private val PaletaFrambuesa = Paleta(
    oscuro = TonoOscuro(
        primario = Color(0xFFF472B6), secundario = Color(0xFFF9A8D4), contenedor = Color(0xFF4A1631), sobreContenedor = Color(0xFFFFD1E8),
        tarjeta = Color(0xFF1A1216), elevado = Color(0xFF24191F), maximo = Color(0xFF2E2128), borde = Color(0xFF3A2A33),
        textoSuave = Color(0xFFC4AAB8), contorno = Color(0xFF7A6370), deshabilitado = Color(0xFF423540),
        informacionFondo = Color(0xFF2A1420), avatarExtra = Color(0xFFFDBA74)
    ),
    claro = TonoClaro(
        primario = Color(0xFFBE185D), secundario = Color(0xFFC2417A), contenedor = Color(0xFFFCE4F0), sobreContenedor = Color(0xFF500724),
        brote = Color(0xFFF9CDE2), profundo = Color(0xFF9D174D), informacion = Color(0xFF831843), informacionFondo = Color(0xFFFDF0F6),
        tarjeta = Color(0xFFFBF4F7), elevado = Color(0xFFF5E9EF), maximo = Color(0xFFECDCE4), borde = Color(0xFFE5D3DC),
        texto = Color(0xFF1D1218), textoSuave = Color(0xFF66505B), contorno = Color(0xFFA08A95),
        deshabilitado = Color(0xFFEEE2E8), snackbar = Color(0xFF2A1D23), avatarExtra = Color(0xFFC2410C)
    )
)

private fun paletaDe(tema: TemaColor): Paleta = when (tema) {
    TemaColor.ESMERALDA -> PaletaEsmeralda
    TemaColor.OCEANO -> PaletaOceano
    TemaColor.LAVANDA -> PaletaLavanda
    TemaColor.GRAFITO -> PaletaGrafito
    TemaColor.FRAMBUESA -> PaletaFrambuesa
}

private fun esquemaOscuro(t: TonoOscuro) = darkColorScheme(
    primary = t.primario,
    onPrimary = Negro,
    primaryContainer = t.contenedor,
    onPrimaryContainer = t.sobreContenedor,
    secondary = t.secundario,
    onSecondary = Negro,
    secondaryContainer = t.contenedor,
    onSecondaryContainer = t.sobreContenedor,
    tertiary = Blanco,
    onTertiary = Negro,
    background = Negro,
    onBackground = Blanco,
    surface = t.tarjeta,
    onSurface = Blanco,
    surfaceVariant = t.elevado,
    onSurfaceVariant = t.textoSuave,
    outline = t.contorno,
    outlineVariant = t.borde,
    surfaceContainerLowest = Negro,
    surfaceContainerLow = t.tarjeta,
    surfaceContainer = t.tarjeta,
    surfaceContainerHigh = t.elevado,
    surfaceContainerHighest = t.maximo,
    inverseSurface = Blanco,
    inverseOnSurface = Negro,
    error = Rojo,
    onError = Negro,
    inversePrimary = t.contenedor,
    scrim = Negro
)

private fun esquemaClaro(p: Paleta) = p.claro.let { t ->
    lightColorScheme(
        primary = t.primario,
        onPrimary = Blanco,
        primaryContainer = t.contenedor,
        onPrimaryContainer = t.sobreContenedor,
        secondary = t.secundario,
        onSecondary = Blanco,
        secondaryContainer = t.contenedor,
        onSecondaryContainer = t.sobreContenedor,
        tertiary = Negro,
        onTertiary = Blanco,
        background = Blanco,
        onBackground = t.texto,
        surface = t.tarjeta,
        onSurface = t.texto,
        surfaceVariant = t.elevado,
        onSurfaceVariant = t.textoSuave,
        outline = t.contorno,
        outlineVariant = t.borde,
        surfaceContainerLowest = Blanco,
        surfaceContainerLow = Blanco,
        surfaceContainer = Blanco,
        surfaceContainerHigh = Blanco,
        surfaceContainerHighest = t.maximo,
        inverseSurface = t.snackbar,
        inverseOnSurface = Blanco,
        error = RojoIntenso,
        onError = Blanco,
        inversePrimary = p.oscuro.primario,
        scrim = Negro
    )
}

private fun extraOscuro(p: Paleta) = p.oscuro.let { t ->
    ColoresExtra(
        pendiente = EstadoPendiente,
        vencido = EstadoVencido,
        pagado = EstadoPagado,
        enRevision = EstadoEnRevision,
        anulado = EstadoAnulado,
        exito = Exito,
        exitoFondo = ExitoFondo,
        informacion = t.sobreContenedor,
        informacionFondo = t.informacionFondo,
        advertencia = Advertencia,
        advertenciaFondo = AdvertenciaFondo,
        errorFondo = ErrorFondo,
        deshabilitado = t.deshabilitado,
        avatares = listOf(t.sobreContenedor, t.primario, EstadoPendiente, t.avatarExtra),
        encabezado = listOf(Negro, t.contenedor),
        encabezadoMenu = listOf(t.contenedor, t.tarjeta),
        textoEncabezado = Blanco,
        textoEncabezadoSuave = t.sobreContenedor,
        tarjetaVisual = listOf(t.contenedor, p.claro.primario),
        tarjetaVisualTexto = t.sobreContenedor
    )
}

private fun extraClaro(p: Paleta) = p.claro.let { t ->
    ColoresExtra(
        pendiente = EstadoPendienteClaro,
        vencido = EstadoVencidoClaro,
        pagado = EstadoPagadoClaro,
        enRevision = EstadoEnRevisionClaro,
        anulado = EstadoAnuladoClaro,
        exito = ExitoClaro,
        exitoFondo = ExitoFondoClaro,
        informacion = t.informacion,
        informacionFondo = t.informacionFondo,
        advertencia = AdvertenciaClaro,
        advertenciaFondo = AdvertenciaFondoClaro,
        errorFondo = ErrorFondoClaro,
        deshabilitado = t.deshabilitado,
        avatares = listOf(EstadoEnRevisionClaro, t.primario, EstadoPendienteClaro, t.avatarExtra),
        encabezado = listOf(t.contenedor, t.brote),
        encabezadoMenu = listOf(t.contenedor, t.brote),
        textoEncabezado = t.sobreContenedor,
        textoEncabezadoSuave = t.profundo,
        tarjetaVisual = listOf(p.oscuro.contenedor, t.primario),
        tarjetaVisualTexto = p.oscuro.sobreContenedor
    )
}

private val EsquemasOscuros = TemaColor.entries.associateWith { esquemaOscuro(paletaDe(it).oscuro) }
private val EsquemasClaros = TemaColor.entries.associateWith { esquemaClaro(paletaDe(it)) }
private val ExtrasOscuros = TemaColor.entries.associateWith { extraOscuro(paletaDe(it)) }
private val ExtrasClaros = TemaColor.entries.associateWith { extraClaro(paletaDe(it)) }

fun coloresMuestra(tema: TemaColor, modoOscuro: Boolean): List<Color> {
    val paleta = paletaDe(tema)
    return if (modoOscuro) listOf(paleta.oscuro.primario, paleta.oscuro.contenedor)
    else listOf(paleta.claro.primario, paleta.claro.contenedor)
}

private val LocalColoresExtra = staticCompositionLocalOf { ExtrasOscuros.getValue(TemaColor.ESMERALDA) }

val MaterialTheme.coloresExtra: ColoresExtra
    @Composable
    @ReadOnlyComposable
    get() = LocalColoresExtra.current

private val Formas = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun PagoFlexTheme(
    modoOscuro: Boolean = true,
    tema: TemaColor = TemaColor.ESMERALDA,
    escalaLetra: Float = 1f,
    content: @Composable () -> Unit
) {
    val densidad = LocalDensity.current
    CompositionLocalProvider(
        LocalColoresExtra provides (if (modoOscuro) ExtrasOscuros else ExtrasClaros).getValue(tema),
        LocalDensity provides Density(densidad.density, densidad.fontScale * escalaLetra)
    ) {
        MaterialTheme(
            colorScheme = (if (modoOscuro) EsquemasOscuros else EsquemasClaros).getValue(tema),
            typography = Tipografia,
            shapes = Formas,
            content = content
        )
    }
}
