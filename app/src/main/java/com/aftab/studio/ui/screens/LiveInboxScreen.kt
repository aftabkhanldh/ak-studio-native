package com.aftab.studio.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aftab.studio.data.StudioConfig
import com.aftab.studio.data.model.ChatMessage
import com.aftab.studio.data.model.ChatThread
import com.aftab.studio.ui.StudioUiState
import com.aftab.studio.ui.components.GlassCard
import com.aftab.studio.ui.components.StatusPill
import com.aftab.studio.ui.components.StudioConfirmDialog
import com.aftab.studio.ui.components.formatTimestamp
import com.aftab.studio.ui.theme.StudioColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun LiveInboxScreen(
    state: StudioUiState,
    onSelectThread: (String?) -> Unit,
    onPollChats: () -> Unit,
    onManualSync: () -> Unit,
    onSendReply: (ChatThread, String) -> Unit,
    onDeleteThread: (String) -> Unit
) {
    // 5-second live auto-polling while Live Inbox is active
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(5000)
            onPollChats()
        }
    }

    var threadToDelete by remember { mutableStateOf<ChatThread?>(null) }
    val activeThread = state.chatThreads.firstOrNull { it.userId == state.selectedThreadUserId }

    if (activeThread == null) {
        ThreadListView(
            threads = state.chatThreads,
            unreadCount = state.unreadChatCount,
            onSync = onManualSync,
            onOpenThread = { onSelectThread(it.userId) },
            onRequestDelete = { threadToDelete = it }
        )
    } else {
        ThreadConversationView(
            thread = activeThread,
            isSending = state.isSendingChat,
            onBack = { onSelectThread(null) },
            onSync = onManualSync,
            onSendReply = { msg -> onSendReply(activeThread, msg) },
            onRequestDelete = { threadToDelete = activeThread }
        )
    }

    if (threadToDelete != null) {
        val target = threadToDelete!!
        StudioConfirmDialog(
            title = "Delete Conversation?",
            message = "This will permanently delete all messages with ${target.visitorName} (${target.messages.size} messages).",
            onConfirm = {
                onDeleteThread(target.userId)
                threadToDelete = null
            },
            onDismiss = { threadToDelete = null }
        )
    }
}

@Composable
private fun ThreadListView(
    threads: List<ChatThread>,
    unreadCount: Int,
    onSync: () -> Unit,
    onOpenThread: (ChatThread) -> Unit,
    onRequestDelete: (ChatThread) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "LIVE INBOX • 5S AUTO-SYNC",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioColors.BurnishedGold
                )
                Text(
                    text = if (unreadCount > 0) "$unreadCount Unread Threads" else "Visitor Conversations",
                    style = MaterialTheme.typography.headlineSmall,
                    color = StudioColors.WarmInk
                )
            }

            IconButton(onClick = onSync) {
                Icon(
                    imageVector = Icons.Rounded.Sync,
                    contentDescription = "Sync messages",
                    tint = StudioColors.BurnishedGold
                )
            }
        }

        if (threads.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Forum,
                        contentDescription = null,
                        tint = StudioColors.SubtleInk,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Inbox is quiet",
                        style = MaterialTheme.typography.titleLarge,
                        color = StudioColors.WarmInk
                    )
                    Text(
                        text = "Visitor threads from The Aftab Archive will appear here in real time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudioColors.MutedInk
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(threads, key = { it.userId }) { thread ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (thread.hasUnread) {
                            StudioColors.UnreadAccent.copy(alpha = 0.65f)
                        } else {
                            StudioColors.CardBorder
                        },
                        onClick = { onOpenThread(thread) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (thread.hasUnread) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(StudioColors.UnreadAccent)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = thread.visitorName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StudioColors.WarmInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (thread.visitorEmail.isNotBlank()) {
                                        Text(
                                            text = thread.visitorEmail,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = StudioColors.SubtleInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(
                                    text = if (thread.hasUnread) "UNREAD" else "${thread.messages.size} msgs",
                                    color = if (thread.hasUnread) StudioColors.UnreadAccent else StudioColors.MutedInk
                                )
                                IconButton(
                                    onClick = { onRequestDelete(thread) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete thread",
                                        tint = StudioColors.MutedInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (thread.lastMessage.sender == "admin") {
                                "You: ${thread.lastMessage.message}"
                            } else {
                                thread.lastMessage.message
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (thread.hasUnread) StudioColors.WarmInk else StudioColors.MutedInk,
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
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun ThreadConversationView(
    thread: ChatThread,
    isSending: Boolean,
    onBack: () -> Unit,
    onSync: () -> Unit,
    onSendReply: (String) -> Unit,
    onRequestDelete: () -> Unit
) {
    var replyText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(thread.messages.size) {
        if (thread.messages.isNotEmpty()) {
            listState.animateScrollToItem(thread.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Conversation Top Bar
        Surface(
            color = StudioColors.DeepPanel,
            border = BorderStroke(1.dp, StudioColors.CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Inbox",
                        tint = StudioColors.BurnishedGold
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = thread.visitorName,
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioColors.WarmInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = thread.visitorEmail.ifBlank { thread.userId },
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioColors.MutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onSync) {
                    Icon(
                        imageVector = Icons.Rounded.Sync,
                        contentDescription = "Sync thread",
                        tint = StudioColors.BurnishedGold
                    )
                }

                IconButton(onClick = onRequestDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete conversation",
                        tint = StudioColors.UnreadAccent
                    )
                }
            }
        }

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(thread.messages, key = { it.id.ifBlank { "${it.createdAt}_${it.message.hashCode()}" } }) { msg ->
                ChatBubble(message = msg)
            }
        }

        // Quick Reply Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioConfig.QUICK_REPLY_CHIPS.forEach { chip ->
                Surface(
                    color = StudioColors.ElevatedPanel,
                    border = BorderStroke(1.dp, StudioColors.GoldHairline),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            replyText = if (replyText.isBlank()) chip else "$replyText $chip"
                        }
                ) {
                    Text(
                        text = chip,
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioColors.BurnishedGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Reply Input Bar
        Surface(
            color = StudioColors.DeepPanel,
            border = BorderStroke(1.dp, StudioColors.CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    placeholder = { Text("Reply as Aftab Khan...") },
                    maxLines = 4,
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = if (replyText.isNotBlank() && !isSending) {
                        StudioColors.BurnishedGold
                    } else {
                        StudioColors.CardBorder
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(enabled = replyText.isNotBlank() && !isSending) {
                            val textToSend = replyText
                            replyText = ""
                            onSendReply(textToSend)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isSending) {
                            CircularProgressIndicator(
                                color = StudioColors.CosmicObsidian,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send reply",
                                tint = StudioColors.CosmicObsidian,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val isAdmin = message.sender.equals("admin", ignoreCase = true)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isAdmin) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = androidx.compose.ui.graphics.Color.Transparent,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isAdmin) 18.dp else 4.dp,
                bottomEnd = if (isAdmin) 4.dp else 18.dp
            ),
            border = BorderStroke(
                1.dp,
                if (isAdmin) StudioColors.BurnishedGold.copy(alpha = 0.5f) else StudioColors.CardBorder
            ),
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isAdmin) 18.dp else 4.dp,
                        bottomEnd = if (isAdmin) 4.dp else 18.dp
                    )
                )
                .background(
                    if (isAdmin) {
                        Brush.linearGradient(
                            colors = listOf(
                                StudioColors.BurnishedGold,
                                StudioColors.Copper
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(
                                StudioColors.ElevatedPanel,
                                StudioColors.DeepPanel
                            )
                        )
                    }
                )
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = if (isAdmin) "Aftab (Founder)" else message.visitorName.ifBlank { "Visitor" },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isAdmin) {
                        StudioColors.CosmicObsidian.copy(alpha = 0.78f)
                    } else {
                        StudioColors.BurnishedGold
                    },
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isAdmin) StudioColors.CosmicObsidian else StudioColors.WarmInk
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatTimestamp(message.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isAdmin) {
                        StudioColors.CosmicObsidian.copy(alpha = 0.65f)
                    } else {
                        StudioColors.SubtleInk
                    }
                )
            }
        }
    }
}
