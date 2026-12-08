package com.lmalecic.iis.backend.weather

data class WeatherObservation(
    val cityName: String,
    val temperature: Double?,
    val humidity: Int?,
    val airPressure: Double?,
    val windDirection: String?,
    val windSpeed: Double?,
    val weather: String?,
)
