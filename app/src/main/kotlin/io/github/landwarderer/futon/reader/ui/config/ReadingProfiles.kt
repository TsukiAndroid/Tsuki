package io.github.landwarderer.futon.reader.ui.config

import android.content.Context
import android.text.InputType
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local, device-only reader presets. Profiles intentionally reuse the existing preference keys,
 * so reader settings continue to be observed by the same AppSettings flows as before.
 */
object ReadingProfiles {

    private const val KEY_CUSTOM_PROFILES = "reading_profiles_custom"

    private val supportedKeys = listOf(
        "reader_mode", "zoom_mode", "reader_background", "reader_animation2",
        "pages_numbers", "reader_crop", "webtoon_gaps", "webtoon_zoom", "webtoon_zoom_out",
        "reader_controls", "reader_fullscreen", "reader_bar", "reader_bar_transparent",
        "novel_font_size", "novel_theme", "novel_bg_color", "novel_text_color",
        "novel_font_family", "novel_line_spacing", "novel_para_margin", "novel_page_margin",
        "novel_text_align", "novel_reading_mode",
    )

    private data class Preset(val name: String, val values: Map<String, Any>)

    private val presets = listOf(
        Preset("Manga", mapOf(
            "reader_mode" to "REVERSED",
            "zoom_mode" to "FIT_WIDTH",
            "reader_background" to "BLACK",
            "reader_animation2" to "DEFAULT",
            "pages_numbers" to false,
            "reader_crop" to setOf("1"),
        )),
        Preset("Manhwa / Webtoon", mapOf(
            "reader_mode" to "WEBTOON",
            "zoom_mode" to "FIT_WIDTH",
            "reader_background" to "BLACK",
            "reader_animation2" to "NONE",
            "pages_numbers" to false,
            "reader_crop" to setOf("2"),
            "webtoon_gaps" to false,
            "webtoon_zoom" to true,
            "webtoon_zoom_out" to 0,
        )),
        Preset("Light Novel", mapOf(
            "novel_font_size" to 19f,
            "novel_theme" to "DARK",
            "novel_font_family" to "serif",
            "novel_line_spacing" to 1.75f,
            "novel_para_margin" to 1.15f,
            "novel_page_margin" to 22,
            "novel_text_align" to "LEFT",
            "novel_reading_mode" to "CONTINUOUS_SCROLL",
        )),
    )

    fun show(
        context: Context,
        includeNovel: Boolean = false,
        onApplied: ((Map<String, Any>) -> Unit)? = null,
    ) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val visiblePresets = presets.filter { it.name == "Light Novel" == includeNovel }
        val custom = readCustomProfiles(prefs).mapValues { (_, values) ->
            values.filterKeys { it.startsWith("novel_") == includeNovel }
        }.filterValues { it.isNotEmpty() }
        val names = visiblePresets.map { it.name } + custom.keys
        val adapter = android.widget.ArrayAdapter(
            context,
            android.R.layout.simple_list_item_1,
            names,
        )
        val dialog = AlertDialog.Builder(context)
            .setTitle("Reading profiles")
            .setMessage("Switch between saved setups for different kinds of reading.")
            .setAdapter(adapter) { _, which ->
                val name = names[which]
                val values = visiblePresets.firstOrNull { it.name == name }?.values ?: custom[name]
                if (values != null) {
                    applyValues(prefs, values)
                    Toast.makeText(context, "$name profile applied", Toast.LENGTH_SHORT).show()
                    onApplied?.invoke(values)
                }
            }
            .setPositiveButton("Save current") { _, _ -> promptToSave(context, includeNovel) }
            .setNegativeButton(android.R.string.cancel, null)
            .create()

        dialog.show()
        dialog.listView.setOnItemLongClickListener { _, _, position, _ ->
            val name = names[position]
            if (name in custom) {
                AlertDialog.Builder(context)
                    .setTitle("Delete profile?")
                    .setMessage("Remove “$name” from your saved reading profiles?")
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton("Delete") { _, _ ->
                        val updated = readCustomProfiles(prefs).toMutableMap().apply { remove(name) }
                        writeCustomProfiles(prefs, updated)
                        Toast.makeText(context, "Profile deleted", Toast.LENGTH_SHORT).show()
                    }
                    .show()
                true
            } else {
                false
            }
        }
    }

    private fun promptToSave(context: Context, includeNovel: Boolean) {
        val input = EditText(context).apply {
            hint = "Profile name"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setSingleLine(true)
        }
        AlertDialog.Builder(context)
            .setTitle("Save reading profile")
            .setView(input)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton("Save") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    val prefs = PreferenceManager.getDefaultSharedPreferences(context)
                    val values = prefs.all.mapNotNull { (key, value) ->
                        if (key in supportedKeys && key.startsWith("novel_") == includeNovel && value != null) key to value else null
                    }.toMap()
                    val updated = readCustomProfiles(prefs).toMutableMap()
                    updated[name] = values
                    writeCustomProfiles(prefs, updated)
                    Toast.makeText(context, "Profile saved", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Enter a profile name", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun applyValues(
        prefs: android.content.SharedPreferences,
        values: Map<String, Any>,
    ) {
        prefs.edit {
            values.forEach { (key, value) ->
                when (value) {
                    is Boolean -> putBoolean(key, value)
                    is Int -> putInt(key, value)
                    is Long -> putLong(key, value)
                    is Float -> putFloat(key, value)
                    is String -> putString(key, value)
                    is Set<*> -> putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
        }
    }

    private fun readCustomProfiles(
        prefs: android.content.SharedPreferences,
    ): Map<String, Map<String, Any>> {
        val root = runCatching { JSONObject(prefs.getString(KEY_CUSTOM_PROFILES, "{}") ?: "{}") }
            .getOrDefault(JSONObject())
        return buildMap {
            root.keys().forEach { name ->
                val encoded = root.optJSONObject(name) ?: return@forEach
                val values = buildMap<String, Any> {
                    encoded.keys().forEach { key ->
                        val value = encoded.opt(key)
                        when (value) {
                            is Boolean, is Int, is Long, is Float, is String -> put(key, value)
                            is Double -> put(key, value.toFloat())
                            is JSONArray -> put(key, buildSet {
                                for (i in 0 until value.length()) add(value.optString(i))
                            })
                        }
                    }
                }
                put(name, values)
            }
        }
    }

    private fun writeCustomProfiles(
        prefs: android.content.SharedPreferences,
        profiles: Map<String, Map<String, Any>>,
    ) {
        val root = JSONObject()
        profiles.forEach { (name, values) ->
            val encoded = JSONObject()
            values.forEach { (key, value) ->
                encoded.put(key, if (value is Set<*>) JSONArray(value.toList()) else value)
            }
            root.put(name, encoded)
        }
        prefs.edit { putString(KEY_CUSTOM_PROFILES, root.toString()) }
    }
}
