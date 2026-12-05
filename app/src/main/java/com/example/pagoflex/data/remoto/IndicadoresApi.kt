package com.example.pagoflex.data.remoto

import android.util.Log
import com.example.pagoflex.model.IndicadorEconomico
import com.example.pagoflex.model.IndicadoresDelDia
import com.example.pagoflex.model.fechaIndicador
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class IndicadorMindicador(
    val codigo: String?,
    val nombre: String?,
    @SerializedName("unidad_medida") val unidadMedida: String?,
    val fecha: String?,
    val valor: Double?
)

class RespuestaMindicador(
    val fecha: String?,
    val uf: IndicadorMindicador?,
    val dolar: IndicadorMindicador?,
    val utm: IndicadorMindicador?
)

class ValorSerie(
    val fecha: String?,
    val valor: Double?
)

class SerieMindicador(
    val codigo: String?,
    val nombre: String?,
    val serie: List<ValorSerie>?
)

interface IndicadoresApi {
    @GET("api")
    suspend fun indicadores(): RespuestaMindicador

    @GET("api/{codigo}")
    suspend fun serie(@Path("codigo") codigo: String): SerieMindicador
}

fun SerieMindicador?.valorAnteriorA(fecha: LocalDate?): Double? {
    if (this == null || fecha == null) return null
    return serie.orEmpty()
        .mapNotNull { punto ->
            val dia = fechaIndicador(punto.fecha)
            val valor = punto.valor
            if (dia != null && valor != null && dia.isBefore(fecha)) dia to valor else null
        }
        .maxByOrNull { it.first }
        ?.second
}

private fun IndicadorMindicador?.aIndicador(nombreCorto: String): IndicadorEconomico? {
    val valor = this?.valor ?: return null
    return IndicadorEconomico(nombre = nombreCorto, valor = valor, fecha = fechaIndicador(fecha))
}

fun RespuestaMindicador.aIndicadores(): IndicadoresDelDia =
    IndicadoresDelDia(
        fecha = fechaIndicador(fecha),
        uf = uf.aIndicador("UF"),
        dolar = dolar.aIndicador("Dólar"),
        utm = utm.aIndicador("UTM")
    )

private fun IndicadorEconomico?.conAnterior(serie: SerieMindicador?): IndicadorEconomico? =
    this?.let { it.copy(valorAnterior = serie.valorAnteriorA(it.fecha) ?: it.valorAnterior) }

fun IndicadoresDelDia.conValoresAnteriores(series: Map<String, SerieMindicador?>): IndicadoresDelDia = copy(
    uf = uf.conAnterior(series["uf"]),
    dolar = dolar.conAnterior(series["dolar"]),
    utm = utm.conAnterior(series["utm"])
)

object ServicioIndicadores {
    const val URL_BASE = "https://mindicador.cl/"
    private const val ESPERA_SERIE_MS = 8_000L
    private const val PAUSA_ENTRE_CONSULTAS_MS = 800L
    private const val ESPERA_REINTENTO_MS = 1_500L
    private const val INTENTOS = 3
    private val CODIGOS = listOf("uf", "dolar", "utm")

    private val api: IndicadoresApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(IndicadoresApi::class.java)
    }

    private suspend fun serieOpcional(codigo: String): SerieMindicador? = try {
        withTimeoutOrNull(ESPERA_SERIE_MS) { api.serie(codigo) }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("Indicadores", "No se pudo leer la serie de $codigo", e)
        null
    }

    private suspend fun serieConReintentos(codigo: String): SerieMindicador? {
        repeat(INTENTOS) { intento ->
            serieOpcional(codigo)?.let { return it }
            delay(ESPERA_REINTENTO_MS * (intento + 1))
        }
        return null
    }

    suspend fun obtener(): IndicadoresDelDia = api.indicadores().aIndicadores()

    suspend fun conVariacion(indicadores: IndicadoresDelDia): IndicadoresDelDia {
        val series = mutableMapOf<String, SerieMindicador?>()
        for (codigo in CODIGOS) {
            delay(PAUSA_ENTRE_CONSULTAS_MS)
            series[codigo] = serieConReintentos(codigo)
        }
        return indicadores.conValoresAnteriores(series)
    }
}
