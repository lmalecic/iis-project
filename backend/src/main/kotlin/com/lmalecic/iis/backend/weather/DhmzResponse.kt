package com.lmalecic.iis.backend.weather

import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement
import jakarta.xml.bind.annotation.XmlRootElement

@XmlRootElement(name = "Hrvatska")
@XmlAccessorType(XmlAccessType.FIELD)
class DhmzResponse {
    @XmlElement(name = "Grad")
    var cities: MutableList<DhmzCity> = mutableListOf()
}

@XmlAccessorType(XmlAccessType.FIELD)
class DhmzCity {
    @XmlElement(name = "GradIme")
    var name: String? = null

    @XmlElement(name = "Podatci")
    var data: DhmzData? = null
}

@XmlAccessorType(XmlAccessType.FIELD)
class DhmzData {
    @XmlElement(name = "Temp")
    var temperature: String? = null

    @XmlElement(name = "Vlaga")
    var humidity: String? = null

    @XmlElement(name = "Tlak")
    var airPressure: String? = null

    @XmlElement(name = "VjetarSmjer")
    var windDirection: String? = null

    @XmlElement(name = "VjetarBrzina")
    var windSpeed: String? = null

    @XmlElement(name = "Vrijeme")
    var weather: String? = null
}