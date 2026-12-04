package com.example.pagoflex.data.remoto

import com.example.pagoflex.model.IndicadorEconomico
import com.example.pagoflex.model.IndicadoresDelDia
import com.example.pagoflex.model.fechaIndicador
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.time.LocalDate
import java.util.concurrent.TimeUnit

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
    @GET("api/{codigo}")
    suspend fun serie(@Path("codigo") codigo: String): SerieMindicador
}

private fun SerieMindicador.valoresRecientes(): List<ValorSerie> =
    serie.orEmpty().filter { it.valor != null }.sortedByDescending { it.fecha.orEmpty() }

fun SerieMindicador.aIndicador(nombreCorto: String): IndicadorEconomico? {
    val valores = valoresRecientes()
    val actual = valores.firstOrNull()?.valor ?: return null
    return IndicadorEconomico(nombre = nombreCorto, valor = actual, valorAnterior = valores.getOrNull(1)?.valor)
}

fun SerieMindicador.fechaActual(): LocalDate? = fechaIndicador(valoresRecientes().firstOrNull()?.fecha)

fun indicadoresDesde(uf: SerieMindicador?, dolar: SerieMindicador?, utm: SerieMindicador?): IndicadoresDelDia =
    IndicadoresDelDia(
        fecha = listOfNotNull(uf, dolar, utm).firstNotNullOfOrNull { it.fechaActual() },
        uf = uf?.aIndicador("UF"),
        dolar = dolar?.aIndicador("Dólar"),
        utm = utm?.aIndicador("UTM")
    )

object ServicioIndicadores {
    const val URL_BASE = "https://mindicador.cl/"

    private val api: IndicadoresApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(20, TimeUnit.SECONDS)
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(IndicadoresApi::class.java)
    }

    private suspend fun serieOpcional(codigo: String): SerieMindicador? = try {
        api.serie(codigo)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    suspend fun obtener(): IndicadoresDelDia = coroutineScope {
        val uf = async { serieOpcional("uf") }
        val dolar = async { serieOpcional("dolar") }
        val utm = async { serieOpcional("utm") }
        indicadoresDesde(uf.await(), dolar.await(), utm.await())
    }
}
