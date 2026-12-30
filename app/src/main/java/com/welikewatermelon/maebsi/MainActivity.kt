package com.welikewatermelon.maebsi

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.welikewatermelon.maebsi.ui.MaebsiApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // 앱이 밝은 모양으로 고정이라 폰이 어두운 모드여도 위아래 막대의 글자는 검은색이다.
        val lightBars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = lightBars, navigationBarStyle = lightBars)
        super.onCreate(savedInstanceState)
        val container = (application as MaebsiApplication).container
        setContent { MaebsiApp(container) }
    }
}
