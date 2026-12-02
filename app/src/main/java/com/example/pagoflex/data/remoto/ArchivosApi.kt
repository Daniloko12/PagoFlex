package com.example.pagoflex.data.remoto

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Url

interface ArchivosApi {
    @GET
    suspend fun descargar(@Url url: String): ResponseBody
}
