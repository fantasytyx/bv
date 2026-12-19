package dev.aaa1115910.bv.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.darkColorScheme
import androidx.tv.material3.lightColorScheme
import dev.aaa1115910.bv.component.FpsMonitor
import dev.aaa1115910.bv.entity.ThemeType
import dev.aaa1115910.bv.util.Prefs
import dev.aaa1115910.bv.util.collectAsStateLazily

private val TvLightColorScheme = lightColorScheme()
private val TvDarkColorScheme = darkColorScheme(border = Color.White)
private val MobileLightColorScheme = androidx.compose.material3.lightColorScheme()
private val MobileDarkColorScheme = androidx.compose.material3.darkColorScheme()
private val DefaultMobileTypography = androidx.compose.material3.Typography()

@Composable
fun BVTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    forceDark: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val fontScale = LocalDensity.current.fontScale
    val view = LocalView.current

    val themeType = if (view.isInEditMode) ThemeType.Auto
    else Prefs.themeTypeFlow.collectAsStateLazily { Prefs.themeType }.value

    val colorSchemeTv = if (forceDark) TvDarkColorScheme else when (themeType) {
        ThemeType.Auto -> if (darkTheme) TvDarkColorScheme else TvLightColorScheme
        ThemeType.Dark -> TvDarkColorScheme
        ThemeType.Light -> TvLightColorScheme
    }
    val colorSchemeCommon = if (forceDark) MobileDarkColorScheme else when (themeType) {
        ThemeType.Auto -> if (darkTheme) MobileDarkColorScheme else MobileLightColorScheme
        ThemeType.Dark -> MobileDarkColorScheme
        ThemeType.Light -> MobileLightColorScheme
    }
    val typographyTv =
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.M) android6AndBelowTypographyTv else tvTypography
    val typographyCommon =
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.M) android6AndBelowTypographyCommon else DefaultMobileTypography

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorSchemeTv.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    val density = if (view.isInEditMode)
        LocalDensity.current.density
    else
        Prefs.densityFlow.collectAsStateLazily { Prefs.density }.value

    val showFps by remember { mutableStateOf(if (!view.isInEditMode) Prefs.showFps else false) }

    MaterialTheme(
        colorScheme = colorSchemeTv,
        typography = typographyTv
    ) {
        androidx.compose.material3.MaterialTheme(
            colorScheme = colorSchemeCommon,
            typography = typographyCommon
        ) {
            CompositionLocalProvider(
                LocalRippleConfiguration provides null,
                LocalDensity provides Density(density = density, fontScale = fontScale)
            ) {
                androidx.compose.material3.Surface(color = Color.Transparent) {
                    Surface(
                        shape = RoundedCornerShape(0.dp),
                    ) {
                        if (showFps) {
                            FpsMonitor {
                                content()
                            }
                        } else {
                            content()
                        }
                    }
                }
            }
        }
    }
}
