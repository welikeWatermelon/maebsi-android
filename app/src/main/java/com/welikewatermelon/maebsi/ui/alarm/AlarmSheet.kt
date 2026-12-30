package com.welikewatermelon.maebsi.ui.alarm

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.welikewatermelon.maebsi.R
import com.welikewatermelon.maebsi.model.Alarm
import com.welikewatermelon.maebsi.ui.component.PrimaryButton
import com.welikewatermelon.maebsi.ui.theme.AppColors
import com.welikewatermelon.maebsi.ui.theme.AppTypography
import com.welikewatermelon.maebsi.ui.theme.Dimens
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmSheet(
    state: AlarmUiState,
    viewModel: AlarmViewModel,
    onDismiss: () -> Unit,
) {
    val sheetState =
        rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))
    val scope = rememberCoroutineScope()
    val turnOn = rememberNotificationPermissionRequest(onResult = viewModel::turnOn)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        // 휠을 굴리다가 창이 닫히지 않게 한다.
        sheetGesturesEnabled = false,
        shape = RoundedCornerShape(topStart = Dimens.SheetCorner, topEnd = Dimens.SheetCorner),
        containerColor = AppColors.Background,
        scrimColor = AppColors.Scrim,
        dragHandle = null,
    ) {
        Column(
            Modifier
                // 가로로 돌리면 창이 화면보다 길어진다.
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.Margin, end = Dimens.Margin, top = 26.dp, bottom = 16.dp),
        ) {
            AlarmSwitch(state.settings.alarm.isOn, onChange = { if (it) turnOn() else viewModel.turnOff() })
            AlarmMessage(state)
            TimeWheels(state.settings.alarm, viewModel::setHour, viewModel::setMinute)
            PrimaryButton(
                stringResource(R.string.done),
                onClick = { scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() } },
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
            )
        }
    }
}

@Composable
private fun AlarmSwitch(
    isOn: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier =
            Modifier.fillMaxWidth().toggleable(
                value = isOn,
                // 줄 전체 대신 스위치만 눌린 표시를 한다.
                interactionSource = interactionSource,
                indication = null,
                role = Role.Switch,
                onValueChange = onChange,
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.alarm_title), style = AppTypography.SheetTitle)
        Switch(
            checked = isOn,
            onCheckedChange = null,
            interactionSource = interactionSource,
            colors =
                SwitchDefaults.colors(
                    uncheckedThumbColor = AppColors.Background,
                    uncheckedTrackColor = AppColors.Disabled,
                    uncheckedBorderColor = AppColors.Disabled,
                ),
        )
    }
}

@Composable
private fun AlarmMessage(state: AlarmUiState) {
    val (category, alarm) = state.settings
    val modifier = Modifier.padding(top = 4.dp)
    val context = LocalContext.current
    when {
        state.isBlocked -> {
            Text(
                stringResource(R.string.alarm_blocked),
                modifier = modifier.clickable(role = Role.Button) { context.openNotificationSettings() },
                textDecoration = TextDecoration.Underline,
            )
        }

        alarm.isOn -> {
            Text(stringResource(R.string.alarm_on, alarm.timeText, category.label), modifier)
        }

        else -> {
            Text(stringResource(R.string.alarm_off), modifier)
        }
    }
}

@Composable
private fun TimeWheels(
    alarm: Alarm,
    onSelectHour: (Int) -> Unit,
    onSelectMinute: (Int) -> Unit,
) {
    Box(Modifier.padding(top = 14.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(Dimens.WheelRowHeight)
                .background(AppColors.ControlBackground, RoundedCornerShape(16.dp)),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.alarm_morning), style = AppTypography.Section)
            NumberWheel(stringResource(R.string.alarm_hour), Alarm.HOURS, alarm.hour, onSelectHour)
            NumberWheel(stringResource(R.string.alarm_minute), Alarm.MINUTES, alarm.minute, onSelectMinute, digits = 2)
        }
    }
}
