package com.welikewatermelon.maebsi.testing

import com.welikewatermelon.maebsi.model.DayPeriod
import com.welikewatermelon.maebsi.model.DayRecord
import com.welikewatermelon.maebsi.model.Outfit
import com.welikewatermelon.maebsi.model.OutfitImage
import com.welikewatermelon.maebsi.model.OutfitItem
import com.welikewatermelon.maebsi.model.PeriodWeather
import com.welikewatermelon.maebsi.model.Precipitation
import com.welikewatermelon.maebsi.model.Recommendation
import com.welikewatermelon.maebsi.model.SEOUL
import com.welikewatermelon.maebsi.model.Sky
import com.welikewatermelon.maebsi.model.Weather
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset

val TODAY: LocalDate = LocalDate.of(2027, 1, 15)

fun clockAt(date: LocalDate): Clock = Clock.fixed(date.atTime(9, 0).toInstant(ZoneOffset.ofHours(9)), SEOUL)

fun sampleRecommendation(
    date: LocalDate = TODAY,
    precipitations: List<Precipitation> = listOf(Precipitation.NONE, Precipitation.NONE, Precipitation.SNOW),
    imageUrl: String? = null,
) = Recommendation(
    date = date,
    weather =
        Weather(
            periods =
                DayPeriod.entries.zip(listOf(-6, 2, -2)).zip(precipitations) { (period, temperature), precipitation ->
                    PeriodWeather(period, temperature, precipitation)
                },
            source = "기상청",
        ),
    outfit =
        Outfit(
            listOf(
                OutfitItem("네이비 울 코트", "#28324A"),
                OutfitItem("아이보리 터틀넥 니트", "#EDE6D6"),
                OutfitItem("블랙 울 슬랙스", "#1E1F22"),
                OutfitItem("블랙 방수 부츠", "#17181A"),
            ),
        ),
    image = imageUrl?.let(::OutfitImage),
)

fun sampleRecord(date: LocalDate) =
    DayRecord(date, temperature = 0, Sky.CLEAR, Precipitation.NONE, thumbnailUrl = null, colors = emptyList())
