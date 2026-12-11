package com.lmalecic.iis.client.weather

import com.lmalecic.iis.contracts.weather.GetTemperaturesRequest
import com.lmalecic.iis.contracts.weather.WeatherServiceGrpc
import io.grpc.ManagedChannelBuilder
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible

data class WeatherRow(
    val cityName: String,
    val temperature: Double? = null,
    val humidity: Int?,
    val airPressure: Double?,
    val windDirection: String?,
    val windSpeed: Double?,
    val weather: String?,
)

interface WeatherDataClient {
    suspend fun fetchTemperatures(query: String = ""): List<WeatherRow>
}

class WeatherClient(
    host: String = "localhost",
    port: Int = 9090,
) : WeatherDataClient, AutoCloseable {

    private val channel = ManagedChannelBuilder.forAddress(host, port)
        .usePlaintext()
        .build()

    private val stub = WeatherServiceGrpc.newBlockingStub(channel)

    override suspend fun fetchTemperatures(query: String): List<WeatherRow> = runInterruptible(Dispatchers.IO) {
        val request = GetTemperaturesRequest.newBuilder()
            .setCityQuery(query)
            .build()

        val response = stub.withDeadlineAfter(20, TimeUnit.SECONDS)
            .getTemperatures(request)

        response.observationsList.map { observation ->
            WeatherRow(
                cityName = observation.cityName,
                temperature = if (observation.hasTemperature()) observation.temperature else null,
                humidity = if (observation.hasHumidity()) observation.humidity else null,
                airPressure = if (observation.hasAirPressure()) observation.airPressure else null,
                windDirection = if (observation.hasWindDirection()) observation.windDirection else null,
                windSpeed = if (observation.hasWindSpeed()) observation.windSpeed else null,
                weather = if (observation.hasWeather()) observation.weather else null,
            )
        }
    }

    override fun close() {
        channel.shutdown()
    }
}