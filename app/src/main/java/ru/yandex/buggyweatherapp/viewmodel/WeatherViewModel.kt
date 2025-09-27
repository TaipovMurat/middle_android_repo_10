package ru.yandex.buggyweatherapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.repository.LocationRepository
import ru.yandex.buggyweatherapp.repository.WeatherRepository
import javax.inject.Inject


private const val TIMER_DELAY = 60000L
private const val UNKNOWN_ERROR = "Unknown error"
private const val UNREACHABLE_LOCATION = "Unable to get current location"
private const val EMPTY_CITY = "City name cannot be empty"
@HiltViewModel
class WeatherViewModel @Inject constructor(
    val locationRepository: LocationRepository,
    val weatherRepository: WeatherRepository
) : ViewModel() {

    private val _weatherData = MutableStateFlow<WeatherData?>(null)
    val weatherData: StateFlow<WeatherData?> = _weatherData.asStateFlow()
    private val _currentLocation = MutableStateFlow<Location?>(null)
    private val _isLoading = MutableStateFlow<Boolean>(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    private val _cityName = MutableStateFlow<String?>(null)
    val cityName: StateFlow<String?> = _cityName.asStateFlow()

    private var refreshJob: Job? = null


    fun initialize() {
        fetchCurrentLocationWeather()
        startAutoRefresh()
    }

    fun fetchCurrentLocationWeather() {
        _isLoading.value = true
        _error.value = null
        locationRepository.getCurrentLocation { location ->
            if (location != null) {
                _currentLocation.value = location
                val cityNameFromLocation = locationRepository.getCityNameFromLocation(location)
                _cityName.value = cityNameFromLocation
                getWeatherForLocation(location)
            } else {
                _isLoading.value = false
                _error.value = UNREACHABLE_LOCATION
            }
        }
    }

    fun getWeatherForLocation(location: Location) {
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val data = weatherRepository.getWeatherData(location)
                _isLoading.value = false
                _weatherData.value = data
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.message ?: UNKNOWN_ERROR
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun searchWeatherByCity(city: String) {
        if (city.isBlank()) {
            _error.value = EMPTY_CITY
            return
        }

        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val data = weatherRepository.getWeatherByCity(city)
                _isLoading.value = false
                _weatherData.value = data
                _cityName.value = data.cityName
                _currentLocation.value = Location(0.0, 0.0, data.cityName)
            } catch (e: CancellationException){
                throw e
            } catch (e: Exception){
                _error.value = e.message ?: UNKNOWN_ERROR
            }
        }
    }

    private fun startAutoRefresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            while (true) {
                delay(TIMER_DELAY)
                _currentLocation.value?.let { getWeatherForLocation(it) }
            }
        }
    }

    fun toggleFavorite() {
        _weatherData.value?.let {
            val updated = it.copy(isFavorite = !it.isFavorite)
            _weatherData.value = updated
        }
    }

}