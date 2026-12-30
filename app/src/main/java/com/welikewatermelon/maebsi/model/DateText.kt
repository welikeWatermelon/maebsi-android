package com.welikewatermelon.maebsi.model

import java.time.LocalDate

val WEEKDAY_NAMES = listOf("일", "월", "화", "수", "목", "금", "토")

/** 0이 일요일 */
val LocalDate.weekdayIndex: Int
    get() = dayOfWeek.value % WEEKDAY_NAMES.size

/** 예: 12월 24일 목 */
val LocalDate.shortName: String
    get() = "${monthValue}월 ${dayOfMonth}일 ${WEEKDAY_NAMES[weekdayIndex]}"

/** 화면을 읽어 주는 기능에 쓰는 이름. 예: 12월 24일 목요일 */
val LocalDate.spokenName: String
    get() = "${shortName}요일"
