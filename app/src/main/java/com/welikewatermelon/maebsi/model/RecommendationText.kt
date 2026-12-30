package com.welikewatermelon.maebsi.model

import com.welikewatermelon.maebsi.model.Precipitation.NONE
import com.welikewatermelon.maebsi.model.Precipitation.RAIN
import com.welikewatermelon.maebsi.model.Precipitation.SNOW

private const val NO_BREAK_SPACE = '\u00A0'

/** 예: 차콜 울 코트, 블랙 슬랙스. 옷 이름 중간에서 줄이 바뀌지 않게 붙는 빈칸을 쓴다. */
val Recommendation.itemNames: String
    get() = outfit.items.joinToString { it.name.replace(' ', NO_BREAK_SPACE) }

/** 예: 아침 −6°, 낮 2°, 저녁 −2°, 저녁에 눈 */
val Recommendation.weatherLine: String
    get() {
        val temperatures = weather.periods.map { "${it.period.label} ${it.temperature.toTemperatureText()}" }
        return (temperatures + listOfNotNull(weather.precipitationText)).joinToString()
    }

/** 예: 날씨 기상청, 옷 사진 AI 생성 */
val Recommendation.sourceLine: String
    get() = "날씨 ${weather.source}" + if (image == null) "" else ", 옷 사진 AI 생성"

/** 화면에서는 붙임표(-) 대신 진짜 빼기 기호를 쓴다. 예: −6° */
fun Int.toTemperatureText(): String = "$this°".replace('-', '−')

private val Weather.precipitationText: String?
    get() {
        val wetPeriods = periods.filter { it.precipitation != NONE }
        if (wetPeriods.isEmpty()) return null
        val isAllDay = wetPeriods.size == periods.size
        val time = if (isAllDay) "하루 종일" else wetPeriods.joinToString(postfix = "에") { it.period.label }
        val kind =
            when (wetPeriods.map { it.precipitation }.toSet()) {
                setOf(RAIN) -> "비"
                setOf(SNOW) -> "눈"
                else -> "비나 눈"
            }
        return "$time $kind"
    }
