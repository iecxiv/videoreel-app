package iecxiv.videoreel.features.prefs.extension

import androidx.annotation.StringRes
import androidx.preference.Preference
import androidx.preference.PreferenceScreen
import iecxiv.videoreel.extension.checkNotNull

fun PreferenceScreen.requirePreference(@StringRes keyId: Int): Preference {
    val key = context.getString(keyId)
    return findPreference<Preference>(key).checkNotNull {
        "Required preference '$key' not found"
    }
}
