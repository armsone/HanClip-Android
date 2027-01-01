package com.hanclip.android.feature.preview

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.viewinterop.AndroidView
import com.hanclip.android.core.media.ByungkiPlayerPolicy
import com.hanclip.android.core.media.VideoSaveShare
import com.hanclip.android.core.media.MediaImportReader
import com.hanclip.android.core.model.OutputAspectRatio
import com.hanclip.android.core.model.OutputQualityPreset
import com.hanclip.android.core.model.WatermarkSettings
import com.hanclip.android.core.model.ClipItem
import com.hanclip.android.core.model.ClipMediaKind
import com.hanclip.android.core.model.MoviePreset
import com.hanclip.android.core.project.ExportedMovieSummary
import com.hanclip.android.core.project.hanClipCompletionTitle
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import com.hanclip.android.core.theme.HanClipPalette
import com.hanclip.android.core.theme.HanClipThemeStore
import com.hanclip.android.core.theme.HanClipSystemBars
import com.hanclip.android.core.theme.currentPalette
import com.hanclip.android.feature.home.HanClipBrandCapsule
import com.hanclip.android.feature.editor.FullScreenDialogSystemBars
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PreviewMovieSummary(
    val presetTitle: String,
    val clipCount: Int,
    val totalDurationSeconds: Double,
    val outputAspectRatio: OutputAspectRatio?,
    val outputQualityPreset: OutputQualityPreset = OutputQualityPreset.Standard,
    val hasBackgroundMusic: Boolean,
    val watermarkSettings: WatermarkSettings,
    val hasWatermark: Boolean = watermarkSettings.shouldRender,
    val detailStatusKnown: Boolean = true
) {
    companion object {
        fun fromHistory(summary: ExportedMovieSummary): PreviewMovieSummary {
            val hasMusic = summary.hasBackgroundMusic
            val hasWatermark = summary.hasWatermark
            val hasTextOverlay = summary.hasTextOverlay
            val hasLogoOverlay = summary.hasLogoOverlay
            return PreviewMovieSummary(
                presetTitle = hanClipCompletionTitle(summary.title),
                clipCount = summary.clipCount,
                totalDurationSeconds = summary.totalDurationSeconds,
                outputAspectRatio = summary.outputAspectRatio,
                outputQualityPreset = summary.outputQualityPreset ?: OutputQualityPreset.Standard,
                hasBackgroundMusic = hasMusic ?: false,
                watermarkSettings = WatermarkSettings(
                    isEnabled = hasTextOverlay == true,
                    logoEnabled = hasLogoOverlay == true
                ),
                hasWatermark = hasWatermark ?: (hasTextOverlay == true || hasLogoOverlay == true),
                detailStatusKnown = hasMusic != null && hasTextOverlay != null && hasLogoOverlay != null
            )
        }
    }
}

@Composable
fun PreviewRoute(
    exportedVideoUri: Uri?,
    movieSummary: PreviewMovieSummary,
    quickResultClips: List<ClipItem> = emptyList(),
    canReturnToEditor: Boolean = true,
    collectionPlaybackOnly: Boolean = false,
    onEdit: () -> Unit,
    onQuickResultEdited: (List<String>) -> Unit = {},
    onDone: () -> Unit,
    onSavingStateChanged: (Boolean) -> Unit = {},
    onSavedMovie: (Uri) -> Unit
) {
    val context = LocalContext.current
    val palette = HanClipThemeStore.load(context).currentPalette
    HanClipSystemBars(palette.solidPanel)
    var message by remember { mutableStateOf<String?>(null) }
    var showSaveOptions by remember { mutableStateOf(false) }
    var showFullscreenPreview by remember { mutableStateOf(false) }
    var fullscreenStartPositionMs by remember { mutableLongStateOf(0L) }
    var inlinePreviewPlayer by remember { mutableStateOf<Player?>(null) }
    var isSavingVideo by remember { mutableStateOf(false) }
    var pendingMovieFileName by remember { mutableStateOf(VideoSaveShare.newMovieFileName(movieSummary.presetTitle)) }
    var albumName by remember { mutableStateOf("HanClip") }
    var preferredShareUri by remember(exportedVideoUri) { mutableStateOf(exportedVideoUri) }
    var showQuickResultEdit by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(isSavingVideo) {
        onSavingStateChanged(isSavingVideo)
    }
    DisposableEffect(Unit) {
        onDispose {
            onSavingStateChanged(false)
        }
    }

    if (collectionPlaybackOnly && exportedVideoUri != null) {
        FullscreenPreviewDialog(
            uri = exportedVideoUri,
            title = movieSummary.presetTitle,
            loop = false,
            showsLoopControl = false,
            onShare = { runCatching { VideoSaveShare.shareVideo(context, exportedVideoUri) } },
            onClose = onDone
        )
        return
    }

    fun performGallerySave() {
        if (exportedVideoUri == null) {
            message = "저장할 영상이 없습니다."
            return
        }
        isSavingVideo = true
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    VideoSaveShare.saveToGallery(
                        context = context,
                        sourceUri = exportedVideoUri,
                        label = movieSummary.presetTitle,
                        filename = pendingMovieFileName,
                        albumName = albumName
                    )
                }
            }.onSuccess { savedUri ->
                preferredShareUri = savedUri
                onSavedMovie(savedUri)
                message = "저장 완료 · 폰 기본 사진첩의 ${VideoSaveShare.sanitizedAlbumName(albumName)} 앨범에서 확인하고 바로 공유할 수 있습니다."
            }.onFailure {
                message = "폰 기본 사진첩 저장에 실패했습니다. 파일 저장을 선택해 원하는 위치에 다시 저장해 주세요."
            }
            isSavingVideo = false
        }
    }
    val legacyStoragePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            performGallerySave()
        } else {
            message = "기본 사진첩 저장에는 저장 권한이 필요합니다. 권한을 허용하거나 파일 저장을 선택해 주세요."
        }
    }
    val createVideoDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("video/mp4")
    ) { targetUri ->
        if (targetUri == null || exportedVideoUri == null) return@rememberLauncherForActivityResult
        isSavingVideo = true
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    VideoSaveShare.copyToUri(context, exportedVideoUri, targetUri)
                }
            }.onSuccess {
                preferredShareUri = targetUri
                onSavedMovie(targetUri)
                message = "선택한 위치에 개봉했습니다."
            }.onFailure {
                message = "파일 저장에 실패했습니다. 저장 위치 권한을 확인해 주세요."
            }
            isSavingVideo = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.clickable(onClickLabel = "다시 편집", onClick = onEdit)) {
                HanClipBrandCapsule(palette)
            }
            Surface(
                modifier = Modifier.size(58.dp),
                shape = RoundedCornerShape(50),
                color = palette.panel.copy(alpha = palette.panel.alpha * 0.72f),
                border = BorderStroke(
                    1.dp,
                    palette.border.copy(alpha = palette.border.alpha * 0.62f)
                ),
                onClick = onEdit
            ) {
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = if (canReturnToEditor) "다시 편집" else "완성본 목록",
                    tint = palette.primary,
                    modifier = Modifier.padding(16.5.dp)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(18.dp),
                shape = RoundedCornerShape(5.dp),
                color = palette.secondary.copy(alpha = 0.10f)
            ) {
                Icon(
                    Icons.Outlined.SmartDisplay,
                    contentDescription = null,
                    tint = palette.primary.copy(alpha = 0.72f),
                    modifier = Modifier.padding(4.dp)
                )
            }
            Box(Modifier.width(7.dp))
            Text(
                text = "시사회",
                fontSize = 15.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.text.copy(alpha = 0.76f)
            )
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Black,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.38f)),
                    shadowElevation = 8.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (exportedVideoUri != null) {
                            ExportedVideoPlayer(
                                uri = exportedVideoUri,
                                onPlayerChanged = { inlinePreviewPlayer = it }
                            )
                            Surface(
                                onClick = {
                                    inlinePreviewPlayer?.let { player ->
                                        fullscreenStartPositionMs = player.currentPosition
                                        player.pause()
                                    }
                                    showFullscreenPreview = true
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                                    .size(48.dp),
                                shape = RoundedCornerShape(999.dp),
                                color = palette.solidPanel.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.38f)),
                                shadowElevation = 5.dp
                            ) {
                                Icon(
                                    Icons.Outlined.Fullscreen,
                                    contentDescription = "시사회 전체 화면",
                                    tint = palette.text,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.PlayCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.height(72.dp)
                            )
                        }
                    }
                }
                PersistentPreviewProgress(inlinePreviewPlayer, palette)
            }
        }
        PreviewActionRow(
            palette = palette,
            canReturnToEditor = canReturnToEditor,
            canEditQuickResult = quickResultClips.isNotEmpty(),
            onEdit = onEdit,
            onEditQuickResult = { showQuickResultEdit = true },
            onShare = {
                val shareUri = preferredShareUri ?: exportedVideoUri
                if (shareUri == null) {
                    message = "공유할 MP4가 없습니다. 먼저 HanClip 앨범 또는 파일로 저장해 주세요."
                } else {
                    runCatching {
                        VideoSaveShare.shareVideo(context, shareUri)
                    }.onFailure {
                        message = "공유 화면을 열지 못했습니다. 폰 기본 사진첩의 HanClip 앨범에 저장한 뒤 다시 공유해 주세요."
                    }
                }
            },
            onRelease = {
                if (exportedVideoUri == null) {
                    message = "저장할 영상이 없습니다."
                } else {
                    pendingMovieFileName = VideoSaveShare.newMovieFileName(movieSummary.presetTitle)
                    showSaveOptions = true
                }
            }
        )
        message?.let {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.panel,
                border = BorderStroke(1.dp, palette.border)
            ) {
                Text(
                    text = it,
                    modifier = Modifier.padding(12.dp),
                    fontWeight = FontWeight.SemiBold,
                    color = palette.subText
                )
            }
        }
    }
    if (showSaveOptions) {
        SaveOptionsSheet(
            palette = palette,
            albumName = albumName,
            onAlbumNameChange = { albumName = it },
            onDismiss = { showSaveOptions = false },
            onSaveToGallery = {
                showSaveOptions = false
                if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    legacyStoragePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                } else {
                    performGallerySave()
                }
            },
            onSaveToFile = {
                showSaveOptions = false
                createVideoDocumentLauncher.launch(pendingMovieFileName)
            }
        )
    }
    if (showFullscreenPreview && exportedVideoUri != null) {
        FullscreenPreviewDialog(
            uri = exportedVideoUri,
            startPositionMs = fullscreenStartPositionMs,
            onClose = {
                showFullscreenPreview = false
                inlinePreviewPlayer?.play()
            }
        )
    }
    if (showQuickResultEdit) {
        QuickResultEditDialog(
            clips = quickResultClips,
            palette = palette,
            onCancel = { showQuickResultEdit = false },
            onDone = { orderedIds ->
                showQuickResultEdit = false
                onQuickResultEdited(orderedIds)
            }
        )
    }
    if (isSavingVideo) {
        SavingMovieDialog(palette)
    }
}

@Composable
private fun PersistentPreviewProgress(player: Player?, palette: HanClipPalette) {
    var progress by remember(player) { mutableFloatStateOf(0f) }
    LaunchedEffect(player) {
        val activePlayer = player ?: return@LaunchedEffect
        while (true) {
            val duration = activePlayer.duration
            progress = if (duration > 0L) {
                (activePlayer.currentPosition.toFloat() / duration).coerceIn(0f, 1f)
            } else {
                0f
            }
            delay(100L)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .background(palette.text.copy(alpha = 0.22f), RoundedCornerShape(999.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(4.dp)
                .background(palette.primary, RoundedCornerShape(999.dp))
        )
    }
}

@Composable
private fun PreviewSummaryPanel(
    summary: PreviewMovieSummary,
    palette: HanClipPalette
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.panel,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "완성 정보",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.text
                    )
                    Text(
                        text = summary.presetTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.subText
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.chip,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Text(
                        text = if (summary.clipCount > 0) "${summary.clipCount}개 클립" else "클립 없음",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryInfoCell(
                    label = "전체 길이",
                    value = formatPreviewDuration(summary.totalDurationSeconds),
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
                SummaryInfoCell(
                    label = "화면",
                    value = previewAspectRatioText(summary.outputAspectRatio),
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryInfoCell(
                    label = "품질",
                    value = summary.outputQualityPreset.chipTitle,
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
                SummaryInfoCell(
                    label = "형식",
                    value = OutputQualityPreset.ExportFormatDetail,
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryStatusChip(
                    label = when {
                        !summary.detailStatusKnown -> "저장 이력"
                        summary.hasBackgroundMusic -> "음악 적용"
                        else -> "음악 없음"
                    },
                    active = summary.hasBackgroundMusic,
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatusChip(
                    label = previewWatermarkStatusText(summary),
                    active = summary.hasWatermark,
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.chip,
                border = BorderStroke(1.dp, palette.border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Outlined.Photo,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "폰 기본 사진첩의 HanClip 앨범에 저장하면 완성본 목록과 공유에서 바로 이어집니다.",
                        color = palette.subText,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun previewWatermarkStatusText(summary: PreviewMovieSummary): String {
    if (!summary.detailStatusKnown) return "정보 확인"
    val hasText = summary.watermarkSettings.shouldRenderText
    val hasLogo = summary.watermarkSettings.logoEnabled
    return when {
        hasText && hasLogo -> "자막/로고 적용"
        hasText -> "자막 적용"
        hasLogo -> "HanClip 로고"
        else -> "자막/로고 없음"
    }
}

private fun previewAspectRatioText(ratio: OutputAspectRatio?): String {
    return ratio?.let { "${it.title} · ${it.width}x${it.height}" } ?: "자동 원본 비율"
}

@Composable
private fun SummaryInfoCell(
    label: String,
    value: String,
    palette: HanClipPalette,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = palette.chip,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.subText
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = palette.text
            )
        }
    }
}

@Composable
private fun SummaryStatusChip(
    label: String,
    active: Boolean,
    palette: HanClipPalette,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (active) palette.primary.copy(alpha = 0.14f) else palette.chip,
        border = BorderStroke(
            1.dp,
            if (active) palette.primary.copy(alpha = 0.42f) else palette.border
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(8.dp),
                shape = RoundedCornerShape(50),
                color = if (active) palette.primary else palette.subText.copy(alpha = 0.45f)
            ) {}
            Box(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (active) palette.primary else palette.subText
            )
        }
    }
}

private fun formatPreviewDuration(seconds: Double): String {
    val safeSeconds = seconds.coerceAtLeast(0.0)
    val minutes = (safeSeconds / 60).toInt()
    val remainingSeconds = safeSeconds - minutes * 60
    return if (minutes > 0) {
        "%d분 %.1f초".format(minutes, remainingSeconds)
    } else {
        "%.1f초".format(remainingSeconds)
    }
}

@Composable
private fun QuickResultEditDialog(
    clips: List<ClipItem>,
    palette: HanClipPalette,
    onCancel: () -> Unit,
    onDone: (List<String>) -> Unit
) {
    var draft by remember(clips) { mutableStateOf(clips) }
    var selectedIds by remember(clips) { mutableStateOf(emptySet<String>()) }
    var draggedId by remember { mutableStateOf<String?>(null) }
    var dragTranslation by remember { mutableStateOf(Offset.Zero) }
    val dragScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize(),
            shape = RoundedCornerShape(0.dp),
            color = palette.solidPanel,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    // Full-screen Dialog can report a zero navigation inset on some Android devices.
                    // Reserve the gesture area explicitly so the persistent actions never sit below it.
                    .padding(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 92.dp)
                    ,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = onCancel, modifier = Modifier.height(48.dp)) { Text("취소", fontWeight = FontWeight.Bold) }
                    Text("퀵모드 결과", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.text)
                    Button(onClick = { onDone(draft.map(ClipItem::id)) }, modifier = Modifier.height(48.dp)) { Text("완료", fontWeight = FontWeight.Bold) }
                }
                Text("결과 편집", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.text)
                Text(
                    "사진을 선택해 제외하거나, 사진을 길게 눌러 끌어 순서를 바꾸세요.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.subText
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    itemsIndexed(draft, key = { _, clip -> clip.id }) { index, clip ->
                        val selected = clip.id in selectedIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                                .graphicsLayer {
                                    if (draggedId == clip.id) {
                                        translationY = dragTranslation.y
                                        alpha = 0.92f
                                        shadowElevation = 18f
                                    }
                                }
                                .pointerInput(clip.id) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = { point ->
                                            draggedId = clip.id
                                            dragTranslation = Offset.Zero
                                            val item = listState.layoutInfo.visibleItemsInfo
                                                .firstOrNull { it.key == clip.id }
                                        },
                                        onDragEnd = {
                                            draggedId = null
                                            dragTranslation = Offset.Zero
                                        },
                                        onDragCancel = {
                                            draggedId = null
                                            dragTranslation = Offset.Zero
                                        },
                                        onDrag = { _, amount ->
                                            dragTranslation += amount
                                            val layout = listState.layoutInfo
                                            val dragged = layout.visibleItemsInfo.firstOrNull { it.key == clip.id }
                                                ?: return@detectDragGesturesAfterLongPress
                                            val draggedCenter = dragged.offset + dragged.size / 2f + dragTranslation.y
                                            val edge = 96f
                                            when {
                                                draggedCenter < layout.viewportStartOffset + edge ->
                                                    dragScope.launch { listState.scrollBy(-28f) }
                                                draggedCenter > layout.viewportEndOffset - edge ->
                                                    dragScope.launch { listState.scrollBy(28f) }
                                            }
                                            val target = layout.visibleItemsInfo.minByOrNull { item ->
                                                kotlin.math.abs(item.offset + item.size / 2f - draggedCenter)
                                            } ?: return@detectDragGesturesAfterLongPress
                                            val from = draft.indexOfFirst { it.id == clip.id }
                                            if (from >= 0 && target.index != from && target.index in draft.indices) {
                                                // Reordering changes the item's layout offset. Compensate by that
                                                // distance so the dragged thumbnail remains under the finger and
                                                // the same long-press can cross any number of rows.
                                                val layoutDisplacement = target.offset - dragged.offset
                                                dragTranslation = dragTranslation.copy(
                                                    y = dragTranslation.y - layoutDisplacement
                                                )
                                                draft = draft.toMutableList().also { list ->
                                                    list.add(target.index, list.removeAt(from))
                                                }
                                            }
                                        }
                                    )
                                }
                                .clickable {
                                    selectedIds = if (clip.id in selectedIds) {
                                        selectedIds - clip.id
                                    } else {
                                        selectedIds + clip.id
                                    }
                                }
                                .background(if (selected) palette.primary.copy(alpha = 0.14f) else palette.solidPanel, RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(if (selected) "✓" else "○", style = MaterialTheme.typography.headlineMedium, color = if (selected) palette.primary else palette.subText)
                            Box(modifier = Modifier.size(60.dp)) { QuickResultThumbnail(clip = clip, palette = palette) }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("사진 ${index + 1}", fontWeight = FontWeight.Bold, color = palette.text)
                                Text(if (clip.mediaKind.name == "Video") "동영상 클립" else "사진 클립", style = MaterialTheme.typography.bodySmall, color = palette.subText)
                            }
                            Text("☰", style = MaterialTheme.typography.headlineSmall, color = palette.subText)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (selectedIds.isNotEmpty()) {
                                draft = draft.filterNot { it.id in selectedIds }
                                selectedIds = emptySet()
                            }
                        },
                        enabled = selectedIds.isNotEmpty() && draft.size > selectedIds.size,
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) { Text(if (selectedIds.isEmpty()) "제외할 사진 선택" else "선택 ${selectedIds.size}장 제외", fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = { onDone(draft.map(ClipItem::id)) },
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) { Text("✓  편집 완료", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun QuickResultThumbnail(clip: ClipItem, palette: HanClipPalette) {
    val context = LocalContext.current
    val thumbnail by produceState<android.graphics.Bitmap?>(
        initialValue = null,
        clip.id,
        clip.thumbnailUri,
        clip.sourceUri,
        clip.mediaKind
    ) {
        val uri = clip.thumbnailUri ?: clip.sourceUri
        val kind = if (clip.thumbnailUri != null) ClipMediaKind.Photo else clip.mediaKind
        value = if (uri.scheme == "sample") null else MediaImportReader.loadThumbnailBitmap(context, uri, kind)
    }
    Box(
        modifier = Modifier
            .size(84.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.chip),
        contentAlignment = Alignment.Center
    ) {
        thumbnail?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } ?: Icon(
            imageVector = if (clip.mediaKind == ClipMediaKind.Video) Icons.Outlined.VideoFile else Icons.Outlined.Photo,
            contentDescription = null,
            tint = palette.primary,
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
private fun PreviewActionRow(
    palette: HanClipPalette,
    canReturnToEditor: Boolean,
    canEditQuickResult: Boolean,
    onEdit: () -> Unit,
    onEditQuickResult: () -> Unit,
    onShare: () -> Unit,
    onRelease: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = if (canEditQuickResult) onEditQuickResult else onEdit,
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.secondary.copy(alpha = 0.10f),
                contentColor = palette.text
            )
        ) {
            Icon(
                if (canEditQuickResult) Icons.Outlined.Edit
                else if (canReturnToEditor) Icons.Outlined.ChevronLeft else Icons.Outlined.Home,
                contentDescription = null
            )
            Text(
                if (canEditQuickResult) "사진 편집"
                else if (canReturnToEditor) "다시 편집" else "완성본 목록",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Surface(
            onClick = onShare,
            modifier = Modifier.width(54.dp).height(48.dp),
            shape = RoundedCornerShape(50),
            color = palette.secondary.copy(alpha = 0.10f)
        ) {
            Icon(
                Icons.Outlined.IosShare,
                contentDescription = "공유하기",
                tint = palette.text,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 15.dp)
            )
        }
        Button(
            onClick = onRelease,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .background(
                    Brush.linearGradient(
                        listOf(palette.primary, palette.secondary.copy(alpha = 0.82f))
                    ),
                    RoundedCornerShape(50)
                ),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = palette.onPrimary
            )
        ) {
            Icon(Icons.Outlined.Download, contentDescription = null)
            Text("개봉하기", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SaveOptionsSheet(
    palette: HanClipPalette,
    albumName: String,
    onAlbumNameChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSaveToGallery: () -> Unit,
    onSaveToFile: () -> Unit
) {
    var downwardDragPx by remember { mutableFloatStateOf(0f) }
    val dismissThresholdPx = with(LocalDensity.current) { 60.dp.toPx() }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .graphicsLayer { translationY = downwardDragPx }
                .pointerInput(onDismiss, dismissThresholdPx) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { change, amount ->
                            if (amount > 0f || downwardDragPx > 0f) {
                                change.consume()
                                downwardDragPx = (downwardDragPx + amount).coerceAtLeast(0f)
                            }
                        },
                        onDragEnd = {
                            if (downwardDragPx >= dismissThresholdPx) onDismiss()
                            downwardDragPx = 0f
                        },
                        onDragCancel = { downwardDragPx = 0f }
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.clickable(onClickLabel = "개봉 화면 닫기", onClick = onDismiss)) {
                        HanClipBrandCapsule(palette)
                    }
                    Surface(
                        modifier = Modifier.size(58.dp),
                        shape = RoundedCornerShape(50),
                        color = palette.panel.copy(alpha = palette.panel.alpha * 0.72f),
                        border = BorderStroke(
                            1.dp,
                            palette.border.copy(alpha = palette.border.alpha * 0.62f)
                        ),
                        onClick = onDismiss
                    ) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "취소",
                            tint = palette.primary,
                            modifier = Modifier.padding(16.5.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(18.dp),
                        shape = RoundedCornerShape(5.dp),
                        color = palette.secondary.copy(alpha = 0.10f)
                    ) {
                        Icon(
                            Icons.Outlined.Download,
                            contentDescription = null,
                            tint = palette.primary.copy(alpha = 0.72f),
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                    Box(Modifier.width(7.dp))
                    Text(
                        "개봉",
                        color = palette.text.copy(alpha = 0.76f),
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(30.dp),
                            color = palette.solidPanel.copy(alpha = 0.98f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.52f)),
                            shadowElevation = 12.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    color = palette.panel,
                                    border = BorderStroke(
                                        1.dp,
                                        palette.primary.copy(alpha = 0.16f)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Button(
                                            onClick = onSaveToGallery,
                                            modifier = Modifier.fillMaxWidth().height(56.dp),
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = palette.primary,
                                                contentColor = palette.onPrimary
                                            )
                                        ) {
                                            Icon(Icons.Outlined.Photo, contentDescription = null)
                                            Text(
                                                "사진 앱으로 개봉",
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                "앨범",
                                                color = palette.subText,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            OutlinedTextField(
                                                value = albumName,
                                                onValueChange = onAlbumNameChange,
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                placeholder = { Text("앨범명") },
                                                shape = RoundedCornerShape(16.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedContainerColor = palette.solidPanel.copy(alpha = 0.28f),
                                                    unfocusedContainerColor = palette.solidPanel.copy(alpha = 0.28f),
                                                    focusedBorderColor = palette.primary.copy(alpha = 0.14f),
                                                    unfocusedBorderColor = palette.primary.copy(alpha = 0.14f)
                                                ),
                                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth().height(84.dp),
                                    shape = RoundedCornerShape(22.dp),
                                    color = palette.secondary.copy(alpha = 0.07f),
                                    border = BorderStroke(
                                        1.dp,
                                        palette.secondary.copy(alpha = 0.12f)
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        OutlinedButton(
                                            onClick = onSaveToFile,
                                            modifier = Modifier.fillMaxWidth().height(50.dp),
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(
                                                1.dp,
                                                palette.secondary.copy(alpha = 0.20f)
                                            ),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = palette.secondary.copy(alpha = 0.10f),
                                                contentColor = palette.text
                                            )
                                        ) {
                                            Icon(Icons.Outlined.FolderOpen, contentDescription = null)
                                            Text(
                                                "파일 앱으로 개봉",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.width(146.dp).height(48.dp),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(
                                1.dp,
                                palette.secondary.copy(alpha = 0.18f)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = palette.secondary.copy(alpha = 0.10f),
                                contentColor = palette.subText
                            )
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = null)
                            Text("취소", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SaveFileNameNote(
    fileName: String,
    palette: HanClipPalette
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.panel,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "저장 파일명",
                color = palette.subText,
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = fileName,
                color = palette.text,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SaveFormatNote(palette: HanClipPalette) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.chip,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.panel,
                border = BorderStroke(1.dp, palette.border)
            ) {
                Icon(
                    imageVector = Icons.Outlined.VideoFile,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.padding(9.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "저장 형식 · 공유 호환",
                    color = palette.text,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = "${OutputQualityPreset.ExportFormatDetail} · Android/iPhone 모두 재생 가능",
                    color = palette.subText,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun SaveDestinationCard(
    title: String,
    badge: String,
    body: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    palette: HanClipPalette,
    primary: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (primary) palette.primary else palette.panel,
        border = BorderStroke(1.dp, if (primary) palette.primary else palette.border),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (primary) palette.onPrimary.copy(alpha = 0.16f) else palette.chip,
                border = BorderStroke(
                    1.dp,
                    if (primary) palette.onPrimary.copy(alpha = 0.22f) else palette.border
                )
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (primary) palette.onPrimary else palette.primary,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        color = if (primary) palette.onPrimary else palette.text,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (primary) palette.onPrimary.copy(alpha = 0.18f) else palette.chip,
                        border = BorderStroke(
                            1.dp,
                            if (primary) palette.onPrimary.copy(alpha = 0.24f) else palette.border
                        )
                    ) {
                        Text(
                            text = badge,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            color = if (primary) palette.onPrimary else palette.primary,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Text(
                    text = body,
                    color = if (primary) palette.onPrimary.copy(alpha = 0.82f) else palette.subText,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

private enum class FullscreenDragMode {
    HorizontalScrub,
    Volume,
    DownwardDismiss
}

@OptIn(UnstableApi::class, ExperimentalFoundationApi::class)
@Composable
internal fun FullscreenPreviewDialog(
    uri: Uri,
    title: String? = null,
    startPositionMs: Long = 0L,
    loop: Boolean = true,
    showsLoopControl: Boolean = true,
    onShare: (() -> Unit)? = null,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    val player = remember(uri, startPositionMs) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            seekTo(startPositionMs.coerceAtLeast(0L))
            playWhenReady = true
            prepare()
        }
    }
    // Standard loop on default persist across entries
    var isLooping by remember { mutableStateOf(ByungkiPlayerPolicy.getVideoRepeat(context)) }
    // Video aspect: fit default / fill persist (NO automatic landscape fill)
    var isFillMode by remember {
        mutableStateOf(ByungkiPlayerPolicy.getVideoAspect(context).equals("fill", ignoreCase = true))
    }
    var verticalDragPx by remember { mutableFloatStateOf(0f) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var zoomOffset by remember { mutableStateOf(Offset.Zero) }
    var areControlsVisible by remember { mutableStateOf(true) }
    var isPlayerPlaying by remember { mutableStateOf(false) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }
    var isScrubbing by remember { mutableStateOf(false) }
    var dragPreviewPositionMs by remember { mutableStateOf<Long?>(null) }
    var dragPreviewVolumePercent by remember { mutableStateOf<Int?>(null) }
    var zoomPreviewScale by remember { mutableStateOf<Float?>(null) }
    val looping by rememberUpdatedState(isLooping)
    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { ByungkiPlayerPolicy.DOWNWARD_DISMISS_DISTANCE_DP.dp.toPx() }
    val startSlopPx = with(density) { ByungkiPlayerPolicy.GESTURE_START_SLOP_DP.dp.toPx() }
    val volumeFullRangePx = with(density) { ByungkiPlayerPolicy.VOLUME_FULL_RANGE_LOGICAL_DP.dp.toPx() }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                isPlayerPlaying = isPlaying
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when {
                    playbackState == Player.STATE_BUFFERING -> areControlsVisible = true
                    playbackState == Player.STATE_ENDED && !looping -> areControlsVisible = true
                }
            }
        }
        player.addListener(listener)
        isPlayerPlaying = player.isPlaying
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }
    DisposableEffect(lifecycleOwner, player) {
        var shouldResumeAfterStop = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    shouldResumeAfterStop = player.playWhenReady
                    player.pause()
                }
                Lifecycle.Event.ON_START -> {
                    if (shouldResumeAfterStop) {
                        shouldResumeAfterStop = false
                        player.play()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    DisposableEffect(context) {
        val activity = context.findActivity()
        val previousOrientation = activity?.requestedOrientation
        val isPhone = context.resources.configuration.smallestScreenWidthDp < 600
        if (activity != null && isPhone) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
        }
        onDispose {
            if (activity != null && isPhone && previousOrientation != null) {
                activity.requestedOrientation = previousOrientation
            }
        }
    }
    SideEffect {
        player.repeatMode = if (isLooping) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }
    // 2.5sec autohide: playing and idle only
    LaunchedEffect(areControlsVisible, zoomScale, isPlayerPlaying, isScrubbing) {
        if (areControlsVisible && zoomScale <= 1f + ByungkiPlayerPolicy.ZOOM_RESET_EPSILON && isPlayerPlaying && !isScrubbing) {
            delay(ByungkiPlayerPolicy.CONTROLS_HIDE_DELAY_MS)
            if (isPlayerPlaying && !isScrubbing) areControlsVisible = false
        }
    }
    LaunchedEffect(zoomPreviewScale) {
        if (zoomPreviewScale == null) return@LaunchedEffect
        delay(500L)
        zoomPreviewScale = null
    }
    LaunchedEffect(player) {
        while (true) {
            val durationMs = player.duration
            if (!isScrubbing) playbackProgress = if (durationMs > 0L) {
                (player.currentPosition.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            delay(100)
        }
    }
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        FullScreenDialogSystemBars(
            background = Color.Black,
            navigationBackground = Color.Black,
            hideSystemBars = true
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .graphicsLayer {
                    translationY = verticalDragPx
                    alpha = (1f - verticalDragPx / (dismissThresholdPx * 3f))
                        .coerceIn(0.72f, 1f)
                }
                .pointerInput(dismissThresholdPx, zoomScale) {
                    var dragMode: FullscreenDragMode? = null
                    var totalDrag = Offset.Zero
                    var dragStartPositionMs = 0L
                    var dragStartVolume = 0
                    detectDragGestures(
                        onDragStart = {
                            dragMode = null
                            totalDrag = Offset.Zero
                            dragStartPositionMs = player.currentPosition
                            dragStartVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                        },
                        onDrag = { change, dragAmount ->
                            // Modes lock through drag; zoomed drag priority
                            if (zoomScale > 1f + ByungkiPlayerPolicy.ZOOM_RESET_EPSILON) return@detectDragGestures
                            change.consume()
                            totalDrag += dragAmount
                            if (dragMode == null) {
                                if (totalDrag.getDistance() >= startSlopPx) {
                                    dragMode = when {
                                        abs(totalDrag.x) >= abs(totalDrag.y) -> FullscreenDragMode.HorizontalScrub
                                        totalDrag.y < 0f -> FullscreenDragMode.Volume // Upward first: volume mode locked
                                        else -> FullscreenDragMode.DownwardDismiss // Downward first: dismiss mode locked
                                    }
                                }
                            }
                            when (dragMode) {
                                FullscreenDragMode.HorizontalScrub -> {
                                    val durationMs = player.duration
                                    if (durationMs > 0L) {
                                        val deltaMs = (totalDrag.x / size.width.coerceAtLeast(1)) * durationMs
                                        val targetMs = (dragStartPositionMs + deltaMs.toLong())
                                            .coerceIn(0L, durationMs)
                                        player.seekTo(targetMs)
                                        dragPreviewPositionMs = targetMs
                                    }
                                    verticalDragPx = 0f
                                }
                                FullscreenDragMode.Volume -> {
                                    val maximumVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                    // 360dp volume full range; upward increases, downward decreases, never dismiss
                                    val volumeFraction = (-totalDrag.y / volumeFullRangePx)
                                    val target = (dragStartVolume + (volumeFraction * maximumVolume).roundToInt())
                                        .coerceIn(0, maximumVolume)
                                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                                    dragPreviewVolumePercent = if (maximumVolume > 0) {
                                        (target * 100f / maximumVolume).roundToInt()
                                    } else {
                                        0
                                    }
                                    verticalDragPx = 0f
                                }
                                FullscreenDragMode.DownwardDismiss -> {
                                    verticalDragPx = totalDrag.y.coerceAtLeast(0f)
                                }
                                else -> Unit
                            }
                            areControlsVisible = true
                        },
                        onDragEnd = {
                            if (dragMode == FullscreenDragMode.DownwardDismiss &&
                                verticalDragPx >= dismissThresholdPx
                            ) onClose()
                            else verticalDragPx = 0f
                            dragMode = null
                            dragPreviewPositionMs = null
                            dragPreviewVolumePercent = null
                        },
                        onDragCancel = {
                            dragMode = null
                            verticalDragPx = 0f
                            dragPreviewPositionMs = null
                            dragPreviewVolumePercent = null
                        }
                    )
                }
        ) {
            val viewportWidthPx = with(LocalDensity.current) {
                maxWidth.toPx()
            }
            val viewportHeightPx = with(LocalDensity.current) {
                maxHeight.toPx()
            }
            fun clampZoomOffset(offset: Offset, scale: Float): Offset {
                val maximumX = viewportWidthPx * (scale - 1f).coerceAtLeast(0f) / 2f
                val maximumY = viewportHeightPx * (scale - 1f).coerceAtLeast(0f) / 2f
                return Offset(
                    x = offset.x.coerceIn(-maximumX, maximumX),
                    y = offset.y.coerceIn(-maximumY, maximumY)
                )
            }
            val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
                val newScale = (zoomScale * zoomChange).coerceIn(ByungkiPlayerPolicy.VIDEO_MIN_ZOOM, ByungkiPlayerPolicy.VIDEO_MAX_ZOOM)
                zoomScale = newScale
                if (abs(zoomChange - 1f) > ByungkiPlayerPolicy.ZOOM_RESET_EPSILON) zoomPreviewScale = newScale
                zoomOffset = if (newScale <= 1f + ByungkiPlayerPolicy.ZOOM_RESET_EPSILON) Offset.Zero else {
                    clampZoomOffset(zoomOffset + panChange, newScale)
                }
                verticalDragPx = 0f
                areControlsVisible = true
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics {
                            contentDescription = "한클립 동영상 플레이어"
                            customActions = listOf(
                                CustomAccessibilityAction("10초 앞으로") {
                                    player.seekTo(
                                        (player.currentPosition + 10_000L)
                                            .coerceAtMost(player.duration.coerceAtLeast(0L))
                                    )
                                    true
                                },
                                CustomAccessibilityAction("10초 뒤로") {
                                    player.seekTo((player.currentPosition - 10_000L).coerceAtLeast(0L))
                                    true
                                },
                                CustomAccessibilityAction("화면 크기 초기화") {
                                    zoomScale = 1f
                                    zoomOffset = Offset.Zero
                                    true
                                }
                            )
                        }
                        .graphicsLayer {
                            scaleX = zoomScale
                            scaleY = zoomScale
                            translationX = zoomOffset.x
                            translationY = zoomOffset.y
                            clip = true
                        }
                        .transformable(state = transformableState)
                        .pointerInput(zoomScale, areControlsVisible) {
                            detectTapGestures(
                                onDoubleTap = {
                                    // double tap reset zoom/pan only, never seek or toggleplay
                                    if (abs(zoomScale - 1f) > ByungkiPlayerPolicy.ZOOM_RESET_EPSILON || zoomOffset != Offset.Zero) {
                                        zoomScale = 1f
                                        zoomOffset = Offset.Zero
                                    }
                                    areControlsVisible = true
                                },
                                onTap = {
                                    // hidden -> first tap reveal only; visible -> playpause toggle
                                    if (!areControlsVisible) {
                                        areControlsVisible = true
                                    } else {
                                        when (
                                            fullscreenPlaybackTapAction(
                                                isPlaying = player.isPlaying,
                                                hasEnded = player.playbackState == Player.STATE_ENDED
                                            )
                                        ) {
                                            FullscreenPlaybackTapAction.Pause -> player.pause()
                                            FullscreenPlaybackTapAction.Play -> player.play()
                                            FullscreenPlaybackTapAction.ReplayFromStart -> {
                                                player.seekTo(0L)
                                                player.play()
                                            }
                                        }
                                        areControlsVisible = true
                                    }
                                }
                            )
                        }
                ) {
                    ExportedVideoPlayerView(
                        player = player,
                        resizeMode = if (isFillMode) {
                            AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        } else {
                            AspectRatioFrameLayout.RESIZE_MODE_FIT
                        },
                        useController = false
                    )
                }
                val gesturePreviewText = when {
                    dragPreviewPositionMs != null -> formatPlaybackPosition(dragPreviewPositionMs!!)
                    dragPreviewVolumePercent != null -> "${dragPreviewVolumePercent}% (기기 음량 단계에 맞춰 조절됩니다)"
                    zoomPreviewScale != null && abs(zoomPreviewScale!! - 1f) > ByungkiPlayerPolicy.ZOOM_RESET_EPSILON ->
                        "%.1f×".format(zoomPreviewScale)
                    else -> null
                }
                gesturePreviewText?.let { previewText ->
                    Surface(
                        modifier = Modifier.align(Alignment.Center),
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.66f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                    ) {
                        Text(
                            previewText,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                // Controls overlay - opacity 0 when hidden, not hit-testable
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .graphicsLayer {
                            alpha = if (areControlsVisible) 1f else 0f
                        }
                ) {
                    if (areControlsVisible) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FullscreenCircleButton(
                                onClick = onClose,
                                contentDescription = title?.takeIf(String::isNotBlank)
                                    ?.let { "$it ${ByungkiPlayerPolicy.LABEL_CLOSE}" } ?: ByungkiPlayerPolicy.LABEL_CLOSE
                            ) {
                                Icon(
                                    Icons.Outlined.Close,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(ByungkiPlayerPolicy.ICON_SIZE_DP.dp)
                                )
                            }
                            title?.takeIf(String::isNotBlank)?.let { safeTitle ->
                                Text(
                                    text = safeTitle,
                                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                                    color = Color.White,
                                    fontSize = ByungkiPlayerPolicy.TITLE_TEXT_SP.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } ?: Spacer(Modifier.weight(1f))
                            if (onShare != null) {
                                FullscreenCircleButton(
                                    onClick = onShare,
                                    contentDescription = ByungkiPlayerPolicy.LABEL_SHARE
                                ) {
                                    Icon(
                                        Icons.Outlined.IosShare,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(ByungkiPlayerPolicy.ICON_SIZE_DP.dp)
                                    )
                                }
                            }
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val currentPosMs = (player.duration * playbackProgress).toLong()
                                Text(
                                    text = "${formatPlaybackPosition(currentPosMs)} / ${formatPlaybackPosition(player.duration)}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = ByungkiPlayerPolicy.SECONDARY_TEXT_SP.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Slider(
                                    value = playbackProgress,
                                    onValueChange = { value ->
                                        isScrubbing = true
                                        playbackProgress = value
                                        areControlsVisible = true
                                    },
                                    onValueChangeFinished = {
                                        val durationMs = player.duration
                                        if (durationMs > 0L) {
                                            player.seekTo((durationMs * playbackProgress).toLong())
                                        }
                                        isScrubbing = false
                                    },
                                    enabled = player.duration > 0L,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FullscreenCircleButton(
                                    onClick = {
                                        if (player.isPlaying) player.pause() else player.play()
                                        areControlsVisible = true
                                    },
                                    contentDescription = if (isPlayerPlaying) ByungkiPlayerPolicy.LABEL_PAUSE else ByungkiPlayerPolicy.LABEL_PLAY
                                ) {
                                    Icon(
                                        if (isPlayerPlaying) Icons.Outlined.PauseCircle else Icons.Outlined.PlayCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(ByungkiPlayerPolicy.ICON_SIZE_DP.dp)
                                    )
                                }
                                if (showsLoopControl) {
                                    FullscreenCircleButton(
                                        onClick = {
                                            isLooping = !isLooping
                                            ByungkiPlayerPolicy.setVideoRepeat(context, isLooping)
                                            areControlsVisible = true
                                        },
                                        active = isLooping,
                                        contentDescription = if (isLooping) "반복 재생 끄기" else "반복 재생 켜기"
                                    ) {
                                        Icon(
                                            Icons.Outlined.Repeat,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(ByungkiPlayerPolicy.ICON_SIZE_DP.dp)
                                        )
                                    }
                                }
                                FullscreenCircleButton(
                                    onClick = {
                                        isFillMode = !isFillMode
                                        ByungkiPlayerPolicy.setVideoAspect(context, if (isFillMode) "fill" else "fit")
                                        areControlsVisible = true
                                    },
                                    active = isFillMode,
                                    contentDescription = if (isFillMode) ByungkiPlayerPolicy.LABEL_FIT else ByungkiPlayerPolicy.LABEL_FILL
                                ) {
                                    Icon(
                                        if (isFillMode) Icons.Outlined.FullscreenExit else Icons.Outlined.Fullscreen,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(ByungkiPlayerPolicy.ICON_SIZE_DP.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                if (!areControlsVisible) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(Color.White.copy(alpha = 0.22f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(playbackProgress)
                                .height(2.dp)
                                .background(Color.White.copy(alpha = 0.92f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FullscreenCircleButton(
    onClick: () -> Unit,
    contentDescription: String,
    active: Boolean? = null,
    icon: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(ByungkiPlayerPolicy.BUTTON_TOUCH_TARGET_DP.dp)
            .semantics {
                this.contentDescription = contentDescription
                active?.let { selected = it }
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.size(ByungkiPlayerPolicy.BUTTON_VISUAL_DP.dp),
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = if (active == true) 0.65f else 0.45f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = if (active == true) 0.55f else 0.35f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                icon()
            }
        }
    }
}

internal enum class FullscreenPlaybackTapAction {
    Pause,
    Play,
    ReplayFromStart
}

internal const val FullscreenControlsHideDelayMillis = 2_500L

internal fun fullscreenPlaybackTapAction(
    isPlaying: Boolean,
    hasEnded: Boolean
): FullscreenPlaybackTapAction = when {
    isPlaying -> FullscreenPlaybackTapAction.Pause
    hasEnded -> FullscreenPlaybackTapAction.ReplayFromStart
    else -> FullscreenPlaybackTapAction.Play
}

internal fun shouldShowFullscreenAspectToggle(
    viewportWidth: Float,
    viewportHeight: Float
): Boolean = viewportWidth > 0f && viewportHeight > 0f

private fun formatPlaybackPosition(positionMs: Long): String {
    val totalSeconds = (positionMs.coerceAtLeast(0L) / 1_000L)
    return "%d:%02d".format(totalSeconds / 60L, totalSeconds % 60L)
}

@Composable
private fun SavingMovieDialog(palette: HanClipPalette) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.solidPanel,
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CircularProgressIndicator(
                    color = palette.primary,
                    trackColor = palette.chip
                )
                Text(
                    text = "완성본을 저장하는 중...",
                    color = palette.text,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "MP4 영상을 폰 기본 사진첩의 HanClip 앨범 또는 선택한 파일 위치에 저장하고 있습니다. 저장 후 바로 공유할 수 있습니다.",
                    color = palette.subText,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun ExportedVideoPlayer(
    uri: Uri,
    onPlayerChanged: (Player?) -> Unit = {}
) {
    ExportedVideoPlayer(
        uri = uri,
        repeatMode = Player.REPEAT_MODE_OFF,
        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT,
        onPlayerChanged = onPlayerChanged
    )
}

@OptIn(UnstableApi::class)
@Composable
private fun ExportedVideoPlayer(
    uri: Uri,
    repeatMode: Int,
    resizeMode: Int,
    onPlayerChanged: (Player?) -> Unit = {}
) {
    val context = LocalContext.current
    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            this.repeatMode = repeatMode
            playWhenReady = true
            prepare()
        }
    }
    player.repeatMode = repeatMode
    DisposableEffect(player) {
        onPlayerChanged(player)
        onDispose {
            onPlayerChanged(null)
            player.release()
        }
    }
    ExportedVideoPlayerView(player = player, resizeMode = resizeMode)
}

@OptIn(UnstableApi::class)
@Composable
private fun ExportedVideoPlayerView(
    player: Player,
    resizeMode: Int,
    useController: Boolean = true
) {
    AndroidView(
        factory = { viewContext ->
            PlayerView(viewContext).apply {
                this.player = player
                contentDescription = "시사회 재생 또는 일시정지"
                this.useController = useController
                controllerShowTimeoutMs = FullscreenControlsHideDelayMillis.toInt()
                this.resizeMode = resizeMode
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        update = { view ->
            view.player = player
            view.resizeMode = resizeMode
            view.useController = useController
            view.controllerShowTimeoutMs = FullscreenControlsHideDelayMillis.toInt()
        },
        modifier = Modifier.fillMaxSize()
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
