package com.welikewatermelon.maebsi.ui.day

import com.welikewatermelon.maebsi.model.OutfitCategory
import com.welikewatermelon.maebsi.model.Recommendation
import com.welikewatermelon.maebsi.testing.FakeRecommendationRepository
import com.welikewatermelon.maebsi.testing.MainDispatcherRule
import com.welikewatermelon.maebsi.testing.SettingsRule
import com.welikewatermelon.maebsi.testing.TODAY
import com.welikewatermelon.maebsi.testing.clockAt
import com.welikewatermelon.maebsi.testing.sampleRecommendation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class DayViewModelTest {
    @get:Rule(order = 0)
    val mainDispatcher = MainDispatcherRule()

    @get:Rule(order = 1)
    val settings = SettingsRule()

    private val yesterday = TODAY.minusDays(1)
    private val loadedToday = DayState.Loaded(sampleRecommendation())

    private fun viewModel(
        clock: Clock = clockAt(TODAY),
        getDay: (LocalDate, OutfitCategory) -> Recommendation? = { date, _ -> sampleRecommendation(date) },
    ) = DayViewModel(FakeRecommendationRepository(getDay), settings.repository, clock)

    @Test
    fun `오늘을 먼저 받고 전날과 다른 스타일도 미리 받는다`() {
        val requested = mutableListOf<Pair<LocalDate, OutfitCategory>>()
        val viewModel =
            viewModel { date, category ->
                requested += date to category
                sampleRecommendation(date)
            }
        viewModel.refresh()
        assertEquals(
            listOf(
                TODAY to OutfitCategory.MINIMAL,
                yesterday to OutfitCategory.MINIMAL,
                TODAY to OutfitCategory.CASUAL,
            ),
            requested,
        )
        assertEquals(loadedToday, viewModel.uiState.value.selectedDay)
    }

    @Test
    fun `받아 둔 날은 다시 받지 않는다`() {
        val requested = mutableListOf<LocalDate>()
        val viewModel =
            viewModel { date, _ ->
                requested += date
                sampleRecommendation(date)
            }
        viewModel.refresh()
        requested.clear()
        viewModel.move(-1)
        assertEquals(listOf(yesterday.minusDays(1)), requested)
    }

    @Test
    fun `오늘보다 뒤로는 갈 수 없다`() {
        val viewModel = viewModel()
        viewModel.refresh()
        viewModel.move(1)
        assertEquals(TODAY, viewModel.uiState.value.selectedDate)
        assertEquals(
            TODAY,
            viewModel.uiState.value.stageDates
                .last(),
        )
    }

    @Test
    fun `기록이 없는 날로는 갈 수 없다`() {
        val viewModel = viewModel { date, _ -> sampleRecommendation(date).takeIf { date == TODAY } }
        viewModel.refresh()
        viewModel.move(-1)
        assertEquals(TODAY, viewModel.uiState.value.selectedDate)
    }

    @Test
    fun `고른 스타일은 앱을 다시 켜도 남는다`() {
        viewModel().run {
            refresh()
            selectCategory(OutfitCategory.CASUAL)
        }
        val reopened = viewModel()
        reopened.refresh()
        assertEquals(OutfitCategory.CASUAL, reopened.uiState.value.category)
        assertEquals(
            OutfitCategory.CASUAL,
            runBlocking {
                settings.repository.settings
                    .first()
                    .category
            },
        )
    }

    @Test
    fun `실패한 뒤 다시 시도하면 보여준다`() {
        var isOnline = false
        val viewModel = viewModel { date, _ -> if (isOnline) sampleRecommendation(date) else throw IOException() }
        viewModel.refresh()
        assertEquals(DayState.Failed, viewModel.uiState.value.selectedDay)

        isOnline = true
        viewModel.retry()
        assertEquals(loadedToday, viewModel.uiState.value.selectedDay)
    }

    @Test
    fun `새벽에 준비 중이던 오늘은 앱으로 돌아오면 다시 받는다`() {
        var isReady = false
        val viewModel = viewModel { date, _ -> sampleRecommendation(date).takeIf { isReady } }
        viewModel.refresh()
        assertEquals(DayState.Missing, viewModel.uiState.value.selectedDay)

        isReady = true
        viewModel.refresh()
        assertEquals(loadedToday, viewModel.uiState.value.selectedDay)
    }

    @Test
    fun `돌아왔을 때 인터넷이 끊겨 있어도 보던 옷은 남긴다`() {
        var isOnline = true
        val viewModel = viewModel { date, _ -> if (isOnline) sampleRecommendation(date) else throw IOException() }
        viewModel.refresh()
        isOnline = false
        viewModel.refresh()
        assertEquals(loadedToday, viewModel.uiState.value.selectedDay)
    }

    @Test
    fun `밤사이 날이 바뀌면 새 오늘로 옮긴다`() {
        val clock = MovableClock(clockAt(TODAY).instant())
        val viewModel = viewModel(clock)
        viewModel.refresh()
        clock.now = clockAt(TODAY.plusDays(1)).instant()
        viewModel.refresh()
        assertTrue(viewModel.uiState.value.isToday)
        assertEquals(TODAY.plusDays(1), viewModel.uiState.value.selectedDate)
    }
}

private class MovableClock(
    var now: Instant,
) : Clock() {
    override fun instant() = now

    override fun getZone(): ZoneId = clockAt(TODAY).zone

    override fun withZone(zone: ZoneId): Clock = this
}
