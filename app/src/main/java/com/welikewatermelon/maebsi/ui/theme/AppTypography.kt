package com.welikewatermelon.maebsi.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.welikewatermelon.maebsi.R

private val Pretendard =
    FontFamily(
        Font(R.font.pretendard_medium, FontWeight.Medium),
        Font(R.font.pretendard_semibold, FontWeight.SemiBold),
        Font(R.font.pretendard_bold, FontWeight.Bold),
    )

object AppTypography {
    val Date = style(size = 32, lineHeight = 40, FontWeight.Bold, tracking = -0.045)
    val CalendarTitle = style(size = 28, lineHeight = 36, FontWeight.Bold, tracking = -0.04)
    val MessageTitle = style(size = 28, lineHeight = 37, FontWeight.Bold, tracking = -0.045)
    val ColorItem = style(size = 28, lineHeight = 34, FontWeight.Bold, tracking = -0.04)
    val WheelNumber = style(size = 28, lineHeight = 34, FontWeight.Bold)
    val SheetTitle = style(size = 26, lineHeight = 34, FontWeight.Bold, tracking = -0.04)
    val Section = style(size = 20, lineHeight = 26, FontWeight.Bold, tracking = -0.03)
    val Button = style(size = 17, lineHeight = 22, FontWeight.Bold)
    val ItemNames = style(size = 17, lineHeight = 25, FontWeight.SemiBold, tracking = -0.025)
    val MessageDetail = style(size = 17, lineHeight = 25)
    val Link = style(size = 16, lineHeight = 22, FontWeight.SemiBold)
    val Body = style(size = 15, lineHeight = 22)
    val DayNumber = style(size = 12, lineHeight = 20)
    val TodayNumber = style(size = 12, lineHeight = 20, FontWeight.Bold)
    val Caption = style(size = 11, lineHeight = 14)

    /** @param tracking 글자 크기에 대한 자간 비율. -0.045는 -4.5% */
    private fun style(
        size: Int,
        lineHeight: Int,
        weight: FontWeight = FontWeight.Medium,
        tracking: Double = -0.015,
    ) = TextStyle(
        fontFamily = Pretendard,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = tracking.em,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
        // 한국어는 낱말 중간에서 줄이 바뀌지 않게 한다. 폰의 언어가 달라도 한국어 규칙을 쓴다.
        localeList = LocaleList("ko-KR"),
        lineBreak = LineBreak.Paragraph.copy(wordBreak = LineBreak.WordBreak.Phrase),
    )
}
