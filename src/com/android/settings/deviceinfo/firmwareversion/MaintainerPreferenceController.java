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

package com.android.settings.deviceinfo.firmwareversion;

import android.content.Context;
import android.os.SystemProperties;
import android.text.TextUtils;

import com.android.settings.core.BasePreferenceController;

// LINT.IfChange
public class MaintainerPreferenceController extends BasePreferenceController {

    private static final String KEY_MAINTAINER_PROP = "ro.custom.maintainer";
    private static final String KEY_COLLAB_PROP = "ro.custom.collab";

    public MaintainerPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    @Override
    public int getAvailabilityStatus() {
        return TextUtils.isEmpty(SystemProperties.get(KEY_MAINTAINER_PROP, ""))
                ? UNSUPPORTED_ON_DEVICE
                : AVAILABLE_UNSEARCHABLE;
    }

    @Override
    public CharSequence getSummary() {
        final String maintainer = SystemProperties.get(KEY_MAINTAINER_PROP, "");
        final String collab = SystemProperties.get(KEY_COLLAB_PROP, "");
        return !TextUtils.isEmpty(collab) ? maintainer + " x " + collab : maintainer;
    }
}
