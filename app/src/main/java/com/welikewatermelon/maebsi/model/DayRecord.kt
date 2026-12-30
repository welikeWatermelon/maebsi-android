package com.welikewatermelon.maebsi.model

import kotlinx.serialization.Serializable
import java.time.LocalDate

/** 캘린더의 하루. 서버의 GET /v1/recommendations?month= 응답과 같은 모양이다. */
@Serializable
data class DayRecord(
    @Serializable(LocalDateSerializer::class) val date: LocalDate,
    /** 낮 기온 */
    val temperature: Int,
    val sky: Sky,
    val precipitation: Precipitation,
    val thumbnailUrl: String?,
    /** 옷 색. 사진이 없는 날 쓴다. */
    val colors: List<String>,
) {
    val weatherName: String
        get() =
            when (precipitation) {
                Precipitation.RAIN -> "비"
                Precipitation.SNOW, Precipitation.SLEET -> "눈"
                Precipitation.NONE -> if (sky == Sky.CLEAR) "맑음" else "흐림"
            }
}

@Serializable
data class MonthRecords(
    val days: List<DayRecord>,
)
