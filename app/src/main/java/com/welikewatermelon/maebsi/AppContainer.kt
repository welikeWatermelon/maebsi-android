package com.welikewatermelon.maebsi

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.welikewatermelon.maebsi.data.NetworkRecommendationRepository
import com.welikewatermelon.maebsi.data.RecommendationRepository
import com.welikewatermelon.maebsi.data.SettingsRepository
import com.welikewatermelon.maebsi.data.network.MaebsiApi

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

/** 앱에서 하나만 두고 나눠 쓰는 것들 */
interface AppContainer {
    val recommendationRepository: RecommendationRepository
    val settingsRepository: SettingsRepository
}

class DefaultAppContainer(
    context: Context,
) : AppContainer {
    override val recommendationRepository by lazy {
        NetworkRecommendationRepository(MaebsiApi.create(BuildConfig.API_BASE_URL))
    }
    override val settingsRepository = SettingsRepository(context.settingsDataStore)
}
