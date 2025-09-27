package ru.yandex.buggyweatherapp.api

import retrofit2.http.GET
import retrofit2.http.Query
import ru.yandex.buggyweatherapp.api.models.WeatherResponse

private const val MEASUREMENT_UNITS = "metric"
private const val WEATHER = "weather"
private const val LATITUDE_PARAM = "lat"
private const val LONGITUDE_PARAM = "lon"
private const val APPID_PARAM = "appid"
private const val UNITS_PARAM = "units"
private const val Q_PARAM = "q"

interface WeatherApiService {

    @GET(WEATHER)
    suspend fun getCurrentWeather(
        @Query(LATITUDE_PARAM) latitude: Double,
        @Query(LONGITUDE_PARAM) longitude: Double,
        @Query(APPID_PARAM) apiKey: String,
        @Query(UNITS_PARAM) units: String = MEASUREMENT_UNITS
    ): WeatherResponse

    @GET(WEATHER)
    suspend fun getWeatherByCity(
        @Query(Q_PARAM) cityName: String,
        @Query(APPID_PARAM) apiKey: String,
        @Query(UNITS_PARAM) units: String = MEASUREMENT_UNITS
    ): WeatherResponse

}