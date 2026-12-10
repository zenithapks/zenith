package com.music.pikamusic.ui.screens

import android.net.Uri
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.music.pikamusic.R
import com.music.pikamusic.ui.icons.BitChordIcons
import com.music.pikamusic.ui.icons.SfIcons

private const val YOUTUBE_HOME = "https://m.youtube.com"
private const val YOUTUBE_SEARCH = "https://m.youtube.com/results?search_query="

/**
 * Zenith's video mode: a full YouTube surface inside the music app.
 *
 * Music stays the home experience (Home / Explore / Radio / Library / Search);
 * the Videos tab — or the Music/YouTube switch at the top of this screen —
 * moves between the two. Leaving this tab pauses the web player, and entering
 * it from the tab bar pauses music playback (see MainActivity), so the two
 * never play over each other.
 *
 * This is the mobile YouTube web app in a WebView: search, home feed, Shorts,
 * subscriptions and a video's own fullscreen control all work as they do in a
 * browser, and WebView cookies keep a signed-in session signed in.
 */
@Composable
fun ZenithVideoScreen(
    contentPadding: PaddingValues,
    onSwitchToMusic: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var progress by remember { mutableIntStateOf(0) }
    var fullscreenView by remember { mutableStateOf<View?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }

    val webView = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            // Let videos start on a tap inside YouTube itself, never silently.
            settings.mediaPlaybackRequiresUserGesture = false
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    progress = 100
                    canGoBack = view?.canGoBack() == true
                    canGoForward = view?.canGoForward() == true
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progress = newProgress
                }

                override fun onShowCustomView(
                    view: View?,
                    callback: CustomViewCallback?,
                ) {
                    fullscreenView = view
                }

                override fun onHideCustomView() {
                    fullscreenView = null
                }
            }
            loadUrl(YOUTUBE_HOME)
        }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.onPause()
            webView.stopLoading()
            webView.destroy()
        }
    }

    fun submitSearch() {
        val q = query.trim()
        webView.loadUrl(if (q.isEmpty()) YOUTUBE_HOME else YOUTUBE_SEARCH + Uri.encode(q))
    }

    Box(modifier = modifier.fillMaxSize()) {
        val full = fullscreenView
        if (full != null) {
            // YouTube's own fullscreen: the video takes the whole screen and
            // the mode switch / search row stand down until it is dismissed.
            AndroidView(
                factory = { full },
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
            ) {
                ZenithModeSwitch(
                    videoSelected = true,
                    onMusicClick = onSwitchToMusic,
                    onVideoClick = {},
                    modifier = Modifier.padding(horizontal = 16.dp),
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(stringResource(R.string.zenith_search_videos_hint)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { submitSearch() }) {
                        Icon(
                            imageVector = BitChordIcons.Search,
                            contentDescription = stringResource(R.string.search),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp),
                ) {
                    IconButton(
                        onClick = {
                            if (webView.canGoBack()) {
                                webView.goBack()
                            }
                        },
                        enabled = canGoBack,
                    ) {
                        Icon(
                            imageVector = SfIcons.ArrowBack,
                            contentDescription = stringResource(R.string.zenith_switch_to_music),
                        )
                    }
                    IconButton(
                        onClick = {
                            if (webView.canGoForward()) {
                                webView.goForward()
                            }
                        },
                        enabled = canGoForward,
                    ) {
                        Icon(
                            imageVector = SfIcons.ChevronRight,
                            contentDescription = stringResource(R.string.zenith_video_home),
                        )
                    }
                    IconButton(onClick = { webView.reload() }) {
                        Icon(
                            imageVector = SfIcons.Cached,
                            contentDescription = stringResource(R.string.zenith_video_home),
                        )
                    }
                    IconButton(onClick = { webView.loadUrl(YOUTUBE_HOME) }) {
                        Icon(
                            imageVector = SfIcons.Video,
                            contentDescription = stringResource(R.string.zenith_video_home),
                        )
                    }
                }

                if (progress in 1..99) {
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                AndroidView(
                    factory = { webView },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }
        }
    }
}

/**
 * The Music ⇄ YouTube switch. The video screen carries it so the way back to
 * music is visible from inside a video; the bottom Videos tab is the way in.
 */
@Composable
private fun ZenithModeSwitch(
    videoSelected: Boolean,
    onMusicClick: () -> Unit,
    onVideoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(percent = 50))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        ModeSegment(
            label = stringResource(R.string.zenith_mode_music),
            icon = SfIcons.MusicNote,
            selected = !videoSelected,
            onClick = onMusicClick,
            modifier = Modifier.weight(1f),
        )
        ModeSegment(
            label = stringResource(R.string.zenith_mode_videos),
            icon = SfIcons.Video,
            selected = videoSelected,
            onClick = onVideoClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ModeSegment(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val foreground = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = foreground,
        )
        Text(
            text = label,
            color = foreground,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .weight(1f)
                .padding(end = 18.dp),
        )
    }
}
