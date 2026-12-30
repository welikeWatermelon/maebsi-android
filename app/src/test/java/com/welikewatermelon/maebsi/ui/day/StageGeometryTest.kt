package com.welikewatermelon.maebsi.ui.day

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class StageGeometryTest {
    @Test
    fun `시안 두 크기의 수치와 맞는다`() {
        val regular = StageSize.of(width = 390.dp, height = 480.dp)
        assertEquals(348f, regular.photo.width.value, 0.5f)
        assertEquals(464f, regular.photo.height.value, 0.5f)
        assertEquals(250f, regular.spacing.value, 1f)

        val small = StageSize.of(width = 375.dp, height = 384.dp)
        assertEquals(276f, small.photo.width.value, 0.5f)
        assertEquals(222f, small.spacing.value, 1f)
    }

    @Test
    fun `옆 옷은 작고 흐리고 이틀 떨어지면 보이지 않는다`() {
        assertEquals(1f, StagePose(0f).scale, 0f)
        assertEquals(0.7f, StagePose(-1f).scale, 0.001f)
        assertEquals(0.42f, StagePose(1f).alpha, 0.001f)
        assertEquals(0f, StagePose(2f).alpha, 0f)
        assertEquals(0f, StagePose(1f).listAlpha, 0f)
    }
}
