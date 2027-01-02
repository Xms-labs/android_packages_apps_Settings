/*
 * Copyright (C) 2026 The Android Open Source Project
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

package com.android.settings.wifi;

import android.content.Context;
import android.net.wifi.WifiManager;

import com.android.settings.R;
import com.android.settings.core.TogglePreferenceController;

public class WifiMultiInternetPreferenceController extends TogglePreferenceController {

    private final WifiManager mWifiManager;

    public WifiMultiInternetPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey);
        mWifiManager = context.getSystemService(WifiManager.class);
    }

    @Override
    public int getAvailabilityStatus() {
        if (mWifiManager != null && mWifiManager.isStaConcurrencyForMultiInternetSupported()) {
            return AVAILABLE;
        }
        return UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public boolean isChecked() {
        return mWifiManager != null
                && mWifiManager.getStaConcurrencyForMultiInternetMode()
                        != WifiManager.WIFI_MULTI_INTERNET_MODE_DISABLED;
    }

    @Override
    public boolean setChecked(boolean isChecked) {
        if (mWifiManager == null) {
            return false;
        }
        final int mode = isChecked
                ? WifiManager.WIFI_MULTI_INTERNET_MODE_DBS_AP
                : WifiManager.WIFI_MULTI_INTERNET_MODE_DISABLED;
        return mWifiManager.setStaConcurrencyForMultiInternetMode(mode);
    }

    @Override
    public int getSliceHighlightMenuRes() {
        return R.string.menu_key_network;
    }
}
