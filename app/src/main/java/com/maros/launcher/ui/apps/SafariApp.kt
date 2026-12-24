package com.maros.launcher.ui.apps

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.maros.launcher.model.BookmarkItem
import com.maros.launcher.ui.components.HomeBar
import com.maros.launcher.ui.theme.MarColors
import java.net.URLEncoder
import java.util.UUID

private data class BrowserTab(
    val id: String,
    val title: String = "Start Page",
    val url: String? = null
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SafariApp(
    initialUrl: String? = null,
    bookmarks: List<BookmarkItem>,
    onAddBookmark: (BookmarkItem) -> Unit,
    onClose: () -> Unit
) {
    val p = MarColors.palette
    val context = LocalContext.current
    val tabs = remember {
        mutableStateListOf(
            BrowserTab(
                id = UUID.randomUUID().toString(),
                title = if (initialUrl != null) "Web" else "Start Page",
                url = initialUrl
            )
        )
    }
    var activeTabId by remember { mutableStateOf(tabs.first().id) }
    var showTabSwitcher by remember { mutableStateOf(false) }
    var addressText by remember(activeTabId) { mutableStateOf(tabs.firstOrNull { it.id == activeTabId }?.url ?: "") }
    var progress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val activeTab = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()

    fun updateActiveTab(transform: (BrowserTab) -> BrowserTab) {
        val idx = tabs.indexOfFirst { it.id == activeTabId }
        if (idx >= 0) tabs[idx] = transform(tabs[idx])
    }

    fun navigateTo(raw: String) {
        val target = normalizeUrlOrSearch(raw) ?: return
        addressText = target
        updateActiveTab { it.copy(url = target, title = hostLabel(target)) }
        webViewRef?.loadUrl(target)
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.appBackground)
            .imePadding()
    ) {
        // Slim top progress area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .background(p.cardBackground)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    activeTab.title,
                    color = p.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Done",
                    color = p.accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onClose() }
                )
            }
            if (progress in 1..99) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    color = p.accent,
                    trackColor = Color.Transparent,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(2.5.dp)
                )
            }
        }

        // Main content area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                showTabSwitcher -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(p.appBackground)
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Open Tabs (${tabs.size})", color = p.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(p.accent)
                                    .clickable {
                                        val nt = BrowserTab(UUID.randomUUID().toString())
                                        tabs.add(nt)
                                        activeTabId = nt.id
                                        addressText = ""
                                        showTabSwitcher = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "New tab", tint = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(tabs, key = { it.id }) { tab ->
                                val isCurrent = tab.id == activeTabId
                                Column(
                                    modifier = Modifier
                                        .height(128.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(p.cardBackground)
                                        .border(if (isCurrent) 2.dp else 0.75.dp, if (isCurrent) p.accent else p.divider, RoundedCornerShape(20.dp))
                                        .clickable {
                                            activeTabId = tab.id
                                            addressText = tab.url ?: ""
                                            showTabSwitcher = false
                                        }
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(tab.title, color = p.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f))
                                        if (tabs.size > 1) {
                                            Icon(
                                                Icons.Rounded.Close,
                                                contentDescription = "Close tab",
                                                tint = p.textMuted,
                                                modifier = Modifier.size(16.dp).clickable {
                                                    tabs.remove(tab)
                                                    if (activeTabId == tab.id) activeTabId = tabs.first().id
                                                }
                                            )
                                        }
                                    }
                                    Text(
                                        tab.url?.let { hostLabel(it) } ?: "Favorites & Start Page",
                                        color = p.textMuted,
                                        fontSize = 11.5.sp,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }

                activeTab.url == null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        Text("Favorites", color = p.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Mar OS 11.5 Safari Start Page", color = p.textMuted, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(18.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(bookmarks) { bm ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { navigateTo(bm.url) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color(bm.accentHex)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(bm.shortCode, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(bm.title, color = p.textPrimary, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                else -> {
                    val targetUrl = activeTab.url
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.allowFileAccess = false
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.setSupportZoom(true)
                                settings.builtInZoomControls = true
                                settings.displayZoomControls = false

                                webViewClient = object : WebViewClient() {
                                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                        if (url != null) {
                                            addressText = url
                                            updateActiveTab { it.copy(url = url, title = hostLabel(url)) }
                                        }
                                        canGoBack = view?.canGoBack() == true
                                        canGoForward = view?.canGoForward() == true
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        canGoBack = view?.canGoBack() == true
                                        canGoForward = view?.canGoForward() == true
                                        val title = view?.title?.takeIf { it.isNotBlank() }
                                        if (title != null) updateActiveTab { it.copy(title = title) }
                                    }

                                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                        val uri = request?.url ?: return false
                                        val scheme = uri.scheme?.lowercase() ?: return false
                                        if (scheme == "http" || scheme == "https") return false
                                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                                        return true
                                    }
                                }

                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        progress = newProgress
                                    }
                                }

                                webViewRef = this
                                loadUrl(targetUrl)
                            }
                        },
                        update = { wv ->
                            webViewRef = wv
                            if (wv.url != targetUrl && targetUrl.isNotBlank()) {
                                wv.loadUrl(targetUrl)
                            }
                        }
                    )
                }
            }
        }

        // Thumb-friendly bottom bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(p.cardBackground)
                .border(0.5.dp, p.divider, RoundedCornerShape(0.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(p.cardElevated)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = p.textMuted, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (addressText.isEmpty()) Text("Search or enter website", color = p.textMuted, fontSize = 14.sp)
                    BasicTextField(
                        value = addressText,
                        onValueChange = { addressText = it },
                        singleLine = true,
                        textStyle = TextStyle(color = p.textPrimary, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { navigateTo(addressText) }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Icon(
                    Icons.Rounded.Refresh,
                    contentDescription = "Reload",
                    tint = p.textPrimary,
                    modifier = Modifier
                        .size(19.dp)
                        .clickable {
                            if (activeTab.url == null && addressText.isNotBlank()) navigateTo(addressText)
                            else webViewRef?.reload()
                        }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.ArrowBackIosNew,
                    contentDescription = "Back",
                    tint = if (canGoBack) p.textPrimary else p.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp).clickable(enabled = canGoBack) { webViewRef?.goBack() }
                )
                Icon(
                    Icons.Rounded.ArrowForwardIos,
                    contentDescription = "Forward",
                    tint = if (canGoForward) p.textPrimary else p.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp).clickable(enabled = canGoForward) { webViewRef?.goForward() }
                )
                Icon(
                    Icons.Rounded.Home,
                    contentDescription = "Start Page",
                    tint = p.textPrimary,
                    modifier = Modifier.size(22.dp).clickable {
                        updateActiveTab { it.copy(url = null, title = "Start Page") }
                        addressText = ""
                        showTabSwitcher = false
                    }
                )
                Icon(
                    Icons.Rounded.BookmarkAdd,
                    contentDescription = "Bookmark",
                    tint = p.textPrimary,
                    modifier = Modifier.size(22.dp).clickable {
                        val u = activeTab.url ?: return@clickable
                        val title = activeTab.title.take(16)
                        val code = title.take(2).uppercase()
                        onAddBookmark(BookmarkItem(title, u, code, 0xFF14B8A6))
                    }
                )
                Icon(
                    Icons.Rounded.Share,
                    contentDescription = "Share",
                    tint = p.textPrimary,
                    modifier = Modifier.size(20.dp).clickable {
                        val u = activeTab.url ?: return@clickable
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, u)
                        }
                        runCatching { context.startActivity(Intent.createChooser(share, "Share Link")) }
                    }
                )
                Icon(
                    Icons.Rounded.Layers,
                    contentDescription = "Tabs",
                    tint = if (showTabSwitcher) p.accent else p.textPrimary,
                    modifier = Modifier.size(22.dp).clickable { showTabSwitcher = !showTabSwitcher }
                )
            }
        }
        HomeBar(onGoHome = onClose)
    }
}

private fun normalizeUrlOrSearch(raw: String): String? {
    val s = raw.trim()
    if (s.isEmpty()) return null
    return when {
        s.startsWith("https://", ignoreCase = true) || s.startsWith("http://", ignoreCase = true) -> s
        s.contains(".") && !s.contains(" ") -> "https://$s"
        else -> "https://duckduckgo.com/?q=${URLEncoder.encode(s, "UTF-8")}"
    }
}

private fun hostLabel(url: String): String =
    runCatching { Uri.parse(url).host?.removePrefix("www.") ?: url }.getOrDefault(url)
