package com.hanclip.android.core.theme

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor

data class HanClipPalette(
    val bg: Color,
    val solidPanel: Color,
    val surface: Color,
    val chip: Color,
    val text: Color,
    val subText: Color,
    val primary: Color,
    val onPrimary: Color,
    val accentSoft: Color,
    val border: Color,
    val danger: Color
) {
    val background: Brush get() = SolidColor(bg)
    val panel: Color get() = solidPanel
    val secondary: Color get() = subText
    val onSecondary: Color get() = bg
}

private val LightPalette = HanClipPalette(
    bg = Color(0xFFF7EFE3),
    solidPanel = Color(0xFFFFFAF1),
    surface = Color(0xFFFFFDF8),
    chip = Color(0xFFF0E2CC),
    text = Color(0xFF2A1F16),
    subText = Color(0xFF725B45),
    primary = Color(0xFF9A4A12),
    onPrimary = Color(0xFFFFFFFF),
    accentSoft = Color(0xFFF6DFC0),
    border = Color(0xFFE8D8C0),
    danger = Color(0xFFA3204A)
)

private val NightPalette = HanClipPalette(
    bg = Color(0xFF0C1420),
    solidPanel = Color(0xFF121C2B),
    surface = Color(0xFF162337),
    chip = Color(0xFF1C2D44),
    text = Color(0xFFE3EDF7),
    subText = Color(0xFF8DA2B8),
    primary = Color(0xFF4CC2E6),
    onPrimary = Color(0xFF04202B),
    accentSoft = Color(0xFF12324A),
    border = Color(0xFF20324A),
    danger = Color(0xFFF28B82)
)

private val UltronPalette = HanClipPalette(
    bg = Color(0xFF121316),
    solidPanel = Color(0xFF1A1C20),
    surface = Color(0xFF202328),
    chip = Color(0xFF272A30),
    text = Color(0xFFE6E7EA),
    subText = Color(0xFF8E929B),
    primary = Color(0xFFF2566A),
    onPrimary = Color(0xFF1A0508),
    accentSoft = Color(0xFF3A1A20),
    border = Color(0xFF2B2E34),
    danger = Color(0xFFFF9A9A)
)

/** 병기스타일 테마. 선언 순서가 수동 선택 목록의 순서다. */
enum class HanClipThemeMode(
    val storageValue: String,
    val displayName: String
) {
    Automatic("auto", "자동"),
    Light("light", "라이트"),
    Night("night", "나이트"),
    Ultron("ultron", "울트론");

    /** 짧게 누르기 순환. 자동은 순환 대상이 아니며 첫 동작은 라이트 고정이다. */
    fun nextInCycle(): HanClipThemeMode = when (this) {
        Automatic, Ultron -> Light
        Light -> Night
        Night -> Ultron
    }

    companion object {
        /** 이전 버전의 저장값을 옮긴다. 없거나 알 수 없는 값(폐지된 테마 포함)은 자동이다. */
        fun fromStoredValue(value: String?): HanClipThemeMode =
            entries.firstOrNull { it.storageValue == value }
                ?: when (value) {
                    "friday", "medium", "readableComfort" -> Light
                    "jarvis", "dark" -> Night
                    else -> Automatic
                }
    }
}

/** 기기 OS의 어두운 모드 여부. 앱·화면에 강제한 설정과 섞이지 않게 시스템 리소스에서 읽는다. */
internal fun isSystemNightMode(): Boolean =
    Resources.getSystem().configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
        Configuration.UI_MODE_NIGHT_YES

internal val HanClipThemeMode.isDarkPalette: Boolean
    get() = when (this) {
        HanClipThemeMode.Automatic -> HanClipThemeStore.isSystemDark
        HanClipThemeMode.Light -> false
        HanClipThemeMode.Night, HanClipThemeMode.Ultron -> true
    }

internal val HanClipThemeMode.resolvedPalette: HanClipPalette
    get() = when (this) {
        HanClipThemeMode.Automatic ->
            if (HanClipThemeStore.isSystemDark) NightPalette else LightPalette
        HanClipThemeMode.Light -> LightPalette
        HanClipThemeMode.Night -> NightPalette
        HanClipThemeMode.Ultron -> UltronPalette
    }

val HanClipThemeMode.currentPalette: HanClipPalette
    @Composable get() = resolvedPalette

object HanClipThemeStore {
    private const val PreferencesName = "hanclip_home_theme_preferences"
    private const val ThemeModeKey = "hanClipThemeMode"
    internal var revision by mutableIntStateOf(0)
        private set

    /** 화면을 켜 둔 채 기기 테마가 바뀌면 다시 그리도록 상태로 보관한다. 저장하지 않는다. */
    internal var isSystemDark by mutableStateOf(isSystemNightMode())
        private set

    fun refreshSystemTheme() {
        isSystemDark = isSystemNightMode()
    }

    fun load(context: Context): HanClipThemeMode {
        revision // 선택이 바뀌면 읽은 화면도 다시 그린다.
        val preferences = context.getSharedPreferences(PreferencesName, Context.MODE_PRIVATE)
        val raw = preferences.getString(ThemeModeKey, null)
        val mode = HanClipThemeMode.fromStoredValue(raw)
        if (raw != null && raw != mode.storageValue) {
            preferences.edit().putString(ThemeModeKey, mode.storageValue).apply()
        }
        return mode
    }

    fun save(context: Context, mode: HanClipThemeMode) {
        context.getSharedPreferences(PreferencesName, Context.MODE_PRIVATE)
            .edit()
            .putString(ThemeModeKey, mode.storageValue)
            .apply()
        revision += 1
    }
}
