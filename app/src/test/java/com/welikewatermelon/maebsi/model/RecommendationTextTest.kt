package com.welikewatermelon.maebsi.model

import com.welikewatermelon.maebsi.model.Precipitation.NONE
import com.welikewatermelon.maebsi.model.Precipitation.RAIN
import com.welikewatermelon.maebsi.model.Precipitation.SLEET
import com.welikewatermelon.maebsi.model.Precipitation.SNOW
import com.welikewatermelon.maebsi.testing.sampleRecommendation
import org.junit.Assert.assertEquals
import org.junit.Test

class RecommendationTextTest {
    @Test
    fun `기온과 눈비를 한 줄로 쓴다`() {
        assertEquals("아침 −6°, 낮 2°, 저녁 −2°, 저녁에 눈", sampleRecommendation().weatherLine)
    }

    @Test
    fun `눈비가 오는 때만 덧붙인다`() {
        val endings =
            mapOf(
                listOf(NONE, NONE, NONE) to "저녁 −2°",
                listOf(RAIN, RAIN, NONE) to "아침, 낮에 비",
                listOf(RAIN, RAIN, RAIN) to "하루 종일 비",
                listOf(NONE, RAIN, SNOW) to "낮, 저녁에 비나 눈",
                listOf(NONE, NONE, SLEET) to "저녁에 비나 눈",
            )
        endings.forEach { (precipitations, ending) ->
            val line = sampleRecommendation(precipitations = precipitations).weatherLine
            assertEquals(ending, line.takeLast(ending.length))
        }
    }

    @Test
    fun `옷 이름 중간에서는 줄이 바뀌지 않는다`() {
        assertEquals("네이비\u00A0울\u00A0코트", sampleRecommendation().itemNames.substringBefore(", "))
    }

    @Test
    fun `사진이 없으면 AI 생성이라고 쓰지 않는다`() {
        assertEquals("날씨 기상청", sampleRecommendation().sourceLine)
        assertEquals("날씨 기상청, 옷 사진 AI 생성", sampleRecommendation(imageUrl = "a.webp").sourceLine)
    }

    @Test
    fun `0도에는 빼기 기호가 없다`() {
        assertEquals("0°", 0.toTemperatureText())
    }
}
