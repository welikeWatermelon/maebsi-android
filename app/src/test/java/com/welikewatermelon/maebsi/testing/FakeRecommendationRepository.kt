package com.welikewatermelon.maebsi.testing

import com.welikewatermelon.maebsi.data.RecommendationRepository
import com.welikewatermelon.maebsi.model.DayRecord
import com.welikewatermelon.maebsi.model.OutfitCategory
import com.welikewatermelon.maebsi.model.Recommendation
import java.time.LocalDate
import java.time.YearMonth

/** 서버 대신 정해 둔 답을 주는 가짜 */
class FakeRecommendationRepository(
    private val getDay: (LocalDate, OutfitCategory) -> Recommendation? = { date, _ -> sampleRecommendation(date) },
    private val getMonth: (YearMonth, OutfitCategory) -> List<DayRecord> = { _, _ -> emptyList() },
) : RecommendationRepository {
    override suspend fun getRecommendation(
        date: LocalDate,
        category: OutfitCategory,
    ) = getDay(date, category)

    override suspend fun getRecords(
        month: YearMonth,
        category: OutfitCategory,
    ) = getMonth(month, category)
}
