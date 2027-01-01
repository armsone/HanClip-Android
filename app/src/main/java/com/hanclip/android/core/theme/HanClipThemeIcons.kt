package com.hanclip.android.core.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** 병기스타일 공통 24×24 테마 아이콘. 색은 Icon의 tint를 따른다. */
val HanClipThemeMode.icon: ImageVector
    get() = when (this) {
        HanClipThemeMode.Automatic -> AutomaticIcon
        HanClipThemeMode.Light -> LightIcon
        HanClipThemeMode.Night -> NightIcon
        HanClipThemeMode.Ultron -> UltronIcon
    }

private val AutomaticIcon by lazy {
    themeIcon("auto") {
        line("M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0z")
        fill("M12 4a8 8 0 0 0 0 16z")
    }
}

private val LightIcon by lazy {
    themeIcon("light") {
        line("M12 3l7.8 4.5v9L12 21l-7.8-4.5v-9z")
        fill("M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z")
        line("M12 9V6.5M12 17.5V15M9 12H6.5M17.5 12H15", width = 1.4f)
    }
}

private val NightIcon by lazy {
    themeIcon("night") {
        line(
            "M13.563 3.137A9 9 0 0 1 20.56 14.781" +
                "M18.894 17.785A9 9 0 0 1 5.312 18.022" +
                "M3.543 15.078A9 9 0 0 1 10.129 3.197"
        )
        line("M7 12a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z", width = 1.4f)
        fill("M10.3 12a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0 -3.4 0z")
    }
}

private val UltronIcon by lazy {
    themeIcon("ultron") { line("M6 4v9a6 6 0 0 0 12 0V4") }
}

private fun themeIcon(name: String, paths: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = "HanClipTheme.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(paths).build()

private fun ImageVector.Builder.line(data: String, width: Float = 1.7f) {
    addPath(
        pathData = addPathNodes(data),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    )
}

private fun ImageVector.Builder.fill(data: String) {
    addPath(pathData = addPathNodes(data), fill = SolidColor(Color.Black))
}
