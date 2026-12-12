package com.shixiaoshi0417.lunexsu.ui.component.choosekmidialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.shixiaoshi0417.lunexsu.R
import com.shixiaoshi0417.lunexsu.ui.util.LocalPageBackdrop
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.preference.CheckboxLocation
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ChooseKmiDialogMiuix(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onSelected: (String?) -> Unit,
    state: KmiDialogState,
) {
    val supportedKMIs = state.supportedKmis
    val currentKmi = state.currentKmi
    val currentSelection = rememberSaveable(currentKmi, show) { mutableStateOf(currentKmi) }
    val cancel = {
        onDismissRequest()
        currentSelection.value = currentKmi
    }
    GlassDialog(
        backdrop = LocalPageBackdrop.current,
        show = show,
        title = stringResource(R.string.select_kmi),
        summary = stringResource(R.string.current_kmi, currentKmi.let { it.ifBlank { "Unknown" } }),
        onDismissRequest = cancel,
        insideMargin = DpSize(0.dp, 24.dp),
        content = {
            Column(modifier = Modifier.heightIn(max = 500.dp)) {
                val message = when {
                    state.loading -> R.string.install_loading_kmis
                    state.failed -> R.string.install_load_kmis_failed
                    supportedKMIs.isEmpty() -> R.string.install_no_bundled_lkm
                    currentKmi.isNotBlank() && currentKmi !in supportedKMIs -> R.string.install_no_matching_lkm
                    else -> null
                }
                message?.let {
                    Text(stringResource(it), modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
                }
                LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                    items(supportedKMIs) { kmi ->
                        CheckboxPreference(
                            title = kmi,
                            summary = if (kmi == currentKmi) stringResource(R.string.current_device_kmi) else null,
                            insideMargin = PaddingValues(horizontal = 30.dp, vertical = 16.dp),
                            checkboxLocation = CheckboxLocation.End,
                            checked = currentSelection.value == kmi,
                            holdDownState = currentSelection.value == kmi,
                            onCheckedChange = { _ ->
                                currentSelection.value = kmi
                            }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    GlassDialogButton(
                        onClick = cancel,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(android.R.string.cancel), style = MiuixTheme.textStyles.button)
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    GlassDialogButton(
                        enabled = state.canConfirm(currentSelection.value),
                        onClick = {
                            if (!state.canConfirm(currentSelection.value)) return@GlassDialogButton
                            onSelected(currentSelection.value)
                            onDismissRequest()
                        },
                        modifier = Modifier.weight(1f),
                        role = GlassDialogButtonRole.Primary,
                    ) {
                        Text(stringResource(R.string.confirm), style = MiuixTheme.textStyles.button)
                    }
                }
            }
        }
    )
}
