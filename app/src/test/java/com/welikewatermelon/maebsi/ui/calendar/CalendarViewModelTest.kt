package com.welikewatermelon.maebsi.ui.calendar

import com.welikewatermelon.maebsi.model.DayRecord
import com.welikewatermelon.maebsi.model.OutfitCategory
import com.welikewatermelon.maebsi.testing.FakeRecommendationRepository
import com.welikewatermelon.maebsi.testing.MainDispatcherRule
import com.welikewatermelon.maebsi.testing.TODAY
import com.welikewatermelon.maebsi.testing.sampleRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import java.time.YearMonth

class CalendarViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val january = YearMonth.of(2027, 1)
    private val december = YearMonth.of(2026, 12)

    private fun viewModel(getMonth: (YearMonth) -> List<DayRecord>) =
        CalendarViewModel(
            FakeRecommendationRepository(getMonth = { month, _ -> getMonth(month) }),
            OutfitCategory.MINIMAL,
            TODAY,
        )

    @Test
    fun `이번 달부터 지난달로 이어서 받는다`() {
        val viewModel = viewModel { listOf(sampleRecord(it.atDay(1))) }
        repeat(2) { viewModel.loadNextMonth() }
        assertEquals(
            listOf(january, december),
            viewModel.uiState.value.sections
                .map { it.month },
        )
    }

    @Test
    fun `기록이 없는 지난달이 나오면 멈춘다`() {
        val requested = mutableListOf<YearMonth>()
        val viewModel =
            viewModel {
                requested += it
                if (it == january) listOf(sampleRecord(TODAY)) else emptyList()
            }
        repeat(4) { viewModel.loadNextMonth() }
        assertEquals(listOf(january, december), requested)
        assertEquals(1, viewModel.uiState.value.sections.size)
        assertTrue(viewModel.uiState.value.isFinished)
    }

    @Test
    fun `이번 달에 기록이 없어도 지난달을 받는다`() {
        val viewModel = viewModel { if (it == january) emptyList() else listOf(sampleRecord(it.atDay(1))) }
        repeat(2) { viewModel.loadNextMonth() }
        assertEquals(2, viewModel.uiState.value.sections.size)
    }

    @Test
    fun `실패하면 알려주고 다시 받을 수 있다`() {
        var isOnline = false
        val viewModel = viewModel { if (isOnline) listOf(sampleRecord(it.atDay(1))) else throw IOException() }
        viewModel.loadNextMonth()
        assertTrue(viewModel.uiState.value.hasFailed)

        isOnline = true
        viewModel.loadNextMonth()
        assertFalse(viewModel.uiState.value.hasFailed)
        assertEquals(1, viewModel.uiState.value.sections.size)
    }
}
