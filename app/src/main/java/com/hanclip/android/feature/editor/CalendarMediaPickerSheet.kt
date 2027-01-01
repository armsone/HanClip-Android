package com.hanclip.android.feature.editor

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.annotation.OptIn as AndroidXOptIn
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.MotionPhotosOn
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick as semanticsOnClick
import androidx.compose.ui.semantics.onLongClick as semanticsOnLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.hanclip.android.core.media.MediaImportReader
import com.hanclip.android.core.model.ClipMediaKind
import com.hanclip.android.core.theme.HanClipPalette
import com.hanclip.android.core.safety.steppedMediaColumnCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun CalendarMediaPickerSheet(
    title: String = "사진첩 날짜별",
    palette: HanClipPalette,
    initialSelectedUris: List<Uri> = emptyList(),
    navigationBarPadding: Dp = 0.dp,
    onDismiss: () -> Unit,
    onImport: (selectedUris: List<Uri>, deselectionScopeUris: Set<Uri>) -> Unit
) {
    FullScreenDialogSystemBars(palette.solidPanel)
    val context = LocalContext.current
    var pickerMode by rememberSaveable(title, saver = MediaPickerModeStateSaver) {
        when (title) {
            "기본 사진첩",
            "사진첩 전체" -> mutableStateOf(MediaPickerSheetMode.Recent)
            "영상만" -> mutableStateOf(MediaPickerSheetMode.Videos)
            else -> mutableStateOf(MediaPickerSheetMode.Calendar)
        }
    }
    var visibleMonth by rememberSaveable(saver = YearMonthStateSaver) {
        mutableStateOf(YearMonth.now())
    }
    var selectedDates by rememberSaveable(saver = LocalDateSetStateSaver) {
        mutableStateOf(setOf(LocalDate.now()))
    }
    var selectedUris by rememberSaveable(title, initialSelectedUris, saver = UriListStateSaver) {
        mutableStateOf(
            if (pickerMode == MediaPickerSheetMode.Recent) {
                initialSelectedUris.distinctBy(Uri::toString)
            } else {
                emptyList()
            }
        )
    }
    var hasAppliedInitialSelection by rememberSaveable(title) {
        mutableStateOf(pickerMode == MediaPickerSheetMode.Recent)
    }
    var recentScopeUris by rememberSaveable(title, saver = UriSetStateSaver) {
        mutableStateOf(emptySet())
    }
    var recentKnownItems by remember(title) {
        mutableStateOf<Map<Uri, CalendarMediaItem>>(emptyMap())
    }
    var pendingRecentScrollDate by rememberSaveable(title, saver = NullableLocalDateStateSaver) {
        mutableStateOf(null)
    }
    var isTodaySelectionArmed by rememberSaveable(title) { mutableStateOf(false) }
    var isMediaDragActive by remember { mutableStateOf(false) }
    var pendingBulkImportUris by remember { mutableStateOf<List<Uri>?>(null) }
    val coroutineScope = rememberCoroutineScope()
    var sortOrder by rememberSaveable(saver = MediaSortOrderStateSaver) {
        mutableStateOf(MediaSortOrder.TakenOldest)
    }
    var recentFilter by rememberSaveable(saver = RecentMediaFilterStateSaver) {
        mutableStateOf(RecentMediaFilter.All)
    }
    var recentFilterBeforeDuration by rememberSaveable(saver = RecentMediaFilterStateSaver) {
        mutableStateOf(RecentMediaFilter.All)
    }
    var videoDurationFilter by rememberSaveable(saver = VideoDurationFilterStateSaver) {
        mutableStateOf(null)
    }
    var showVideoDurationFilter by rememberSaveable { mutableStateOf(false) }
    val loadedMonthItems by produceState<Pair<YearMonth, List<CalendarMediaItem>>?>(
        null,
        visibleMonth,
        pickerMode
    ) {
        val initialItems = if (pickerMode == MediaPickerSheetMode.Recent) {
            CalendarMediaRepository.loadAll(context)
        } else {
            CalendarMediaRepository.loadMonth(context, visibleMonth)
        }
        value = visibleMonth to initialItems
        val photoBatches = initialItems
            .filter { it.kind == ClipMediaKind.Photo }
            .chunked(12)
        val motionUris = mutableSetOf<Uri>()
        photoBatches.forEachIndexed { batchIndex, batch ->
            motionUris += CalendarMediaRepository.findMotionPhotoUris(context, batch)
            val shouldPublish = batchIndex == 0 || batchIndex == photoBatches.lastIndex
            if (shouldPublish && motionUris.isNotEmpty()) {
                value = visibleMonth to initialItems.map { item ->
                    if (item.uri in motionUris) item.copy(kind = ClipMediaKind.LivePhoto) else item
                }
            }
        }
    }
    val monthItems = loadedMonthItems
        ?.takeIf { (loadedMonth) -> loadedMonth == visibleMonth }
        ?.second
        .orEmpty()
    val itemsByDate = remember(monthItems) { monthItems.groupBy { it.date } }
    val selectedItems = remember(monthItems, selectedDates, sortOrder) {
        selectedDates
            .flatMap { date -> itemsByDate[date].orEmpty() }
            .sortedBySortOrder(sortOrder)
    }
    val visibleItems = remember(
        pickerMode,
        monthItems,
        selectedItems,
        sortOrder,
        recentFilter,
        videoDurationFilter
    ) {
        val baseItems = when (pickerMode) {
            MediaPickerSheetMode.Recent -> monthItems
                .filter(recentFilter::accepts)
                .sortedBySortOrder(sortOrder)
            MediaPickerSheetMode.Videos -> monthItems
                .filter { it.kind == ClipMediaKind.Video }
                .sortedBySortOrder(sortOrder)
            MediaPickerSheetMode.Calendar -> selectedItems
        }
        baseItems.filterByVideoDuration(videoDurationFilter)
    }
    LaunchedEffect(pickerMode, visibleItems, initialSelectedUris) {
        if (pickerMode == MediaPickerSheetMode.Calendar) {
            selectedUris = visibleItems.map { it.uri }
        } else if (!hasAppliedInitialSelection && visibleItems.isNotEmpty()) {
            val visibleUriStrings = visibleItems.mapTo(mutableSetOf()) { it.uri.toString() }
            selectedUris = initialSelectedUris
                .distinctBy(Uri::toString)
                .filter { it.toString() in visibleUriStrings }
            hasAppliedInitialSelection = true
        }
    }
    LaunchedEffect(pickerMode, loadedMonthItems, recentFilter) {
        if (pickerMode == MediaPickerSheetMode.Recent) {
            recentScopeUris = recentScopeUris + visibleItems.map { it.uri }
            recentKnownItems = recentKnownItems + visibleItems.associateBy { it.uri }
        }
    }
    fun deselectionScopeUris(): Set<Uri> = if (pickerMode == MediaPickerSheetMode.Recent) {
        recentScopeUris
    } else {
        emptySet()
    }
    fun requestImport() {
        val orderedUris = if (pickerMode == MediaPickerSheetMode.Recent) {
            selectedUris
        } else {
            selectedUris.mapNotNull { selectedUri ->
                visibleItems.firstOrNull { it.uri == selectedUri }?.uri
            }
        }
        if (orderedUris.size >= BulkImportConfirmationThreshold) {
            pendingBulkImportUris = orderedUris
        } else {
            onImport(orderedUris, deselectionScopeUris())
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(0.dp),
        color = palette.solidPanel
    ) {
        // 다이얼로그 창에 내비게이션 바 인셋이 전달되지 않는 기기가 있어
        // 호스트 화면에서 전달받은 값과 비교해 더 큰 안전 영역을 적용합니다.
        val bottomSafeAreaPadding = maxOf(
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            navigationBarPadding
        )
        Box(
            modifier = Modifier
                .background(palette.background)
                .statusBarsPadding()
                .padding(bottom = bottomSafeAreaPadding)
        ) {
            Crossfade(
                targetState = pickerMode,
                animationSpec = tween(durationMillis = 110),
                label = "photo-calendar-mode",
                modifier = Modifier.fillMaxSize()
            ) { displayedMode ->
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            val moveToPreviousMonth = {
                isTodaySelectionArmed = false
                val newMonth = visibleMonth.minusMonths(1)
                visibleMonth = newMonth
                selectedDates = setOf(newMonth.atDay(1))
                if (displayedMode != MediaPickerSheetMode.Recent) selectedUris = emptyList()
            }
            val moveToNextMonth = {
                isTodaySelectionArmed = false
                val newMonth = visibleMonth.plusMonths(1)
                visibleMonth = newMonth
                selectedDates = setOf(newMonth.atDay(1))
                if (displayedMode != MediaPickerSheetMode.Recent) selectedUris = emptyList()
            }
            if (displayedMode == MediaPickerSheetMode.Calendar) {
                CalendarTopActions(
                    palette = palette,
                    selectedCount = selectedUris.size,
                    onCancel = onDismiss,
                    onShowPhotos = {
                        isTodaySelectionArmed = false
                        pickerMode = MediaPickerSheetMode.Recent
                        hasAppliedInitialSelection = true
                    },
                    onConfirm = ::requestImport
                )
                CalendarMonthNavigation(
                    palette = palette,
                    visibleMonth = visibleMonth,
                    onPrevious = moveToPreviousMonth,
                    onNext = moveToNextMonth
                )
            } else if (displayedMode == MediaPickerSheetMode.Recent) {
                RecentPickerHeader(
                    palette = palette,
                    selectedCount = selectedUris.size,
                    canApplyEmptySelection = initialSelectedUris.isNotEmpty(),
                    onShowCalendar = {
                        isTodaySelectionArmed = false
                        val selectedDays = selectedUris.mapNotNull { uri ->
                            recentKnownItems[uri]?.date
                        }.toSet()
                        selectedDates = selectedDays.ifEmpty { setOf(LocalDate.now()) }
                        visibleMonth = YearMonth.from(selectedDates.first())
                        pickerMode = MediaPickerSheetMode.Calendar
                    },
                    onCancel = onDismiss,
                    onConfirm = ::requestImport
                )
            } else {
                CalendarSheetHeader(
                    title = title,
                    mode = displayedMode,
                    sortOrder = sortOrder,
                    palette = palette,
                    visibleMonth = visibleMonth,
                    onPrevious = moveToPreviousMonth,
                    onNext = moveToNextMonth,
                    onDismiss = onDismiss
                )
            }
            if (displayedMode == MediaPickerSheetMode.Calendar) {
                CalendarMonthGrid(
                    palette = palette,
                    visibleMonth = visibleMonth,
                    selectedDates = selectedDates,
                    itemCountsByDate = itemsByDate.mapValues { it.value.size },
                    onToggleDate = { date ->
                        isTodaySelectionArmed = false
                        selectedDates = if (date in selectedDates && selectedDates.size > 1) {
                            selectedDates - date
                        } else {
                            selectedDates + date
                        }
                        selectedUris = emptyList()
                    }
                )
                CalendarSelectionSummary(
                    palette = palette,
                    selectedDateCount = selectedDates.size,
                    selectedMediaCount = visibleItems.size,
                    onClear = {
                        selectedDates = emptySet()
                        selectedUris = emptyList()
                    }
                )
            }
            CalendarMediaStrip(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp)
                    .then(
                        // 하단 고정 원형 버튼(44dp 하단 여백 + 64dp 높이)과 사진 스크롤
                        // 영역이 겹치지 않도록 그리드 자체를 버튼 위로 올립니다.
                        if (displayedMode == MediaPickerSheetMode.Videos) {
                            Modifier
                        } else {
                            Modifier.padding(bottom = 106.dp)
                        }
                    ),
                palette = palette,
                mode = displayedMode,
                visibleMonth = visibleMonth,
                selectedDates = selectedDates,
                items = visibleItems,
                selectedUris = selectedUris,
                sortOrder = sortOrder,
                recentFilter = recentFilter,
                videoDurationFilter = videoDurationFilter,
                pendingRecentScrollDate = pendingRecentScrollDate,
                onRecentScrollHandled = { pendingRecentScrollDate = null },
                onRecentUserScroll = { isTodaySelectionArmed = false },
                onDragActiveChange = { isMediaDragActive = it },
                onSortOrderChange = {
                    isTodaySelectionArmed = false
                    sortOrder = it
                },
                onOpenVideoDurationFilter = { showVideoDurationFilter = true },
                onSelectAll = {
                    selectedUris = visibleItems.map { it.uri }
                },
                onClearSelection = {
                    selectedUris = emptyList()
                },
                onReplaceSelection = { replacement ->
                    selectedUris = replacement
                },
                onToggle = { uri ->
                    selectedUris = if (uri in selectedUris) {
                        selectedUris.filterNot { it == uri }
                    } else {
                        selectedUris + uri
                    }
                }
            )
            if (displayedMode == MediaPickerSheetMode.Videos) {
                MediaSelectionSummary(
                    palette = palette,
                    items = visibleItems,
                    selectedUris = selectedUris
                )
                StandardPickerBottomActions(
                    palette = palette,
                    selectedCount = selectedUris.size,
                    onDismiss = onDismiss,
                    onImport = ::requestImport
                )
            }
        }

        if (displayedMode != MediaPickerSheetMode.Videos && !isMediaDragActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 44.dp)
            ) {
                when (displayedMode) {
                MediaPickerSheetMode.Calendar -> {
                    CalendarDayActions(
                        palette = palette,
                        selectedCount = selectedUris.size,
                        isTodaySelectionArmed = isTodaySelectionArmed,
                        canClear = selectedDates.isNotEmpty(),
                        onPreviousDay = {
                            isTodaySelectionArmed = false
                            coroutineScope.launch {
                                val availableDates = CalendarMediaRepository
                                    .loadAll(context)
                                    .filterByVideoDuration(videoDurationFilter)
                                    .map(CalendarMediaItem::date)
                                val target = previousAvailableMediaDate(
                                    availableDates = availableDates,
                                    selectedDates = selectedDates,
                                    today = LocalDate.now()
                                ) ?: return@launch
                                visibleMonth = YearMonth.from(target)
                                selectedDates = selectedDates + target
                                selectedUris = emptyList()
                            }
                        },
                        onToday = {
                            val today = LocalDate.now()
                            val todayMonth = YearMonth.from(today)
                            if (isTodaySelectionArmed && visibleMonth == todayMonth) {
                                selectedDates = setOf(today)
                                selectedUris = itemsByDate[today].orEmpty().sortedBySortOrder(sortOrder).map { it.uri }
                                isTodaySelectionArmed = false
                            } else {
                                visibleMonth = todayMonth
                                selectedDates = emptySet()
                                selectedUris = emptyList()
                                isTodaySelectionArmed = true
                            }
                        },
                        onClear = {
                            isTodaySelectionArmed = false
                            selectedDates = emptySet()
                            selectedUris = emptyList()
                        },
                        onAdd = ::requestImport
                    )
                }
                MediaPickerSheetMode.Recent -> {
                    RecentDayActions(
                        palette = palette,
                        selectedCount = selectedUris.size,
                        currentFilter = recentFilter,
                        currentSort = sortOrder,
                        hasDurationFilter = videoDurationFilter != null,
                        isTodaySelectionArmed = isTodaySelectionArmed,
                        canClear = selectedUris.isNotEmpty(),
                        onFilterChange = {
                            isTodaySelectionArmed = false
                            recentFilter = it
                            if (it != RecentMediaFilter.Video) videoDurationFilter = null
                            selectedUris = emptyList()
                            hasAppliedInitialSelection = false
                        },
                        onSortChange = {
                            isTodaySelectionArmed = false
                            sortOrder = it
                        },
                        onDurationFilter = { showVideoDurationFilter = true },
                        onPreviousDay = {
                            isTodaySelectionArmed = false
                            val selectedMediaDates = selectedUris.mapNotNull { uri ->
                                recentKnownItems[uri]?.date
                            }
                            val target = previousAvailableMediaDate(
                                availableDates = visibleItems.map(CalendarMediaItem::date),
                                selectedDates = selectedMediaDates,
                                today = LocalDate.now()
                            )
                            if (target != null) {
                                val targetMonth = YearMonth.from(target)
                                val targetUris = visibleItems.filter { it.date == target }.map { it.uri }
                                visibleMonth = targetMonth
                                pendingRecentScrollDate = target
                                selectedUris = selectedUris + targetUris.filterNot(selectedUris::contains)
                            }
                        },
                        onToday = {
                            val today = LocalDate.now()
                            when (
                                todaySelectionAction(
                                    isArmed = isTodaySelectionArmed,
                                    hasTodayItems = visibleItems.any { it.date == today }
                                )
                            ) {
                                TodaySelectionAction.MoveAndArm -> {
                                    visibleMonth = YearMonth.from(today)
                                    pendingRecentScrollDate = today
                                    isTodaySelectionArmed = true
                                }
                                TodaySelectionAction.Select -> {
                                    selectedUris = visibleItems.filter { it.date == today }.map { it.uri }
                                    isTodaySelectionArmed = false
                                }
                                TodaySelectionAction.MoveOnly -> {
                                    pendingRecentScrollDate = visibleItems.maxOfOrNull { it.date }
                                    isTodaySelectionArmed = false
                                }
                            }
                        },
                        onClear = {
                            isTodaySelectionArmed = false
                            selectedUris = emptyList()
                        },
                        onAdd = ::requestImport
                    )
                }
                MediaPickerSheetMode.Videos -> Unit
                }
            }
                }
            }
        }
    }
    }
    pendingBulkImportUris?.let { uris ->
        AlertDialog(
            onDismissRequest = { pendingBulkImportUris = null },
            dismissButton = {
                OutlinedButton(
                    onClick = { pendingBulkImportUris = null },
                    border = BorderStroke(1.dp, palette.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.solidPanel,
                        contentColor = palette.text
                    )
                ) {
                    Text("취소")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingBulkImportUris = null
                        onImport(uris, deselectionScopeUris())
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    )
                ) {
                    Icon(Icons.Outlined.MovieCreation, contentDescription = null)
                    Text("HanClip에 넣기")
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = palette.solidPanel,
            titleContentColor = palette.text,
            textContentColor = palette.subText,
            title = { Text("HanClip 클립 순서 확인") },
            text = {
                Text(
                    "${selectedMediaSummaryText(
                        if (pickerMode == MediaPickerSheetMode.Recent) {
                            recentKnownItems.values.toList()
                        } else {
                            visibleItems
                        },
                        uris
                    )}를 선택했습니다. " +
                        "기본 사진첩에서 고른 번호순 그대로 배치하고, 영상은 스윙 타격점 기준 자동 컷을 준비합니다."
                )
            }
        )
    }
    if (showVideoDurationFilter) {
        VideoDurationFilterDialog(
            current = videoDurationFilter,
            palette = palette,
            onApply = { filter ->
                isTodaySelectionArmed = false
                if (videoDurationFilter == null && pickerMode == MediaPickerSheetMode.Recent) {
                    recentFilterBeforeDuration = recentFilter
                }
                videoDurationFilter = filter
                if (pickerMode == MediaPickerSheetMode.Recent) {
                    recentFilter = if (filter == null) recentFilterBeforeDuration else RecentMediaFilter.Video
                }
                selectedUris = emptyList()
                showVideoDurationFilter = false
            },
            onDismiss = { showVideoDurationFilter = false }
        )
    }
}

private const val BulkImportConfirmationThreshold = 10

private enum class MediaPickerSheetMode {
    Recent,
    Videos,
    Calendar
}

internal enum class RecentMediaFilter(
    val title: String,
    private val kinds: Set<ClipMediaKind>
) {
    All("전체", setOf(ClipMediaKind.Photo, ClipMediaKind.LivePhoto, ClipMediaKind.Video)),
    Photo("사진", setOf(ClipMediaKind.Photo)),
    LivePhoto("모션포토", setOf(ClipMediaKind.LivePhoto)),
    Video("영상", setOf(ClipMediaKind.Video)),
    PhotoAndLivePhoto("사진·모션포토", setOf(ClipMediaKind.Photo, ClipMediaKind.LivePhoto)),
    PhotoAndVideo("사진·영상", setOf(ClipMediaKind.Photo, ClipMediaKind.Video)),
    LivePhotoAndVideo("모션포토·영상", setOf(ClipMediaKind.LivePhoto, ClipMediaKind.Video));

    fun accepts(item: CalendarMediaItem): Boolean = item.kind in kinds

    fun includes(filter: RecentMediaFilter): Boolean = when (filter) {
        All -> this == All
        Photo, LivePhoto, Video -> filter.kinds.single() in kinds
        PhotoAndLivePhoto, PhotoAndVideo, LivePhotoAndVideo -> filter.kinds.all(kinds::contains)
    }

    fun toggled(filter: RecentMediaFilter): RecentMediaFilter {
        if (filter == All) return All
        val kind = filter.kinds.single()
        val updatedKinds = if (kind in kinds) kinds - kind else kinds + kind
        if (updatedKinds.isEmpty()) return this
        return entries.first { it.kinds == updatedKinds }
    }

    companion object {
        val MenuEntries = listOf(All, Photo, LivePhoto, Video)
    }
}

internal enum class MediaSortOrder(val label: String, val usesAddedDate: Boolean, val ascending: Boolean) {
    TakenNewest("날짜순 ↓", false, false),
    TakenOldest("날짜순 ↑", false, true),
    AddedNewest("추가순 ↓", true, false),
    AddedOldest("추가순 ↑", true, true);

    fun selectingMode(targetUsesAddedDate: Boolean): MediaSortOrder {
        val targetAscending = if (usesAddedDate == targetUsesAddedDate) !ascending else ascending
        return entries.first {
            it.usesAddedDate == targetUsesAddedDate && it.ascending == targetAscending
        }
    }
}

private enum class VideoDurationComparison(val title: String) {
    AtLeast("이상"),
    AtMost("이하")
}

private data class VideoDurationFilter(
    val comparison: VideoDurationComparison,
    val seconds: Int
) {
    val label: String
        get() = "${seconds / 60}분 ${seconds % 60}초 ${comparison.title}"
}

internal fun encodeSavedDateSet(dates: Set<LocalDate>): ArrayList<String> =
    ArrayList(dates.map(LocalDate::toString).sorted())

internal fun decodeSavedDateSet(values: List<String>): Set<LocalDate> =
    values.mapNotNull { value -> runCatching { LocalDate.parse(value) }.getOrNull() }.toSet()

internal fun encodeSavedYearMonth(month: YearMonth): String = month.toString()

internal fun decodeSavedYearMonth(value: String): YearMonth? =
    runCatching { YearMonth.parse(value) }.getOrNull()

internal fun encodeSavedVideoFilter(comparisonName: String?, seconds: Int?): String =
    if (comparisonName == null || seconds == null) "" else "$comparisonName|$seconds"

internal fun decodeSavedVideoFilter(value: String): Pair<String, Int>? {
    val separator = value.indexOf('|')
    if (separator <= 0) return null
    val seconds = value.substring(separator + 1).toIntOrNull()?.takeIf { it >= 1 } ?: return null
    return value.substring(0, separator) to seconds
}

private inline fun <reified T : Enum<T>> savedEnumOrDefault(value: String, default: T): T =
    enumValues<T>().firstOrNull { it.name == value } ?: default

private val MediaPickerModeStateSaver = Saver<MutableState<MediaPickerSheetMode>, String>(
    save = { it.value.name },
    restore = { value ->
        mutableStateOf(savedEnumOrDefault(value, MediaPickerSheetMode.Calendar))
    }
)

private val YearMonthStateSaver = Saver<MutableState<YearMonth>, String>(
    save = { encodeSavedYearMonth(it.value) },
    restore = { value -> mutableStateOf(decodeSavedYearMonth(value) ?: YearMonth.now()) }
)

private val LocalDateSetStateSaver = Saver<MutableState<Set<LocalDate>>, ArrayList<String>>(
    save = { encodeSavedDateSet(it.value) },
    restore = { values -> mutableStateOf(decodeSavedDateSet(values)) }
)

private val UriListStateSaver = Saver<MutableState<List<Uri>>, ArrayList<String>>(
    save = { state -> ArrayList(state.value.map(Uri::toString)) },
    restore = { values -> mutableStateOf(values.map(Uri::parse)) }
)

private val UriSetStateSaver = Saver<MutableState<Set<Uri>>, ArrayList<String>>(
    save = { state -> ArrayList(state.value.map(Uri::toString)) },
    restore = { values -> mutableStateOf(values.map(Uri::parse).toSet()) }
)

private val NullableLocalDateStateSaver = Saver<MutableState<LocalDate?>, String>(
    save = { it.value?.toString().orEmpty() },
    restore = { value -> mutableStateOf(value.takeIf(String::isNotEmpty)?.let(LocalDate::parse)) }
)

private val MediaSortOrderStateSaver = Saver<MutableState<MediaSortOrder>, String>(
    save = { it.value.name },
    restore = { value -> mutableStateOf(savedEnumOrDefault(value, MediaSortOrder.TakenOldest)) }
)

private val RecentMediaFilterStateSaver = Saver<MutableState<RecentMediaFilter>, String>(
    save = { it.value.name },
    restore = { value -> mutableStateOf(savedEnumOrDefault(value, RecentMediaFilter.All)) }
)

private val VideoDurationFilterStateSaver = Saver<MutableState<VideoDurationFilter?>, String>(
    save = { state ->
        encodeSavedVideoFilter(state.value?.comparison?.name, state.value?.seconds)
    },
    restore = { value ->
        val decoded = decodeSavedVideoFilter(value)
        val filter = decoded?.let { (comparisonName, seconds) ->
            savedEnumOrDefault(comparisonName, VideoDurationComparison.AtLeast)
                .let { comparison -> VideoDurationFilter(comparison, seconds) }
        }
        mutableStateOf(filter)
    }
)

@Composable
private fun RecentPickerHeader(
    palette: HanClipPalette,
    selectedCount: Int,
    canApplyEmptySelection: Boolean,
    onShowCalendar: () -> Unit,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            modifier = Modifier.widthIn(min = 88.dp).heightIn(min = 48.dp),
            onClick = onCancel,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, palette.border),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = palette.solidPanel,
                contentColor = palette.text
            )
        ) { Text("취소", fontWeight = FontWeight.Bold) }
        Row(
            modifier = Modifier
                .widthIn(min = 88.dp)
                .height(48.dp)
                .clickable(onClickLabel = "달력 열기", onClick = onShowCalendar),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "사진",
                color = palette.text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                lineHeight = 23.sp
            )
        }
        Button(
            modifier = Modifier.widthIn(min = 88.dp).heightIn(min = 48.dp),
            onClick = onConfirm,
            enabled = selectedCount > 0 || canApplyEmptySelection,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
                disabledContainerColor = palette.subText.copy(alpha = 0.38f),
                disabledContentColor = palette.onPrimary.copy(alpha = 0.72f)
            )
        ) {
            Text(
                if (selectedCount == 0) "0개 추가" else "${selectedCount}개 추가",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RecentMonthNavigation(
    palette: HanClipPalette,
    visibleMonth: YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrevious, modifier = Modifier.size(48.dp)) {
            Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = "이전 달",
                tint = palette.primary
            )
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = palette.chip,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Text(
                visibleMonth.format(DateTimeFormatter.ofPattern("yyyy년 M월", Locale.KOREAN)),
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 6.dp),
                color = palette.text,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
            Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "다음 달",
                tint = palette.primary
            )
        }
    }
}

@Composable
private fun RecentSelectionPreview(
    palette: HanClipPalette,
    items: List<CalendarMediaItem>,
    selectedUris: List<Uri>,
    onRemove: (Uri) -> Unit
) {
    val selectedItems = selectedUris.mapNotNull { uri -> items.firstOrNull { it.uri == uri } }
    val date = selectedItems.firstOrNull()?.date ?: LocalDate.now()
    var previewItem by remember { mutableStateOf<CalendarMediaItem?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = palette.chip
        ) {
            Text(
                date.format(DateTimeFormatter.ofPattern("yyyy년 M월 d일 EEEE", Locale.KOREAN)),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                color = palette.text,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(76.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            selectedItems.take(8).forEachIndexed { index, item ->
                CalendarMediaThumb(
                    palette = palette,
                    item = item,
                    selectedOrder = index + 1,
                    onClick = {},
                    onLongClick = { previewItem = item },
                    modifier = Modifier.size(76.dp)
                )
            }
            if (selectedItems.isEmpty()) {
                Text(
                    "선택한 미디어가 여기에 순서대로 표시됩니다.",
                    color = palette.subText,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }
    }
    previewItem?.let { item ->
        CalendarMediaPreviewDialog(
            palette = palette,
            item = item,
            onDismiss = { previewItem = null },
            isSelected = true,
            onToggleSelection = {
                onRemove(item.uri)
                previewItem = null
            }
        )
    }
}

@AndroidXOptIn(UnstableApi::class)
@Composable
private fun CalendarMediaPreviewDialog(
    palette: HanClipPalette,
    item: CalendarMediaItem,
    onDismiss: () -> Unit,
    isSelected: Boolean,
    onToggleSelection: () -> Unit
) {
    val context = LocalContext.current
    val isVideo = item.kind == ClipMediaKind.Video
    var motionPreviewUri by remember(item.uri) { mutableStateOf<Uri?>(null) }
    LaunchedEffect(item.uri, item.kind) {
        if (item.kind == ClipMediaKind.LivePhoto) {
            motionPreviewUri = MediaImportReader.createMotionPhotoPreview(context, item.uri)
        }
    }
    DisposableEffect(motionPreviewUri) {
        val previewUri = motionPreviewUri
        onDispose { MediaImportReader.discardMotionPhotoPreview(context, previewUri) }
    }
    val previewVideoUri = if (isVideo) item.uri else motionPreviewUri
    val thumbnail by produceState<Bitmap?>(null, item.uri, isVideo) {
        if (!isVideo) {
            value = MediaImportReader.loadThumbnailBitmap(
                context = context,
                uri = item.uri,
                mediaKind = item.kind,
                targetSize = 1200
            )
        }
    }
    val player = remember(previewVideoUri) {
        if (previewVideoUri != null) {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(previewVideoUri))
                repeatMode = Player.REPEAT_MODE_ALL
                playWhenReady = true
                prepare()
            }
        } else {
            null
        }
    }
    var isVideoPlaying by remember { mutableStateOf(isVideo) }
    var videoProgress by remember { mutableFloatStateOf(0f) }
    var isVideoSeeking by remember { mutableStateOf(false) }
    var isVideoLooping by remember { mutableStateOf(true) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                isVideoPlaying = isPlaying
            }
        }
        player?.addListener(listener)
        onDispose {
            player?.removeListener(listener)
            player?.release()
        }
    }
    LaunchedEffect(player, isVideoSeeking) {
        val activePlayer = player ?: return@LaunchedEffect
        while (!isVideoSeeking) {
            val duration = activePlayer.duration
            videoProgress = if (duration > 0L) {
                (activePlayer.currentPosition.toFloat() / duration).coerceIn(0f, 1f)
            } else {
                0f
            }
            delay(100L)
        }
    }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (player != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(0.70f).height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = palette.solidPanel.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = { if (player.isPlaying) player.pause() else player.play() },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                if (isVideoPlaying) Icons.Outlined.PauseCircle else Icons.Outlined.PlayCircle,
                                contentDescription = if (isVideoPlaying) "일시정지" else "재생",
                                tint = palette.secondary
                            )
                        }
                        Slider(
                            value = videoProgress,
                            onValueChange = {
                                isVideoSeeking = true
                                videoProgress = it
                            },
                            onValueChangeFinished = {
                                val duration = player.duration
                                if (duration > 0L) player.seekTo((duration * videoProgress).toLong())
                                isVideoSeeking = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = if (isSelected) onToggleSelection else onDismiss,
                            modifier = Modifier.size(52.dp),
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.secondary)
                        ) {
                            Text(if (isSelected) "제거" else "닫기", fontWeight = FontWeight.Bold)
                        }
                        IconButton(
                            onClick = {
                                isVideoLooping = !isVideoLooping
                                player.repeatMode = if (isVideoLooping) {
                                    Player.REPEAT_MODE_ALL
                                } else {
                                    Player.REPEAT_MODE_OFF
                                }
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Repeat,
                                contentDescription = "무한 재생",
                                tint = if (isVideoLooping) palette.secondary else palette.subText
                            )
                        }
                    }
                }
            } else {
                Button(
                    onClick = if (isSelected) onToggleSelection else onDismiss,
                    modifier = Modifier.fillMaxWidth(0.70f),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
                ) {
                    Icon(
                        if (isSelected) Icons.Outlined.Delete else Icons.Outlined.Close,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(if (isSelected) "제거" else "닫기")
                }
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.70f)
                    .aspectRatio(1f),
                shape = RoundedCornerShape(18.dp),
                color = if (player != null) Color.Black else palette.solidPanel,
                border = BorderStroke(1.25.dp, palette.border)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (player != null) {
                        AndroidView(
                            factory = { viewContext ->
                                PlayerView(viewContext).apply {
                                    this.player = player
                                    useController = false
                                    contentDescription = "${item.displayName} 영상 미리보기"
                                }
                            },
                            update = { view -> view.player = player },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (thumbnail != null) {
                        Image(
                            bitmap = thumbnail!!.asImageBitmap(),
                            contentDescription = "${item.displayName} 크게 보기",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        CircularProgressIndicator(color = palette.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentDayActions(
    palette: HanClipPalette,
    selectedCount: Int,
    currentFilter: RecentMediaFilter,
    currentSort: MediaSortOrder,
    hasDurationFilter: Boolean,
    isTodaySelectionArmed: Boolean,
    canClear: Boolean,
    onFilterChange: (RecentMediaFilter) -> Unit,
    onSortChange: (MediaSortOrder) -> Unit,
    onDurationFilter: () -> Unit,
    onPreviousDay: () -> Unit,
    onToday: () -> Unit,
    onClear: () -> Unit,
    onAdd: () -> Unit
) {
    var showFilterMenu by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            DayCircleButton("필터", palette, enabled = true, onClick = { showFilterMenu = true })
            DropdownMenu(
                expanded = showFilterMenu,
                onDismissRequest = { showFilterMenu = false },
                shape = RoundedCornerShape(16.dp),
                containerColor = palette.solidPanel
            ) {
                RecentMediaFilter.MenuEntries.forEach { filter ->
                    val selected = currentFilter.includes(filter)
                    val enabled = filter == RecentMediaFilter.All || !hasDurationFilter
                    DropdownMenuItem(
                        enabled = enabled,
                        modifier = Modifier.semantics {
                            this.selected = selected
                        },
                        text = { Text(if (selected) "✓ ${filter.title}" else filter.title) },
                        onClick = {
                            onFilterChange(currentFilter.toggled(filter))
                        }
                    )
                }
                DropdownMenuItem(
                    text = { Text("영상 시간 필터") },
                    onClick = {
                        showFilterMenu = false
                        onDurationFilter()
                    }
                )
                listOf(
                    currentSort.selectingMode(targetUsesAddedDate = false),
                    currentSort.selectingMode(targetUsesAddedDate = true)
                ).forEach { order ->
                    DropdownMenuItem(
                        text = { Text(order.label) },
                        onClick = {
                            showFilterMenu = false
                            onSortChange(order)
                        }
                    )
                }
            }
        }
        DayCircleButton("전날", palette, enabled = true, onClick = onPreviousDay)
        DayCircleButton(
            "오늘",
            palette,
            enabled = true,
            emphasized = isTodaySelectionArmed,
            onClick = onToday
        )
        DayCircleButton("해제", palette, enabled = canClear, onClick = onClear)
        DayCircleButton("추가", palette, enabled = selectedCount > 0, onClick = onAdd)
    }
}

@Composable
private fun CalendarDayActions(
    palette: HanClipPalette,
    selectedCount: Int,
    isTodaySelectionArmed: Boolean,
    canClear: Boolean,
    onPreviousDay: () -> Unit,
    onToday: () -> Unit,
    onClear: () -> Unit,
    onAdd: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DayCircleButton("전날", palette, enabled = true, onClick = onPreviousDay)
        DayCircleButton(
            "오늘",
            palette,
            enabled = true,
            emphasized = isTodaySelectionArmed,
            onClick = onToday
        )
        DayCircleButton("해제", palette, enabled = canClear, onClick = onClear)
        DayCircleButton("추가", palette, enabled = selectedCount > 0, onClick = onAdd)
    }
}

@Composable
private fun DayCircleButton(
    title: String,
    palette: HanClipPalette,
    enabled: Boolean,
    emphasized: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(64.dp)
            .semantics {
                if (emphasized) stateDescription = "오늘 미디어 선택 준비"
            },
        shape = CircleShape,
        color = if (emphasized) {
            palette.primary.copy(alpha = 0.18f)
        } else {
            palette.solidPanel.copy(alpha = if (enabled) 0.88f else 0.46f)
        },
        border = BorderStroke(
            1.25.dp,
            palette.primary.copy(alpha = if (emphasized) 0.50f else if (enabled) 0.48f else 0.16f)
        ),
        enabled = enabled,
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                title,
                color = palette.primary.copy(alpha = if (enabled) 1f else 0.30f),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StandardPickerBottomActions(
    palette: HanClipPalette,
    selectedCount: Int,
    onDismiss: () -> Unit,
    onImport: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedButton(
            modifier = Modifier.weight(1f).height(48.dp),
            onClick = onDismiss,
            border = BorderStroke(1.dp, palette.border),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = palette.solidPanel,
                contentColor = palette.text
            )
        ) { Text("닫기") }
        Button(
            modifier = Modifier.weight(1f).height(48.dp),
            enabled = selectedCount > 0,
            onClick = onImport,
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
                disabledContainerColor = palette.chip,
                disabledContentColor = palette.subText
            )
        ) {
            Icon(Icons.Outlined.MovieCreation, contentDescription = null)
            Text(if (selectedCount == 0) "선택 후 가져오기" else "HanClip에 가져오기", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CalendarTopActions(
    palette: HanClipPalette,
    selectedCount: Int,
    onCancel: () -> Unit,
    onShowPhotos: () -> Unit,
    onConfirm: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onCancel,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, palette.border),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.solidPanel, contentColor = palette.text)
        ) { Text("취소", fontWeight = FontWeight.Bold) }
        OutlinedButton(
            onClick = onShowPhotos,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, palette.border),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.solidPanel, contentColor = palette.text)
        ) { Text("달력", fontWeight = FontWeight.Bold) }
        OutlinedButton(
            onClick = onConfirm,
            enabled = selectedCount > 0,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, palette.border),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = palette.solidPanel,
                contentColor = palette.primary,
                disabledContainerColor = palette.chip,
                disabledContentColor = palette.subText
            )
        ) { Text("추가", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun CalendarMonthNavigation(
    palette: HanClipPalette,
    visibleMonth: YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = palette.panel,
            border = BorderStroke(1.dp, palette.border),
            onClick = onPrevious
        ) {
            Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = "이전 달",
                tint = palette.primary,
                modifier = Modifier.padding(11.dp)
            )
        }
        Text(
            visibleMonth.format(DateTimeFormatter.ofPattern("yyyy년 M월", Locale.KOREAN)),
            color = palette.text,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            lineHeight = 23.sp
        )
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = palette.panel,
            border = BorderStroke(1.dp, palette.border),
            onClick = onNext
        ) {
            Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "다음 달",
                tint = palette.primary,
                modifier = Modifier.padding(11.dp)
            )
        }
    }
}

private fun selectedMediaSummaryText(
    items: List<CalendarMediaItem>,
    selectedUris: List<Uri>
): String {
    val selectedItems = selectedUris.mapNotNull { selectedUri ->
        items.firstOrNull { it.uri == selectedUri }
    }
    val photoCount = selectedItems.count { it.kind != ClipMediaKind.Video }
    val videoCount = selectedItems.count { it.kind == ClipMediaKind.Video }
    val selectedVideoDurationMillis = selectedItems.sumOf { item ->
        item.durationMillis.takeIf { item.kind == ClipMediaKind.Video } ?: 0L
    }
    return listOfNotNull(
        selectedUris.size.takeIf { it > 0 }?.let { "${it}개" },
        photoCount.takeIf { it > 0 }?.let { "사진 ${it}개" },
        videoCount.takeIf { it > 0 }?.let { "영상 ${it}개" },
        selectedVideoDurationMillis.takeIf { it > 0L }?.let { "원본 ${formatDurationBadge(it)}" }
    ).joinToString(" · ").ifBlank { "0개" }
}

@Composable
private fun CalendarSheetHeader(
    title: String,
    mode: MediaPickerSheetMode,
    sortOrder: MediaSortOrder,
    palette: HanClipPalette,
    visibleMonth: YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(16.dp),
            color = palette.primary
        ) {
            Icon(
                when (mode) {
                    MediaPickerSheetMode.Recent -> Icons.Outlined.Photo
                    MediaPickerSheetMode.Videos -> Icons.Outlined.MovieCreation
                    MediaPickerSheetMode.Calendar -> Icons.Outlined.CalendarMonth
                },
                contentDescription = null,
                tint = palette.onPrimary,
                modifier = Modifier.padding(8.dp)
            )
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.text, fontWeight = FontWeight.Bold)
            Text(
                if (mode == MediaPickerSheetMode.Recent || mode == MediaPickerSheetMode.Videos) {
                    "Android 기본 사진첩 · ${visibleMonth.format(DateTimeFormatter.ofPattern("yyyy년 M월", Locale.KOREAN))} ${sortOrder.label}"
                } else {
                    "Android 기본 사진첩 · ${visibleMonth.format(DateTimeFormatter.ofPattern("yyyy년 M월", Locale.KOREAN))}"
                },
                color = palette.subText,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onPrevious) {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "이전 달", tint = palette.text)
        }
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "다음 달", tint = palette.text)
        }
        IconButton(onClick = onDismiss) {
            Icon(Icons.Outlined.Close, contentDescription = "닫기", tint = palette.text)
        }
    }
}

@Composable
private fun CalendarMonthGrid(
    palette: HanClipPalette,
    visibleMonth: YearMonth,
    selectedDates: Set<LocalDate>,
    itemCountsByDate: Map<LocalDate, Int>,
    onToggleDate: (LocalDate) -> Unit
) {
    val context = LocalContext.current
    val holidayNames by produceState<Map<LocalDate, String>>(emptyMap(), visibleMonth.year) {
        value = KoreanHolidayRepository.loadYear(context, visibleMonth.year)
    }
    val firstDayOffset = (visibleMonth.atDay(1).dayOfWeek.value % 7)
    val days = buildList {
        repeat(firstDayOffset) { add(null) }
        for (day in 1..visibleMonth.lengthOfMonth()) add(visibleMonth.atDay(day))
    }
    val rowCount = (days.size + 6) / 7
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
            listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT").forEachIndexed { index, label ->
                Surface(
                    modifier = Modifier.weight(1f).height(30.dp),
                    color = when (index) {
                        0 -> palette.primary
                        6 -> palette.secondary
                        else -> palette.subText.copy(alpha = 0.82f)
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            color = palette.onPrimary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.height((rowCount * 48).dp),
            userScrollEnabled = false,
            verticalArrangement = Arrangement.spacedBy(0.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            items(days) { date ->
                if (date == null) {
                    Spacer(Modifier.height(48.dp))
                } else {
                    CalendarDayCell(
                        palette = palette,
                        date = date,
                        selected = date in selectedDates,
                        count = itemCountsByDate[date] ?: 0,
                        holidayName = holidayNames[date],
                        onClick = { onToggleDate(date) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    palette: HanClipPalette,
    date: LocalDate,
    selected: Boolean,
    count: Int,
    holidayName: String?,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .height(48.dp)
            .selectable(selected = selected, role = Role.Checkbox, onClick = onClick),
        shape = RoundedCornerShape(0.dp),
        color = if (selected) palette.primary else palette.panel,
        border = BorderStroke(1.dp, if (selected) palette.primary else palette.border)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                modifier = Modifier.size(if (count > 0) 27.dp else 1.dp),
                shape = CircleShape,
                color = when {
                    count == 0 -> Color.Transparent
                    selected -> palette.onPrimary.copy(alpha = 0.28f)
                    else -> palette.chip
                }
            ) {}
            Text(
                text = date.dayOfMonth.toString(),
                modifier = Modifier.align(if (holidayName == null) Alignment.Center else Alignment.TopCenter).padding(top = if (holidayName == null) 0.dp else 3.dp),
                color = when {
                    selected -> palette.onPrimary
                    holidayName != null || date.dayOfWeek.value == 7 -> palette.primary
                    date.dayOfWeek.value == 6 -> palette.secondary
                    else -> palette.text
                },
                fontWeight = if (count > 0 || date == LocalDate.now()) FontWeight.SemiBold else FontWeight.Medium
            )
            holidayName?.let {
                Text(
                    text = it.take(7),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp),
                    color = if (selected) palette.onPrimary.copy(alpha = 0.88f) else palette.primary,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CalendarSelectionSummary(
    palette: HanClipPalette,
    selectedDateCount: Int,
    selectedMediaCount: Int,
    onClear: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50),
        color = palette.panel,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Row(
            modifier = Modifier.height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "선택 ${selectedDateCount}일 · 미디어 ${selectedMediaCount}개",
                modifier = Modifier.weight(2f).padding(start = 16.dp),
                color = if (selectedDateCount == 0) palette.subText else palette.secondary,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier.width(1.dp).height(24.dp).background(palette.border)
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clickable(enabled = selectedDateCount > 0, onClick = onClear),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (selectedDateCount == 0) palette.subText else palette.secondary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                text = "해제",
                    color = if (selectedDateCount == 0) palette.subText else palette.secondary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CalendarMediaStrip(
    modifier: Modifier = Modifier,
    palette: HanClipPalette,
    mode: MediaPickerSheetMode,
    visibleMonth: YearMonth,
    selectedDates: Set<LocalDate>,
    items: List<CalendarMediaItem>,
    selectedUris: List<Uri>,
    sortOrder: MediaSortOrder,
    recentFilter: RecentMediaFilter,
    videoDurationFilter: VideoDurationFilter?,
    pendingRecentScrollDate: LocalDate?,
    onRecentScrollHandled: () -> Unit,
    onRecentUserScroll: () -> Unit,
    onDragActiveChange: (Boolean) -> Unit,
    onSortOrderChange: (MediaSortOrder) -> Unit,
    onOpenVideoDurationFilter: () -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onReplaceSelection: (List<Uri>) -> Unit,
    onToggle: (Uri) -> Unit
) {
    var previewItem by remember { mutableStateOf<CalendarMediaItem?>(null) }
    var showSortMenu by remember { mutableStateOf(false) }
    val gridState = rememberLazyGridState()
    val itemByKey = remember(items) { items.associateBy { it.uri.toString() } }
    val orderedUris = remember(items) { items.map { it.uri } }
    val currentSelectedUris by rememberUpdatedState(selectedUris)
    val currentOnToggle by rememberUpdatedState(onToggle)
    val currentOnReplaceSelection by rememberUpdatedState(onReplaceSelection)
    val currentOnDragActiveChange by rememberUpdatedState(onDragActiveChange)
    var dragSelects by remember { mutableStateOf(true) }
    var dragAnchorUri by remember { mutableStateOf<Uri?>(null) }
    var dragInitialSelection by remember { mutableStateOf<List<Uri>?>(null) }
    var lastDraggedUri by remember { mutableStateOf<Uri?>(null) }
    var edgeDragDirection by remember { mutableIntStateOf(0) }
    var edgeDragSpeedPxPerSecond by remember { mutableStateOf(0f) }
    var dragPosition by remember { mutableStateOf<Offset?>(null) }
    var mediaColumnCount by rememberSaveable { mutableIntStateOf(5) }
    val density = LocalDensity.current
    // 사진 그리드가 하단 고정 버튼과 더 이상 겹치지 않으므로 가림 보정이 필요 없습니다.
    val bottomDragOcclusionPx = with(density) { 0.dp.toPx() }
    val currentEdgeDragSpeedPxPerSecond by rememberUpdatedState(edgeDragSpeedPxPerSecond)
    val currentDragPosition by rememberUpdatedState(dragPosition)
    fun applyDragSelection(current: Uri) {
        val anchor = dragAnchorUri ?: current
        val initial = dragInitialSelection ?: currentSelectedUris
        val next = dragSelectionFromAnchor(
            items = orderedUris,
            initialSelection = initial,
            anchor = anchor,
            current = current,
            selects = dragSelects
        )
        currentOnReplaceSelection(next)
    }
    LaunchedEffect(edgeDragDirection) {
        while (edgeDragDirection != 0) {
            gridState.scrollBy(edgeDragDirection * currentEdgeDragSpeedPxPerSecond * 0.016f)
            currentDragPosition?.let { position ->
                val probeY = mediaDragProbeY(
                    pointerY = position.y,
                    viewportHeight = gridState.layoutInfo.viewportSize.height.toFloat(),
                    bottomOcclusion = bottomDragOcclusionPx
                )
                val info = gridState.layoutInfo.visibleItemsInfo.firstOrNull { cell ->
                    position.x >= cell.offset.x &&
                        position.x < cell.offset.x + cell.size.width &&
                        probeY >= cell.offset.y &&
                        probeY < cell.offset.y + cell.size.height
                }
                val item = info?.let { itemByKey[it.key.toString()] }
                if (item != null && item.uri != lastDraggedUri) {
                    lastDraggedUri = item.uri
                    applyDragSelection(item.uri)
                }
            }
            delay(16L)
        }
    }
    LaunchedEffect(mode, items, sortOrder) {
        if (mode == MediaPickerSheetMode.Recent &&
            sortOrder.ascending &&
            items.isNotEmpty()
        ) {
            val lastGridIndex = items.size + items.map { it.date }.distinct().size - 1
            gridState.scrollToItem(lastGridIndex.coerceAtLeast(0))
        }
    }
    LaunchedEffect(mode, pendingRecentScrollDate, items) {
        val targetDate = pendingRecentScrollDate
        if (mode == MediaPickerSheetMode.Recent && targetDate != null && items.isNotEmpty()) {
            val sections = items.groupBy { it.date }.toList()
            val sectionPosition = sections.indexOfFirst { (date) -> date == targetDate }
            if (sectionPosition >= 0) {
                val gridIndex = sections.take(sectionPosition).sumOf { (_, dayItems) -> 1 + dayItems.size }
                gridState.animateScrollToItem(gridIndex)
            }
            onRecentScrollHandled()
        }
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (mode == MediaPickerSheetMode.Videos) Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = mediaStripTitle(
                    mode = mode,
                    visibleMonth = visibleMonth,
                    selectedDates = selectedDates,
                    items = items,
                    recentFilter = recentFilter
                ),
                color = palette.subText,
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box {
                    OutlinedButton(
                        modifier = Modifier.height(48.dp),
                        onClick = { showSortMenu = true },
                        border = BorderStroke(1.dp, palette.border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = palette.solidPanel,
                            contentColor = palette.text
                        )
                    ) {
                        Icon(Icons.Outlined.SwapVert, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(
                            sortOrder.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                        shape = RoundedCornerShape(14.dp),
                        containerColor = palette.solidPanel
                    ) {
                        listOf(
                            sortOrder.selectingMode(targetUsesAddedDate = false),
                            sortOrder.selectingMode(targetUsesAddedDate = true)
                        ).forEach { candidate ->
                            DropdownMenuItem(
                                text = { Text(candidate.label) },
                                leadingIcon = { Icon(Icons.Outlined.SwapVert, contentDescription = null) },
                                onClick = {
                                    showSortMenu = false
                                    onSortOrderChange(candidate)
                                }
                            )
                        }
                    }
                }
                OutlinedButton(
                    modifier = Modifier.height(48.dp),
                    onClick = onOpenVideoDurationFilter,
                    border = BorderStroke(
                        1.dp,
                        if (videoDurationFilter == null) palette.border else palette.primary
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (videoDurationFilter == null) palette.solidPanel else palette.chip,
                        contentColor = if (videoDurationFilter == null) palette.text else palette.primary
                    ),
                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp)
                ) {
                    Icon(Icons.Outlined.FilterAlt, contentDescription = null, modifier = Modifier.size(14.dp))
                    videoDurationFilter?.let {
                        Spacer(Modifier.width(3.dp))
                        Text(it.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
                if (items.isNotEmpty()) {
                    OutlinedButton(
                        modifier = Modifier.height(48.dp),
                        onClick = if (selectedUris.size == items.size) onClearSelection else onSelectAll,
                        border = BorderStroke(1.dp, palette.border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = palette.solidPanel,
                            contentColor = palette.text
                        )
                    ) {
                        Text(
                            if (selectedUris.size == items.size) "해제" else "전체 ${items.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        if (items.isEmpty()) {
            EmptyMediaStrip(
                mode = mode,
                recentFilter = recentFilter,
                palette = palette,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(mediaColumnCount),
                state = gridState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(items) {
                        var accumulatedZoom = 1f
                        detectTransformGestures { _, _, zoom, _ ->
                            accumulatedZoom *= zoom
                            val stepped = steppedMediaColumnCount(mediaColumnCount, accumulatedZoom)
                            if (stepped != mediaColumnCount) {
                                mediaColumnCount = stepped
                                accumulatedZoom = 1f
                            }
                        }
                    }
                    .then(
                        if (mode == MediaPickerSheetMode.Recent) {
                            Modifier.pointerInput(items) {
                                fun mediaAt(x: Float, y: Float): CalendarMediaItem? {
                                    val info = gridState.layoutInfo.visibleItemsInfo.firstOrNull { cell ->
                                        x >= cell.offset.x &&
                                            x < cell.offset.x + cell.size.width &&
                                            y >= cell.offset.y &&
                                            y < cell.offset.y + cell.size.height
                                    } ?: return null
                                    return itemByKey[info.key.toString()]
                                }

                                detectDragGestures(
                                    onDragStart = { position ->
                                        onRecentUserScroll()
                                        currentOnDragActiveChange(true)
                                        dragPosition = position
                                        mediaAt(position.x, position.y)?.let { item ->
                                            dragSelects = item.uri !in currentSelectedUris
                                            dragAnchorUri = item.uri
                                            dragInitialSelection = currentSelectedUris
                                            lastDraggedUri = item.uri
                                            applyDragSelection(item.uri)
                                        }
                                    },
                                    onDragEnd = {
                                        currentOnDragActiveChange(false)
                                        dragAnchorUri = null
                                        dragInitialSelection = null
                                        lastDraggedUri = null
                                        edgeDragDirection = 0
                                        edgeDragSpeedPxPerSecond = 0f
                                        dragPosition = null
                                    },
                                    onDragCancel = {
                                        currentOnDragActiveChange(false)
                                        dragAnchorUri = null
                                        dragInitialSelection = null
                                        lastDraggedUri = null
                                        edgeDragDirection = 0
                                        edgeDragSpeedPxPerSecond = 0f
                                        dragPosition = null
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        dragPosition = change.position
                                        val edgePx = 105.dp.toPx()
                                        val topEdgeProgress = mediaDragEdgeProgress(
                                            pointerY = change.position.y,
                                            viewportHeight = size.height.toFloat(),
                                            edgeSize = edgePx,
                                            bottomOcclusion = bottomDragOcclusionPx,
                                            direction = -1
                                        )
                                        val bottomEdgeProgress = mediaDragEdgeProgress(
                                            pointerY = change.position.y,
                                            viewportHeight = size.height.toFloat(),
                                            edgeSize = edgePx,
                                            bottomOcclusion = bottomDragOcclusionPx,
                                            direction = 1
                                        )
                                        edgeDragDirection = when {
                                            topEdgeProgress > 0f -> -1
                                            bottomEdgeProgress > 0f -> 1
                                            else -> 0
                                        }
                                        val edgeProgress = when (edgeDragDirection) {
                                            -1 -> topEdgeProgress
                                            1 -> bottomEdgeProgress
                                            else -> 0f
                                        }
                                        edgeDragSpeedPxPerSecond =
                                            (120f + 1_180f * edgeProgress * edgeProgress).dp.toPx()
                                        val probeY = mediaDragProbeY(
                                            pointerY = change.position.y,
                                            viewportHeight = size.height.toFloat(),
                                            bottomOcclusion = bottomDragOcclusionPx
                                        )
                                        mediaAt(change.position.x, probeY)?.let { item ->
                                            if (item.uri != lastDraggedUri) {
                                                lastDraggedUri = item.uri
                                                applyDragSelection(item.uri)
                                            }
                                        }
                                    }
                                )
                            }
                        } else {
                            Modifier
                        }
                    ),
                contentPadding = PaddingValues(
                    bottom = if (mode == MediaPickerSheetMode.Videos) 4.dp else 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (mode == MediaPickerSheetMode.Recent) {
                    val datedSections = items.groupBy { it.date }.toList()
                    datedSections.forEach { (date, dayItems) ->
                        item(
                            key = "date-$date",
                            span = { GridItemSpan(maxLineSpan) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = palette.chip
                                ) {
                                    Text(
                                        date.format(
                                            DateTimeFormatter.ofPattern(
                                                "yyyy년 M월 d일 EEEE",
                                                Locale.KOREAN
                                            )
                                        ),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        color = palette.text,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        items(dayItems, key = { it.uri.toString() }) { item ->
                            CalendarMediaThumb(
                                palette = palette,
                                item = item,
                                selectedOrder = selectedUris.indexOf(item.uri)
                                    .takeIf { it >= 0 }
                                    ?.plus(1),
                                onClick = { onToggle(item.uri) },
                                onLongClick = { previewItem = item }
                            )
                        }
                    }
                } else {
                    items(items, key = { it.uri.toString() }) { item ->
                        CalendarMediaThumb(
                            palette = palette,
                            item = item,
                            selectedOrder = selectedUris.indexOf(item.uri)
                                .takeIf { it >= 0 }
                                ?.plus(1),
                            onClick = { onToggle(item.uri) },
                            onLongClick = { previewItem = item }
                        )
                    }
                }
            }
        }
    }
    previewItem?.let { item ->
        CalendarMediaPreviewDialog(
            palette = palette,
            item = item,
            onDismiss = { previewItem = null },
            isSelected = item.uri in selectedUris,
            onToggleSelection = {
                onToggle(item.uri)
                previewItem = null
            }
        )
    }
}

internal fun <T> inclusiveMediaDragRange(
    items: List<T>,
    previous: T?,
    current: T
): List<T> {
    val start = items.indexOf(previous ?: current)
    val end = items.indexOf(current)
    if (start < 0 || end < 0) return listOf(current)
    return if (start <= end) items.subList(start, end + 1) else items.subList(end, start + 1)
}

internal fun <T> dragSelectionFromAnchor(
    items: List<T>,
    initialSelection: List<T>,
    anchor: T,
    current: T,
    selects: Boolean
): List<T> {
    val range = inclusiveMediaDragRange(items, anchor, current)
    return if (selects) {
        initialSelection + range.filterNot { it in initialSelection }
    } else {
        val removing = range.toSet()
        initialSelection.filterNot { it in removing }
    }
}

internal fun mediaDragEdgeProgress(
    pointerY: Float,
    viewportHeight: Float,
    edgeSize: Float,
    bottomOcclusion: Float,
    direction: Int
): Float {
    if (edgeSize <= 0f || viewportHeight <= 0f) return 0f
    return when (direction) {
        -1 -> ((edgeSize - pointerY) / edgeSize).coerceIn(0f, 1f)
        1 -> {
            val effectiveBottom = (viewportHeight - bottomOcclusion)
                .coerceAtLeast(edgeSize)
            ((pointerY - (effectiveBottom - edgeSize)) / edgeSize).coerceIn(0f, 1f)
        }
        else -> 0f
    }
}

internal fun mediaDragProbeY(
    pointerY: Float,
    viewportHeight: Float,
    bottomOcclusion: Float
): Float {
    val effectiveBottom = (viewportHeight - bottomOcclusion - 1f).coerceAtLeast(0f)
    return pointerY.coerceIn(0f, effectiveBottom)
}

internal enum class TodaySelectionAction {
    MoveAndArm,
    Select,
    MoveOnly
}

internal fun todaySelectionAction(
    isArmed: Boolean,
    hasTodayItems: Boolean
): TodaySelectionAction = when {
    !hasTodayItems -> TodaySelectionAction.MoveOnly
    isArmed -> TodaySelectionAction.Select
    else -> TodaySelectionAction.MoveAndArm
}

internal fun previousAvailableMediaDate(
    availableDates: Iterable<LocalDate>,
    selectedDates: Iterable<LocalDate>,
    today: LocalDate
): LocalDate? {
    val distinctDates = availableDates.distinct()
    val earliestSelectedDate = selectedDates.minOrNull()
    if (earliestSelectedDate != null) {
        return distinctDates.filter { it < earliestSelectedDate }.maxOrNull()
    }

    val yesterday = today.minusDays(1)
    return distinctDates.minWithOrNull(
        compareBy<LocalDate> { date ->
            kotlin.math.abs(date.toEpochDay() - yesterday.toEpochDay())
        }.thenBy { it }
    )
}

@Composable
private fun VideoDurationFilterDialog(
    current: VideoDurationFilter?,
    palette: HanClipPalette,
    onApply: (VideoDurationFilter?) -> Unit,
    onDismiss: () -> Unit
) {
    var comparison by remember(current) {
        mutableStateOf(current?.comparison ?: VideoDurationComparison.AtLeast)
    }
    var seconds by remember(current) { mutableStateOf(current?.seconds ?: 60) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        containerColor = palette.solidPanel,
        title = { Text("영상 시간 필터") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VideoDurationComparison.entries.forEach { candidate ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            color = if (comparison == candidate) palette.primary else palette.chip,
                            onClick = { comparison = candidate }
                        ) {
                            Text(
                                candidate.title,
                                modifier = Modifier.padding(vertical = 9.dp),
                                color = if (comparison == candidate) palette.onPrimary else palette.text,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(60, 180, 300, 600).forEach { presetSeconds ->
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = { seconds = presetSeconds },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (seconds == presetSeconds) palette.primary else palette.border
                            ),
                            contentPadding = PaddingValues(vertical = 7.dp)
                        ) {
                            Text("${presetSeconds / 60}분", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DurationValueStepper(
                        label = "분",
                        value = seconds / 60,
                        onMinus = { seconds = (seconds - 60).coerceAtLeast(0) },
                        onPlus = { seconds = (seconds + 60).coerceAtMost(3_599) },
                        palette = palette
                    )
                    DurationValueStepper(
                        label = "초",
                        value = seconds % 60,
                        onMinus = { seconds = (seconds - 5).coerceAtLeast(1) },
                        onPlus = { seconds = (seconds + 5).coerceAtMost(3_599) },
                        palette = palette
                    )
                }
                Text(
                    "${seconds / 60}분 ${seconds % 60}초 ${comparison.title}인 영상만 표시합니다.",
                    modifier = Modifier.fillMaxWidth(),
                    color = palette.subText,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        dismissButton = {
            OutlinedButton(onClick = { onApply(null) }) { Text("필터 해제") }
        },
        confirmButton = {
            Button(
                onClick = { onApply(VideoDurationFilter(comparison, seconds.coerceAtLeast(1))) },
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
            ) { Text("적용") }
        }
    )
}

@Composable
private fun DurationValueStepper(
    label: String,
    value: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    palette: HanClipPalette
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onMinus, contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp)) {
            Text("−", fontWeight = FontWeight.SemiBold)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value.toString(), color = palette.text, fontWeight = FontWeight.SemiBold)
            Text(label, color = palette.subText, style = MaterialTheme.typography.labelSmall)
        }
        OutlinedButton(onClick = onPlus, contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp)) {
            Text("+", fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MediaSelectionSummary(
    palette: HanClipPalette,
    items: List<CalendarMediaItem>,
    selectedUris: List<Uri>
) {
    val selectedItems = selectedUris.mapNotNull { selectedUri ->
        items.firstOrNull { it.uri == selectedUri }
    }
    val photoCount = selectedItems.count { it.kind != ClipMediaKind.Video }
    val videoCount = selectedItems.count { it.kind == ClipMediaKind.Video }
    val selectedVideoDurationMillis = selectedItems.sumOf { item ->
        item.durationMillis.takeIf { item.kind == ClipMediaKind.Video } ?: 0L
    }
    val selectionEdgeText = remember(selectedItems) { selectionEdgeText(selectedItems) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (selectedUris.isEmpty()) palette.panel else palette.chip,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                text = if (selectedUris.isEmpty()) {
                    "기본 사진첩에서 사진과 영상을 한 번에 고르면 HanClip 완성본 순서가 표시됩니다."
                } else {
                    "선택 ${selectedUris.size}개 · 선택한 순서 그대로 완성본 배치"
                },
                color = if (selectedUris.isEmpty()) palette.subText else palette.primary,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodySmall
            )
            selectionEdgeText?.let {
                Text(
                    text = it,
                    color = palette.subText,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selectedUris.isEmpty()) {
                MediaSelectionSummaryPill("Android 기본 사진첩", palette, active = false)
                MediaSelectionSummaryPill("여러 사진/영상 한 번에 선택", palette, active = false)
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    photoCount.takeIf { it > 0 }?.let {
                        MediaSelectionSummaryPill("사진 ${it}개", palette, active = true)
                    }
                    videoCount.takeIf { it > 0 }?.let {
                        MediaSelectionSummaryPill("영상 ${it}개", palette, active = true)
                        MediaSelectionSummaryPill("타격점 자동 컷", palette, active = true)
                    }
                    selectedVideoDurationMillis.takeIf { it > 0L }?.let {
                        MediaSelectionSummaryPill("원본 ${formatDurationBadge(it)}", palette, active = true)
                    }
                    selectedUris.size.takeIf { it > 1 }?.let {
                        MediaSelectionSummaryPill("1-${it} 번호순 연결", palette, active = true)
                    }
                }
            }
        }
    }
}

private fun selectionEdgeText(selectedItems: List<CalendarMediaItem>): String? {
    if (selectedItems.size <= 1) return null
    val first = selectedItems.first()
    val last = selectedItems.last()
    return "처음 ${first.selectionLabel()} → 마지막 ${last.selectionLabel()}"
}

private fun CalendarMediaItem.selectionLabel(): String {
    val type = if (kind == ClipMediaKind.Video) "영상" else "사진"
    val dateText = date.format(DateTimeFormatter.ofPattern("M월 d일", Locale.KOREAN))
    return "$type · $dateText"
}

@Composable
private fun MediaSelectionSummaryPill(
    text: String,
    palette: HanClipPalette,
    active: Boolean
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (active) palette.panel else palette.chip,
        border = BorderStroke(1.dp, if (active) palette.primary.copy(alpha = 0.42f) else palette.border)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            color = if (active) palette.text else palette.subText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyMediaStrip(
    mode: MediaPickerSheetMode,
    recentFilter: RecentMediaFilter,
    palette: HanClipPalette,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.chip,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (
                    mode == MediaPickerSheetMode.Videos || recentFilter == RecentMediaFilter.Video
                ) {
                    Icons.Outlined.MovieCreation
                } else {
                    Icons.Outlined.Photo
                },
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(30.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = when {
                    mode == MediaPickerSheetMode.Videos || recentFilter == RecentMediaFilter.Video ->
                        "이번 달 기본 사진첩에는 영상이 없습니다."
                    mode == MediaPickerSheetMode.Recent && recentFilter == RecentMediaFilter.LivePhoto ->
                        "기본 사진첩에는 모션포토가 없습니다."
                    else -> "기본 사진첩에는 사진이나 영상이 없습니다."
                },
                color = palette.text,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (mode == MediaPickerSheetMode.Recent) {
                    "필터를 바꾸거나 파일에서 미디어를 직접 가져오세요."
                } else {
                    "상단 화살표로 다른 달을 보거나 파일에서 미디어를 직접 가져오세요."
                },
                color = palette.subText,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun mediaStripTitle(
    mode: MediaPickerSheetMode,
    visibleMonth: YearMonth,
    selectedDates: Set<LocalDate>,
    items: List<CalendarMediaItem>,
    recentFilter: RecentMediaFilter
): String {
    val photoCount = items.count { it.kind != ClipMediaKind.Video }
    val videoCount = items.count { it.kind == ClipMediaKind.Video }
    val count = items.size
    if (mode == MediaPickerSheetMode.Recent) {
        return if (count == 0) {
            when (recentFilter) {
                RecentMediaFilter.Photo -> "${visibleMonth.monthValue}월 기본 사진첩에는 사진이 없습니다."
                RecentMediaFilter.LivePhoto -> "기본 사진첩에는 모션포토가 없습니다."
                RecentMediaFilter.Video -> "${visibleMonth.monthValue}월 기본 사진첩에는 영상이 없습니다."
                RecentMediaFilter.All -> "기본 사진첩에는 미디어가 없습니다."
                RecentMediaFilter.PhotoAndLivePhoto,
                RecentMediaFilter.PhotoAndVideo,
                RecentMediaFilter.LivePhotoAndVideo -> "선택한 종류의 미디어가 없습니다."
            }
        } else {
            mediaCountText("이번 달", photoCount, videoCount)
        }
    }
    if (mode == MediaPickerSheetMode.Videos) {
        return if (count == 0) {
            "${visibleMonth.monthValue}월 기본 사진첩에는 영상이 없습니다."
        } else {
            "이번 달 영상 ${videoCount}개"
        }
    }
    val selectedDateText = if (selectedDates.size == 1) {
        "${selectedDates.first().dayOfMonth}일"
    } else {
        "선택 ${selectedDates.size}일"
    }
    return if (count == 0) {
        "${selectedDateText} 기본 사진첩에는 사진이나 영상이 없습니다."
    } else {
        mediaCountText(selectedDateText, photoCount, videoCount)
    }
}

private fun mediaCountText(prefix: String, photoCount: Int, videoCount: Int): String {
    val parts = buildList {
        if (photoCount > 0) add("사진 ${photoCount}장")
        if (videoCount > 0) add("영상 ${videoCount}개")
    }
    return "$prefix ${parts.joinToString(" · ")}"
}

private fun List<CalendarMediaItem>.sortedBySortOrder(sortOrder: MediaSortOrder): List<CalendarMediaItem> {
    val timestamp: (CalendarMediaItem) -> Long = if (sortOrder.usesAddedDate) {
        { it.addedMillis }
    } else {
        { it.takenMillis }
    }
    return if (sortOrder.ascending) sortedBy(timestamp) else sortedByDescending(timestamp)
}

internal fun resolveAddedMillis(
    dateModifiedSeconds: Long,
    dateAddedSeconds: Long,
    takenMillis: Long
): Long = dateModifiedSeconds.takeIf { it > 0L }?.times(1000)
    ?: dateAddedSeconds.takeIf { it > 0L }?.times(1000)
    ?: takenMillis

private fun List<CalendarMediaItem>.filterByVideoDuration(
    durationFilter: VideoDurationFilter?
): List<CalendarMediaItem> {
    if (durationFilter == null) return this
    val thresholdMillis = durationFilter.seconds * 1_000L
    return filter { item ->
        if (item.kind != ClipMediaKind.Video) return@filter false
        val duration = item.durationMillis ?: return@filter false
        when (durationFilter.comparison) {
            VideoDurationComparison.AtLeast -> duration >= thresholdMillis
            VideoDurationComparison.AtMost -> duration <= thresholdMillis
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalendarMediaThumb(
    palette: HanClipPalette,
    item: CalendarMediaItem,
    selectedOrder: Int?,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val thumbnail by produceState<Bitmap?>(null, item.uri) {
        value = MediaImportReader.loadThumbnailBitmap(
            context = context,
            uri = item.uri,
            mediaKind = item.kind,
            targetSize = 220
        )
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (selectedOrder != null) palette.secondary.copy(alpha = 0.16f) else palette.chip
            )
            .then(
                if (onLongClick == null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier.combinedClickable(
                        onClick = onClick,
                        onLongClick = onLongClick,
                        onLongClickLabel = "미디어 크게 보기"
                    )
                }
            )
            .clearAndSetSemantics {
                contentDescription = item.displayName
                selected = selectedOrder != null
                stateDescription = selectedOrder?.let { "선택 ${it}번째" } ?: "선택 안 됨"
                role = Role.Button
                semanticsOnClick {
                    onClick()
                    true
                }
                onLongClick?.let { action ->
                    semanticsOnLongClick(label = "미디어 크게 보기") {
                        action()
                        true
                    }
                }
            }
    ) {
        if (thumbnail == null) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.Center),
                strokeWidth = 2.dp,
                color = palette.primary
            )
        } else {
            Image(
                bitmap = thumbnail!!.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        if (selectedOrder != null) {
                            scaleX = 0.86f
                            scaleY = 0.86f
                            clip = true
                            shape = RoundedCornerShape(9.dp)
                        }
                    },
                contentScale = ContentScale.Crop
            )
        }
        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 5.dp, bottom = 5.dp)
                .size(width = 20.dp, height = 18.dp),
            shape = RoundedCornerShape(7.dp),
            color = palette.text.copy(alpha = 0.32f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    when (item.kind) {
                        ClipMediaKind.Video -> Icons.Outlined.MovieCreation
                        ClipMediaKind.LivePhoto -> Icons.Outlined.MotionPhotosOn
                        ClipMediaKind.Photo -> Icons.Outlined.Photo
                    },
                    contentDescription = when (item.kind) {
                        ClipMediaKind.Video -> "영상"
                        ClipMediaKind.LivePhoto -> "모션포토"
                        ClipMediaKind.Photo -> "사진"
                    },
                    tint = palette.solidPanel.copy(alpha = 0.80f),
                    modifier = Modifier.size(12.dp)
                )
            }
        }
        if (selectedOrder != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        scaleX = 0.86f
                        scaleY = 0.86f
                    }
                    .background(palette.secondary.copy(alpha = 0.18f))
                    .border(2.4.dp, palette.secondary, RoundedCornerShape(9.dp))
            )
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 6.dp, bottom = 5.dp)
                    .size(18.dp),
                shape = RoundedCornerShape(9.dp),
                color = palette.secondary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "✓",
                        color = palette.onSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

data class CalendarMediaItem(
    val uri: Uri,
    val date: LocalDate,
    val kind: ClipMediaKind,
    val takenMillis: Long,
    val addedMillis: Long,
    val displayName: String,
    val durationMillis: Long? = null
)

private fun formatDurationBadge(durationMillis: Long): String {
    val totalSeconds = (durationMillis / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return if (minutes >= 60) {
        val hours = minutes / 60
        val remainingMinutes = minutes % 60
        "%d:%02d:%02d".format(hours, remainingMinutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}

private object CalendarMediaRepository {
    private val motionPhotoCache = java.util.concurrent.ConcurrentHashMap<String, Boolean>()

    suspend fun loadAll(context: Context): List<CalendarMediaItem> =
        withContext(Dispatchers.IO) {
            (queryCollection(
                context,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                ClipMediaKind.Photo,
                0L,
                Long.MAX_VALUE
            ) + queryCollection(
                context,
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                ClipMediaKind.Video,
                0L,
                Long.MAX_VALUE
            )).sortedByDescending { it.takenMillis }
        }

    suspend fun loadMonth(context: Context, month: YearMonth): List<CalendarMediaItem> =
        withContext(Dispatchers.IO) {
            val start = month.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val end = month.plusMonths(1).atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            (queryCollection(context, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, ClipMediaKind.Photo, start, end) +
                queryCollection(context, MediaStore.Video.Media.EXTERNAL_CONTENT_URI, ClipMediaKind.Video, start, end))
                .sortedByDescending { it.takenMillis }
        }

    suspend fun findMotionPhotoUris(
        context: Context,
        items: List<CalendarMediaItem>
    ): Set<Uri> = withContext(Dispatchers.IO) {
        items.mapNotNullTo(mutableSetOf()) { item ->
            val cacheKey = "${item.uri}|${item.addedMillis}"
            val isMotionPhoto = motionPhotoCache[cacheKey]
                ?: MediaImportReader.isMotionPhoto(context, item.uri).also {
                    motionPhotoCache[cacheKey] = it
                }
            item.uri.takeIf { isMotionPhoto }
        }
    }

    private fun queryCollection(
        context: Context,
        collection: Uri,
        kind: ClipMediaKind,
        startMillis: Long,
        endMillis: Long
    ): List<CalendarMediaItem> {
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.DATE_MODIFIED,
            MediaStore.MediaColumns.DATE_TAKEN,
            MediaStore.MediaColumns.DURATION
        )
        val startSeconds = startMillis / 1000
        val endSeconds = endMillis / 1000
        val selection = """
            (${MediaStore.MediaColumns.DATE_TAKEN} >= ? AND ${MediaStore.MediaColumns.DATE_TAKEN} < ?)
            OR ((${MediaStore.MediaColumns.DATE_TAKEN} IS NULL OR ${MediaStore.MediaColumns.DATE_TAKEN} = 0)
                AND ${MediaStore.MediaColumns.DATE_ADDED} >= ? AND ${MediaStore.MediaColumns.DATE_ADDED} < ?)
            OR ((${MediaStore.MediaColumns.DATE_TAKEN} IS NULL OR ${MediaStore.MediaColumns.DATE_TAKEN} = 0)
                AND (${MediaStore.MediaColumns.DATE_ADDED} IS NULL OR ${MediaStore.MediaColumns.DATE_ADDED} = 0)
                AND ${MediaStore.MediaColumns.DATE_MODIFIED} >= ? AND ${MediaStore.MediaColumns.DATE_MODIFIED} < ?)
        """.trimIndent()
        val selectionArgs = arrayOf(
            startMillis.toString(),
            endMillis.toString(),
            startSeconds.toString(),
            endSeconds.toString(),
            startSeconds.toString(),
            endSeconds.toString()
        )
        val sortOrder = "${MediaStore.MediaColumns.DATE_TAKEN} DESC"

        return runCatching {
            context.contentResolver.query(collection, projection, selection, selectionArgs, sortOrder)
                ?.use { cursor ->
                    val idColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                    val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                    val takenColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_TAKEN)
                    val addedColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
                    val modifiedColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)
                    val durationColumn = cursor.getColumnIndex(MediaStore.MediaColumns.DURATION)
                    buildList {
                        while (cursor.moveToNext()) {
                            val id = cursor.getLong(idColumn)
                            val takenMillis = cursor.getLong(takenColumn).takeIf { it > 0L }
                                ?.let(::normalizeMediaTimestamp)
                                ?: cursor.getLong(addedColumn).takeIf { it > 0L }?.times(1000)
                                ?: cursor.getLong(modifiedColumn).takeIf { it > 0L }?.times(1000)
                                ?: continue
                            val addedMillis = resolveAddedMillis(
                                dateModifiedSeconds = cursor.getLong(modifiedColumn),
                                dateAddedSeconds = cursor.getLong(addedColumn),
                                takenMillis = takenMillis
                            )
                            if (takenMillis !in startMillis until endMillis) continue
                            val date = Instant.ofEpochMilli(takenMillis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            val itemUri = ContentUris.withAppendedId(collection, id)
                            add(
                                CalendarMediaItem(
                                    uri = itemUri,
                                    date = date,
                                    kind = kind,
                                    takenMillis = takenMillis,
                                    addedMillis = addedMillis,
                                    displayName = cursor.getString(nameColumn)
                                        ?.takeIf { it.isNotBlank() }
                                        ?: if (kind == ClipMediaKind.Video) "영상" else "사진",
                                    durationMillis = if (kind == ClipMediaKind.Video && durationColumn >= 0) {
                                        cursor.getLong(durationColumn).takeIf { it > 0L }
                                    } else {
                                        null
                                    }
                                )
                            )
                        }
                    }
                }.orEmpty()
        }.getOrDefault(emptyList())
    }

    private fun normalizeMediaTimestamp(rawValue: Long): Long {
        return if (rawValue in 1 until 100_000_000_000L) {
            rawValue * 1_000L
        } else {
            rawValue
        }
    }
}

private object KoreanHolidayRepository {
    private const val PreferencesName = "hanclip_korean_holidays"
    private const val CachedJsonKey = "holiday_json"
    private const val CachedAtKey = "holiday_cached_at"
    private const val RefreshIntervalMillis = 24L * 60L * 60L * 1_000L
    private const val Endpoint = "https://holidays.hyunbin.page/basic.json"

    suspend fun loadYear(context: Context, year: Int): Map<LocalDate, String> =
        withContext(Dispatchers.IO) {
            val preferences = context.getSharedPreferences(PreferencesName, Context.MODE_PRIVATE)
            val cachedJson = preferences.getString(CachedJsonKey, null)
            val cached = cachedJson?.let { parseYear(it, year) }.orEmpty()
            val cacheAge = System.currentTimeMillis() - preferences.getLong(CachedAtKey, 0L)
            if (cached.isNotEmpty() && cacheAge in 0 until RefreshIntervalMillis) {
                return@withContext cached
            }
            val refreshedJson = runCatching {
                val connection = (URL(Endpoint).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4_000
                    readTimeout = 5_000
                    requestMethod = "GET"
                }
                try {
                    require(connection.responseCode in 200..299)
                    connection.inputStream.bufferedReader().use { it.readText() }
                } finally {
                    connection.disconnect()
                }
            }.getOrNull()
            if (!refreshedJson.isNullOrBlank()) {
                preferences.edit()
                    .putString(CachedJsonKey, refreshedJson)
                    .putLong(CachedAtKey, System.currentTimeMillis())
                    .apply()
                parseYear(refreshedJson, year).ifEmpty { cached }
            } else {
                cached
            }
        }

    private fun parseYear(json: String, year: Int): Map<LocalDate, String> = runCatching {
        val root = JSONObject(json)
        val dateEntries = mutableMapOf<String, Any?>()
        fun collect(objectValue: JSONObject) {
            objectValue.keys().forEach { key ->
                val value = objectValue.opt(key)
                if (key.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                    dateEntries[key] = value
                } else if (value is JSONObject) {
                    collect(value)
                }
            }
        }
        collect(root)
        dateEntries.mapNotNull { (dateText, value) ->
            val date = runCatching { LocalDate.parse(dateText) }.getOrNull()
                ?.takeIf { it.year == year }
                ?: return@mapNotNull null
            val name = when (value) {
                is JSONArray -> value.optString(0)
                is String -> value
                else -> value?.toString().orEmpty()
            }.takeIf(String::isNotBlank) ?: return@mapNotNull null
            date to name
        }.toMap()
    }.getOrDefault(emptyMap())
}
