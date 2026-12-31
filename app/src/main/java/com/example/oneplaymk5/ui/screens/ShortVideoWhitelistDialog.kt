package com.example.oneplaymk5.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.oneplaymk5.R
import com.example.oneplaymk5.carui.CarUiSettings
import com.example.oneplaymk5.carui.MapApps
import com.example.oneplaymk5.carui.ProjectionApps
import com.example.oneplaymk5.carui.ShortVideoApps
import com.example.oneplaymk5.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 短视频自适应名单: every selectable installed app as an ordinary checkbox (including the 5
 * built-in short-video suggestions, which start ticked and can be unticked). Ticked apps go
 * through the same short-video treatment as 红果免费短剧 (ignore orientation request + expanded
 * 1731x720 window), so e.g. 红果免费漫剧 can be ticked to get 1731x720.
 */
@Composable
internal fun ShortVideoWhitelistDialog(onClose: () -> Unit) {
    val context = LocalContext.current
    val selected = CarUiSettings.shortVideoPackages
    var search by rememberSaveable { mutableStateOf("") }
    val loaded by produceState<Result<List<ProjectionApps.Candidate>>?>(null, context) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val pm = context.packageManager
                val intent = android.content.Intent(android.content.Intent.ACTION_MAIN)
                    .addCategory(android.content.Intent.CATEGORY_LAUNCHER)
                val collator = java.text.Collator.getInstance()
                pm.queryIntentActivities(intent, 0).mapNotNull { it.activityInfo }
                    .filter { it.exported }
                    .distinctBy { it.packageName }
                    .filter { ShortVideoApps.isSelectable(it.packageName, context.packageName, MapApps.selected(context)) }
                    .mapNotNull { info ->
                        runCatching {
                            val label = pm.getApplicationLabel(info.applicationInfo).toString()
                            ProjectionApps.Candidate(info.packageName, label.ifBlank { info.packageName })
                        }.getOrNull()
                    }
                    .sortedWith(compareBy(collator) { it.label })
            }
        }
    }
    val installed = loaded?.getOrNull()
    // Built-in suggestions shown first with friendly labels; ticked-but-not-installed selections
    // remain visible so they can be unticked.
    val builtIn = ShortVideoApps.DEFAULTS.map { pkg ->
        val label = installed?.firstOrNull { it.packageName == pkg }?.label ?: pkg
        ProjectionApps.Candidate(pkg, label)
    }
    val others = installed.orEmpty().filter { it.packageName !in ShortVideoApps.DEFAULTS }
    val unavailable = (selected - ShortVideoApps.DEFAULTS.toSet())
        .filter { pkg -> others.none { it.packageName == pkg } }
        .map { ProjectionApps.Candidate(it, it) }
    val query = search.trim()
    fun match(app: ProjectionApps.Candidate) =
        app.label.contains(query, ignoreCase = true) || app.packageName.contains(query, ignoreCase = true)
    val visibleBuiltIn = builtIn.filter(::match)
    val visible = (others + unavailable).filter(::match).sortedBy { it.packageName !in selected }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.phone_short_video_apps)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.phone_short_video_apps_hint),
                    color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.phone_projection_apps_search)) }, singleLine = true)
                when {
                    loaded == null -> Text(stringResource(R.string.phone_loading_installed_apps))
                    installed == null -> Text(stringResource(R.string.phone_projection_apps_load_failed))
                    visibleBuiltIn.isEmpty() && visible.isEmpty() -> Text(stringResource(R.string.phone_no_matching_apps))
                    else -> LazyColumn(Modifier.fillMaxWidth().heightIn(max = 380.dp)) {
                        if (visibleBuiltIn.isNotEmpty()) {
                            item { Text(stringResource(R.string.phone_short_video_builtin_title),
                                style = MaterialTheme.typography.labelMedium, color = TextSecondary) }
                            items(visibleBuiltIn, key = { "b:" + it.packageName }) { app ->
                                ShortVideoOption(app.label, app.packageName, checked = app.packageName in selected) {
                                    CarUiSettings.updateShortVideoPackage(app.packageName, it)
                                }
                            }
                        }
                        if (visible.isNotEmpty()) {
                            item { Text(stringResource(R.string.phone_short_video_user_title),
                                style = MaterialTheme.typography.labelMedium, color = TextSecondary) }
                            items(visible, key = { "u:" + it.packageName }) { app ->
                                ShortVideoOption(app.label, app.packageName, checked = app.packageName in selected) {
                                    CarUiSettings.updateShortVideoPackage(app.packageName, it)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.phone_done)) } },
        dismissButton = {
            TextButton(onClick = { CarUiSettings.resetShortVideoPackages() }) {
                Text(stringResource(R.string.phone_short_video_reset))
            }
        },
    )
}

@Composable
private fun ShortVideoOption(label: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .toggleable(checked, role = Role.Checkbox, onValueChange = onChange)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Checkbox(checked, onCheckedChange = null)
        Column(Modifier.weight(1f)) {
            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(detail, color = TextSecondary, style = MaterialTheme.typography.bodySmall,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
