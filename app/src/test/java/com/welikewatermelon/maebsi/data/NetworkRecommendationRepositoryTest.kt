package com.welikewatermelon.maebsi.data

import com.welikewatermelon.maebsi.data.network.MaebsiApi
import com.welikewatermelon.maebsi.model.DayPeriod
import com.welikewatermelon.maebsi.model.DayRecord
import com.welikewatermelon.maebsi.model.OutfitCategory
import com.welikewatermelon.maebsi.model.OutfitImage
import com.welikewatermelon.maebsi.model.OutfitItem
import com.welikewatermelon.maebsi.model.PeriodWeather
import com.welikewatermelon.maebsi.model.Precipitation
import com.welikewatermelon.maebsi.model.Sky
import com.welikewatermelon.maebsi.testing.TODAY
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.time.YearMonth

class NetworkRecommendationRepositoryTest {
    private val server = MockWebServer()
    private val repository by lazy {
        NetworkRecommendationRepository(MaebsiApi.create(server.url("/").toString()))
    }

    @Before
    fun startServer() = server.start()

    @After
    fun stopServer() = server.close()

    private fun respond(
        body: String,
        code: Int = 200,
    ) = server.enqueue(MockResponse(code = code, body = body))

    private fun getToday() = runBlocking { repository.getRecommendation(TODAY, OutfitCategory.MINIMAL) }

    @Test
    fun `하루 추천을 읽는다`() {
        respond(
            """
            { "date": "2027-01-15", "category": "MINIMAL", "version": 1,
              "weather": { "region": "서울", "source": "기상청", "periods": [
                { "period": "MORNING", "temperature": -6, "sky": "CLEAR", "precipitation": "NONE" }] },
              "outfit": { "summary": "추워요", "items": [
                { "slot": "OUTER", "name": "차콜 울 코트", "color": "#3A3D42" }] },
              "image": { "url": "http://test.local/a.webp", "alt": "차콜 울 코트 차림", "aiGenerated": true } }
            """,
        )
        val recommendation = checkNotNull(getToday())
        assertEquals("/v1/recommendations/2027-01-15?category=MINIMAL", server.takeRequest().target)
        assertEquals(TODAY, recommendation.date)
        assertEquals(
            listOf(PeriodWeather(DayPeriod.MORNING, temperature = -6, Precipitation.NONE)),
            recommendation.weather.periods,
        )
        assertEquals(listOf(OutfitItem("차콜 울 코트", "#3A3D42")), recommendation.outfit.items)
        assertEquals(OutfitImage("http://test.local/a.webp"), recommendation.image)
    }

    @Test
    fun `한 달 기록을 읽는다`() {
        respond(
            """
            { "month": "2027-01", "category": "CASUAL", "days": [
              { "date": "2027-01-15", "temperature": 2, "sky": "OVERCAST", "precipitation": "SNOW",
                "thumbnailUrl": null, "colors": ["#28324A"] }] }
            """,
        )
        val records = runBlocking { repository.getRecords(YearMonth.of(2027, 1), OutfitCategory.CASUAL) }
        assertEquals("/v1/recommendations?month=2027-01&category=CASUAL", server.takeRequest().target)
        assertEquals(
            listOf(DayRecord(TODAY, 2, Sky.OVERCAST, Precipitation.SNOW, thumbnailUrl = null, listOf("#28324A"))),
            records,
        )
    }

    @Test
    fun `아직 추천이 없으면 null이다`() {
        respond("""{ "code": "RECOMMENDATION_NOT_READY", "message": "..." }""", code = 404)
        assertNull(getToday())
    }

    @Test
    fun `다른 오류와 읽을 수 없는 답은 모두 IOException이다`() {
        respond("""{ "code": "INTERNAL_ERROR" }""", code = 500)
        respond("<html>Bad Gateway</html>", code = 502)
        respond("""{ "date": "어제" }""")
        repeat(3) { assertThrows(IOException::class.java) { getToday() } }
    }
}
