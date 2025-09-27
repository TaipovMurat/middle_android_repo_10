package ru.yandex.buggyweatherapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ru.yandex.buggyweatherapp.R
import ru.yandex.buggyweatherapp.model.WeatherData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WeatherCard(
    weather: WeatherData,
    cityName: String,
    onFavoriteClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            WeatherHeader(
                cityName = cityName.ifEmpty { weather.cityName },
                isFavorite = weather.isFavorite,
                onFavoriteClick = onFavoriteClick,
                onRefreshClick = onRefreshClick
            )

            WeatherIconAndTemp(weather)


            Text(
                text = weather.description.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
            WeatherDetails(weather)

        }
    }
}

@Composable
private fun WeatherHeader(
    cityName: String,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = cityName,
            style = MaterialTheme.typography.headlineMedium
        )
        Row {
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = stringResource(R.string.favorite)
                )
            }
            IconButton(onClick = onRefreshClick) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.refresh)
                )
            }
        }
    }
}

@Composable
private fun WeatherIconAndTemp(weather: WeatherData) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        val iconUrl = "https://openweathermap.org/img/wn/${weather.icon}@2x.png"
        ImageLoaderComposable(iconUrl, size = 50.dp)

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = weather.temperature.toString() + "°C",
            style = MaterialTheme.typography.headlineLarge
        )
    }
}

@Composable
private fun WeatherDetails(weather: WeatherData) {
    LazyColumn {
        item {
            WeatherDataRow("Feels like", weather.feelsLike.toString() + "°C")
        }
        item {
            WeatherDataRow("Min/Max", "${weather.minTemp}°C / ${weather.maxTemp}°C")
        }
        item {
            WeatherDataRow("Humidity", weather.humidity.toString() + "%")
        }
        item {
            WeatherDataRow("Pressure", weather.pressure.toString() + " hPa")
        }
        item {
            WeatherDataRow("Wind", weather.windSpeed.toString() + " m/s")
        }
        item {
            WeatherDataRow(
                "Sunrise",
                formatTimestamp(weather.sunriseTime)
            )
        }
        item {
            WeatherDataRow("Sunset", formatTimestamp(weather.sunsetTime))
        }
    }
}

@Composable
fun ImageLoaderComposable(url: String, size: Dp) {
    AsyncImage(
        model = url,
        contentDescription = null,
        modifier = Modifier.size(size)
    )
}

@Composable
private fun WeatherDataRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val date = Date(timestamp * 1000)
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(date)
}