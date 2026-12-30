package com.welikewatermelon.maebsi.data

import com.welikewatermelon.maebsi.data.network.ApiProblem
import com.welikewatermelon.maebsi.data.network.MaebsiApi
import com.welikewatermelon.maebsi.model.DayRecord
import com.welikewatermelon.maebsi.model.OutfitCategory
import com.welikewatermelon.maebsi.model.Recommendation
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDate
import java.time.YearMonth

/** 추천을 가져오는 곳. 테스트에서 가짜로 바꿔 끼운다. 가져오지 못하면 [IOException]을 던진다. */
interface RecommendationRepository {
    /** 그날의 추천이 없으면 null */
    suspend fun getRecommendation(
        date: LocalDate,
        category: OutfitCategory,
    ): Recommendation?

    /** 추천이 있는 날만 날짜 순서대로 준다. */
    suspend fun getRecords(
        month: YearMonth,
        category: OutfitCategory,
    ): List<DayRecord>
}

class NetworkRecommendationRepository(
    private val api: MaebsiApi,
) : RecommendationRepository {
    override suspend fun getRecommendation(
        date: LocalDate,
        category: OutfitCategory,
    ): Recommendation? =
        wrapErrors {
            try {
                api.getRecommendation(date, category)
            } catch (exception: HttpException) {
                if (exception.problemCode() == ApiProblem.RECOMMENDATION_NOT_READY) null else throw exception
            }
        }

    override suspend fun getRecords(
        month: YearMonth,
        category: OutfitCategory,
    ): List<DayRecord> = wrapErrors { api.getMonthRecords(month, category).days }

    /** 화면은 까닭을 나눠 보여주지 않는다. 통신 도구의 오류를 하나로 모아 밖으로 새지 않게 한다. */
    private suspend fun <T> wrapErrors(request: suspend () -> T): T =
        try {
            request()
        } catch (exception: HttpException) {
            throw IOException(exception)
        } catch (exception: SerializationException) {
            throw IOException(exception)
        }
}

private fun HttpException.problemCode(): String? =
    try {
        response()?.errorBody()?.string()?.let { MaebsiApi.json.decodeFromString<ApiProblem>(it).code }
    } catch (_: SerializationException) {
        // 서버 앞의 프록시가 HTML로 답할 수도 있다.
        null
    }
