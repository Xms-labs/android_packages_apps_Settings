/*
 * Copyright (C) 2026 PixelOS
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

package com.android.settings.deviceinfo.firmwareversion

import android.content.Context
import android.os.SystemProperties
import androidx.preference.Preference
import com.android.settings.R
import com.android.settingslib.datastore.KeyValueStore
import com.android.settingslib.metadata.PersistentPreference
import com.android.settingslib.metadata.PreferenceAvailabilityProvider
import com.android.settingslib.metadata.PreferenceMetadata
import com.android.settingslib.metadata.PreferenceSummaryProvider
import com.android.settingslib.metadata.SensitivityLevel
import com.android.settingslib.metadata.preferencesapi.Stability
import com.android.settingslib.preference.PreferenceBinding

// LINT.IfChange
class MaintainerPreference :
    PersistentPreference<String>,
    PreferenceMetadata,
    PreferenceSummaryProvider,
    PreferenceAvailabilityProvider,
    PreferenceBinding {

    override val key: String
        get() = "custom_maintainer"

    override val purpose: Int
        get() = R.string.maintainer_title

    override val title: Int
        get() = R.string.maintainer_title

    override val indexable
        get() = false

    override val supportsWrite = false

    override val valueType = String::class.javaObjectType

    override fun storage(context: Context): KeyValueStore = createSummaryStorage(context, key)

    override fun getSummary(context: Context): CharSequence {
        val maintainer = SystemProperties.get(KEY_MAINTAINER_PROP, "")
        val collab = SystemProperties.get(KEY_COLLAB_PROP, "")
        return if (collab.isNotEmpty()) "$maintainer x $collab" else maintainer
    }

    override val availabilityDescription =
        "The ro.custom.maintainer system property must be set."

    override fun getAvailabilityStability() = Stability.STABLE_UNTIL_APK_UPDATE

    override fun isAvailable(context: Context): Boolean =
        SystemProperties.get(KEY_MAINTAINER_PROP, "").isNotEmpty()

    companion object {
        private const val KEY_MAINTAINER_PROP = "ro.custom.maintainer"
        private const val KEY_COLLAB_PROP = "ro.custom.collab"
    }
}

