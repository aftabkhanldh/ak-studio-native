package com.aftab.studio.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.aftab.studio.data.StudioConfig
import com.aftab.studio.data.model.ArchiveArticle
import com.aftab.studio.data.model.GalleryItem
import com.aftab.studio.data.model.VoiceEntry
import com.aftab.studio.security.BiometricHelper
import com.aftab.studio.ui.ManageSection
import com.aftab.studio.ui.StudioUiState
import com.aftab.studio.ui.components.GlassCard
import com.aftab.studio.ui.components.StatusPill
import com.aftab.studio.ui.components.StudioConfirmDialog
import com.aftab.studio.ui.components.formatTimestamp
import com.aftab.studio.ui.theme.StudioColors

@Composable
fun ManageVaultScreen(
    state: StudioUiState,
    onSectionChange: (ManageSection) -> Unit,
    onEditArticle: (ArchiveArticle) -> Unit,
    onToggleVisibility: (ArchiveArticle) -> Unit,
    onDeleteArticle: (ArchiveArticle) -> Unit,
    onDeleteVoice: (VoiceEntry) -> Unit,
    onDeleteGallery: (GalleryItem) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onExportBackup: (includePrivateAndChats: Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    var articleToDelete by remember { mutableStateOf<ArchiveArticle?>(null) }
    var voiceToDelete by remember { mutableStateOf<VoiceEntry?>(null) }
    var galleryToDelete by remember { mutableStateOf<GalleryItem?>(null) }
    var zoomedGalleryItem by remember { mutableStateOf<GalleryItem?>(null) }
    var showSignOutConfirm by remember { mutableStateOf(false) }

    // Audio Preview Player for Voice entries
    var activeVoiceId by remember { mutableStateOf<String?>(null) }
    var isAudioBuffering by remember { mutableStateOf(false) }
    var isAudioPlaying by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var audioPreviewError by remember { mutableStateOf<String?>(null) }

    fun stopAudioPreview() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
        activeVoiceId = null
        isAudioBuffering = false
        isAudioPlaying = false
    }

    fun toggleVoicePreview(entry: VoiceEntry) {
        audioPreviewError = null
        if (activeVoiceId == entry.id && mediaPlayer != null) {
            if (isAudioPlaying) {
                runCatching { mediaPlayer?.pause() }
                isAudioPlaying = false
            } else if (!isAudioBuffering) {
                runCatching { mediaPlayer?.start() }
                isAudioPlaying = true
            }
            return
        }

        stopAudioPreview()
        activeVoiceId = entry.id
        isAudioBuffering = true

        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(entry.mediaUrl)
                setOnPreparedListener {
                    isAudioBuffering = false
                    isAudioPlaying = true
                    it.start()
                }
                setOnCompletionListener {
                    stopAudioPreview()
                }
                setOnErrorListener { _, _, _ ->
                    audioPreviewError = "Could not stream audio preview."
                    stopAudioPreview()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure { err ->
            audioPreviewError = err.message ?: "Audio preview error"
            stopAudioPreview()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopAudioPreview()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Segmented Tabs: Essays | Voice | Gallery | Vault
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ManageSection.entries.forEach { section ->
                val selected = state.manageSection == section
                val title = when (section) {
                    ManageSection.ESSAYS -> "Essays"
                    ManageSection.VOICE -> "Voice"
                    ManageSection.GALLERY -> "Gallery"
                    ManageSection.VAULT -> "Vault"
                }
                Surface(
                    color = if (selected) {
                        StudioColors.BurnishedGold.copy(alpha = 0.2f)
                    } else {
                        StudioColors.DeepPanel
                    },
                    border = BorderStroke(
                        1.dp,
                        if (selected) StudioColors.BurnishedGold else StudioColors.CardBorder
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSectionChange(section) }
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) StudioColors.BurnishedGold else StudioColors.MutedInk,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 10.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // Search Bar for Essays, Voice, Gallery
        if (state.manageSection != ManageSection.VAULT) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search ${state.manageSection.name.lowercase()}...") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                colors = studioTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (!audioPreviewError.isNullOrBlank()) {
            Text(
                text = audioPreviewError!!,
                style = MaterialTheme.typography.bodyMedium,
                color = StudioColors.UnreadAccent,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        when (state.manageSection) {
            ManageSection.ESSAYS -> {
                val filtered = state.articles.filter {
                    searchQuery.isBlank() ||
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true) ||
                        it.description.contains(searchQuery, ignoreCase = true)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            EmptyManagePlaceholder("No essays match your search.")
                        }
                    } else {
                        items(filtered, key = { it.id }) { article ->
                            EssayManageCard(
                                article = article,
                                onEdit = { onEditArticle(article) },
                                onToggleVisibility = { onToggleVisibility(article) },
                                onDelete = { articleToDelete = article }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }

            ManageSection.VOICE -> {
                val filtered = state.voiceEntries.filter {
                    searchQuery.isBlank() ||
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true) ||
                        it.transcript.contains(searchQuery, ignoreCase = true)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            EmptyManagePlaceholder("No voice episodes found.")
                        }
                    } else {
                        items(filtered, key = { it.id }) { entry ->
                            VoiceManageCard(
                                entry = entry,
                                isActive = activeVoiceId == entry.id,
                                isBuffering = activeVoiceId == entry.id && isAudioBuffering,
                                isPlaying = activeVoiceId == entry.id && isAudioPlaying,
                                onTogglePlay = { toggleVoicePreview(entry) },
                                onDelete = { voiceToDelete = entry }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }

            ManageSection.GALLERY -> {
                val filtered = state.galleryItems.filter {
                    searchQuery.isBlank() ||
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true) ||
                        it.caption.contains(searchQuery, ignoreCase = true)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            EmptyManagePlaceholder("No gallery artifacts found.")
                        }
                    } else {
                        items(filtered, key = { it.id }) { item ->
                            GalleryManageCard(
                                item = item,
                                onPreview = { zoomedGalleryItem = item },
                                onDelete = { galleryToDelete = item }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }

            ManageSection.VAULT -> {
                VaultSettingsSection(
                    state = state,
                    onToggleBiometric = onToggleBiometric,
                    onExportBackup = onExportBackup,
                    onRequestSignOut = { showSignOutConfirm = true }
                )
            }
        }
    }

    if (articleToDelete != null) {
        val target = articleToDelete!!
        StudioConfirmDialog(
            title = "Delete Essay?",
            message = "Permanently remove \"${target.title}\" from The Aftab Archive?",
            onConfirm = {
                onDeleteArticle(target)
                articleToDelete = null
            },
            onDismiss = { articleToDelete = null }
        )
    }

    if (voiceToDelete != null) {
        val target = voiceToDelete!!
        StudioConfirmDialog(
            title = "Delete Voice Episode?",
            message = "Permanently remove \"${target.title}\" from Voice Archive?",
            onConfirm = {
                if (activeVoiceId == target.id) stopAudioPreview()
                onDeleteVoice(target)
                voiceToDelete = null
            },
            onDismiss = { voiceToDelete = null }
        )
    }

    if (galleryToDelete != null) {
        val target = galleryToDelete!!
        StudioConfirmDialog(
            title = "Delete Artifact?",
            message = "Permanently remove \"${target.title}\" from Visual Gallery?",
            onConfirm = {
                onDeleteGallery(target)
                galleryToDelete = null
            },
            onDismiss = { galleryToDelete = null }
        )
    }

    if (showSignOutConfirm) {
        StudioConfirmDialog(
            title = "Sign Out of AK Studio?",
            message = "Your local unsaved essay draft stays intact, and you will need to re-authenticate with ${StudioConfig.OWNER_EMAIL}.",
            confirmText = "Sign Out",
            onConfirm = {
                showSignOutConfirm = false
                onSignOut()
            },
            onDismiss = { showSignOutConfirm = false }
        )
    }

    if (zoomedGalleryItem != null) {
        val item = zoomedGalleryItem!!
        Dialog(
            onDismissRequest = { zoomedGalleryItem = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StudioColors.CosmicObsidian.copy(alpha = 0.95f))
                    .padding(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = StudioColors.WarmInk,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { zoomedGalleryItem = null }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = StudioColors.BurnishedGold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    if (item.caption.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = item.caption,
                            style = MaterialTheme.typography.bodyMedium,
                            color = StudioColors.MutedInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EssayManageCard(
    article: ArchiveArticle,
    onEdit: () -> Unit,
    onToggleVisibility: () -> Unit,
    onDelete: () -> Unit
) {
    val isPublic = article.visibility == "public"

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                text = article.category.ifBlank { "Archive" },
                color = StudioColors.BurnishedGold
            )
            StatusPill(
                text = article.visibility.uppercase(),
                color = if (isPublic) StudioColors.SuccessEmerald else StudioColors.Copper
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = article.title,
            style = MaterialTheme.typography.titleLarge,
            color = StudioColors.WarmInk
        )

        if (article.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = article.description,
                style = MaterialTheme.typography.bodyMedium,
                color = StudioColors.MutedInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${article.status} • ${formatTimestamp(article.createdAt)}",
            style = MaterialTheme.typography.labelSmall,
            color = StudioColors.SubtleInk
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onToggleVisibility,
                border = BorderStroke(
                    1.dp,
                    if (isPublic) StudioColors.SuccessEmerald.copy(alpha = 0.6f) else StudioColors.Copper.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isPublic) Icons.Rounded.Public else Icons.Rounded.VisibilityOff,
                    contentDescription = null,
                    tint = if (isPublic) StudioColors.SuccessEmerald else StudioColors.Copper,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPublic) "Set Draft" else "Go Public",
                    color = if (isPublic) StudioColors.SuccessEmerald else StudioColors.Copper,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            OutlinedButton(
                onClick = onEdit,
                border = BorderStroke(1.dp, StudioColors.BurnishedGold.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    tint = StudioColors.BurnishedGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Edit", color = StudioColors.BurnishedGold, style = MaterialTheme.typography.labelMedium)
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete essay",
                    tint = StudioColors.UnreadAccent
                )
            }
        }
    }
}

@Composable
private fun VoiceManageCard(
    entry: VoiceEntry,
    isActive: Boolean,
    isBuffering: Boolean,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onDelete: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (isActive) StudioColors.BurnishedGold else StudioColors.CardBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (isActive) StudioColors.BurnishedGold else StudioColors.ElevatedPanel,
                shape = CircleShape,
                border = BorderStroke(1.dp, StudioColors.BurnishedGold),
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onTogglePlay)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isBuffering) {
                        CircularProgressIndicator(
                            color = StudioColors.CosmicObsidian,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Audio preview",
                            tint = if (isActive) StudioColors.CosmicObsidian else StudioColors.BurnishedGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = StudioColors.WarmInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.category} • ${entry.duration.ifBlank { "00:00" }} • ${entry.mediaType}",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioColors.MutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (entry.transcript.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = entry.transcript,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudioColors.SubtleInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete voice episode",
                    tint = StudioColors.UnreadAccent
                )
            }
        }
    }
}

@Composable
private fun GalleryManageCard(
    item: GalleryItem,
    onPreview: () -> Unit,
    onDelete: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onPreview
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudioColors.CosmicObsidian)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                StatusPill(
                    text = item.category.ifBlank { "Gallery" },
                    color = StudioColors.BurnishedGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = StudioColors.WarmInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.caption.isNotBlank()) {
                    Text(
                        text = item.caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudioColors.MutedInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete gallery item",
                    tint = StudioColors.UnreadAccent
                )
            }
        }
    }
}

@Composable
private fun VaultSettingsSection(
    state: StudioUiState,
    onToggleBiometric: (Boolean) -> Unit,
    onExportBackup: (includePrivateAndChats: Boolean) -> Unit,
    onRequestSignOut: () -> Unit
) {
    val context = LocalContext.current
    val canUseBiometrics = remember { BiometricHelper.canAuthenticate(context) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = StudioColors.BurnishedGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "FOUNDER IDENTITY & SECURITY",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioColors.BurnishedGold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Aftab Khan",
                    style = MaterialTheme.typography.titleLarge,
                    color = StudioColors.WarmInk
                )
                Text(
                    text = state.session?.email ?: StudioConfig.OWNER_EMAIL,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StudioColors.MutedInk
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fingerprint,
                            contentDescription = null,
                            tint = StudioColors.BurnishedGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Biometric App Lock",
                                style = MaterialTheme.typography.titleMedium,
                                color = StudioColors.WarmInk
                            )
                            Text(
                                text = if (canUseBiometrics) {
                                    "Require Fingerprint / Face on launch"
                                } else {
                                    "No biometrics enrolled on this device"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = StudioColors.MutedInk
                            )
                        }
                    }

                    Switch(
                        checked = state.biometricEnabled,
                        enabled = canUseBiometrics || state.biometricEnabled,
                        onCheckedChange = onToggleBiometric,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = StudioColors.CosmicObsidian,
                            checkedTrackColor = StudioColors.BurnishedGold
                        )
                    )
                }
            }
        }

        // Digital Legacy Vault
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = StudioColors.BurnishedGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DIGITAL LEGACY VAULT • JSON BACKUP",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioColors.BurnishedGold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Export your entire archive as portable JSON via Android Share Sheet or Files.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StudioColors.MutedInk
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = { onExportBackup(false) },
                    border = BorderStroke(1.dp, StudioColors.BurnishedGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDownload,
                        contentDescription = null,
                        tint = StudioColors.BurnishedGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Export Public Archive JSON",
                        color = StudioColors.BurnishedGold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { onExportBackup(true) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioColors.BurnishedGold,
                        contentColor = StudioColors.CosmicObsidian
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDownload,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Export Full Private Backup (with Chats)",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onRequestSignOut,
                border = BorderStroke(1.dp, StudioColors.UnreadAccent.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Logout,
                    contentDescription = null,
                    tint = StudioColors.UnreadAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sign Out of AK Studio",
                    color = StudioColors.UnreadAccent,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun EmptyManagePlaceholder(message: String) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = StudioColors.SubtleInk
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = StudioColors.MutedInk
            )
        }
    }
}
