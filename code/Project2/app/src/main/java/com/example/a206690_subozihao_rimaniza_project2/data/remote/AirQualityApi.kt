package com.example.a206690_subozihao_rimaniza_project2.data.remote

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Project 2 - Data from the Internet (REST API).
 *
 * Open-Meteo Air Quality is a free public API and needs no key. Retrofit sends
 * the GET request, Gson turns the JSON into the classes below.
 *
 * Request:
 *   GET https://air-quality-api.open-meteo.com/v1/air-quality
 *       ?latitude=2.9236&longitude=101.7747
 *       &current=pm2_5,pm10,us_aqi,european_aqi&timezone=auto
 */
data class AirQualityResponse(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String? = null,
    @SerializedName("current_units") val currentUnits: Map<String, String>? = null,
    val current: AirQualityCurrent? = null
)

data class AirQualityCurrent(
    val time: String? = null,
    @SerializedName("pm2_5") val pm25: Double? = null,
    val pm10: Double? = null,
    @SerializedName("us_aqi") val usAqi: Int? = null,
    @SerializedName("european_aqi") val europeanAqi: Int? = null
)

interface AirQualityApi {

    @GET("v1/air-quality")
    suspend fun current(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "pm2_5,pm10,us_aqi,european_aqi",
        @Query("timezone") timezone: String = "auto"
    ): AirQualityResponse
}

object AirQualityService {

    private const val BASE_URL = "https://air-quality-api.open-meteo.com/"

    private val client = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .build()

    /** One Retrofit instance for the whole app; the converter is Gson. */
    val api: AirQualityApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AirQualityApi::class.java)
    }
}
