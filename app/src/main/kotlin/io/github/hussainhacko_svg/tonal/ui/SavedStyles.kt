package io.github.hussainhacko_svg.tonal.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.hussainhacko_svg.tonal.R
import io.github.hussainhacko_svg.tonal.design.DefaultStyle
import io.github.hussainhacko_svg.tonal.design.SavedStyle
import io.github.hussainhacko_svg.tonal.design.StyleLibrary
import io.github.hussainhacko_svg.tonal.design.Styles
import io.github.hussainhacko_svg.tonal.design.WidgetStyle
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

internal fun CoroutineScope.writeStyle(context: Context, action: suspend () -> Unit) = launch {
    try {
        action()
    } catch (_: IOException) {
        Toast.makeText(context, R.string.style_storage_error, Toast.LENGTH_SHORT).show()
    }
}

@Composable
internal fun rememberLibrary(): StyleLibrary? {
    val context = LocalContext.current
    return remember(context) {
        Styles.flow(context).catch {
            if (it !is IOException) throw it
            Toast.makeText(context, R.string.style_storage_error, Toast.LENGTH_SHORT).show()
            emit(StyleLibrary(emptyList(), null))
        }
    }.collectAsState(null).value
}

@Composable
internal fun CopyStyleButton(style: WidgetStyle) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    TextButton({
        scope.writeStyle(context) {
            Styles.copy(context, style)
            Toast.makeText(context, R.string.style_copied, Toast.LENGTH_SHORT).show()
        }
    }, Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.copy_style)) }
}

private enum class Action { Save, Duplicate, Rename, Delete }

@Composable
internal fun SavedStylesScreen(default: WidgetStyle, modifier: Modifier, back: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val library = rememberLibrary()
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var action by rememberSaveable { mutableStateOf<Action?>(null) }
    val entry = library?.entries?.find { it.id == selected }
    Column(modifier) {
        WidgetTopBar(stringResource(R.string.saved_styles), back)
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Surface(shape = RoundedCornerShape(30.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.library_note), style = MaterialTheme.typography.bodyMedium)
                        Button({ action = Action.Save }, Modifier.heightIn(min = 48.dp)) {
                            Text(stringResource(R.string.save_current_style))
                        }
                    }
                }
            }
            items(library?.entries.orEmpty(), key = { it.id }) { item ->
                val expanded = item.id == selected
                StyleRow(item, { selected = if (expanded) null else item.id }, expanded) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                        CollectionButton(R.string.edit_style) { context.startActivity(DefaultStyleActivity.edit(context, item.id)) }
                        if (item.style == default) {
                            Text(
                                stringResource(R.string.current_default),
                                Modifier.padding(horizontal = 8.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            TextButton({
                                scope.writeStyle(context) {
                                    DefaultStyle.save(context, item.style)
                                    Toast.makeText(context, R.string.use_for_new_done, Toast.LENGTH_SHORT).show()
                                }
                            }) { Text(stringResource(R.string.use_for_new)) }
                        }
                        CopyStyleButton(item.style)
                        TextButton({ action = Action.Rename }) { Text(stringResource(R.string.rename_style)) }
                        TextButton({ action = Action.Duplicate }) { Text(stringResource(R.string.duplicate_style)) }
                        TextButton({ action = Action.Delete }) {
                            Text(stringResource(R.string.delete_style), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
    val close = { action = null }
    when (action) {
        Action.Save -> NameStyleDialog(default, onClose = close)
        Action.Duplicate -> if (entry != null) NameStyleDialog(entry.style, title = R.string.duplicate_style, onClose = close)
        Action.Rename -> if (entry != null) NameStyleDialog(entry.style, entry, R.string.rename_style, close)
        Action.Delete -> if (entry != null) AlertDialog(
            onDismissRequest = close,
            title = { Text(stringResource(R.string.delete_style_title, entry.name)) },
            text = { Text(stringResource(R.string.delete_style_note)) },
            confirmButton = {
                TextButton({
                    scope.writeStyle(context) {
                        Styles.delete(context, entry.id)
                        selected = null
                        close()
                    }
                }) { Text(stringResource(R.string.delete_style), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(close) { Text(stringResource(R.string.cancel)) } },
        )
        null -> Unit
    }
}

@Composable
internal fun NameStyleDialog(
    style: WidgetStyle,
    rename: SavedStyle? = null,
    title: Int = R.string.save_style,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf(rename?.name.orEmpty()) }
    var taken by rememberSaveable { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    fun canSave() = name.isNotBlank() && !taken && !saving
    fun save() {
        if (!canSave()) return
        val submitted = name
        saving = true
        scope.writeStyle(context) {
            val result = try {
                if (rename == null) Styles.save(context, submitted, style) else Styles.rename(context, rename.id, submitted)
            } finally {
                saving = false
            }
            when (result) {
                Styles.Result.Saved -> {
                    Toast.makeText(context, R.string.style_saved, Toast.LENGTH_SHORT).show()
                    onClose()
                }
                Styles.Result.NameTaken -> taken = true
                Styles.Result.Missing -> onClose()
                Styles.Result.InvalidName -> Unit
            }
        }
    }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(title)) },
        text = {
            val focus = LocalFocusManager.current
            OutlinedTextField(
                value = name,
                readOnly = saving,
                onValueChange = {
                    if (it.length <= 48) name = it
                    taken = false
                },
                label = { Text(stringResource(R.string.style_name)) },
                isError = taken,
                supportingText = if (taken) ({ Text(stringResource(R.string.name_taken)) }) else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    focus.clearFocus()
                    save()
                }),
            )
        },
        confirmButton = {
            TextButton(::save, enabled = canSave()) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClose) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
internal fun StylePicker(library: StyleLibrary?, close: () -> Unit, choose: (SavedStyle) -> Unit) {
    AlertDialog(
        onDismissRequest = close,
        title = { Text(stringResource(R.string.saved_styles)) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(library?.entries.orEmpty(), key = { it.id }) { item ->
                    StyleRow(item, { choose(item) })
                }
            }
        },
        confirmButton = { TextButton(close) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun StyleRow(item: SavedStyle, select: () -> Unit, expanded: Boolean = false, actions: @Composable () -> Unit = {}) {
    Surface(onClick = select, shape = RoundedCornerShape(30.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ColorDots(item.style)
                    Text(item.name, style = MaterialTheme.typography.titleMedium, fontFamily = item.style.font.fontFamily)
                }
                val down = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -90f else 90f
                Icon(painterResource(R.drawable.ic_open), null, Modifier.rotate(if (expanded) down else 0f))
            }
            if (expanded) actions()
        }
    }
}
