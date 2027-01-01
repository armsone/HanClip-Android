package com.hanclip.android.core.theme

import android.graphics.drawable.ColorDrawable
import androidx.activity.ComponentActivity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

private fun HanClipPalette.toColorScheme(dark: Boolean): ColorScheme =
    (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = accentSoft,
        onPrimaryContainer = text,
        inversePrimary = primary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = accentSoft,
        onSecondaryContainer = text,
        tertiary = primary,
        onTertiary = onPrimary,
        tertiaryContainer = accentSoft,
        onTertiaryContainer = text,
        background = bg,
        onBackground = text,
        surface = solidPanel,
        onSurface = text,
        surfaceVariant = chip,
        onSurfaceVariant = subText,
        surfaceTint = primary,
        inverseSurface = text,
        inverseOnSurface = bg,
        error = danger,
        onError = onPrimary,
        errorContainer = chip,
        onErrorContainer = danger,
        outline = subText,
        outlineVariant = border,
        surfaceBright = surface,
        surfaceDim = bg,
        surfaceContainerLowest = bg,
        surfaceContainerLow = solidPanel,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = chip
    )

/** 첫 화면을 그리기 전에 저장된 테마의 창 배경과 시스템 바를 적용한다. */
fun ComponentActivity.applyHanClipWindowTheme() {
    HanClipThemeStore.refreshSystemTheme()
    val mode = HanClipThemeStore.load(this)
    val palette = mode.resolvedPalette
    window.setBackgroundDrawable(ColorDrawable(palette.bg.toArgb()))
    window.statusBarColor = android.graphics.Color.TRANSPARENT
    window.navigationBarColor = palette.solidPanel.toArgb()
    WindowCompat.getInsetsController(window, window.decorView).apply {
        isAppearanceLightStatusBars = !mode.isDarkPalette
        isAppearanceLightNavigationBars = !mode.isDarkPalette
    }
}

/** 기기 테마가 바뀌거나 앱으로 돌아올 때 자동 테마를 다시 읽는다. */
@Composable
private fun SystemThemeObserver() {
    LocalConfiguration.current // 기기 설정이 바뀌면 다시 실행한다.
    SideEffect { HanClipThemeStore.refreshSystemTheme() }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) HanClipThemeStore.refreshSystemTheme()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

@Composable
fun HanClipTheme(content: @Composable () -> Unit) {
    SystemThemeObserver()
    val context = LocalContext.current
    val view = LocalView.current
    val mode = HanClipThemeStore.load(context)
    val palette = mode.currentPalette
    val background = palette.bg.toArgb()
    SideEffect {
        (view.context as? ComponentActivity)?.window?.setBackgroundDrawable(ColorDrawable(background))
    }
    MaterialTheme(
        colorScheme = palette.toColorScheme(mode.isDarkPalette),
        typography = HanClipTypography,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(22.dp),
            extraLarge = RoundedCornerShape(28.dp)
        ),
        content = content
    )
}
