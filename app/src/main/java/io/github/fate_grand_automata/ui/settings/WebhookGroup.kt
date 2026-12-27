package io.github.fate_grand_automata.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import android.os.Build
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
    val detectedDeviceName = remember {
        val manufacturer = Build.MANUFACTURER.trim().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.trim()
        when {
            model.isBlank() -> manufacturer.ifBlank { "Android device" }
            manufacturer.isBlank() || model.startsWith(manufacturer, ignoreCase = true) -> model
            else -> "$manufacturer $model"
        }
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
        val testing by vm.webhookTesting
        val testResult by vm.webhookTestResult
        Column(modifier = Modifier.padding(12.dp)) {
            Button(
                onClick = vm::testWebhook,
                enabled = !testing,
            ) {
                Text(stringResource(if (testing) R.string.p_webhook_testing else R.string.p_webhook_test))
            }
            if (testResult != null) {
                Text(
                    stringResource(
                        if (testResult) R.string.p_webhook_test_success else R.string.p_webhook_test_failed,
                    ),
                )
            }
        }
    }
}
