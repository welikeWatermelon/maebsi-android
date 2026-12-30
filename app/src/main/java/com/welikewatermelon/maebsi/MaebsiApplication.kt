package com.welikewatermelon.maebsi

import android.app.Application

class MaebsiApplication : Application() {
    val container: AppContainer by lazy { DefaultAppContainer(this) }
}
