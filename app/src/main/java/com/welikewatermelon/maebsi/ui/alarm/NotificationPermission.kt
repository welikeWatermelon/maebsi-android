package com.welikewatermelon.maebsi.ui.alarm

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat

/** 앱을 열 때가 아니라 알림을 처음 켤 때 권한을 물어본다. 이미 답했으면 묻지 않고 그 답을 준다. */
@Composable
fun rememberNotificationPermissionRequest(onResult: (isAllowed: Boolean) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            onResult(context.canNotify())
        }
    return {
        // Android 13부터 권한을 물어본다. 그 전에는 폰 설정에서 끄지 않았으면 보낼 수 있다.
        if (context.canNotify() || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            onResult(context.canNotify())
        } else {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

fun Context.openNotificationSettings() {
    val intent =
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    startActivity(intent)
}

private fun Context.canNotify(): Boolean = NotificationManagerCompat.from(this).areNotificationsEnabled()
