package ru.alexender.waterwatch

import com.google.gson.annotations.SerializedName
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class WeatherResponse(val current: WeatherCurrent?)
data class WeatherCurrent(
    @SerializedName("temperature_2m") val temperature: Double?,
    @SerializedName("wind_speed_10m") val wind: Double?,
    @SerializedName("weather_code") val code: Int?
)
data class RiverResponse(val daily: RiverDaily?)
data class RiverDaily(
    @SerializedName("river_discharge") val discharge: List<Double?>?
)

interface WeatherApi {
    @GET("v1/forecast")
    fun current(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") fields: String = "temperature_2m,wind_speed_10m,weather_code",
        @Query("timezone") timezone: String = "auto"
    ): Call<WeatherResponse>
}

interface RiverApi {
    @GET("v1/flood")
    fun daily(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily") fields: String = "river_discharge",
        @Query("forecast_days") days: Int = 1
    ): Call<RiverResponse>
}

object Api {
    private fun retrofit(url: String): Retrofit = Retrofit.Builder()
        .baseUrl(url)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val weather: WeatherApi = retrofit("https://api.open-meteo.com/").create(WeatherApi::class.java)
    val river: RiverApi = retrofit("https://flood-api.open-meteo.com/").create(RiverApi::class.java)
}
