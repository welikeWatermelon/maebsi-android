package com.welikewatermelon.maebsi.testing

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.welikewatermelon.maebsi.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import org.junit.rules.TemporaryFolder
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** 테스트마다 빈 설정에서 시작한다. */
class SettingsRule : TestWatcher() {
    private val scope = CoroutineScope(Dispatchers.Unconfined + Job())
    private val folder = TemporaryFolder()

    val repository by lazy {
        SettingsRepository(
            PreferenceDataStoreFactory.create(scope = scope) { folder.root.resolve("settings.preferences_pb") },
        )
    }

    override fun starting(description: Description) = folder.create()

    override fun finished(description: Description) {
        scope.cancel()
        folder.delete()
    }
}
