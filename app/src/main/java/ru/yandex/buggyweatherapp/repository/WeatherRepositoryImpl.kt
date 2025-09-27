package ru.yandex.buggyweatherapp.repository

import android.util.Log
import ru.yandex.buggyweatherapp.api.WeatherApiService
import ru.yandex.buggyweatherapp.di.ApiKey
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.model.WeatherData
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

private const val WEATHER_TAG = "WeatherRepository"
private const val WEATHER_ERROR = "Error fetching  data"
private const val CITY_WEATHER_ERROR = "Error fetching weather data"
class WeatherRepositoryImpl @Inject constructor(
    @ApiKey private val apiKey: String,
    private val weatherApi: WeatherApiService
) : WeatherRepository {

    override suspend fun getWeatherData(location: Location): WeatherData {
        try {
            val response = weatherApi.getCurrentWeather(
                latitude = location.latitude,
                longitude = location.longitude,
                apiKey = apiKey
            )

            return response.toDomain()
        } catch (e: CancellationException) {
            throw e
        } catch (exception: Exception){
            Log.e(WEATHER_TAG, WEATHER_ERROR, exception)
            throw exception
        }
    }

    override suspend fun getWeatherByCity(cityName: String): WeatherData {
        try {
            val response = weatherApi.getWeatherByCity(
                cityName = cityName,
                apiKey = apiKey
            )
            return response.toDomain()
        } catch (e: CancellationException) {
            throw e
        } catch (exception: Exception) {
            Log.e(WEATHER_TAG, CITY_WEATHER_ERROR, exception)
            throw exception
        }
    }
}