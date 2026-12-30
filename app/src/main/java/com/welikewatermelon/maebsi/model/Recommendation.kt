package com.welikewatermelon.maebsi.model

import kotlinx.serialization.Serializable
import java.time.LocalDate

/** 하루의 날씨와 추천 옷차림. 서버의 GET /v1/recommendations/{date} 응답과 같은 모양이다. */
@Serializable
data class Recommendation(
    @Serializable(LocalDateSerializer::class) val date: LocalDate,
    val weather: Weather,
    val outfit: Outfit,
    /** 맞는 사진이 없는 날은 null. 옷 색과 이름으로 보여준다. */
    val image: OutfitImage?,
)

@Serializable
data class Weather(
    val periods: List<PeriodWeather>,
    val source: String,
)

@Serializable
data class PeriodWeather(
    val period: DayPeriod,
    val temperature: Int,
    val precipitation: Precipitation,
)

@Serializable
enum class DayPeriod(
    val label: String,
) {
    MORNING("아침"),
    DAY("낮"),
    EVENING("저녁"),
}

@Serializable
enum class Precipitation { NONE, RAIN, SLEET, SNOW }

@Serializable
enum class Sky { CLEAR, CLOUDY, OVERCAST }

@Serializable
data class Outfit(
    val items: List<OutfitItem>,
)

@Serializable
data class OutfitItem(
    val name: String,
    /** 대표 색. 예: #28324A */
    val color: String,
)

@Serializable
data class OutfitImage(
    val url: String,
)
