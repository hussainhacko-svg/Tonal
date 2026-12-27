package io.github.hussainhacko_svg.tonal.design

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesFileSerializer
import androidx.datastore.preferences.core.byteArrayPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.ByteArrayOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

internal data class SavedStyle(val id: String, val name: String, val style: WidgetStyle)

internal data class StyleLibrary(val entries: List<SavedStyle>, val copied: WidgetStyle?)

private val Context.styleStore by preferencesDataStore("style_library")

/** Names can change. The ID stays the same even when two entries look alike. */
internal object Styles {
    private const val NAME = "name."
    private val copied = byteArrayPreferencesKey("copied")
    private fun nameKey(id: String) = stringPreferencesKey(NAME + id)
    private fun styleKey(id: String) = byteArrayPreferencesKey("style.$id")

    // Use exactly the widget style format. A place, unit or clock face never enters the library.
    private suspend fun WidgetStyle.encode(): ByteArray {
        val output = ByteArrayOutputStream()
        PreferencesFileSerializer.writeTo(mutablePreferencesOf().also(::writeTo), output)
        return output.toByteArray()
    }

    private suspend fun ByteArray.decode() = WidgetStyle.from(PreferencesFileSerializer.readFrom(inputStream()))

    private fun Preferences.names() = asMap().mapNotNull { (key, value) ->
        if (key.name.startsWith(NAME)) key.name.removePrefix(NAME) to value as String else null
    }

    fun flow(context: Context) = context.styleStore.data.map { data ->
        val entries = data.names().mapNotNull { (id, name) ->
            data[styleKey(id)]?.let { SavedStyle(id, name, it.decode()) }
        }.sortedBy { it.name.lowercase() }
        StyleLibrary(entries, data[copied]?.decode())
    }.flowOn(Dispatchers.Default)

    /** Copy inside Tonal only. The system clipboard is untouched. */
    suspend fun copy(context: Context, style: WidgetStyle?) {
        context.styleStore.edit {
            if (style == null) it.remove(copied) else it[copied] = style.encode()
        }
    }

    enum class Result { Saved, InvalidName, NameTaken, Missing }

    suspend fun save(context: Context, name: String, style: WidgetStyle) =
        writeName(context, name, UUID.randomUUID().toString(), style)

    suspend fun rename(context: Context, id: String, name: String) = writeName(context, name, id, null)

    /** Check uniqueness inside the write. A rename never overwrites an edit made elsewhere. */
    private suspend fun writeName(context: Context, name: String, id: String, newStyle: WidgetStyle?): Result {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return Result.InvalidName
        var result = Result.Saved
        context.styleStore.edit { data ->
            when {
                newStyle == null && nameKey(id) !in data -> result = Result.Missing
                data.names().any { (key, other) -> key != id && other.equals(trimmed, ignoreCase = true) } ->
                    result = Result.NameTaken
                else -> {
                    data[nameKey(id)] = trimmed
                    if (newStyle != null) data[styleKey(id)] = newStyle.encode()
                }
            }
        }
        return result
    }

    suspend fun update(context: Context, id: String, style: WidgetStyle): Boolean {
        val result = context.styleStore.edit {
            if (nameKey(id) in it) it[styleKey(id)] = style.encode()
        }
        return nameKey(id) in result
    }

    suspend fun delete(context: Context, id: String) {
        context.styleStore.edit {
            it.remove(nameKey(id))
            it.remove(styleKey(id))
        }
    }
}
