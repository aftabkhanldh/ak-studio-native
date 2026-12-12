package com.aftab.studio

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aftab.studio.ui.AppGate
import com.aftab.studio.ui.ManageSection
import com.aftab.studio.ui.MediaMode
import com.aftab.studio.ui.StudioTab
import com.aftab.studio.ui.StudioUiState
import com.aftab.studio.ui.StudioViewModel
import com.aftab.studio.ui.components.StudioCrestEmblem
import com.aftab.studio.ui.screens.AuthScreen
import com.aftab.studio.ui.screens.BiometricLockScreen
import com.aftab.studio.ui.screens.DashboardScreen
import com.aftab.studio.ui.screens.LiveInboxScreen
import com.aftab.studio.ui.screens.ManageVaultScreen
import com.aftab.studio.ui.screens.MediaStudioScreen
import com.aftab.studio.ui.screens.SplashScreen
import com.aftab.studio.ui.screens.WriteStudioScreen
import com.aftab.studio.ui.theme.AKStudioTheme
import com.aftab.studio.ui.theme.StudioColors

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AKStudioTheme {
                val viewModel: StudioViewModel = viewModel()
                val state by viewModel.uiState.collectAsState()

                Surface(
                    color = StudioColors.CosmicObsidian,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Crossfade(
                        targetState = state.gate,
                        animationSpec = tween(450),
                        label = "appGate"
                    ) { gate ->
                        when (gate) {
                            AppGate.SPLASH -> {
                                SplashScreen(
                                    onFinished = { viewModel.onSplashComplete() }
                                )
                            }

                            AppGate.AUTH -> {
                                AuthScreen(
                                    isLoading = state.authLoading,
                                    errorMessage = state.authError,
                                    onSignIn = { email, password ->
                                        viewModel.signIn(email, password)
                                    }
                                )
                            }

                            AppGate.BIOMETRIC_LOCK -> {
                                BiometricLockScreen(
                                    onUnlocked = { viewModel.onBiometricUnlocked() },
                                    onSignOutFallback = { viewModel.signOut() }
                                )
                            }

                            AppGate.WORKSPACE -> {
                                StudioWorkspace(
                                    state = state,
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class NavItemSpec(
    val tab: StudioTab,
    val label: String,
    val icon: ImageVector
)

@Composable
private fun StudioWorkspace(
    state: StudioUiState,
    viewModel: StudioViewModel
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusBanner, state.errorBanner) {
        val message = state.errorBanner ?: state.statusBanner
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearBanners()
        }
    }

    BackHandler(
        enabled = state.currentTab == StudioTab.INBOX && state.selectedThreadUserId != null
    ) {
        viewModel.openThread(null)
    }

    val navItems = remember {
        listOf(
            NavItemSpec(StudioTab.DASHBOARD, "Home", Icons.Rounded.Dashboard),
            NavItemSpec(StudioTab.WRITE, "Write", Icons.Rounded.EditNote),
            NavItemSpec(StudioTab.MEDIA, "Media", Icons.Rounded.Mic),
            NavItemSpec(StudioTab.INBOX, "Inbox", Icons.Rounded.Forum),
            NavItemSpec(StudioTab.MANAGE, "Vault", Icons.Rounded.FolderSpecial)
        )
    }

    Scaffold(
        containerColor = StudioColors.CosmicObsidian,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = StudioColors.ElevatedPanel,
                    contentColor = StudioColors.WarmInk,
                    actionColor = StudioColors.BurnishedGold,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        topBar = {
            Surface(
                color = StudioColors.DeepPanel,
                border = BorderStroke(0.5.dp, StudioColors.CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StudioCrestEmblem(size = 34.dp, glowAlpha = 0.25f)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "AK STUDIO",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    letterSpacing = 2.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = StudioColors.BurnishedGold
                            )
                        }

                        IconButton(
                            onClick = {
                                viewModel.navigateTo(
                                    tab = StudioTab.MANAGE,
                                    manageSection = ManageSection.VAULT
                                )
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderSpecial,
                                contentDescription = "Open Vault",
                                tint = StudioColors.MutedInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (state.isRefreshing) {
                        LinearProgressIndicator(
                            color = StudioColors.BurnishedGold,
                            trackColor = StudioColors.DeepPanel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = StudioColors.DeepPanel,
                tonalElevation = 0.dp
            ) {
                navItems.forEach { item ->
                    val selected = state.currentTab == item.tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.navigateTo(item.tab) },
                        icon = {
                            if (item.tab == StudioTab.INBOX && state.unreadChatCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = StudioColors.UnreadAccent,
                                            contentColor = StudioColors.WarmInk
                                        ) {
                                            Text(state.unreadChatCount.toString())
                                        }
                                    }
                                ) {
                                    Icon(item.icon, contentDescription = item.label)
                                }
                            } else {
                                Icon(item.icon, contentDescription = item.label)
                            }
                        },
                        label = {
                            Text(
                                text = item.label,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = StudioColors.CosmicObsidian,
                            selectedTextColor = StudioColors.BurnishedGold,
                            indicatorColor = StudioColors.BurnishedGold,
                            unselectedIconColor = StudioColors.MutedInk,
                            unselectedTextColor = StudioColors.SubtleInk
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(StudioColors.CosmicObsidian)
                .padding(innerPadding)
        ) {
            when (state.currentTab) {
                StudioTab.DASHBOARD -> {
                    DashboardScreen(
                        state = state,
                        onRefresh = { viewModel.refreshAll() },
                        onWriteEssay = { viewModel.startNewEssay() },
                        onRecordVoice = {
                            viewModel.navigateTo(StudioTab.MEDIA, mediaMode = MediaMode.VOICE)
                        },
                        onUploadPhoto = {
                            viewModel.navigateTo(StudioTab.MEDIA, mediaMode = MediaMode.GALLERY)
                        },
                        onOpenInbox = { viewModel.openThread(null) },
                        onOpenThread = { userId -> viewModel.openThread(userId) },
                        onOpenManageSection = { section ->
                            viewModel.navigateTo(StudioTab.MANAGE, manageSection = section)
                        }
                    )
                }

                StudioTab.WRITE -> {
                    WriteStudioScreen(
                        state = state,
                        onUpdateDraft = { transform -> viewModel.updateDraft(transform) },
                        onClearDraft = { viewModel.clearLocalDraft() },
                        onPublish = { viewModel.publishOrUpdateArticle() }
                    )
                }

                StudioTab.MEDIA -> {
                    MediaStudioScreen(
                        state = state,
                        onModeChange = { mode ->
                            viewModel.navigateTo(StudioTab.MEDIA, mediaMode = mode)
                        },
                        onUploadRecordedVoice = { file, title, category, duration, mediaType, transcript, mime, onDone ->
                            viewModel.uploadVoiceFromFile(
                                file = file,
                                title = title,
                                category = category,
                                duration = duration,
                                mediaType = mediaType,
                                transcript = transcript,
                                mimeType = mime,
                                onComplete = onDone
                            )
                        },
                        onUploadPickedVoice = { ctx, uri, title, category, duration, mediaType, transcript, onDone ->
                            viewModel.uploadVoiceFromUri(
                                context = ctx,
                                uri = uri,
                                title = title,
                                category = category,
                                duration = duration,
                                mediaType = mediaType,
                                transcript = transcript,
                                onComplete = onDone
                            )
                        },
                        onUploadGalleryImage = { ctx, uri, title, category, caption, credit, onDone ->
                            viewModel.uploadGalleryImage(
                                context = ctx,
                                uri = uri,
                                title = title,
                                category = category,
                                caption = caption,
                                credit = credit,
                                onComplete = onDone
                            )
                        }
                    )
                }

                StudioTab.INBOX -> {
                    LiveInboxScreen(
                        state = state,
                        onSelectThread = { userId -> viewModel.openThread(userId) },
                        onPollChats = { viewModel.refreshChatsOnly(silent = true) },
                        onManualSync = { viewModel.refreshChatsOnly(silent = false) },
                        onSendReply = { thread, message ->
                            viewModel.sendReply(thread, message)
                        },
                        onDeleteThread = { userId -> viewModel.deleteThread(userId) }
                    )
                }

                StudioTab.MANAGE -> {
                    ManageVaultScreen(
                        state = state,
                        onSectionChange = { section ->
                            viewModel.navigateTo(StudioTab.MANAGE, manageSection = section)
                        },
                        onEditArticle = { article -> viewModel.editEssay(article) },
                        onToggleVisibility = { article -> viewModel.toggleArticleVisibility(article) },
                        onDeleteArticle = { article -> viewModel.deleteArticle(article) },
                        onDeleteVoice = { entry -> viewModel.deleteVoiceEntry(entry) },
                        onDeleteGallery = { item -> viewModel.deleteGalleryItem(item) },
                        onToggleBiometric = { enabled -> viewModel.setBiometricEnabled(enabled) },
                        onExportBackup = { includePrivate ->
                            viewModel.exportAndShareBackup(context, includePrivate)
                        },
                        onSignOut = { viewModel.signOut() }
                    )
                }
            }
        }
    }
}
