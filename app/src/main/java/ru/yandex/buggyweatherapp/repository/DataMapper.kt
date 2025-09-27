package ru.yandex.buggyweatherapp.repository

import com.google.gson.Gson
import ru.yandex.buggyweatherapp.api.models.WeatherResponse
import ru.yandex.buggyweatherapp.model.WeatherData

fun WeatherResponse.toDomain() = WeatherData(
    cityName = cityName.orEmpty(),
    country = sys?.country.orEmpty(),
    temperature = main?.temperature ?: 0.0,
    feelsLike = main?.feelsLike ?: 0.0,
    minTemp = main?.minimalTemperature ?: 0.0,
    maxTemp = main?.maximalTemperature ?: 0.0,
    humidity = main?.humidity ?: 0,
    pressure = main?.pressure ?: 0,
    windSpeed = wind?.windSpeed ?: 0.0,
    windDirection = wind?.windAzimuth ?: 0,
    description = weather[0]?.description.orEmpty(),
    icon = weather[0]?.icon.orEmpty(),
    rain = rain?.thisHour ?: 0.0,
    snow = snow?.thisHour ?: 0.0,
    cloudiness = clouds?.cloudiness ?: 0,
    sunriseTime = sys?.sunrise ?: 0L,
    sunsetTime = sys?.sunset ?: 0L,
    timezone = timezone ?: 0,
    timestamp = timeStamp ?: 0L,
    rawApiData = Gson().toJson(this)
)