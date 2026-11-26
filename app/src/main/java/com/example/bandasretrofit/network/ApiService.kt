package com.example.bandasretrofit.network

import com.example.bandasretrofit.data.*
import retrofit2.Call
import retrofit2.http.*

interface ApiService {
    // Bandas
    @GET("bandas")
    fun getBandas(): Call<List<BandaDTO>>

    @GET("bandas/{id}")
    fun getBanda(@Path("id") id: Long): Call<BandaDTO>

    @POST("bandas")
    fun createBanda(@Body body: BandaRequest): Call<BandaDTO>

    @PUT("bandas/{id}")
    fun updateBanda(@Path("id") id: Long, @Body body: BandaRequest): Call<BandaDTO>

    @DELETE("bandas/{id}")
    fun deleteBanda(@Path("id") id: Long): Call<Map<String, String>>

    // Artistas
    @GET("artistas")
    fun getArtistas(): Call<List<ArtistaDTO>>

    @GET("artistas/{id}")
    fun getArtista(@Path("id") id: Long): Call<ArtistaDTO>

    @POST("artistas")
    fun createArtista(@Body body: ArtistaRequest): Call<ArtistaDTO>

    @PUT("artistas/{id}")
    fun updateArtista(@Path("id") id: Long, @Body body: ArtistaRequest): Call<ArtistaDTO>

    @DELETE("artistas/{id}")
    fun deleteArtista(@Path("id") id: Long): Call<Map<String, String>>
}