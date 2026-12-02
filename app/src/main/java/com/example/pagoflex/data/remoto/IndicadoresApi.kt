package com.example.pagoflex.data.remoto

import com.example.pagoflex.model.IndicadorEconomico
import com.example.pagoflex.model.IndicadoresDelDia
import com.example.pagoflex.model.fechaIndicador
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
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

interface IndicadoresApi {
    @GET("api")
    suspend fun indicadores(): RespuestaMindicador
}

fun RespuestaMindicador.aIndicadores(): IndicadoresDelDia = IndicadoresDelDia(
    fecha = fechaIndicador(fecha),
    uf = uf.aIndicador("UF"),
    dolar = dolar.aIndicador("Dólar"),
    utm = utm.aIndicador("UTM")
)

private fun IndicadorMindicador?.aIndicador(nombreCorto: String): IndicadorEconomico? {
    val valor = this?.valor ?: return null
    return IndicadorEconomico(nombre = nombreCorto, valor = valor)
}

object ServicioIndicadores {
    const val URL_BASE = "https://mindicador.cl/"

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

    suspend fun obtener(): IndicadoresDelDia = api.indicadores().aIndicadores()
}
