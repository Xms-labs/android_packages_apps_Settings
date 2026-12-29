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

import android.app.WallpaperManager
import android.app.settings.SettingsEnums
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.os.SystemProperties
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.android.settings.R
import com.android.settings.core.InstrumentedFragment
import com.android.settings.core.SubSettingLauncher
import com.android.settingslib.DeviceInfoUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FirmwareInfoFragment : InstrumentedFragment() {

    override fun getMetricsCategory(): Int = SettingsEnums.DIALOG_FIRMWARE_VERSION

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        activity?.setTitle(R.string.firmware_info_title)
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
            )
            setContent {
                val context = LocalContext.current
                val darkTheme = isSystemInDarkTheme()
                val colorScheme = remember(context, darkTheme) {
                    if (darkTheme) dynamicDarkColorScheme(context)
                    else dynamicLightColorScheme(context)
                }
                MaterialTheme(colorScheme = colorScheme) {
                    FirmwareInfoScreen(
                        onOpenFullOverview = {
                            SubSettingLauncher(requireContext())
                                .setDestination(FirmwareVersionSettings::class.java.name)
                                .setTitleRes(R.string.firmware_version)
                                .setSourceMetricsCategory(metricsCategory)
                                .launch()
                        },
                    )
                }
            }
        }
    }
}

@Immutable
private data class FirmwareInfoRow(
    val title: String,
    val summary: String,
)

@Composable
private fun FirmwareInfoScreen(
    onOpenFullOverview: () -> Unit,
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val darkTheme = isSystemInDarkTheme()

    val wallpaperBitmap by produceState<ImageBitmap?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            loadWallpaperBitmap(context)
        }
    }

    val pixelosVersion = remember {
        SystemProperties.get("ro.custom.version", "").ifEmpty { Build.DISPLAY }
    }
    val maintainer = remember {
        val main = SystemProperties.get("ro.custom.maintainer", "")
        val collab = SystemProperties.get("ro.custom.collab", "")
        when {
            main.isNotEmpty() && collab.isNotEmpty() -> "$main x $collab"
            main.isNotEmpty() -> main
            else -> ""
        }
    }
    val securityPatch = remember {
        DeviceInfoUtils.getSecurityPatch().orEmpty()
    }
    val kernelVersion = remember(context) {
        DeviceInfoUtils.getFormattedKernelVersion(context).orEmpty()
    }

    val titlePixelOs = stringResource(R.string.firmware_info_pixelos_version)
    val titleMaintainer = stringResource(R.string.maintainer_title)
    val titleSecurity = stringResource(R.string.security_patch)
    val titleKernel = stringResource(R.string.kernel_version)

    val rows = remember(
        pixelosVersion,
        maintainer,
        securityPatch,
        kernelVersion,
        titlePixelOs,
        titleMaintainer,
        titleSecurity,
        titleKernel,
    ) {
        buildList {
            add(FirmwareInfoRow(titlePixelOs, pixelosVersion))
            if (maintainer.isNotEmpty()) {
                add(FirmwareInfoRow(titleMaintainer, maintainer))
            }
            if (securityPatch.isNotEmpty()) {
                add(FirmwareInfoRow(titleSecurity, securityPatch))
            }
            if (kernelVersion.isNotEmpty()) {
                add(FirmwareInfoRow(titleKernel, kernelVersion))
            }
        }
    }

    val sheetColor = if (darkTheme) scheme.surfaceContainer else scheme.surfaceContainerLowest
    val cardColor = remember(scheme, darkTheme) {
        if (darkTheme) {
            lerp(scheme.surfaceContainerHigh, scheme.primaryContainer, 0.08f)
        } else {
            lerp(scheme.surfaceContainerLow, scheme.primaryContainer, 0.05f)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = sheetColor,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .navigationBarsPadding(),
            ) {
                FirmwareHeroCard(wallpaper = wallpaperBitmap)

                Spacer(Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.firmware_info_general_header),
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.primary,
                    modifier = Modifier.padding(start = 8.dp, bottom = 10.dp),
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    rows.forEachIndexed { index, row ->
                        FirmwareInfoItemCard(
                            title = row.title,
                            summary = row.summary,
                            shape = groupItemShape(index, rows.size),
                            containerColor = cardColor,
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.firmware_info_more_header),
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.primary,
                    modifier = Modifier.padding(start = 8.dp, bottom = 10.dp),
                )

                FullOverviewCard(
                    containerColor = cardColor,
                    onClick = onOpenFullOverview,
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun FullOverviewCard(
    containerColor: Color,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 520f),
        label = "full_overview_scale",
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.firmware_info_full_overview),
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
            )
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right_24dp),
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun FirmwareHeroCard(
    wallpaper: ImageBitmap?,
) {
    val scheme = MaterialTheme.colorScheme
    val heroShape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(heroShape),
        contentAlignment = Alignment.Center,
    ) {
        if (wallpaper != null) {
            Image(
                bitmap = wallpaper,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .blur(
                        radius = BlurRadiusSpec.verticalGradient(
                            startRadius = 10.dp,
                            endRadius = 28.dp,
                        ),
                        edgeTreatment = BlurredEdgeTreatment.Rectangle,
                    ),
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                scheme.primary,
                                scheme.tertiary,
                            ),
                        ),
                    ),
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.22f),
                            Color.Black.copy(alpha = 0.44f),
                        ),
                    ),
                ),
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_pixelos_logo),
                contentDescription = "PixelOS",
                tint = Color.White,
                modifier = Modifier.size(48.dp),
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "PixelOS",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = Color.White,
            )
        }
    }
}

@Composable
private fun FirmwareInfoItemCard(
    title: String,
    summary: String,
    shape: Shape,
    containerColor: Color,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

private fun groupItemShape(index: Int, count: Int): Shape = when {
    count <= 1 -> RoundedCornerShape(24.dp)
    index == 0 -> RoundedCornerShape(
        topStart = 24.dp,
        topEnd = 24.dp,
        bottomStart = 4.dp,
        bottomEnd = 4.dp,
    )
    index == count - 1 -> RoundedCornerShape(
        topStart = 4.dp,
        topEnd = 4.dp,
        bottomStart = 24.dp,
        bottomEnd = 24.dp,
    )
    else -> RoundedCornerShape(4.dp)
}

private fun loadWallpaperBitmap(context: Context): ImageBitmap? = runCatching {
    val drawable = WallpaperManager.getInstance(context).fastDrawable ?: return null
    val w = drawable.intrinsicWidth.coerceIn(1, 512)
    val h = drawable.intrinsicHeight.coerceIn(1, 512)
    drawable.toBitmap(w, h, Bitmap.Config.ARGB_8888).asImageBitmap()
}.getOrNull()
