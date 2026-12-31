package com.example.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ClosedCaptionDisabled
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.local.KinoRepository
import com.example.data.model.DownloadQuality
import com.example.data.model.DownloadStatus
import com.example.data.model.MembershipTier
import com.example.data.model.VideoComment
import com.example.data.model.VideoDownload
import com.example.data.model.VideoQuality
import com.example.data.model.VideoReaction
import com.example.ui.components.CaptionsBottomSheet
import com.example.ui.components.DownloadQualitySheet
import com.example.ui.components.PlayerResizeMode
import com.example.ui.components.SubtitleTrackOption
import com.example.ui.components.captionLanguageLabel
import com.example.ui.components.TierBadge
import com.example.ui.components.tierColor
import com.example.ui.components.VideoCommentComposer
import com.example.ui.components.VideoCommentRow
import com.example.ui.components.VideoCommentsEmptyState
import com.example.ui.components.VideoQualitySheet
import com.example.ui.components.VideoReactionBar
import java.util.Locale
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LockedRose
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OffWhite
import com.example.ui.theme.OnAmber
import com.example.ui.theme.RaisedGraphite
import com.example.util.findHostActivity
import com.example.viewmodel.ActivePlaybackSession
import kotlinx.coroutines.delay

private val SPEED_OPTIONS = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    session: ActivePlaybackSession,
    showPreviewCountdown: Boolean,
    selectedQuality: VideoQuality,
    captionsEnabled: Boolean,
    captionsLanguage: String,
    reaction: VideoReaction,
    comments: List<VideoComment>,
    download: VideoDownload?,
    defaultDownloadQuality: DownloadQuality,
    activeTier: MembershipTier,
    isSaved: Boolean,
    currentAuthorName: String,
    isAdmin: Boolean,
    onSelectQuality: (VideoQuality) -> Unit,
    onToggleCaptions: (Boolean) -> Unit,
    onSelectCaptionLanguage: (String) -> Unit,
    onSelectDownloadQuality: (DownloadQuality) -> Unit,
    onToggleLike: () -> Unit,
    onToggleDislike: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onDownload: (DownloadQuality) -> Unit,
    onRemoveDownload: () -> Unit,
    onAddComment: (String) -> Unit,
    onLikeComment: (Int) -> Unit,
    onDeleteComment: (Int) -> Unit,
    onSaveProgress: (videoId: String, positionMs: Long, durationMs: Long) -> Unit,
    onRequestUpgrade: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val activity = context.findHostActivity()
    val view = LocalView.current
    val configuration = LocalConfiguration.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var positionMs by remember { mutableLongStateOf(session.startPositionMs) }
    var durationMs by remember { mutableLongStateOf((session.video.durationSeconds * 1000L).coerceAtLeast(1000L)) }
    var controlsVisible by remember { mutableStateOf(true) }
    var speedIndex by remember { mutableIntStateOf(1) }
    var isMuted by remember { mutableStateOf(false) }
    var isLandscape by remember { mutableStateOf(false) }
    val isEffectiveLandscape = isLandscape || configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    var previewEnded by remember { mutableStateOf(false) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }
    var preferSoftwareDecoder by remember(session.streamUrl) { mutableStateOf(false) }
    var showQualitySheet by remember { mutableStateOf(false) }
    var showCaptionsSheet by remember { mutableStateOf(false) }
    var showDownloadQualitySheet by remember { mutableStateOf(false) }
    var actualResolutionLabel by remember(session.streamUrl) { mutableStateOf<String?>(null) }
    var synopsisExpanded by remember { mutableStateOf(false) }
    var resizeMode by remember { mutableStateOf(PlayerResizeMode.ZOOM) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var surfaceSize by remember { mutableStateOf(IntSize.Zero) }
    var statusBadgeText by remember { mutableStateOf<String?>(null) }
    var statusBadgeTrigger by remember { mutableIntStateOf(0) }
    var availableTextTracks by remember(session.streamUrl) { mutableStateOf<List<SubtitleTrackOption>>(emptyList()) }
    var selectedTextTrack by remember(session.streamUrl) { mutableStateOf<SubtitleTrackOption?>(null) }

    fun showTransientBadge(text: String) {
        statusBadgeText = text
        statusBadgeTrigger += 1
    }

    // Hide status/navigation bars & extend video into display cutout when fullscreen
    DisposableEffect(isEffectiveLandscape, activity, view) {
        val window = activity?.window
        val prevCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && window != null) {
            window.attributes.layoutInDisplayCutoutMode
        } else {
            null
        }
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            if (isEffectiveLandscape) {
                WindowCompat.setDecorFitsSystemWindows(window, false)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    window.attributes = window.attributes.apply {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && prevCutoutMode != null) {
                    window.attributes = window.attributes.apply {
                        layoutInDisplayCutoutMode = prevCutoutMode
                    }
                }
            }
        }
        onDispose {
            if (window != null && isEffectiveLandscape) {
                WindowCompat.getInsetsController(window, view).show(WindowInsetsCompat.Type.systemBars())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && prevCutoutMode != null) {
                    window.attributes = window.attributes.apply {
                        layoutInDisplayCutoutMode = prevCutoutMode
                    }
                }
            }
        }
    }

    // Automatically fill the entire fullscreen viewport when rotating into landscape
    LaunchedEffect(isEffectiveLandscape) {
        if (isEffectiveLandscape && resizeMode == PlayerResizeMode.FIT) {
            resizeMode = PlayerResizeMode.ZOOM
            zoomScale = 1f
            panX = 0f
            panY = 0f
            showTransientBadge(PlayerResizeMode.ZOOM.badgeText)
        }
    }

    LaunchedEffect(statusBadgeTrigger) {
        if (statusBadgeText != null) {
            delay(1_400L)
            statusBadgeText = null
        }
    }

    val trackSelector = remember(session.streamUrl, preferSoftwareDecoder) {
        DefaultTrackSelector(context)
    }

    val exoPlayer = remember(session.streamUrl, preferSoftwareDecoder) {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("DonghuaHindi/1.0 (Linux; Android) AndroidXMedia3/1.5.1")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)

        val renderersFactory = DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)
            .apply {
                if (preferSoftwareDecoder) {
                    setMediaCodecSelector { mimeType, requiresSecureDecoder, requiresTunnelingDecoder ->
                        val decoders = MediaCodecSelector.DEFAULT.getDecoderInfos(
                            mimeType,
                            requiresSecureDecoder,
                            requiresTunnelingDecoder
                        )
                        if (mimeType.startsWith("video/")) {
                            decoders.sortedByDescending { info ->
                                info.name.contains("android", ignoreCase = true) ||
                                    info.name.contains("google", ignoreCase = true)
                            }
                        } else {
                            decoders
                        }
                    }
                }
            }

        val resumePos = if (preferSoftwareDecoder) positionMs else session.startPositionMs
        val dataSourceFactory = DefaultDataSource.Factory(context, httpDataSourceFactory)
        ExoPlayer.Builder(context, renderersFactory)
            .setTrackSelector(trackSelector)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
            .apply {
                setMediaItem(MediaItem.fromUri(session.streamUrl))
                if (resumePos > 0L) {
                    seekTo(resumePos)
                }
                playWhenReady = true
                prepare()
            }
    }

    // Apply selected video quality & CC subtitle track/language constraints to Media3 track selector
    LaunchedEffect(trackSelector, selectedQuality, captionsEnabled, captionsLanguage, selectedTextTrack) {
        val builder = trackSelector.buildUponParameters()
        if (selectedQuality.maxWidth != null && selectedQuality.maxHeight != null) {
            builder.setMaxVideoSize(selectedQuality.maxWidth, selectedQuality.maxHeight)
        } else {
            builder.clearVideoSizeConstraints()
        }
        if (selectedQuality.maxBitrate != null) {
            builder.setMaxVideoBitrate(selectedQuality.maxBitrate)
        } else {
            builder.setMaxVideoBitrate(Int.MAX_VALUE)
        }
        builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !captionsEnabled)
        builder.clearOverridesOfType(C.TRACK_TYPE_TEXT)
        if (captionsLanguage.isNotBlank() && !captionsLanguage.equals("auto", ignoreCase = true)) {
            builder.setPreferredTextLanguage(captionsLanguage)
        } else {
            builder.setPreferredTextLanguage(null)
        }
        val chosen = selectedTextTrack
        if (captionsEnabled && chosen != null) {
            builder.addOverride(TrackSelectionOverride(chosen.trackGroup, listOf(chosen.trackIndex)))
        }
        trackSelector.setParameters(builder.build())
    }

    fun persistCurrentPosition() {
        if (!session.isPreviewOnly) {
            val dur = exoPlayer.duration.takeIf { it > 0L } ?: durationMs
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            if (dur > 0L) {
                onSaveProgress(session.video.id, pos, dur)
            }
        }
    }

    fun exitPlayer() {
        if (isEffectiveLandscape) {
            isLandscape = false
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            return
        }
        persistCurrentPosition()
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        onClose()
    }

    BackHandler { exitPlayer() }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (!playing) {
                    persistCurrentPosition()
                }
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    actualResolutionLabel = "${videoSize.width}×${videoSize.height}"
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                val options = mutableListOf<SubtitleTrackOption>()
                tracks.groups.forEachIndexed { groupIdx, group ->
                    if (group.type == C.TRACK_TYPE_TEXT) {
                        for (i in 0 until group.length) {
                            if (!group.isTrackSupported(i)) continue
                            val format = group.getTrackFormat(i)
                            val rawLang = format.language.orEmpty()
                            val displayLang = if (rawLang.isNotBlank() && rawLang != C.LANGUAGE_UNDETERMINED) {
                                Locale.forLanguageTag(rawLang).getDisplayLanguage(Locale.getDefault())
                                    .replaceFirstChar { it.uppercase() }
                                    .ifBlank { rawLang.uppercase() }
                            } else {
                                "Subtitles ${options.size + 1}"
                            }
                            val label = format.label?.takeIf { it.isNotBlank() } ?: displayLang
                            options.add(
                                SubtitleTrackOption(
                                    id = "g${groupIdx}_t$i",
                                    label = label,
                                    languageTag = if (rawLang == C.LANGUAGE_UNDETERMINED) "" else rawLang,
                                    trackGroup = group.mediaTrackGroup,
                                    trackIndex = i,
                                    isSelected = group.isTrackSelected(i)
                                )
                            )
                        }
                    }
                }
                availableTextTracks = options
                if (selectedTextTrack != null && options.none { it.id == selectedTextTrack?.id }) {
                    selectedTextTrack = null
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    playerError = null
                    val actualDuration = exoPlayer.duration
                    if (actualDuration > 0L) {
                        durationMs = actualDuration
                    }
                } else if (playbackState == Player.STATE_ENDED) {
                    persistCurrentPosition()
                    if (session.isPreviewOnly) {
                        previewEnded = true
                    } else {
                        controlsVisible = true
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val isDecoderError = error.errorCode == PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ||
                    error.errorCode == PlaybackException.ERROR_CODE_DECODING_FAILED ||
                    error.errorCode == PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES
                if (isDecoderError && !preferSoftwareDecoder) {
                    isBuffering = true
                    playerError = null
                    preferSoftwareDecoder = true
                    return
                }
                isBuffering = false
                playerError = error.localizedMessage ?: "Unable to stream this video right now."
            }
        }
        exoPlayer.addListener(listener)

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    exoPlayer.pause()
                    persistCurrentPosition()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            persistCurrentPosition()
            exoPlayer.removeListener(listener)
            exoPlayer.release()
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Poll current playback position & enforce 15s preview cap
    LaunchedEffect(exoPlayer, session.isPreviewOnly) {
        var saveTick = 0
        while (true) {
            if (!isScrubbing) {
                positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            }
            val actualDuration = exoPlayer.duration
            if (actualDuration > 0L) {
                durationMs = actualDuration
            }
            if (session.isPreviewOnly && positionMs >= KinoRepository.PREVIEW_LIMIT_MS && !previewEnded) {
                exoPlayer.pause()
                previewEnded = true
                controlsVisible = true
            }
            saveTick++
            if (saveTick >= 10 && exoPlayer.isPlaying && !session.isPreviewOnly) {
                saveTick = 0
                persistCurrentPosition()
            }
            delay(500L)
        }
    }

    // Auto-hide controls while playing
    LaunchedEffect(controlsVisible, isPlaying, previewEnded, playerError, showQualitySheet, showCaptionsSheet, showDownloadQualitySheet) {
        if (controlsVisible && isPlaying && !previewEnded && playerError == null && !isScrubbing && !showQualitySheet && !showCaptionsSheet && !showDownloadQualitySheet) {
            delay(3500L)
            controlsVisible = false
        }
    }

    val effectiveDuration = if (session.isPreviewOnly) {
        KinoRepository.PREVIEW_LIMIT_MS
    } else {
        durationMs.coerceAtLeast(1L)
    }

    if (showQualitySheet) {
        VideoQualitySheet(
            currentQuality = selectedQuality,
            actualResolutionLabel = actualResolutionLabel,
            onSelectQuality = onSelectQuality,
            onDismiss = { showQualitySheet = false }
        )
    }

    if (showCaptionsSheet) {
        CaptionsBottomSheet(
            captionsEnabled = captionsEnabled,
            selectedLanguageCode = captionsLanguage,
            availableTracks = availableTextTracks,
            selectedTrackId = selectedTextTrack?.id,
            onSetCaptionsEnabled = { enabled ->
                onToggleCaptions(enabled)
                showTransientBadge(
                    when {
                        !enabled -> "CC Off"
                        availableTextTracks.isEmpty() -> "CC On (${captionLanguageLabel(captionsLanguage)})"
                        else -> "CC On"
                    }
                )
            },
            onSelectLanguage = { langOption ->
                selectedTextTrack = null
                onSelectCaptionLanguage(langOption.code)
                showTransientBadge("CC: ${langOption.label}")
            },
            onSelectTrack = { track ->
                selectedTextTrack = track
                onToggleCaptions(true)
                showTransientBadge("CC: ${track.label}")
            },
            onDismiss = { showCaptionsSheet = false }
        )
    }

    if (showDownloadQualitySheet) {
        DownloadQualitySheet(
            videoTitle = session.video.title,
            durationSeconds = session.video.durationSeconds,
            selectedQuality = defaultDownloadQuality,
            activeTier = activeTier,
            confirmLabel = if (download?.status == DownloadStatus.FAILED) "Retry" else "Download",
            onConfirm = { quality, saveAsDefault ->
                showDownloadQualitySheet = false
                if (saveAsDefault) {
                    onSelectDownloadQuality(quality)
                }
                onDownload(quality)
            },
            onUpgradeRequired = {
                showDownloadQualitySheet = false
                exitPlayer()
                onRequestUpgrade()
            },
            onDismiss = { showDownloadQualitySheet = false }
        )
    }

    val videoSurfaceContent: @Composable (Modifier) -> Unit = { boxModifier ->
        Box(
            modifier = boxModifier
                .clipToBounds()
                .background(MidnightVoid)
                .onSizeChanged { surfaceSize = it }
                .pointerInput(previewEnded, playerError, resizeMode, zoomScale) {
                    if (previewEnded || playerError != null) return@pointerInput
                    detectTapGestures(
                        onTap = { controlsVisible = !controlsVisible },
                        onDoubleTap = {
                            if (zoomScale > 1.05f) {
                                zoomScale = 1f
                                panX = 0f
                                panY = 0f
                                resizeMode = PlayerResizeMode.FIT
                                showTransientBadge("Fit")
                            } else {
                                val next = if (resizeMode == PlayerResizeMode.FIT) {
                                    PlayerResizeMode.ZOOM
                                } else {
                                    PlayerResizeMode.FIT
                                }
                                resizeMode = next
                                zoomScale = 1f
                                panX = 0f
                                panY = 0f
                                showTransientBadge(next.badgeText)
                            }
                        }
                    )
                }
                .pointerInput(previewEnded, playerError) {
                    if (previewEnded || playerError != null) return@pointerInput
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        do {
                            val event = awaitPointerEvent()
                            val pointerCount = event.changes.count { it.pressed }
                            if (pointerCount >= 2 || zoomScale > 1.01f) {
                                val zoomChange = event.calculateZoom()
                                val panChange = event.calculatePan()
                                if (zoomChange != 1f || (zoomScale > 1.01f && (panChange.x != 0f || panChange.y != 0f))) {
                                    val newScale = (zoomScale * zoomChange).coerceIn(1f, 3.0f)
                                    zoomScale = newScale
                                    if (newScale <= 1.02f) {
                                        panX = 0f
                                        panY = 0f
                                    } else {
                                        val maxPanX = (surfaceSize.width * (newScale - 1f)) / 2f
                                        val maxPanY = (surfaceSize.height * (newScale - 1f)) / 2f
                                        panX = (panX + panChange.x).coerceIn(-maxPanX, maxPanX)
                                        panY = (panY + panChange.y).coerceIn(-maxPanY, maxPanY)
                                    }
                                    if (pointerCount >= 2) {
                                        event.changes.forEach { it.consume() }
                                    }
                                }
                            }
                        } while (event.changes.any { it.pressed })
                    }
                }
        ) {
            AndroidView(
                factory = { ctx ->
                    val playerView = LayoutInflater.from(ctx)
                        .inflate(R.layout.kino_player_surface, null, false) as PlayerView
                    playerView.apply {
                        player = exoPlayer
                        useController = false
                        setBackgroundColor(android.graphics.Color.BLACK)
                        clipChildren = true
                        clipToPadding = true
                        setResizeMode(resizeMode.mode)
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { playerView ->
                    if (playerView.player != exoPlayer) {
                        playerView.player = exoPlayer
                    }
                    if (playerView.resizeMode != resizeMode.mode) {
                        playerView.resizeMode = resizeMode.mode
                        playerView.requestLayout()
                        playerView.invalidate()
                    }
                    // Scale only the video surface so CC captions remain sharp and legible
                    playerView.videoSurfaceView?.apply {
                        scaleX = zoomScale
                        scaleY = zoomScale
                        translationX = panX
                        translationY = panY
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Transient zoom/resize/CC feedback pill
            AnimatedVisibility(
                visible = statusBadgeText != null && !previewEnded && playerError == null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = if (isLandscape) 44.dp else 14.dp)
            ) {
                Surface(
                    color = Obsidian.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = statusBadgeText.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = CinemaAmber,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

                    // Reset pill when manually pinched zoomed
            if (zoomScale > 1.05f && !previewEnded && playerError == null) {
                Surface(
                    color = Obsidian.copy(alpha = 0.84f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(0.75.dp, CinemaAmber.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 12.dp, top = if (isLandscape) 56.dp else 10.dp)
                        .minimumInteractiveComponentSize()
                        .clickable {
                            zoomScale = 1f
                            panX = 0f
                            panY = 0f
                            showTransientBadge(resizeMode.badgeText)
                        }
                        .testTag("player_zoom_reset_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomOutMap,
                            contentDescription = "Reset zoom",
                            tint = CinemaAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "%.1f× · Reset".format(zoomScale),
                            style = MaterialTheme.typography.labelSmall,
                            color = OffWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Buffering spinner
            if (isBuffering && playerError == null && !previewEnded) {
                CircularProgressIndicator(
                    color = CinemaAmber,
                    strokeWidth = 3.dp,
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.Center)
                )
            }

            // Preview countdown pill when locked title is playing in preview mode
            if (session.isPreviewOnly && showPreviewCountdown && !previewEnded && playerError == null) {
                val remainingSec = ((KinoRepository.PREVIEW_LIMIT_MS - positionMs) / 1000L).coerceIn(0L, 15L)
                Surface(
                    color = Obsidian.copy(alpha = 0.86f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, CinemaAmber.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = CinemaAmber,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Preview · ${remainingSec}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = CinemaAmber
                        )
                    }
                }
            }

            // Controls overlay
            AnimatedVisibility(
                visible = controlsVisible && !previewEnded && playerError == null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Obsidian.copy(alpha = 0.82f),
                                    Color.Transparent,
                                    Obsidian.copy(alpha = 0.9f)
                                )
                            )
                        )
                        .let { mod ->
                            if (isEffectiveLandscape) mod.padding(horizontal = 24.dp, vertical = 12.dp) else mod.padding(horizontal = 10.dp, vertical = 6.dp)
                        }
                ) {
                    // Top bar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .padding(end = if (session.isPreviewOnly && showPreviewCountdown) 104.dp else 0.dp)
                    ) {
                        IconButton(
                            onClick = { exitPlayer() },
                            modifier = Modifier.testTag("player_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Close player",
                                tint = OffWhite
                            )
                        }
                        Spacer(Modifier.width(2.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.video.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = OffWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitle = when {
                                session.episode != null -> "Ep ${session.episode.episodeNumber}: ${session.episode.title}"
                                session.isPreviewOnly -> "${session.video.requiredTier.label} Preview"
                                session.isOfflinePlayback -> "OFFLINE · Saved on device"
                                else -> "${selectedQuality.shortLabel}${actualResolutionLabel?.let { " · $it" }.orEmpty()}"
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (session.isOfflinePlayback) EmeraldSuccess else MoonlightSilver,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        // CC Captions button
                        Surface(
                            color = if (captionsEnabled) CinemaAmber.copy(alpha = 0.22f) else ElevatedSlate.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                0.75.dp,
                                if (captionsEnabled) CinemaAmber else CardBorder
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { showCaptionsSheet = true }
                                .testTag("player_cc_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = if (captionsEnabled) Icons.Rounded.ClosedCaption else Icons.Rounded.ClosedCaptionDisabled,
                                    contentDescription = if (captionsEnabled) "Closed captions on" else "Closed captions off",
                                    tint = if (captionsEnabled) CinemaAmber else OffWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "CC",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (captionsEnabled) CinemaAmber else OffWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                        // Fit / Zoom to Fill / Stretch switcher
                        Surface(
                            color = if (resizeMode != PlayerResizeMode.FIT) CinemaAmber.copy(alpha = 0.22f) else ElevatedSlate.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                0.75.dp,
                                if (resizeMode != PlayerResizeMode.FIT) CinemaAmber else CardBorder
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    val next = resizeMode.next()
                                    resizeMode = next
                                    zoomScale = 1f
                                    panX = 0f
                                    panY = 0f
                                    showTransientBadge(next.badgeText)
                                }
                                .testTag("player_resize_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AspectRatio,
                                    contentDescription = "Switch video zoom mode: ${resizeMode.badgeText}",
                                    tint = if (resizeMode != PlayerResizeMode.FIT) CinemaAmber else OffWhite,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = resizeMode.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (resizeMode != PlayerResizeMode.FIT) CinemaAmber else OffWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        IconButton(
                            onClick = { showQualitySheet = true },
                            modifier = Modifier.testTag("player_overlay_quality_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HighQuality,
                                contentDescription = "Video quality settings",
                                tint = CinemaAmber
                            )
                        }
                    }

                    // Center transport controls
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        IconButton(
                            onClick = {
                                val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(target)
                                positionMs = target
                            },
                            modifier = Modifier.testTag("player_rewind_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = "Rewind 10 seconds",
                                tint = OffWhite,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Surface(
                            color = CinemaAmber,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(54.dp)
                                .clickable {
                                    if (exoPlayer.isPlaying) {
                                        exoPlayer.pause()
                                    } else {
                                        if (exoPlayer.playbackState == Player.STATE_ENDED) {
                                            exoPlayer.seekTo(0L)
                                        }
                                        exoPlayer.play()
                                    }
                                }
                                .testTag("player_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = OnAmber,
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxSize()
                            )
                        }
                        IconButton(
                            onClick = {
                                val cap = if (session.isPreviewOnly) KinoRepository.PREVIEW_LIMIT_MS else durationMs
                                val target = (exoPlayer.currentPosition + 10_000L).coerceAtMost(cap)
                                exoPlayer.seekTo(target)
                                positionMs = target
                            },
                            modifier = Modifier.testTag("player_forward_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forward10,
                                contentDescription = "Forward 10 seconds",
                                tint = OffWhite,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    // Bottom scrubber & utility controls
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                    ) {
                        val displayedFraction = if (isScrubbing) {
                            scrubFraction
                        } else {
                            (positionMs.toFloat() / effectiveDuration.toFloat()).coerceIn(0f, 1f)
                        }
                        Slider(
                            value = displayedFraction,
                            onValueChange = { fraction ->
                                isScrubbing = true
                                scrubFraction = fraction
                            },
                            onValueChangeFinished = {
                                val target = (scrubFraction * effectiveDuration).toLong()
                                exoPlayer.seekTo(target)
                                positionMs = target
                                isScrubbing = false
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = CinemaAmber,
                                activeTrackColor = CinemaAmber,
                                inactiveTrackColor = OffWhite.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_seek_slider")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${formatTimeMs(positionMs.coerceAtMost(effectiveDuration))} / ${formatTimeMs(effectiveDuration)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OffWhite
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isEffectiveLandscape) {
                                    // Direct Zoom / Zoom to Fill / Fit toggles in fullscreen
                                    listOf(
                                        PlayerResizeMode.ZOOM to "Zoom",
                                        PlayerResizeMode.FILL to "Fill",
                                        PlayerResizeMode.FIT to "Fit"
                                    ).forEach { (modeOption, label) ->
                                        val isActive = resizeMode == modeOption && zoomScale <= 1.02f
                                        Surface(
                                            color = if (isActive) CinemaAmber.copy(alpha = 0.25f) else ElevatedSlate.copy(alpha = 0.78f),
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(
                                                0.75.dp,
                                                if (isActive) CinemaAmber else CardBorder
                                            ),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable {
                                                    resizeMode = modeOption
                                                    zoomScale = 1f
                                                    panX = 0f
                                                    panY = 0f
                                                    showTransientBadge(modeOption.badgeText)
                                                }
                                                .testTag("player_fullscreen_mode_${modeOption.name.lowercase()}")
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isActive) CinemaAmber else OffWhite,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    color = ElevatedSlate.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(0.75.dp, CardBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            speedIndex = (speedIndex + 1) % SPEED_OPTIONS.size
                                            exoPlayer.playbackParameters = PlaybackParameters(SPEED_OPTIONS[speedIndex])
                                        }
                                        .testTag("player_speed_button")
                                ) {
                                    Text(
                                        text = "${SPEED_OPTIONS[speedIndex]}×",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CinemaAmber,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        isMuted = !isMuted
                                        exoPlayer.volume = if (isMuted) 0f else 1f
                                    },
                                    modifier = Modifier.testTag("player_mute_button")
                                ) {
                                    Icon(
                                        imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = if (isMuted) "Unmute" else "Mute",
                                        tint = OffWhite
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val nextLandscape = !isEffectiveLandscape
                                        isLandscape = nextLandscape
                                        activity?.requestedOrientation = if (nextLandscape) {
                                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                        } else {
                                            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                        }
                                    },
                                    modifier = Modifier.testTag("player_fullscreen_button")
                                ) {
                                    Icon(
                                        imageVector = if (isEffectiveLandscape) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                        contentDescription = "Toggle fullscreen orientation",
                                        tint = OffWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Error overlay with real retry
            if (playerError != null) {
                Surface(
                    color = ElevatedSlate.copy(alpha = 0.96f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LockedRose.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = LockedRose,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Playback Interrupted",
                            style = MaterialTheme.typography.titleMedium,
                            color = OffWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = playerError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = { exitPlayer() }) {
                                Text(stringResource(R.string.btn_close))
                            }
                            Button(
                                onClick = {
                                    playerError = null
                                    isBuffering = true
                                    exoPlayer.prepare()
                                    exoPlayer.play()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CinemaAmber,
                                    contentColor = OnAmber
                                )
                            ) {
                                Text(stringResource(R.string.btn_retry))
                            }
                        }
                    }
                }
            }

            // Preview-ended upgrade gate
            if (previewEnded) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Obsidian.copy(alpha = 0.92f))
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = CinemaAmber,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.preview_ended_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = OffWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Requires ${session.video.requiredTier.label} membership.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    previewEnded = false
                                    exoPlayer.seekTo(0L)
                                    positionMs = 0L
                                    exoPlayer.play()
                                },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Replay")
                            }
                            Button(
                                onClick = {
                                    exitPlayer()
                                    onRequestUpgrade()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CinemaAmber,
                                    contentColor = OnAmber
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("preview_upgrade_button")
                            ) {
                                Text(stringResource(R.string.btn_upgrade))
                            }
                        }
                    }
                }
            }
        }
    }

    if (isEffectiveLandscape) {
        videoSurfaceContent(
            Modifier
                .fillMaxSize()
                .background(MidnightVoid)
                .testTag("player_root")
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Obsidian)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .testTag("player_root")
        ) {
            // Crisp 16:9 pinned player at top
            videoSurfaceContent(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )

            // Scrollable info, quality switcher, likes & comments below
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                item(key = "video_header") {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TierBadge(tier = session.video.requiredTier, locked = session.isPreviewOnly)
                            if (session.isOfflinePlayback) {
                                Surface(
                                    color = EmeraldSuccess.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(0.75.dp, EmeraldSuccess.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = "OFFLINE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSuccess,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Surface(
                                color = RaisedGraphite,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = actualResolutionLabel?.let { "${selectedQuality.shortLabel} ($it)" }
                                        ?: selectedQuality.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinemaAmber,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "${session.video.releaseYear} · ${session.video.genre}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MoonlightSilver
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = session.video.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = OffWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.testTag("player_views_row")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = "Video views",
                                    tint = CinemaAmber,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = reaction.formattedViews(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OffWhite
                                )
                            }
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.labelSmall,
                                color = MoonlightSilver
                            )
                            val ccStatus = if (captionsEnabled) {
                                val langText = selectedTextTrack?.label ?: captionLanguageLabel(captionsLanguage)
                                "CC: $langText"
                            } else {
                                "CC: Off"
                            }
                            Text(
                                text = "Zoom: ${resizeMode.badgeText} · $ccStatus",
                                style = MaterialTheme.typography.labelSmall,
                                color = MoonlightSilver
                            )
                        }
                        if (session.episode != null) {
                            Text(
                                text = "Episode ${session.episode.episodeNumber}: ${session.episode.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CinemaAmber
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = session.video.synopsis,
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlightSilver,
                            maxLines = if (synopsisExpanded) 10 else 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable { synopsisExpanded = !synopsisExpanded }
                        )
                    }
                }

                // Likes, Dislikes, Quality & Save bar
                item(key = "reaction_bar") {
                    VideoReactionBar(
                        reaction = reaction,
                        commentCount = comments.size,
                        onToggleLike = onToggleLike,
                        onToggleDislike = onToggleDislike,
                        selectedQuality = selectedQuality,
                        onOpenQuality = { showQualitySheet = true },
                        isSaved = isSaved,
                        onToggleWatchlist = onToggleWatchlist
                    )
                }

                // Offline download action & progress row
                item(key = "offline_download_row") {
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            0.75.dp,
                            when (download?.status) {
                                DownloadStatus.COMPLETED -> EmeraldSuccess.copy(alpha = 0.5f)
                                DownloadStatus.DOWNLOADING -> CinemaAmber.copy(alpha = 0.5f)
                                DownloadStatus.FAILED -> LockedRose.copy(alpha = 0.5f)
                                null -> CardBorder
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    when (download?.status) {
                                        DownloadStatus.DOWNLOADING -> {
                                            CircularProgressIndicator(
                                                progress = { download.progressFraction },
                                                color = CinemaAmber,
                                                trackColor = RaisedGraphite,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        DownloadStatus.COMPLETED -> {
                                            Icon(
                                                imageVector = Icons.Rounded.DownloadDone,
                                                contentDescription = null,
                                                tint = EmeraldSuccess,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        DownloadStatus.FAILED -> {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = null,
                                                tint = LockedRose,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        null -> {
                                            Icon(
                                                imageVector = Icons.Rounded.Download,
                                                contentDescription = null,
                                                tint = CinemaAmber,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = when (download?.status) {
                                                DownloadStatus.DOWNLOADING -> "Downloading ${download.qualityLabel} · ${download.percent}%"
                                                DownloadStatus.COMPLETED -> "Saved Offline · ${download.qualityLabel}"
                                                DownloadStatus.FAILED -> "Download Failed · ${download.qualityLabel}"
                                                null -> "Offline Download"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = when (download?.status) {
                                                DownloadStatus.COMPLETED -> EmeraldSuccess
                                                DownloadStatus.DOWNLOADING -> CinemaAmber
                                                DownloadStatus.FAILED -> LockedRose
                                                null -> OffWhite
                                            }
                                        )
                                        Text(
                                            text = when (download?.status) {
                                                DownloadStatus.DOWNLOADING -> download.formattedSize
                                                DownloadStatus.COMPLETED -> "${download.formattedSize} · Plays without internet"
                                                DownloadStatus.FAILED -> download.errorMessage.ifBlank { "Tap Retry to download again." }
                                                null -> when {
                                                    session.isPreviewOnly -> "Requires ${session.video.requiredTier.label} plan"
                                                    !activeTier.canDownloadOffline -> "Upgrade to Plus membership to download"
                                                    else -> "${defaultDownloadQuality.shortLabel} · ${defaultDownloadQuality.estimateSizeLabel(session.video.durationSeconds)} est."
                                                }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MoonlightSilver,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                when (download?.status) {
                                    DownloadStatus.DOWNLOADING -> {
                                        OutlinedButton(
                                            onClick = onRemoveDownload,
                                            border = BorderStroke(1.dp, CardBorder),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("player_cancel_download_button")
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Cancel")
                                        }
                                    }
                                    DownloadStatus.COMPLETED -> {
                                        IconButton(
                                            onClick = onRemoveDownload,
                                            modifier = Modifier.testTag("player_remove_download_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete offline download",
                                                tint = MoonlightSilver
                                            )
                                        }
                                    }
                                    DownloadStatus.FAILED -> {
                                        Button(
                                            onClick = { showDownloadQualitySheet = true },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = CinemaAmber,
                                                contentColor = OnAmber
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("player_retry_download_button")
                                        ) {
                                            Text("Retry")
                                        }
                                    }
                                    null -> {
                                        Button(
                                            onClick = {
                                                if (session.isPreviewOnly) {
                                                    onDownload(defaultDownloadQuality)
                                                } else {
                                                    showDownloadQualitySheet = true
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = RaisedGraphite,
                                                contentColor = CinemaAmber
                                            ),
                                            border = BorderStroke(1.dp, CinemaAmber.copy(alpha = 0.55f)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("player_download_button")
                                        ) {
                                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Download")
                                        }
                                    }
                                }
                            }
                            if (download?.status == DownloadStatus.DOWNLOADING) {
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { download.progressFraction },
                                    color = CinemaAmber,
                                    trackColor = RaisedGraphite,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Download Quality",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OffWhite
                                )
                                Text(
                                    text = "${defaultDownloadQuality.fullLabel} (${defaultDownloadQuality.estimateSizeLabel(session.video.durationSeconds)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinemaAmber
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(DownloadQuality.entries, key = { it.name }) { q ->
                                    val selected = defaultDownloadQuality == q
                                    val locked = !q.isUnlockedFor(activeTier)
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            if (locked) {
                                                showDownloadQualitySheet = true
                                            } else {
                                                onSelectDownloadQuality(q)
                                            }
                                        },
                                        leadingIcon = if (locked) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lock,
                                                    contentDescription = "Requires ${q.requiredTier.label}",
                                                    tint = tierColor(q.requiredTier),
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        } else null,
                                        label = {
                                            Text(
                                                text = if (locked) "${q.shortLabel} · ${q.requiredTier.label}" else q.shortLabel,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = RaisedGraphite,
                                            labelColor = MoonlightSilver,
                                            selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                            selectedLabelColor = CinemaAmber
                                        ),
                                        modifier = Modifier.testTag("player_chip_download_quality_${q.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }

                // Inline quick quality row (Low <-> High)
                item(key = "quality_quick_row") {
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.75.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Quality (Low ↔ High)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OffWhite
                                )
                                Text(
                                    text = selectedQuality.fullLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinemaAmber
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(VideoQuality.entries, key = { it.name }) { q ->
                                    val selected = selectedQuality == q
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectQuality(q) },
                                        label = {
                                            Text(
                                                text = q.shortLabel,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = RaisedGraphite,
                                            labelColor = MoonlightSilver,
                                            selectedContainerColor = CinemaAmber.copy(alpha = 0.22f),
                                            selectedLabelColor = CinemaAmber
                                        ),
                                        modifier = Modifier.testTag("player_chip_quality_${q.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "comments_divider") {
                    HorizontalDivider(color = CardBorder.copy(alpha = 0.6f))
                }

                item(key = "comments_header") {
                    Text(
                        text = "Comments (${comments.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = OffWhite
                    )
                }

                item(key = "comment_composer") {
                    VideoCommentComposer(
                        authorName = currentAuthorName,
                        onPostComment = onAddComment
                    )
                }

                if (comments.isEmpty()) {
                    item(key = "comments_empty") {
                        VideoCommentsEmptyState()
                    }
                } else {
                    items(comments, key = { "comment_${it.id}" }) { comment ->
                        val canDelete = isAdmin || comment.authorName.equals(currentAuthorName, ignoreCase = true)
                        VideoCommentRow(
                            comment = comment,
                            canDelete = canDelete,
                            onLike = { onLikeComment(comment.id) },
                            onDelete = { onDeleteComment(comment.id) }
                        )
                    }
                }
            }
        }
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}
