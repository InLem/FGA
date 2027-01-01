package io.github.fate_grand_automata.ui.settings

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.fate_grand_automata.R
import io.github.fate_grand_automata.ui.prefs.Preference
import io.github.fate_grand_automata.ui.prefs.SwitchPreference
import io.github.fate_grand_automata.ui.prefs.remember

fun SettingsEntries.webhookGroup(vm: SettingsViewModel) {
    val prefs = vm.prefsCore
    val manufacturer = Build.MANUFACTURER.trim().replaceFirstChar { it.uppercase() }
    val model = Build.MODEL.trim()
    val detectedDeviceName = when {
        model.isBlank() -> manufacturer.ifBlank { "Android device" }
        manufacturer.isBlank() || model.startsWith(manufacturer, ignoreCase = true) -> model
        else -> "$manufacturer $model"
    }

    item {
        prefs.webhookEnabled.SwitchPreference(
            title = stringResource(R.string.p_webhook_enabled),
            summary = stringResource(R.string.p_webhook_enabled_summary),
        )
    }

    item {
        var showDialog by remember { mutableStateOf(false) }
        var url by prefs.webhookUrl.remember()
        var editedUrl by remember(url) { mutableStateOf(url) }

        Preference(
            title = stringResource(R.string.p_webhook_url),
            summary = if (url.isBlank()) {
                stringResource(R.string.p_webhook_url_not_set)
            } else {
                url
            },
            enabled = true,
            onClick = {
                editedUrl = url
                showDialog = true
            },
        )

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text(stringResource(R.string.p_webhook_url)) },
                text = {
                    OutlinedTextField(
                        value = editedUrl,
                        onValueChange = { editedUrl = it },
                        singleLine = true,
                        placeholder = { Text("https://trigger.macrodroid.com/...") },
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            url = editedUrl.trim()
                            showDialog = false
                        },
                    ) {
                        Text(stringResource(R.string.save))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text(stringResource(R.string.navigate_back))
                    }
                },
            )
        }
    }

    item {
        var showDialog by remember { mutableStateOf(false) }
        var deviceName by prefs.webhookDeviceName.remember()
        var editedName by remember(deviceName) { mutableStateOf(deviceName) }

        Preference(
            title = stringResource(R.string.p_webhook_device_name),
            summary = deviceName.ifBlank { stringResource(R.string.p_webhook_device_name_auto, detectedDeviceName) },
            enabled = true,
            onClick = {
                editedName = deviceName
                showDialog = true
            },
        )

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text(stringResource(R.string.p_webhook_device_name)) },
                text = {
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it },
                        singleLine = true,
                        placeholder = { Text(detectedDeviceName) },
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            deviceName = editedName.trim()
                            showDialog = false
                        },
                    ) {
                        Text(stringResource(R.string.save))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text(stringResource(R.string.navigate_back))
                    }
                },
            )
        }
    }

    item {
        Preference(
            title = stringResource(R.string.p_webhook_parameters_title),
            summary = stringResource(R.string.p_webhook_parameters_summary),
            enabled = false,
        )
    }

    item {
        val testing by vm.webhookTesting
        val testResult by vm.webhookTestResult
        val testCases = listOf(
            R.string.p_webhook_test_task_completed to "FGA 測試：任務正常完成。",
            R.string.p_webhook_test_ap_depleted to "FGA 測試：AP 已耗盡，任務停止。",
            R.string.p_webhook_test_ap_wait to "FGA 測試：任務完成後 AP 不足，開始等待 AP 恢復。",
            R.string.p_webhook_test_inventory_full to "FGA 測試：道具或庫存已滿，任務中止。",
            R.string.p_webhook_test_screen_failed to "FGA 測試：遊戲畫面辨識失敗，任務中止。",
            R.string.p_webhook_test_unexpected_error to "FGA 測試：發生未預期程式錯誤，任務中止。",
            R.string.p_webhook_test_start_failed to "FGA 測試：任務無法啟動。",
            R.string.p_webhook_test_card_missing to "FGA 測試：找不到指定指令卡，任務已停止。",
            R.string.p_webhook_test_np_unavailable to "FGA 測試：指定寶具不可用（NP 未充滿或未能辨識），任務已停止。",
            R.string.p_webhook_test_skill_missing to "FGA 測試：找不到指定技能，任務已停止。",
            R.string.p_webhook_test_skill_cooldown to "FGA 測試：指定技能仍在冷卻中，任務已停止。",
            R.string.p_webhook_test_skill_unavailable to "FGA 測試：指定技能目前無法使用，任務已停止。",
        )
        Column(modifier = Modifier.padding(12.dp)) {
            Text(stringResource(R.string.p_webhook_test_section))
            Text(stringResource(R.string.p_webhook_test_hint))
            testCases.forEach { (label, message) ->
                Button(
                    onClick = { vm.testWebhook(message) },
                    enabled = !testing,
                ) {
                    Text(stringResource(if (testing) R.string.p_webhook_testing else label))
                }
            }
            if (testResult != null) {
                Text(
                    stringResource(
                        if (testResult == true) R.string.p_webhook_test_success else R.string.p_webhook_test_failed,
                    ),
                )
            }
        }
    }
}
