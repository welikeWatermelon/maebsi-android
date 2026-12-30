package com.welikewatermelon.maebsi.data.network

import com.welikewatermelon.maebsi.model.MonthRecords
import com.welikewatermelon.maebsi.model.OutfitCategory
import com.welikewatermelon.maebsi.model.Recommendation
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.time.LocalDate
import java.time.YearMonth

/** maebsi-server의 API. 규격은 서버 레포에 있다. */
interface MaebsiApi {
    @GET("v1/recommendations/{date}")
    suspend fun getRecommendation(
        @Path("date") date: LocalDate,
        @Query("category") category: OutfitCategory,
    ): Recommendation

    @GET("v1/recommendations")
    suspend fun getMonthRecords(
        @Query("month") month: YearMonth,
        @Query("category") category: OutfitCategory,
    ): MonthRecords

    companion object {
        // 서버가 새 항목을 더해도 옛 앱이 멈추지 않게 한다.
        val json = Json { ignoreUnknownKeys = true }

        fun create(baseUrl: String): MaebsiApi =
            Retrofit
                .Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create()
    }
}

/** 서버가 돌려준 오류. code는 서버의 error-codes.ts에 있다. */
@Serializable
data class ApiProblem(
    val code: String,
) {
    companion object {
        const val RECOMMENDATION_NOT_READY = "RECOMMENDATION_NOT_READY"
    }
}
