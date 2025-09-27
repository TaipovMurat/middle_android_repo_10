package ru.yandex.buggyweatherapp.api.models

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("coord") val coordination: CoordinationResponse?,
    @SerializedName("weather") val weather: List<WeatherAPIResponse?>,
    @SerializedName("main") val main: MainResponse?,
    @SerializedName("wind") val wind: WindResponse?,
    @SerializedName("clouds") val clouds: CloudsResponse?,
    @SerializedName("rain") val rain: PrecipitationResponse?,
    @SerializedName("snow") val snow: PrecipitationResponse?,
    @SerializedName("dt") val timeStamp: Long?,
    @SerializedName("sys") val sys: SysResponse?,
    @SerializedName("timezone") val timezone: Int?,
    @SerializedName("name") val cityName: String?,
)

data class CoordinationResponse(
    @SerializedName("lon") val longitude: Double?,
    @SerializedName("lat") val latitude: Double?
)

data class WeatherAPIResponse(
    @SerializedName("description") val description: String?,
    @SerializedName("icon") val icon: String?
)

data class MainResponse(
    @SerializedName("temp") val temperature: Double?,
    @SerializedName("feels_like") val feelsLike: Double?,
    @SerializedName("pressure") val pressure: Int?,
    @SerializedName("humidity") val humidity: Int?,
    @SerializedName("temp_min") val minimalTemperature: Double?,
    @SerializedName("temp_max") val maximalTemperature: Double?,
)

data class WindResponse(
    @SerializedName("speed") val windSpeed: Double?,
    @SerializedName("deg") val windAzimuth: Int?
)

data class CloudsResponse(
    @SerializedName("all") val cloudiness: Int?
)

data class PrecipitationResponse(
    @SerializedName("1h") val thisHour: Double?
)

data class SysResponse(
    @SerializedName("country") val country: String?,
    @SerializedName("sunrise") val sunrise: Long?,
    @SerializedName("sunset") val sunset: Long?
)
