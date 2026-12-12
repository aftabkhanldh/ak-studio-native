package com.aftab.studio.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aftab.studio.data.StudioConfig
import com.aftab.studio.data.model.ChatThread
import com.aftab.studio.ui.ManageSection
import com.aftab.studio.ui.MediaMode
import com.aftab.studio.ui.StudioTab
import com.aftab.studio.ui.StudioUiState
import com.aftab.studio.ui.components.GlassCard
import com.aftab.studio.ui.components.LiveDot
import com.aftab.studio.ui.components.StatusPill
import com.aftab.studio.ui.components.formatTimestamp
import com.aftab.studio.ui.theme.StudioColors

@Composable
fun DashboardScreen(
    state: StudioUiState,
    onRefresh: () -> Unit,
    onWriteEssay: () -> Unit,
    onRecordVoice: () -> Unit,
    onUploadPhoto: () -> Unit,
    onOpenInbox: () -> Unit,
    onOpenThread: (String) -> Unit,
    onOpenManageSection: (ManageSection) -> Unit
) {
    val context = LocalContext.current
    val publishedCount = state.articles.count { it.visibility == "public" }
    val draftCount = state.articles.count { it.visibility != "public" }
    val recentThreads = state.chatThreads.take(5)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header greeting + Supabase live status + Public site button
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FOUNDER COMMAND CENTER",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioColors.BurnishedGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Welcome back, Aftab",
                            style = MaterialTheme.typography.headlineMedium,
                            color = StudioColors.WarmInk
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LiveDot(isOnline = state.isOnline)
                    }

                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Sync Studio",
                            tint = StudioColors.BurnishedGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(StudioConfig.PUBLIC_SITE_URL))
                        context.startActivity(intent)
                    },
                    border = BorderStroke(1.dp, StudioColors.BurnishedGold.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = StudioColors.BurnishedGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Open Public Site ↗",
                        color = StudioColors.BurnishedGold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        // 4 Sleek Glass Metric Cards (2x2 grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "Published Essays",
                        value = publishedCount.toString(),
                        subtitle = "$draftCount drafts / private",
                        icon = Icons.Rounded.AutoStories,
                        accent = StudioColors.BurnishedGold,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenManageSection(ManageSection.ESSAYS) }
                    )
                    MetricCard(
                        title = "Voice Episodes",
                        value = state.voiceEntries.size.toString(),
                        subtitle = "Audio & media",
                        icon = Icons.Rounded.GraphicEq,
                        accent = StudioColors.Copper,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenManageSection(ManageSection.VOICE) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "Gallery Artifacts",
                        value = state.galleryItems.size.toString(),
                        subtitle = "Visual archive",
                        icon = Icons.Rounded.Collections,
                        accent = StudioColors.BurnishedGold,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenManageSection(ManageSection.GALLERY) }
                    )
                    MetricCard(
                        title = "Active Chats",
                        value = state.chatThreads.size.toString(),
                        subtitle = if (state.unreadChatCount > 0) {
                            "${state.unreadChatCount} awaiting reply"
                        } else {
                            "All caught up"
                        },
                        icon = Icons.Rounded.Forum,
                        accent = if (state.unreadChatCount > 0) StudioColors.UnreadAccent else StudioColors.SuccessEmerald,
                        badgeCount = state.unreadChatCount,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenInbox
                    )
                }
            }
        }

        // Quick Action Tiles
        item {
            Text(
                text = "QUICK ACTIONS",
                style = MaterialTheme.typography.labelSmall,
                color = StudioColors.MutedInk,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = "+ Write Essay",
                        icon = Icons.Rounded.EditNote,
                        accent = StudioColors.BurnishedGold,
                        modifier = Modifier.weight(1f),
                        onClick = onWriteEssay
                    )
                    QuickActionTile(
                        label = "● Record Voice",
                        icon = Icons.Rounded.Mic,
                        accent = StudioColors.UnreadAccent,
                        modifier = Modifier.weight(1f),
                        onClick = onRecordVoice
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = "+ Upload Photo",
                        icon = Icons.Rounded.AddPhotoAlternate,
                        accent = StudioColors.Copper,
                        modifier = Modifier.weight(1f),
                        onClick = onUploadPhoto
                    )
                    QuickActionTile(
                        label = "✉ Unread Chats",
                        icon = Icons.Rounded.MarkEmailUnread,
                        accent = if (state.unreadChatCount > 0) StudioColors.UnreadAccent else StudioColors.BurnishedGold,
                        badgeCount = state.unreadChatCount,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenInbox
                    )
                }
            }
        }

        // Recent Visitor Messages preview list
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RECENT VISITOR MESSAGES",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioColors.MutedInk
                )
                Text(
                    text = "View All",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioColors.BurnishedGold,
                    modifier = Modifier.clickable(onClick = onOpenInbox)
                )
            }
        }

        if (recentThreads.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No visitor conversations yet. Messages from The Aftab Archive will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudioColors.MutedInk
                    )
                }
            }
        } else {
            items(recentThreads, key = { it.userId }) { thread ->
                RecentMessagePreviewCard(
                    thread = thread,
                    onClick = { onOpenThread(thread.userId) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (badgeCount > 0) {
                Surface(
                    color = StudioColors.UnreadAccent,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "$badgeCount unread",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioColors.WarmInk,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = StudioColors.WarmInk,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = StudioColors.WarmInk
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = StudioColors.MutedInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    Surface(
        color = StudioColors.DeepPanel,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, StudioColors.CardBorder),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = StudioColors.WarmInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(StudioColors.UnreadAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioColors.WarmInk
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentMessagePreviewCard(
    thread: ChatThread,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (thread.hasUnread) {
            StudioColors.UnreadAccent.copy(alpha = 0.55f)
        } else {
            StudioColors.CardBorder
        },
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (thread.hasUnread) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(StudioColors.UnreadAccent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = thread.visitorName,
                    style = MaterialTheme.typography.titleMedium,
                    color = StudioColors.WarmInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusPill(
                text = if (thread.hasUnread) "NEW" else "REPLIED",
                color = if (thread.hasUnread) StudioColors.UnreadAccent else StudioColors.SuccessEmerald
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = thread.lastMessage.message,
            style = MaterialTheme.typography.bodyMedium,
            color = StudioColors.MutedInk,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = formatTimestamp(thread.lastMessage.createdAt),
            style = MaterialTheme.typography.labelSmall,
            color = StudioColors.SubtleInk
        )
    }
}
