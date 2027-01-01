package com.hanclip.android.feature.browser

import android.app.Activity
import android.content.Intent
import android.content.Context
import android.content.ContextWrapper
import android.content.ClipData
import android.content.ClipboardManager
import android.app.DownloadManager
import android.net.Uri
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardReturn
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.content.FileProvider
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.hanclip.android.core.theme.HanClipThemeStore
import com.hanclip.android.core.theme.HanClipSystemBars
import com.hanclip.android.core.theme.currentPalette
import com.hanclip.android.feature.preview.FullscreenPreviewDialog
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlinx.coroutines.delay

private const val GoogleUrl = "https://www.google.com/"
private const val PixabayMusicUrl = "https://pixabay.com/music/"
private const val MixkitMusicUrl = "https://mixkit.co/free-stock-music/"

private data class BrowserFullscreenContent(
    val view: View,
    val callback: WebChromeClient.CustomViewCallback
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnlineMusicBrowserRoute(
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val composeView = LocalView.current
    val hapticFeedback = LocalHapticFeedback.current
    val palette = HanClipThemeStore.load(context).currentPalette
    HanClipSystemBars(palette.solidPanel)
    var favorites by remember { mutableStateOf(BrowserFavoritesStore.load(context)) }
    var favoriteRemovalCandidate by remember { mutableStateOf<String?>(null) }
    var isFavoritePanelVisible by remember { mutableStateOf(false) }
    var isFavoriteManagerVisible by remember { mutableStateOf(false) }
    var targetUrl by rememberSaveable {
        mutableStateOf(favorites.firstOrNull() ?: GoogleUrl)
    }
    var addressText by rememberSaveable { mutableStateOf(targetUrl) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var isPageLoading by remember { mutableStateOf(false) }
    var detectedVideoUrl by remember { mutableStateOf<String?>(null) }
    var detectedVideoPreviewUri by remember { mutableStateOf<Uri?>(null) }
    var dismissedVideoUrl by remember { mutableStateOf<String?>(null) }
    var activeDownload by remember { mutableStateOf<BrowserDownloadTicket?>(null) }
    var downloadProgress by remember { mutableStateOf<BrowserDownloadProgress?>(null) }
    var fullscreenContent by remember { mutableStateOf<BrowserFullscreenContent?>(null) }
    val latestFullscreenContent by rememberUpdatedState(fullscreenContent)
    fun closeFullscreenVideo() {
        fullscreenContent?.callback?.onCustomViewHidden()
        fullscreenContent = null
    }

    DisposableEffect(fullscreenContent, composeView) {
        val isFullscreen = fullscreenContent != null
        val window = context.findActivity()?.window
        val controller = window?.let { WindowInsetsControllerCompat(it, composeView) }
        if (isFullscreen) {
            controller?.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller?.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            if (isFullscreen) {
                controller?.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    fun beginDownload(
        url: String,
        userAgent: String? = webView?.settings?.userAgentString,
        contentDisposition: String? = null,
        mimeType: String? = null
    ) {
        runCatching {
            enqueueBrowserDownload(
                context = context,
                url = url,
                userAgent = userAgent,
                contentDisposition = contentDisposition,
                mimeType = mimeType
            )
        }.onSuccess { ticket ->
            activeDownload = ticket
            downloadProgress = BrowserDownloadProgress(
                title = ticket.filename,
                downloadedBytes = 0L,
                totalBytes = null,
                status = DownloadManager.STATUS_PENDING
            )
        }.onFailure {
            Toast.makeText(
                context,
                "다운로드를 시작하지 못했습니다. 사이트에서 저장한 뒤 음악/원본 소리의 내 음악 파일 선택을 사용하세요.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    LaunchedEffect(activeDownload?.id) {
        val ticket = activeDownload ?: return@LaunchedEffect
        val manager = context.getSystemService(DownloadManager::class.java)
            ?: return@LaunchedEffect
        while (activeDownload?.id == ticket.id) {
            val progress = queryBrowserDownload(manager, ticket)
            if (progress != null) downloadProgress = progress
            when (progress?.status) {
                DownloadManager.STATUS_SUCCESSFUL -> {
                    Toast.makeText(
                        context,
                        "Downloads/HanClip에 ${ticket.filename} 저장을 마쳤습니다.",
                        Toast.LENGTH_LONG
                    ).show()
                    activeDownload = null
                }
                DownloadManager.STATUS_FAILED -> {
                    Toast.makeText(context, "다운로드하지 못했습니다.", Toast.LENGTH_LONG).show()
                    activeDownload = null
                }
                else -> delay(300)
            }
        }
    }

    fun loadAddress() {
        targetUrl = normalizedBrowserUrl(addressText)
        isPageLoading = true
    }

    fun closeOrGoBack() {
        val view = webView
        if (view?.canGoBack() == true) {
            view.goBack()
            canGoBack = view.canGoBack()
            canGoForward = view.canGoForward()
        } else {
            onClose()
        }
    }

    fun pasteCopiedAddressAndLoad() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val copiedAddress = clipboard
            ?.primaryClip
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.coerceToText(context)
            ?.toString()
            ?.trim()
            .orEmpty()
        if (copiedAddress.isBlank()) {
            Toast.makeText(context, "복사한 주소가 없습니다.", Toast.LENGTH_SHORT).show()
            return
        }
        addressText = copiedAddress
        targetUrl = normalizedBrowserUrl(copiedAddress)
        isPageLoading = true
    }

    fun toggleCurrentFavorite() {
        val normalized = normalizedBrowserUrl(addressText)
        val isRemoving = normalized in favorites
        favorites = if (isRemoving) {
            favorites.filterNot { it == normalized }
        } else {
            favorites + normalized
        }
        BrowserFavoritesStore.save(context, favorites)
        Toast.makeText(
            context,
            if (isRemoving) "즐겨찾기에서 해제했습니다." else "즐겨찾기에 등록했습니다.",
            Toast.LENGTH_SHORT
        ).show()
    }

    if (isFavoriteManagerVisible) {
        BrowserFavoriteManager(
                favorites = favorites,
                palette = palette,
            onFavoritesChange = { nextFavorites ->
                favorites = nextFavorites
                BrowserFavoritesStore.save(context, nextFavorites)
            },
            onShare = { BrowserFavoritesStore.share(context, favorites) },
            onClose = {
                isFavoriteManagerVisible = false
                isFavoritePanelVisible = false
            }
        )
        return
    }

    BackHandler {
        if (fullscreenContent != null) {
            closeFullscreenVideo()
        } else if (isFavoritePanelVisible) {
            isFavoritePanelVisible = false
        } else {
            val view = webView
            if (view?.canGoBack() == true) {
                view.goBack()
                canGoBack = view.canGoBack()
                canGoForward = view.canGoForward()
            } else {
                onClose()
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = palette.solidPanel
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .combinedClickable(
                            onClick = ::closeOrGoBack,
                            onLongClick = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                onClose()
                            },
                            onLongClickLabel = "브라우저 닫기"
                        )
                        .semantics(mergeDescendants = true) {
                            contentDescription = if (canGoBack) {
                                "이전 페이지, 길게 눌러 브라우저 닫기"
                            } else {
                                "브라우저 닫기"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    BrowserToolbarGlyph(
                        icon = if (canGoBack) Icons.AutoMirrored.Outlined.ArrowBack else Icons.Outlined.Close,
                        palette = palette
                    )
                }
                BasicTextField(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .background(
                            palette.panel.copy(alpha = 0.72f),
                            androidx.compose.foundation.shape.CircleShape
                        )
                        .border(
                            1.dp,
                            palette.secondary.copy(alpha = 0.14f),
                            androidx.compose.foundation.shape.CircleShape
                        ),
                    value = addressText,
                    onValueChange = { addressText = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = palette.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { loadAddress() }),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (addressText.isBlank()) {
                                Text(
                                    "웹 주소 입력",
                                    color = palette.subText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            innerTextField()
                        }
                    }
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .combinedClickable(
                            onClick = {
                                if (isPageLoading) {
                                    webView?.stopLoading()
                                    isPageLoading = false
                                } else {
                                    loadAddress()
                                }
                            },
                            onLongClick = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                pasteCopiedAddressAndLoad()
                            },
                            onLongClickLabel = "복사한 주소로 이동"
                        )
                        .semantics(mergeDescendants = true) {
                            contentDescription = if (isPageLoading) {
                                "로딩 중지"
                            } else {
                                "주소로 이동, 길게 눌러 복사한 주소로 이동"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    BrowserToolbarGlyph(
                        icon = if (isPageLoading) Icons.Outlined.Close else Icons.AutoMirrored.Outlined.KeyboardReturn,
                        isPrimary = true,
                        palette = palette
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .combinedClickable(onClick = { webView?.reload() }),
                    contentAlignment = Alignment.Center
                ) {
                    BrowserToolbarGlyph(icon = Icons.Outlined.Refresh, palette = palette)
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .combinedClickable(
                            onClick = { isFavoritePanelVisible = !isFavoritePanelVisible },
                            onLongClick = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                toggleCurrentFavorite()
                            },
                            onLongClickLabel = "현재 주소 즐겨찾기 등록 또는 해제"
                        )
                        .semantics(mergeDescendants = true) {
                            contentDescription = "즐겨찾기 목록, 길게 눌러 현재 주소 등록 또는 해제"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    BrowserToolbarGlyph(
                        icon = Icons.Outlined.Bookmark,
                        palette = palette,
                        isSelected = favorites.contains(normalizedBrowserUrl(addressText)),
                        tint = if (favorites.contains(normalizedBrowserUrl(addressText))) {
                            palette.primary
                        } else {
                            palette.text.copy(alpha = 0.68f)
                        }
                    )
                }
            }

            detectedVideoUrl?.let { videoUrl ->
                BrowserDetectedVideoPanel(
                    palette = palette,
                    onDownload = {
                        beginDownload(videoUrl, mimeType = "video/mp4")
                        detectedVideoUrl = null
                    },
                    onPreview = { detectedVideoPreviewUri = Uri.parse(videoUrl) },
                    onDismiss = {
                        dismissedVideoUrl = videoUrl
                        detectedVideoUrl = null
                    }
                )
            }
            activeDownload?.let { ticket ->
                BrowserDownloadPanel(
                    title = downloadProgress?.title ?: ticket.filename,
                    downloadedBytes = downloadProgress?.downloadedBytes ?: 0L,
                    totalBytes = downloadProgress?.totalBytes,
                    palette = palette,
                    onCancel = {
                        context.getSystemService(DownloadManager::class.java)?.remove(ticket.id)
                        activeDownload = null
                        downloadProgress = null
                        Toast.makeText(context, "다운로드를 취소했습니다.", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                factory = { appContext ->
                    WebView(appContext).apply {
                        webView = this
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        addJavascriptInterface(
                            BrowserVideoBridge { source ->
                                if (source != dismissedVideoUrl && isDownloadableVideoUrl(source)) {
                                    detectedVideoUrl = source
                                }
                            },
                            "HanClipVideo"
                        )
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView,
                                request: WebResourceRequest
                            ): Boolean = false

                            override fun onPageStarted(
                                view: WebView,
                                url: String?,
                                favicon: android.graphics.Bitmap?
                            ) {
                                super.onPageStarted(view, url, favicon)
                                isPageLoading = true
                            }

                            override fun onPageFinished(view: WebView, url: String?) {
                                super.onPageFinished(view, url)
                                isPageLoading = false
                                url?.let {
                                    addressText = it
                                    targetUrl = it
                                }
                                canGoBack = view.canGoBack()
                                canGoForward = view.canGoForward()
                                installBrowserVideoDetection(view)
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onShowCustomView(
                                view: View?,
                                callback: CustomViewCallback?
                            ) {
                                if (view == null || callback == null) return
                                fullscreenContent?.callback?.onCustomViewHidden()
                                fullscreenContent = BrowserFullscreenContent(view, callback)
                            }

                            override fun onHideCustomView() {
                                closeFullscreenVideo()
                            }
                        }
                        setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                            if (isDownloadableVideo(url, mimeType)) {
                                if (url != dismissedVideoUrl) detectedVideoUrl = url
                            } else {
                                beginDownload(url, userAgent, contentDisposition, mimeType)
                            }
                        }
                        loadUrl(targetUrl)
                    }
                },
                update = { view ->
                    if (view.url != targetUrl) {
                        view.loadUrl(targetUrl)
                    }
                },
                onRelease = { view ->
                    latestFullscreenContent?.callback?.onCustomViewHidden()
                    view.stopLoading()
                    view.removeJavascriptInterface("HanClipVideo")
                    view.setDownloadListener(null)
                    view.webChromeClient = WebChromeClient()
                    view.webViewClient = WebViewClient()
                    view.removeAllViews()
                    view.destroy()
                }
            )
        }
        if (isFavoritePanelVisible) {
            BrowserFavoritesFloatingPanel(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(start = 12.dp, top = 58.dp, end = 12.dp)
                    .zIndex(2f),
                favorites = favorites,
                maxPanelHeight = (maxHeight - 90.dp).coerceAtLeast(136.dp),
                palette = palette,
                onManage = { isFavoriteManagerVisible = true },
                onOpen = { favorite ->
                    addressText = favorite
                    targetUrl = favorite
                    isFavoritePanelVisible = false
                },
                onRemove = { favorite ->
                    favoriteRemovalCandidate = favorite
                },
                onMakeHome = { favorite ->
                    favorites = listOf(favorite) + favorites.filterNot { it == favorite }
                    BrowserFavoritesStore.save(context, favorites)
                }
            )
        }
        favoriteRemovalCandidate?.let { favorite ->
            AlertDialog(
                onDismissRequest = { favoriteRemovalCandidate = null },
                dismissButton = {
                    OutlinedButton(onClick = { favoriteRemovalCandidate = null }) { Text("취소") }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            favorites = favorites.filterNot { it == favorite }
                            BrowserFavoritesStore.save(context, favorites)
                            favoriteRemovalCandidate = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError)
                    ) { Text("삭제") }
                },
                title = { Text("즐겨찾기를 삭제할까요?") },
                text = { Text(browserFavoriteTitle(favorite)) },
                containerColor = palette.solidPanel,
                titleContentColor = palette.text,
                textContentColor = palette.subText
            )
        }
        fullscreenContent?.let { content ->
            key(content.view) {
                BrowserFullscreenVideo(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(10f),
                    content = content
                )
            }
        }
        detectedVideoPreviewUri?.let { previewUri ->
            FullscreenPreviewDialog(
                uri = previewUri,
                onClose = { detectedVideoPreviewUri = null }
            )
        }
        }
    }
}

@Composable
private fun BrowserFullscreenVideo(
    modifier: Modifier,
    content: BrowserFullscreenContent
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            FrameLayout(context).apply {
                setBackgroundColor(android.graphics.Color.BLACK)
                (content.view.parent as? ViewGroup)?.removeView(content.view)
                addView(
                    content.view,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                )
            }
        },
        onRelease = { container ->
            container.removeView(content.view)
        }
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun BrowserFavoritesFloatingPanel(
    modifier: Modifier,
    favorites: List<String>,
    maxPanelHeight: androidx.compose.ui.unit.Dp,
    palette: com.hanclip.android.core.theme.HanClipPalette,
    onManage: () -> Unit,
    onOpen: (String) -> Unit,
    onRemove: (String) -> Unit,
    onMakeHome: (String) -> Unit
) {
    val listState = rememberLazyListState()
    val desiredHeight = if (favorites.isEmpty()) {
        112.dp
    } else {
        (53 + 16 + favorites.size * 50 + (favorites.size - 1).coerceAtLeast(0) * 4).dp
    }
    val panelHeight = minOf(desiredHeight, maxPanelHeight)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(panelHeight),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
        color = palette.solidPanel,
        border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.22f)),
        shadowElevation = 14.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(53.dp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = palette.text,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        "즐겨찾기",
                        color = palette.text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                IconButton(onClick = onManage, modifier = Modifier.size(48.dp)) {
                    Icon(
                        Icons.Outlined.Tune,
                        contentDescription = "즐겨찾기 편집",
                        tint = palette.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (favorites.isEmpty()) {
                    Text(
                        "등록된 즐겨찾기가 없습니다.",
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(horizontal = 14.dp),
                        color = palette.subText
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 8.dp, end = 12.dp, bottom = 8.dp),
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(favorites, key = { it }) { favorite ->
                            BrowserFavoriteRow(
                                favorite = favorite,
                                isHome = favorite == favorites.firstOrNull(),
                                palette = palette,
                                onOpen = { onOpen(favorite) },
                                onRemove = { onRemove(favorite) },
                                onMakeHome = { onMakeHome(favorite) }
                            )
                        }
                    }
                    if (listState.canScrollBackward || listState.canScrollForward) {
                        BrowserFavoritesScrollbar(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxHeight()
                                .width(5.dp),
                            state = listState,
                            totalItems = favorites.size,
                            trackColor = palette.border.copy(alpha = 0.42f),
                            thumbColor = palette.primary.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowserFavoritesScrollbar(
    modifier: Modifier,
    state: androidx.compose.foundation.lazy.LazyListState,
    totalItems: Int,
    trackColor: Color,
    thumbColor: Color
) {
    val visibleItems = state.layoutInfo.visibleItemsInfo
    val visibleCount = visibleItems.size.coerceAtLeast(1)
    val scrollableItems = (totalItems - visibleCount).coerceAtLeast(1)
    val firstItemSize = visibleItems.firstOrNull()?.size?.coerceAtLeast(1) ?: 1
    val progress = (
        state.firstVisibleItemIndex + state.firstVisibleItemScrollOffset.toFloat() / firstItemSize
    ).div(scrollableItems).coerceIn(0f, 1f)
    Canvas(modifier = modifier.padding(vertical = 5.dp)) {
        val thumbHeight = (size.height * visibleCount / totalItems.coerceAtLeast(1))
            .coerceAtLeast(24.dp.toPx())
            .coerceAtMost(size.height)
        val thumbTop = (size.height - thumbHeight) * progress
        drawRoundRect(trackColor, cornerRadius = CornerRadius(size.width, size.width))
        drawRoundRect(
            color = thumbColor,
            topLeft = Offset(0f, thumbTop),
            size = Size(size.width, thumbHeight),
            cornerRadius = CornerRadius(size.width, size.width)
        )
    }
}

private data class BrowserDownloadTicket(
    val id: Long,
    val filename: String
)

private data class BrowserDownloadProgress(
    val title: String,
    val downloadedBytes: Long,
    val totalBytes: Long?,
    val status: Int
)

private class BrowserVideoBridge(
    private val onDetected: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun report(source: String) {
        val normalized = source.trim()
        if (normalized.isNotEmpty()) mainHandler.post { onDetected(normalized) }
    }
}

private fun installBrowserVideoDetection(webView: WebView) {
    webView.evaluateJavascript(
        """
        (() => {
          const report = () => {
            const videos = Array.from(document.querySelectorAll('video'));
            const video = videos.find(item =>
              item.currentSrc || item.src || item.querySelector('source')?.src
            );
            if (!video) return;
            const source = video.currentSrc || video.src ||
              video.querySelector('source')?.src || '';
            if (source) HanClipVideo.report(source);
          };
          report();
          document.addEventListener('loadedmetadata', report, true);
          if (!window.__hanclipVideoObserver) {
            window.__hanclipVideoObserver = new MutationObserver(report);
            window.__hanclipVideoObserver.observe(document.documentElement, {
              childList: true,
              subtree: true,
              attributes: true,
              attributeFilter: ['src']
            });
          }
        })();
        """.trimIndent(),
        null
    )
}

private fun isDownloadableVideo(url: String, mimeType: String?): Boolean =
    mimeType?.lowercase()?.let { it.startsWith("video/") && !it.contains("mpegurl") } == true ||
        isDownloadableVideoUrl(url)

private fun isDownloadableVideoUrl(url: String): Boolean {
    val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
    if (uri.scheme !in setOf("http", "https")) return false
    return uri.lastPathSegment
        ?.substringBefore('?')
        ?.substringAfterLast('.', "")
        ?.lowercase() in setOf("mp4", "mov", "m4v", "webm")
}

private fun queryBrowserDownload(
    manager: DownloadManager,
    ticket: BrowserDownloadTicket
): BrowserDownloadProgress? {
    return manager.query(DownloadManager.Query().setFilterById(ticket.id))?.use { cursor ->
        if (!cursor.moveToFirst()) return@use null
        val status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
        val downloaded = cursor.getLong(
            cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
        ).coerceAtLeast(0L)
        val rawTotal = cursor.getLong(
            cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
        )
        BrowserDownloadProgress(
            title = ticket.filename,
            downloadedBytes = downloaded,
            totalBytes = rawTotal.takeIf { it > 0L },
            status = status
        )
    }
}

@Composable
private fun BrowserToolbarGlyph(
    icon: ImageVector,
    palette: com.hanclip.android.core.theme.HanClipPalette,
    isPrimary: Boolean = false,
    isSelected: Boolean = false,
    tint: Color = if (isPrimary) palette.onPrimary else palette.text.copy(alpha = 0.68f)
) {
    Surface(
        modifier = Modifier.size(32.dp),
        shape = androidx.compose.foundation.shape.CircleShape,
        color = when {
            isPrimary -> palette.primary
            isSelected -> palette.primary.copy(alpha = 0.12f)
            else -> palette.panel.copy(alpha = 0.90f)
        },
        border = BorderStroke(
            1.dp,
            when {
                isPrimary -> palette.primary.copy(alpha = 0.34f)
                isSelected -> palette.primary.copy(alpha = 0.30f)
                else -> palette.secondary.copy(alpha = 0.14f)
            }
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
        }
    }
}

@Composable
private fun BrowserDetectedVideoPanel(
    palette: com.hanclip.android.core.theme.HanClipPalette,
    onDownload: () -> Unit,
    onPreview: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .padding(top = 12.dp)
            .fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
        color = palette.solidPanel,
        border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp).height(52.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Filled.SmartDisplay,
                contentDescription = null,
                tint = palette.text,
                modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.weight(1f))
            Button(
                onClick = onDownload,
                modifier = Modifier.semantics { contentDescription = "영상 다운로드" },
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
            ) {
                Text("다운", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onPreview,
                modifier = Modifier.semantics { contentDescription = "감지된 영상 전체 화면 보기" },
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
            ) {
                Text("보기", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onDismiss, shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)) {
                Text("닫기", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BrowserDownloadPanel(
    title: String,
    downloadedBytes: Long,
    totalBytes: Long?,
    palette: com.hanclip.android.core.theme.HanClipPalette,
    onCancel: () -> Unit
) {
    Surface(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .padding(top = 12.dp)
            .fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
        color = palette.solidPanel,
        border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.32f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "가져오는 중 · $title",
                    modifier = Modifier.weight(1f),
                    color = palette.text,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                IconButton(onClick = onCancel, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "다운로드 취소", tint = palette.primary)
                }
            }
            if (totalBytes != null) {
                LinearProgressIndicator(
                    progress = { (downloadedBytes.toFloat() / totalBytes).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = palette.primary,
                    trackColor = palette.secondary.copy(alpha = 0.24f)
                )
            } else {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = palette.primary,
                    trackColor = palette.secondary.copy(alpha = 0.24f)
                )
            }
        }
    }
}

private fun enqueueBrowserDownload(
    context: Context,
    url: String,
    userAgent: String?,
    contentDisposition: String?,
    mimeType: String?
): BrowserDownloadTicket {
    val uri = Uri.parse(url)
    val filename = URLUtil.guessFileName(url, contentDisposition, mimeType)
        .ifBlank { "HanClip-download" }
    val request = DownloadManager.Request(uri)
        .setTitle(filename)
        .setDescription("HanClip 브라우저 다운로드")
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        .setDestinationInExternalPublicDir(
            Environment.DIRECTORY_DOWNLOADS,
            "HanClip/$filename"
        )
        .setAllowedOverMetered(true)
        .setAllowedOverRoaming(true)
    if (!mimeType.isNullOrBlank()) {
        request.setMimeType(mimeType)
    }
    if (!userAgent.isNullOrBlank()) {
        request.addRequestHeader("User-Agent", userAgent)
    }
    CookieManager.getInstance().getCookie(url)
        ?.takeIf { it.isNotBlank() }
        ?.let { request.addRequestHeader("Cookie", it) }
    val manager = context.getSystemService(DownloadManager::class.java)
        ?: error("다운로드 관리자를 사용할 수 없습니다.")
    return BrowserDownloadTicket(
        id = manager.enqueue(request),
        filename = filename
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BrowserFavoriteRow(
    favorite: String,
    isHome: Boolean,
    palette: com.hanclip.android.core.theme.HanClipPalette,
    onOpen: () -> Unit,
    onMakeHome: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(palette.panel.copy(alpha = 0.84f), androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .combinedClickable(
                    onClick = {},
                    onLongClick = onMakeHome,
                    onLongClickLabel = "홈페이지로 지정"
                )
                .semantics { contentDescription = "${browserFavoriteTitle(favorite)} 아이콘, 길게 눌러 홈페이지로 지정" },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Public, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
        }
        Surface(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            onClick = onOpen,
            color = Color.Transparent
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = browserFavoriteTitle(favorite),
                        color = palette.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = favorite,
                        color = palette.subText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isHome) {
                    Icon(Icons.Outlined.Home, contentDescription = "홈페이지", tint = palette.primary, modifier = Modifier.size(14.dp))
                }
            }
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Outlined.Delete, contentDescription = "${browserFavoriteTitle(favorite)} 즐겨찾기 삭제", tint = palette.subText)
        }
    }
}

@Composable
private fun BrowserFavoriteManager(
    favorites: List<String>,
    palette: com.hanclip.android.core.theme.HanClipPalette,
    onFavoritesChange: (List<String>) -> Unit,
    onShare: () -> Unit,
    onClose: () -> Unit
) {
    var pendingRemoval by remember { mutableStateOf<String?>(null) }
    var isRemoveAllConfirmationVisible by remember { mutableStateOf(false) }
    BackHandler(onBack = onClose)
    Surface(modifier = Modifier.fillMaxSize(), color = palette.solidPanel) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { isRemoveAllConfirmationVisible = true },
                    enabled = favorites.isNotEmpty()
                ) {
                    Icon(Icons.Outlined.Delete, contentDescription = null)
                    Text("전체삭제")
                }
                Text("즐겨찾기", color = palette.text, fontWeight = FontWeight.Black)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onShare, enabled = favorites.isNotEmpty()) {
                        Icon(Icons.Outlined.IosShare, contentDescription = "현재 즐겨찾기 파일로 저장", tint = palette.primary)
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Outlined.Close, contentDescription = "닫기", tint = palette.primary)
                    }
                }
            }
            if (favorites.isEmpty()) {
                Text(
                    "등록된 즐겨찾기가 없습니다.",
                    modifier = Modifier.padding(vertical = 28.dp),
                    color = palette.subText
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    favorites.forEachIndexed { index, favorite ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                            color = palette.panel,
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        browserFavoriteTitle(favorite),
                                        color = palette.text,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        favorite,
                                        color = palette.subText,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val next = favorites.toMutableList()
                                        next.add(index - 1, next.removeAt(index))
                                        onFavoritesChange(next)
                                    },
                                    enabled = index > 0
                                ) {
                                    Icon(Icons.Outlined.KeyboardArrowUp, contentDescription = "위로 이동")
                                }
                                IconButton(
                                    onClick = {
                                        val next = favorites.toMutableList()
                                        next.add(index + 1, next.removeAt(index))
                                        onFavoritesChange(next)
                                    },
                                    enabled = index < favorites.lastIndex
                                ) {
                                    Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "아래로 이동")
                                }
                                IconButton(onClick = {
                                    pendingRemoval = favorite
                                }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "${browserFavoriteTitle(favorite)} 삭제")
                                }
                            }
                        }
                    }
                }
            }
            Text(
                "첫 항목이 브라우저 홈페이지입니다. 위·아래 버튼으로 순서를 바꿀 수 있습니다.",
                color = palette.subText,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
    pendingRemoval?.let { favorite ->
        AlertDialog(
            onDismissRequest = { pendingRemoval = null },
            dismissButton = { OutlinedButton(onClick = { pendingRemoval = null }) { Text("취소") } },
            confirmButton = {
                Button(
                    onClick = {
                        onFavoritesChange(favorites.filterNot { it == favorite })
                        pendingRemoval = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError)
                ) { Text("삭제") }
            },
            title = { Text("즐겨찾기를 삭제할까요?") },
            text = { Text(browserFavoriteTitle(favorite)) },
            containerColor = palette.solidPanel,
            titleContentColor = palette.text,
            textContentColor = palette.subText
        )
    }
    if (isRemoveAllConfirmationVisible) {
        AlertDialog(
            onDismissRequest = { isRemoveAllConfirmationVisible = false },
            dismissButton = { OutlinedButton(onClick = { isRemoveAllConfirmationVisible = false }) { Text("취소") } },
            confirmButton = {
                Button(
                    onClick = {
                        onFavoritesChange(emptyList())
                        isRemoveAllConfirmationVisible = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError)
                ) { Text("전체삭제") }
            },
            title = { Text("즐겨찾기를 모두 삭제할까요?") },
            text = { Text("삭제한 즐겨찾기는 복구할 수 없습니다.") },
            containerColor = palette.solidPanel,
            titleContentColor = palette.text,
            textContentColor = palette.subText
        )
    }
}

object BrowserFavoritesStore {
    private const val PreferencesName = "hanclip_browser_preferences"
    private const val FavoritesKey = "favorites"
    const val ArchiveMimeType = "application/vnd.hanclip.browser-favorites+json"
    private const val ArchiveExtension = "hanclipfavorites"
    val DefaultFavorites = listOf(
        GoogleUrl,
        PixabayMusicUrl,
        MixkitMusicUrl,
        "https://intosharp.com/"
    )

    fun load(context: Context): List<String> {
        val preferences = context.getSharedPreferences(PreferencesName, Context.MODE_PRIVATE)
        if (!preferences.contains(FavoritesKey)) return DefaultFavorites
        val raw = preferences.getString(FavoritesKey, "").orEmpty()
        val loaded = raw
            .split('\n')
            .map { it.trim() }
            .filter { it.isNotBlank() }
        if (loaded.firstOrNull() == PixabayMusicUrl && GoogleUrl !in loaded) {
            return listOf(GoogleUrl) + loaded
        }
        return loaded
    }

    fun save(context: Context, favorites: List<String>) {
        val normalized = favorites
            .map(::normalizedBrowserUrl)
            .distinct()
        context.getSharedPreferences(PreferencesName, Context.MODE_PRIVATE)
            .edit()
            .putString(FavoritesKey, normalized.joinToString("\n"))
            .apply()
    }

    fun merge(context: Context, importedFavorites: List<String>): BrowserFavoritesMergeResult {
        val merged = mutableListOf<String>()
        val indexByAddress = mutableMapOf<String, Int>()

        load(context).forEach { value ->
            val normalized = normalizedBrowserUrl(value)
            val key = browserFavoriteAddressKey(normalized) ?: return@forEach
            indexByAddress[key] = merged.size
            merged.add(normalized)
        }

        var addedCount = 0
        val replacedAddresses = mutableSetOf<String>()
        importedFavorites.forEach { value ->
            val normalized = normalizedBrowserUrl(value)
            val key = browserFavoriteAddressKey(normalized) ?: return@forEach
            val existingIndex = indexByAddress[key]
            if (existingIndex == null) {
                indexByAddress[key] = merged.size
                merged.add(normalized)
                addedCount += 1
            } else {
                merged[existingIndex] = normalized
                replacedAddresses += key
            }
        }

        save(context, merged)
        return BrowserFavoritesMergeResult(
            addedCount = addedCount,
            replacedCount = replacedAddresses.size,
            totalCount = merged.size
        )
    }

    fun parseArchive(context: Context, uri: Uri): List<String> {
        val text = if (uri.scheme == "file") {
            uri.path?.let { path ->
                runCatching { File(path).readText() }.getOrNull()
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader().use { it.readText() }
            }
        }.orEmpty()
        if (text.isBlank()) return emptyList()
        val json = JSONObject(text)
        val favorites = json.optJSONArray("favorites") ?: JSONArray()
        return List(favorites.length()) { index ->
            favorites.optString(index)
        }.filter { it.isNotBlank() }
    }

    fun share(context: Context, favorites: List<String>) {
        val archive = JSONObject()
            .put("version", 1)
            .put("favorites", JSONArray().also { array ->
                favorites.map(::normalizedBrowserUrl).distinct().forEach(array::put)
            })
            .toString(2)
        val directory = File(context.cacheDir, "browser-favorites").apply { mkdirs() }
        val file = File(directory, "HanClip-Favorites.$ArchiveExtension")
        file.writeText(archive)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = ArchiveMimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newUri(context.contentResolver, "HanClip Favorites", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "HanClip 즐겨찾기 공유"))
    }
}

data class BrowserFavoritesMergeResult(
    val addedCount: Int,
    val replacedCount: Int,
    val totalCount: Int
)

fun browserFavoritesImportMessage(result: BrowserFavoritesMergeResult): String = when {
    result.addedCount > 0 && result.replacedCount > 0 ->
        "브라우저 즐겨찾기 ${result.addedCount}개를 추가하고 ${result.replacedCount}개를 덮어썼습니다."
    result.addedCount > 0 ->
        "브라우저 즐겨찾기 ${result.addedCount}개를 추가했습니다."
    result.replacedCount > 0 ->
        "브라우저 즐겨찾기 ${result.replacedCount}개를 덮어썼습니다."
    else ->
        "가져올 브라우저 즐겨찾기가 없습니다."
}

private fun normalizedBrowserUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return GoogleUrl
    if (URLUtil.isNetworkUrl(trimmed)) return trimmed
    if (trimmed.contains(".") && !trimmed.contains(" ")) return "https://$trimmed"
    return "https://www.google.com/search?q=" + Uri.encode("$trimmed free music")
}

private fun browserFavoriteTitle(url: String): String {
    val uri = Uri.parse(url)
    val host = uri.host.orEmpty().ifBlank { return url }
    val path = uri.path.orEmpty().trim('/')
    return if (path.isBlank()) host else "$host/$path"
}

private fun browserFavoriteAddressKey(url: String): String? {
    val normalized = normalizedBrowserUrl(url)
    val uri = Uri.parse(normalized)
    val scheme = uri.scheme?.lowercase()?.takeIf { it == "http" || it == "https" }
        ?: return null
    val host = uri.host?.lowercase() ?: return null
    val path = uri.path.orEmpty().trimEnd('/').ifBlank { "/" }
    val port = uri.port.takeIf { it >= 0 && !(
        scheme == "https" && it == 443 || scheme == "http" && it == 80
    ) }
    val authority = if (port == null) host else "$host:$port"
    return uri.buildUpon()
        .scheme(scheme)
        .encodedAuthority(authority)
        .encodedPath(path)
        .fragment(null)
        .build()
        .toString()
}
