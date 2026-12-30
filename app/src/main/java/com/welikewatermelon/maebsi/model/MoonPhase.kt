package com.welikewatermelon.maebsi.model

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor

/**
 * 날짜로 계산한 달 모양. 하루 안팎의 오차가 있을 수 있다.
 *
 * @property progress 0은 그믐, 0.5는 보름, 1은 다시 그믐
 */
data class MoonPhase(
    val progress: Double,
) {
    val isFull: Boolean
        get() = abs(progress - 0.5) < 0.017

    /** 보름까지는 오른쪽이, 보름이 지나면 왼쪽이 밝다. */
    val isWaning: Boolean
        get() = progress > 0.5

    /** 밝은 쪽 경계가 가운데에서 얼마나 떨어져 있는지. 1이면 그믐, 0이면 반달, -1이면 보름. */
    val terminator: Double
        get() = cos(2 * PI * progress)

    companion object {
        private val KNOWN_NEW_MOON = Instant.parse("2000-01-06T18:14:00Z")
        private const val CYCLE_DAYS = 29.530588

        fun on(date: LocalDate): MoonPhase {
            val noon = date.atTime(LocalTime.NOON).atZone(SEOUL).toInstant()
            val days = Duration.between(KNOWN_NEW_MOON, noon).toMinutes() / Duration.ofDays(1).toMinutes().toDouble()
            val cycles = days / CYCLE_DAYS
            return MoonPhase(progress = cycles - floor(cycles))
        }
    }
}

/** 서버가 날짜를 정하는 기준. 폰의 시간대가 달라도 서버와 같은 날을 가리키게 한다. */
val SEOUL: ZoneId = ZoneId.of("Asia/Seoul")
