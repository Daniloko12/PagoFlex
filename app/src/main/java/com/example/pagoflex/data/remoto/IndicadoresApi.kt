package com.example.pagoflex.data.remoto

import android.util.Log
import com.example.pagoflex.model.IndicadorEconomico
import com.example.pagoflex.model.IndicadoresDelDia
import com.example.pagoflex.model.fechaIndicador
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.CancellationException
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

private fun IndicadorMindicador?.aIndicador(nombreCorto: String, serie: SerieMindicador?): IndicadorEconomico? {
    val valor = this?.valor ?: return null
    return IndicadorEconomico(
        nombre = nombreCorto,
        valor = valor,
        valorAnterior = serie.valorAnteriorA(fechaIndicador(fecha))
    )
}

fun RespuestaMindicador.aIndicadores(series: Map<String, SerieMindicador?> = emptyMap()): IndicadoresDelDia =
    IndicadoresDelDia(
        fecha = fechaIndicador(fecha),
        uf = uf.aIndicador("UF", series["uf"]),
        dolar = dolar.aIndicador("Dólar", series["dolar"]),
        utm = utm.aIndicador("UTM", series["utm"])
    )

object ServicioIndicadores {
    const val URL_BASE = "https://mindicador.cl/"
    private const val ESPERA_SERIE_MS = 8_000L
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

    suspend fun obtener(): IndicadoresDelDia {
        val deHoy = api.indicadores()
        val series = CODIGOS.associateWith { serieOpcional(it) }
        return deHoy.aIndicadores(series)
    }
}
