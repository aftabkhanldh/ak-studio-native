package com.aftab.studio.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.aftab.studio.data.StudioConfig
import com.aftab.studio.ui.MediaMode
import com.aftab.studio.ui.StudioUiState
import com.aftab.studio.ui.components.GlassCard
import com.aftab.studio.ui.components.StatusPill
import com.aftab.studio.ui.components.StudioDropdown
import com.aftab.studio.ui.components.formatDurationSeconds
import com.aftab.studio.ui.theme.StudioColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.io.File

@Composable
fun MediaStudioScreen(
    state: StudioUiState,
    onModeChange: (MediaMode) -> Unit,
    onUploadRecordedVoice: (
        file: File,
        title: String,
        category: String,
        duration: String,
        mediaType: String,
        transcript: String,
        mimeType: String,
        onComplete: () -> Unit
    ) -> Unit,
    onUploadPickedVoice: (
        context: Context,
        uri: Uri,
        title: String,
        category: String,
        duration: String,
        mediaType: String,
        transcript: String,
        onComplete: () -> Unit
    ) -> Unit,
    onUploadGalleryImage: (
        context: Context,
        uri: Uri,
        title: String,
        category: String,
        caption: String,
        credit: String,
        onComplete: () -> Unit
    ) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Segmented Mode Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MediaModeTab(
                label = "Voice Recorder",
                icon = Icons.Rounded.Mic,
                selected = state.mediaMode == MediaMode.VOICE,
                modifier = Modifier.weight(1f),
                onClick = { onModeChange(MediaMode.VOICE) }
            )
            MediaModeTab(
                label = "Gallery Publisher",
                icon = Icons.Rounded.PhotoLibrary,
                selected = state.mediaMode == MediaMode.GALLERY,
                modifier = Modifier.weight(1f),
                onClick = { onModeChange(MediaMode.GALLERY) }
            )
        }

        if (state.mediaMode == MediaMode.VOICE) {
            VoiceRecorderSection(
                state = state,
                onUploadRecordedVoice = onUploadRecordedVoice,
                onUploadPickedVoice = onUploadPickedVoice
            )
        } else {
            GalleryPublisherSection(
                state = state,
                onUploadGalleryImage = onUploadGalleryImage
            )
        }
    }
}

@Composable
private fun MediaModeTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) StudioColors.BurnishedGold.copy(alpha = 0.2f) else StudioColors.DeepPanel,
        border = BorderStroke(
            1.dp,
            if (selected) StudioColors.BurnishedGold else StudioColors.CardBorder
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) StudioColors.BurnishedGold else StudioColors.MutedInk,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) StudioColors.BurnishedGold else StudioColors.MutedInk
            )
        }
    }
}

@Composable
private fun VoiceRecorderSection(
    state: StudioUiState,
    onUploadRecordedVoice: (
        file: File,
        title: String,
        category: String,
        duration: String,
        mediaType: String,
        transcript: String,
        mimeType: String,
        onComplete: () -> Unit
    ) -> Unit,
    onUploadPickedVoice: (
        context: Context,
        uri: Uri,
        title: String,
        category: String,
        duration: String,
        mediaType: String,
        transcript: String,
        onComplete: () -> Unit
    ) -> Unit
) {
    val context = LocalContext.current

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(StudioConfig.CATEGORIES.first()) }
    var duration by remember { mutableStateOf("00:00") }
    var transcript by remember { mutableStateOf("") }
    var mediaType by remember { mutableStateOf("audio") }

    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var recordedFile by remember { mutableStateOf<File?>(null) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedLabel by remember { mutableStateOf<String?>(null) }
    var recorderError by remember { mutableStateOf<String?>(null) }

    val amplitudes = remember { mutableStateListOf<Float>().apply { repeat(36) { add(0.08f) } } }
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }

    // Playback Preview state
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }

    fun releasePlayer() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
        isPlaying = false
        playbackProgress = 0f
    }

    fun startRecordingInternal() {
        releasePlayer()
        recorderError = null
        pickedUri = null
        pickedLabel = null
        mediaType = "audio"

        val outFile = File(context.cacheDir, "ak_voice_${System.currentTimeMillis()}.m4a")
        runCatching {
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128_000)
                setAudioSamplingRate(44_100)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            recordedFile = outFile
            recordingSeconds = 0
            duration = "00:00"
            isRecording = true
        }.onFailure { err ->
            recorderError = err.message ?: "Could not start microphone recording"
            isRecording = false
        }
    }

    fun stopRecordingInternal() {
        isRecording = false
        runCatching {
            mediaRecorder?.stop()
        }
        runCatching {
            mediaRecorder?.release()
        }
        mediaRecorder = null
        duration = formatDurationSeconds(recordingSeconds)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecordingInternal()
        } else {
            recorderError = "Microphone permission is required to record voice episodes."
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            releasePlayer()
            if (isRecording) stopRecordingInternal()
            recordedFile = null
            pickedUri = uri
            val mime = context.contentResolver.getType(uri).orEmpty()
            mediaType = if (mime.startsWith("video")) "video" else "audio"
            pickedLabel = uri.lastPathSegment ?: "Selected Media"
            duration = extractDurationFromUri(context, uri)
            recorderError = null
        }
    }

    // Live amplitude & timer loop while recording
    LaunchedEffect(isRecording) {
        if (isRecording) {
            val startMs = System.currentTimeMillis()
            while (isActive && isRecording) {
                val amp = runCatching { mediaRecorder?.maxAmplitude ?: 0 }.getOrDefault(0)
                val normalized = (amp / 24000f).coerceIn(0.08f, 1f)
                if (amplitudes.size >= 36) {
                    amplitudes.removeAt(0)
                }
                amplitudes.add(normalized)

                val secs = ((System.currentTimeMillis() - startMs) / 1000L).toInt()
                recordingSeconds = secs
                duration = formatDurationSeconds(secs)
                delay(80)
            }
        }
    }

    // Playback progress updater
    LaunchedEffect(isPlaying) {
        while (isActive && isPlaying) {
            val mp = mediaPlayer
            if (mp != null && mp.isPlaying && mp.duration > 0) {
                playbackProgress = (mp.currentPosition.toFloat() / mp.duration.toFloat()).coerceIn(0f, 1f)
            }
            delay(150)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { mediaRecorder?.stop() }
            runCatching { mediaRecorder?.release() }
            mediaRecorder = null
            releasePlayer()
        }
    }

    fun togglePlaybackPreview() {
        val currentPlayer = mediaPlayer
        if (currentPlayer != null) {
            if (isPlaying) {
                runCatching { currentPlayer.pause() }
                isPlaying = false
            } else {
                runCatching { currentPlayer.start() }
                isPlaying = true
            }
            return
        }

        runCatching {
            val mp = MediaPlayer().apply {
                if (recordedFile != null) {
                    setDataSource(recordedFile!!.absolutePath)
                } else if (pickedUri != null) {
                    setDataSource(context, pickedUri!!)
                } else {
                    return@runCatching
                }
                setOnCompletionListener {
                    isPlaying = false
                    playbackProgress = 0f
                }
                prepare()
                start()
            }
            mediaPlayer = mp
            isPlaying = true
        }.onFailure { err ->
            recorderError = err.message ?: "Unable to preview audio"
            releasePlayer()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Native Voice Recorder Card + Waveform
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "NATIVE VOICE RECORDER",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioColors.BurnishedGold
                        )
                        Text(
                            text = "AAC .m4a • Web & Mobile Ready",
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioColors.MutedInk
                        )
                    }
                    StatusPill(
                        text = duration,
                        color = if (isRecording) StudioColors.UnreadAccent else StudioColors.BurnishedGold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Animated Audio Amplitude Waveform
                Surface(
                    color = StudioColors.CosmicObsidian,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StudioColors.CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        val count = amplitudes.size
                        val step = size.width / count.toFloat()
                        val barWidth = (step * 0.56f).coerceAtLeast(3f)
                        val midY = size.height / 2f

                        amplitudes.forEachIndexed { idx, level ->
                            val barH = (size.height * level).coerceAtLeast(6f)
                            val x = idx * step + (step - barWidth) / 2f
                            val top = midY - barH / 2f
                            val brush = Brush.verticalGradient(
                                colors = if (isRecording) {
                                    listOf(StudioColors.UnreadAccent, StudioColors.BurnishedGold)
                                } else {
                                    listOf(StudioColors.BurnishedGold, StudioColors.Copper)
                                }
                            )
                            drawRoundRect(
                                brush = brush,
                                topLeft = Offset(x, top),
                                size = Size(barWidth, barH),
                                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (isRecording) {
                                stopRecordingInternal()
                            } else {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    startRecordingInternal()
                                } else {
                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRecording) StudioColors.UnreadAccent else StudioColors.BurnishedGold,
                            contentColor = if (isRecording) StudioColors.WarmInk else StudioColors.CosmicObsidian
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRecording) "Stop Recording" else "Record Voice",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    OutlinedButton(
                        onClick = { filePickerLauncher.launch(arrayOf("audio/*", "video/*")) },
                        enabled = !isRecording,
                        border = BorderStroke(1.dp, StudioColors.CardBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AudioFile,
                            contentDescription = null,
                            tint = StudioColors.BurnishedGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick File", color = StudioColors.WarmInk)
                    }
                }

                if (!recorderError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = recorderError!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudioColors.UnreadAccent
                    )
                }

                // Playback Preview Strip when recorded or picked media is ready
                val hasMedia = (recordedFile != null && !isRecording) || pickedUri != null
                if (hasMedia) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = StudioColors.CosmicObsidian.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StudioColors.GoldHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { togglePlaybackPreview() },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(StudioColors.BurnishedGold)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Preview playback",
                                    tint = StudioColors.CosmicObsidian
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (recordedFile != null) {
                                        "Recorded Voice (.m4a)"
                                    } else {
                                        "${mediaType.uppercase()} File: ${pickedLabel.orEmpty()}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StudioColors.WarmInk
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { playbackProgress },
                                    color = StudioColors.BurnishedGold,
                                    trackColor = StudioColors.CardBorder,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }

                            IconButton(
                                onClick = {
                                    releasePlayer()
                                    recordedFile = null
                                    pickedUri = null
                                    pickedLabel = null
                                    duration = "00:00"
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Discard media",
                                    tint = StudioColors.UnreadAccent
                                )
                            }
                        }
                    }
                }
            }
        }

        // Metadata Fields
        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Episode Title *") },
                placeholder = { Text("e.g. Late Night Thought on Entropy") },
                colors = studioTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StudioDropdown(
                    label = "Category",
                    selected = category,
                    options = StudioConfig.CATEGORIES,
                    onSelected = { category = it },
                    modifier = Modifier.weight(1.6f)
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duration") },
                    singleLine = true,
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            OutlinedTextField(
                value = transcript,
                onValueChange = { transcript = it },
                label = { Text("Transcript / Show Notes") },
                placeholder = { Text("Optional summary or spoken transcript...") },
                minLines = 4,
                colors = studioTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (state.isUploadingMedia) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Uploading to archive-media/voice... ${(state.uploadProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioColors.BurnishedGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { state.uploadProgress },
                        color = StudioColors.BurnishedGold,
                        trackColor = StudioColors.CardBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                }
            }
        }

        item {
            val readyToUpload = !state.isUploadingMedia &&
                !isRecording &&
                title.isNotBlank() &&
                (recordedFile != null || pickedUri != null)

            Button(
                onClick = {
                    releasePlayer()
                    val recFile = recordedFile
                    val pUri = pickedUri
                    val resetFields = {
                        title = ""
                        transcript = ""
                        duration = "00:00"
                        recordedFile = null
                        pickedUri = null
                        pickedLabel = null
                    }
                    if (recFile != null) {
                        onUploadRecordedVoice(
                            recFile,
                            title,
                            category,
                            duration,
                            "audio",
                            transcript,
                            "audio/mp4",
                            resetFields
                        )
                    } else if (pUri != null) {
                        onUploadPickedVoice(
                            context,
                            pUri,
                            title,
                            category,
                            duration,
                            mediaType,
                            transcript,
                            resetFields
                        )
                    }
                },
                enabled = readyToUpload,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudioColors.BurnishedGold,
                    contentColor = StudioColors.CosmicObsidian
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudUpload,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Publish Voice Episode",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun GalleryPublisherSection(
    state: StudioUiState,
    onUploadGalleryImage: (
        context: Context,
        uri: Uri,
        title: String,
        category: String,
        caption: String,
        credit: String,
        onComplete: () -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(StudioConfig.CATEGORIES.first()) }
    var caption by remember { mutableStateOf("") }
    var credit by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { imagePicker.launch("image/*") }
            ) {
                if (selectedImageUri != null) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = "Selected gallery artifact",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tap to choose a different image",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioColors.BurnishedGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            tint = StudioColors.BurnishedGold,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Select Visual Artifact",
                            style = MaterialTheme.typography.titleMedium,
                            color = StudioColors.WarmInk
                        )
                        Text(
                            text = "Tap to open Android Photo Picker",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StudioColors.MutedInk
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Artifact Title *") },
                colors = studioTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            StudioDropdown(
                label = "Category",
                selected = category,
                options = StudioConfig.CATEGORIES,
                onSelected = { category = it }
            )
        }

        item {
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("Curatorial Caption") },
                minLines = 3,
                colors = studioTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = credit,
                onValueChange = { credit = it },
                label = { Text("Visual / Archive Credit") },
                colors = studioTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (state.isUploadingMedia) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Uploading to archive-media/gallery... ${(state.uploadProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioColors.BurnishedGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { state.uploadProgress },
                        color = StudioColors.BurnishedGold,
                        trackColor = StudioColors.CardBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    val uri = selectedImageUri ?: return@Button
                    onUploadGalleryImage(
                        context,
                        uri,
                        title,
                        category,
                        caption,
                        credit
                    ) {
                        selectedImageUri = null
                        title = ""
                        caption = ""
                        credit = ""
                    }
                },
                enabled = !state.isUploadingMedia && selectedImageUri != null && title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudioColors.BurnishedGold,
                    contentColor = StudioColors.CosmicObsidian
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudUpload,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Publish to Visual Archive",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun extractDurationFromUri(context: Context, uri: Uri): String {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        val ms = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        formatDurationSeconds((ms / 1000L).toInt())
    } catch (_: Exception) {
        "00:00"
    } finally {
        runCatching { retriever.release() }
    }
}
