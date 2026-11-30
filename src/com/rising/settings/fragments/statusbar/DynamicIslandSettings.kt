/*
 * Copyright (C) 2024-2026 Lunaris AOSP
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.rising.settings.fragments.statusbar

import android.app.AlertDialog
import android.content.ContentResolver
import android.os.Bundle
import android.os.UserHandle
import android.provider.Settings
import android.widget.Toast
import androidx.preference.Preference
import androidx.preference.SwitchPreferenceCompat
import com.android.internal.logging.nano.MetricsProto
import com.android.settings.R
import com.android.settings.preferences.SystemSettingListPreference
import com.android.settings.preferences.colorpicker.SystemSettingColorPickerPreference
import com.android.settings.search.BaseSearchIndexProvider
import com.android.settingslib.search.SearchIndexable
import com.rising.settings.fragments.OptimizedSettingsFragment

@SearchIndexable
class DynamicIslandSettings :
    OptimizedSettingsFragment(),
    Preference.OnPreferenceChangeListener {

    private companion object {
        const val KEY_SPLIT_CIRCLE = "status_bar_dynamic_island_split_circle"
        const val KEY_CIRCLE_BG_MODE = "status_bar_dynamic_island_circle_bg_mode"
        const val KEY_CIRCLE_BG_COLOR = "status_bar_dynamic_island_circle_bg_color"
        const val KEY_CIRCLE_BORDER_MODE = "status_bar_dynamic_island_circle_border_mode"
        const val KEY_CIRCLE_BORDER_COLOR = "status_bar_dynamic_island_circle_border_color"
        const val KEY_CIRCLE_BORDER_WIDTH = "status_bar_dynamic_island_circle_border_width_dp10"
        const val KEY_MAIN_BORDER_MODE = "status_bar_dynamic_island_border_mode"
        const val KEY_MAIN_BORDER_COLOR = "status_bar_dynamic_island_border_color"
        const val KEY_MAIN_BORDER_WIDTH = "status_bar_dynamic_island_border_width_dp10"
        const val KEY_RESET = "dynamic_island_reset"

        const val BG_MODE_CUSTOM = 2
        const val BORDER_MODE_NONE = 2
        const val BORDER_MODE_CUSTOM = 3

        val SPLIT_CIRCLE_DEPENDENT_KEYS =
            listOf(
                "status_bar_dynamic_island_circle_priority_rule",
                "status_bar_dynamic_island_circle_tap_action",
                "status_bar_dynamic_island_circle_long_press_action",
                "status_bar_dynamic_island_circle_swipe_action",
                "status_bar_dynamic_island_circle_side",
                "status_bar_dynamic_island_circle_alignment",
                "status_bar_dynamic_island_circle_size_scale",
                "status_bar_dynamic_island_circle_gap_dp",
                "status_bar_dynamic_island_circle_corner_radius",
                "status_bar_dynamic_island_circle_content_mode",
                "status_bar_dynamic_island_circle_waveform_style",
                "status_bar_dynamic_island_circle_progress_ring",
                "status_bar_dynamic_island_circle_show_badge",
                "status_bar_dynamic_island_circle_animation_style",
                KEY_CIRCLE_BG_MODE,
                KEY_CIRCLE_BG_COLOR,
                KEY_CIRCLE_BORDER_MODE,
                KEY_CIRCLE_BORDER_COLOR,
                KEY_CIRCLE_BORDER_WIDTH,
            )

        val DEFAULT_INT_SETTINGS: Map<String, Int> =
            mapOf(
                KEY_SPLIT_CIRCLE to 1,
                "status_bar_dynamic_island_circle_priority_rule" to 0,
                "status_bar_dynamic_island_circle_tap_action" to 0,
                "status_bar_dynamic_island_circle_long_press_action" to 0,
                "status_bar_dynamic_island_circle_swipe_action" to 0,
                "status_bar_dynamic_island_circle_side" to 0,
                "status_bar_dynamic_island_circle_alignment" to 0,
                "status_bar_dynamic_island_circle_size_scale" to 100,
                "status_bar_dynamic_island_circle_gap_dp" to 6,
                "status_bar_dynamic_island_circle_corner_radius" to 50,
                "status_bar_dynamic_island_circle_content_mode" to 0,
                "status_bar_dynamic_island_circle_waveform_style" to 1,
                "status_bar_dynamic_island_circle_progress_ring" to 1,
                "status_bar_dynamic_island_circle_show_badge" to 1,
                "status_bar_dynamic_island_circle_animation_style" to 0,
                KEY_CIRCLE_BG_MODE to 0,
                KEY_CIRCLE_BG_COLOR to 0xFF000000.toInt(),
                KEY_CIRCLE_BORDER_MODE to 0,
                KEY_CIRCLE_BORDER_COLOR to 0xFF8E8E93.toInt(),
                KEY_CIRCLE_BORDER_WIDTH to 10,
                "status_bar_dynamic_island_width_scale" to 100,
                "status_bar_dynamic_island_height_scale" to 100,
                "status_bar_dynamic_island_offset_x_dp10" to 0,
                "status_bar_dynamic_island_offset_y_dp10" to 0,
                "status_bar_dynamic_island_corner_radius" to 50,
                KEY_MAIN_BORDER_MODE to 0,
                KEY_MAIN_BORDER_COLOR to 0xFF8E8E93.toInt(),
                KEY_MAIN_BORDER_WIDTH to 10,
                "status_bar_dynamic_island_landscape_top" to 1,
                "status_bar_dynamic_island_coloros_style" to 0,
                "status_bar_dynamic_island_popup_color_mode" to 0,
                "status_bar_dynamic_island_swipe_hide" to 1,
                "status_bar_dynamic_island_haptics" to 1,
                "status_bar_dynamic_island_auto_collapse_sec" to 0,
                "status_bar_dynamic_island_charging_peek" to 1,
                "status_bar_dynamic_island_hide_overlap_icons" to 1,
                "status_bar_dynamic_island_media_controls" to 1,
                "status_bar_dynamic_island_screen_recording" to 1,
                "status_bar_dynamic_island_alarms" to 1,
                "status_bar_dynamic_island_charging" to 0,
                "status_bar_dynamic_island_bluetooth" to 1,
                "status_bar_dynamic_island_hotspot" to 1,
                "status_bar_dynamic_island_vpn" to 1,
                "status_bar_dynamic_island_calls" to 1,
                "status_bar_dynamic_island_flashlight" to 1,
                "status_bar_dynamic_island_stopwatch" to 1,
                "status_bar_dynamic_island_live_updates" to 1,
                "status_bar_dynamic_island_live_scores" to 1,
                "status_bar_dynamic_island_lyrics" to 0,
            )

        @JvmField
        val SEARCH_INDEX_DATA_PROVIDER =
            object : BaseSearchIndexProvider(R.xml.dynamic_island_settings) {}
    }

    private val resolver: ContentResolver
        get() = requireContext().contentResolver

    override fun onCreate(icicle: Bundle?) {
        super.onCreate(icicle)
        addPreferencesFromResource(R.xml.dynamic_island_settings)
        bindPreferenceStates()
    }

    override fun onPreferenceChange(preference: Preference, newValue: Any): Boolean {
        when (preference.key) {
            KEY_SPLIT_CIRCLE -> {
                val enabled = newValue as? Boolean ?: return false
                updateCircleVisibility(splitEnabled = enabled)
                return true
            }
            KEY_CIRCLE_BG_MODE -> {
                val mode = (newValue as? String)?.toIntOrNull() ?: return false
                updateCircleVisibility(bgMode = mode)
                return true
            }
            KEY_CIRCLE_BORDER_MODE -> {
                val mode = (newValue as? String)?.toIntOrNull() ?: return false
                updateCircleVisibility(circleBorderMode = mode)
                return true
            }
            KEY_MAIN_BORDER_MODE -> {
                val mode = (newValue as? String)?.toIntOrNull() ?: return false
                updateMainBorderVisibility(mainBorderMode = mode)
                return true
            }
        }
        return true
    }

    private fun bindPreferenceStates() {
        findPreference<SwitchPreferenceCompat>(KEY_SPLIT_CIRCLE)?.onPreferenceChangeListener = this
        findPreference<SystemSettingListPreference>(KEY_CIRCLE_BG_MODE)?.onPreferenceChangeListener =
            this
        findPreference<SystemSettingListPreference>(KEY_CIRCLE_BORDER_MODE)
            ?.onPreferenceChangeListener = this
        findPreference<SystemSettingListPreference>(KEY_MAIN_BORDER_MODE)
            ?.onPreferenceChangeListener = this

        listOf(KEY_CIRCLE_BG_COLOR, KEY_CIRCLE_BORDER_COLOR, KEY_MAIN_BORDER_COLOR).forEach { key ->
            findPreference<SystemSettingColorPickerPreference>(key)?.setAlphaSliderEnabled(true)
        }

        findPreference<Preference>(KEY_RESET)?.setOnPreferenceClickListener {
            confirmResetSettings()
            true
        }

        updateCircleVisibility()
        updateMainBorderVisibility()
    }

    private fun updateCircleVisibility(
        splitEnabled: Boolean = readBoolean(KEY_SPLIT_CIRCLE, defaultValue = true),
        bgMode: Int = readInt(KEY_CIRCLE_BG_MODE, 0),
        circleBorderMode: Int = readInt(KEY_CIRCLE_BORDER_MODE, 0),
    ) {
        SPLIT_CIRCLE_DEPENDENT_KEYS.forEach { key ->
            val pref = findPreference<Preference>(key) ?: return@forEach
            pref.isVisible =
                when {
                    !splitEnabled -> false
                    key == KEY_CIRCLE_BG_COLOR -> bgMode == BG_MODE_CUSTOM
                    key == KEY_CIRCLE_BORDER_COLOR -> circleBorderMode == BORDER_MODE_CUSTOM
                    key == KEY_CIRCLE_BORDER_WIDTH -> circleBorderMode != BORDER_MODE_NONE
                    else -> true
                }
        }
    }

    private fun updateMainBorderVisibility(
        mainBorderMode: Int = readInt(KEY_MAIN_BORDER_MODE, 0),
    ) {
        findPreference<Preference>(KEY_MAIN_BORDER_COLOR)?.isVisible =
            mainBorderMode == BORDER_MODE_CUSTOM
        findPreference<Preference>(KEY_MAIN_BORDER_WIDTH)?.isVisible =
            mainBorderMode != BORDER_MODE_NONE
    }

    private fun confirmResetSettings() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.dynamic_island_reset_title)
            .setMessage(R.string.dynamic_island_reset_message)
            .setPositiveButton(R.string.ok) { _, _ -> resetAllToDefaults() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun resetAllToDefaults() {
        DEFAULT_INT_SETTINGS.forEach { (key, defaultValue) ->
            Settings.System.putIntForUser(resolver, key, defaultValue, UserHandle.USER_CURRENT)
        }
        preferenceScreen?.removeAll()
        addPreferencesFromResource(R.xml.dynamic_island_settings)
        bindPreferenceStates()
        Toast.makeText(requireContext(), R.string.dynamic_island_reset_done, Toast.LENGTH_SHORT)
            .show()
    }

    private fun readInt(key: String, defaultValue: Int): Int =
        Settings.System.getIntForUser(resolver, key, defaultValue, UserHandle.USER_CURRENT)

    private fun readBoolean(key: String, defaultValue: Boolean): Boolean =
        readInt(key, if (defaultValue) 1 else 0) != 0

    override fun getMetricsCategory(): Int = MetricsProto.MetricsEvent.VIEW_UNKNOWN
}
