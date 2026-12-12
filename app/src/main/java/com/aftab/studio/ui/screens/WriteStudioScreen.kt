package com.aftab.studio.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aftab.studio.data.StudioConfig
import com.aftab.studio.data.model.LocalArticleDraft
import com.aftab.studio.ui.StudioUiState
import com.aftab.studio.ui.components.GlassCard
import com.aftab.studio.ui.components.StatusPill
import com.aftab.studio.ui.components.StudioDropdown
import com.aftab.studio.ui.theme.StudioColors
import kotlin.math.ceil

@Composable
fun WriteStudioScreen(
    state: StudioUiState,
    onUpdateDraft: ((LocalArticleDraft) -> LocalArticleDraft) -> Unit,
    onClearDraft: () -> Unit,
    onPublish: () -> Unit
) {
    val draft = state.draft
    var showParchmentPreview by remember { mutableStateOf(false) }

    val wordCount = remember(draft.body) {
        draft.body.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }
    val readMinutes = remember(wordCount) {
        if (wordCount == 0) 0 else ceil(wordCount / 200.0).toInt().coerceAtLeast(1)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Editor Header + Live Word Count / Read Time pill
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (draft.editingId != null) "EDITING ESSAY" else "WRITE STUDIO",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioColors.BurnishedGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (draft.editingId != null) "Refine Archive Essay" else "Compose New Essay",
                            style = MaterialTheme.typography.headlineSmall,
                            color = StudioColors.WarmInk
                        )
                    }

                    StatusPill(
                        text = "$wordCount words • ~$readMinutes min read",
                        color = StudioColors.BurnishedGold
                    )
                }

                if (state.hasLocalDraft) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = null,
                                tint = StudioColors.SuccessEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Draft auto-saved locally",
                                style = MaterialTheme.typography.labelMedium,
                                color = StudioColors.SuccessEmerald
                            )
                        }

                        TextButton(onClick = onClearDraft) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = null,
                                tint = StudioColors.UnreadAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (draft.editingId != null) "Cancel Edit" else "Clear Draft",
                                color = StudioColors.UnreadAccent,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        // Core Metadata & Fields
        item {
            OutlinedTextField(
                value = draft.title,
                onValueChange = { value -> onUpdateDraft { it.copy(title = value) } },
                label = { Text("Essay Title *") },
                placeholder = { Text("e.g. The Architecture of Consciousness") },
                colors = studioTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            StudioDropdown(
                label = "Category (8 Archive Realms)",
                selected = draft.category,
                options = StudioConfig.CATEGORIES,
                onSelected = { cat -> onUpdateDraft { it.copy(category = cat) } }
            )
        }

        item {
            StudioDropdown(
                label = "Epistemic Status",
                selected = draft.status,
                options = StudioConfig.ARTICLE_STATUSES,
                onSelected = { status -> onUpdateDraft { it.copy(status = status) } }
            )
        }

        item {
            OutlinedTextField(
                value = draft.description,
                onValueChange = { value -> onUpdateDraft { it.copy(description = value) } },
                label = { Text("Short Epigraph / Summary") },
                placeholder = { Text("A compelling opening thesis for readers...") },
                minLines = 2,
                maxLines = 4,
                colors = studioTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = draft.credit,
                onValueChange = { value -> onUpdateDraft { it.copy(credit = value) } },
                label = { Text("Book / Thinker Credit") },
                placeholder = { Text("e.g. Inspired by Roger Penrose, Carl Sagan") },
                colors = studioTextFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Essay Body Editor
        item {
            OutlinedTextField(
                value = draft.body,
                onValueChange = { value -> onUpdateDraft { it.copy(body = value) } },
                label = { Text("Essay Manuscript *") },
                placeholder = { Text("Begin writing your essay here...") },
                minLines = 10,
                colors = studioTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Visibility Selector + Switches
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "VISIBILITY & FLAGS",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioColors.BurnishedGold
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioConfig.VISIBILITY_OPTIONS.forEach { vis ->
                        val selected = draft.visibility == vis
                        Surface(
                            color = if (selected) {
                                StudioColors.BurnishedGold.copy(alpha = 0.2f)
                            } else {
                                StudioColors.CosmicObsidian.copy(alpha = 0.6f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (selected) StudioColors.BurnishedGold else StudioColors.CardBorder
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onUpdateDraft { it.copy(visibility = vis) } }
                        ) {
                            Text(
                                text = vis.replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) StudioColors.BurnishedGold else StudioColors.MutedInk,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pin to Home (Universal)",
                            style = MaterialTheme.typography.titleMedium,
                            color = StudioColors.WarmInk
                        )
                        Text(
                            text = "Feature prominently across the Archive landing room",
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioColors.MutedInk
                        )
                    }
                    Switch(
                        checked = draft.isUniversal,
                        onCheckedChange = { checked -> onUpdateDraft { it.copy(isUniversal = checked) } },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = StudioColors.CosmicObsidian,
                            checkedTrackColor = StudioColors.BurnishedGold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "AI Approved Seal",
                                style = MaterialTheme.typography.titleMedium,
                                color = StudioColors.WarmInk
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = StudioColors.BurnishedGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Display AI-reviewed verification badge",
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioColors.MutedInk
                        )
                    }
                    Switch(
                        checked = draft.aiApproved,
                        onCheckedChange = { checked -> onUpdateDraft { it.copy(aiApproved = checked) } },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = StudioColors.CosmicObsidian,
                            checkedTrackColor = StudioColors.BurnishedGold
                        )
                    )
                }
            }
        }

        // Actions: Parchment Preview + Publish / Update
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showParchmentPreview = true },
                    border = BorderStroke(1.dp, StudioColors.BurnishedGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Book,
                        contentDescription = null,
                        tint = StudioColors.BurnishedGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Parchment Preview",
                        color = StudioColors.BurnishedGold,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onPublish,
                    enabled = !state.isPublishingArticle && draft.title.isNotBlank() && draft.body.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioColors.BurnishedGold,
                        contentColor = StudioColors.CosmicObsidian
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    if (state.isPublishingArticle) {
                        CircularProgressIndicator(
                            color = StudioColors.CosmicObsidian,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Saving...")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Publish,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (draft.editingId != null) "Update Essay" else "Publish Essay",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showParchmentPreview) {
        AncientParchmentPreviewDialog(
            draft = draft,
            readMinutes = readMinutes,
            onDismiss = { showParchmentPreview = false }
        )
    }
}

@Composable
private fun AncientParchmentPreviewDialog(
    draft: LocalArticleDraft,
    readMinutes: Int,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(StudioColors.CosmicObsidian.copy(alpha = 0.92f))
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(2.dp, StudioColors.ParchmentGold.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    StudioColors.ParchmentBg,
                                    StudioColors.ParchmentEdge,
                                    StudioColors.ParchmentBg
                                )
                            )
                        )
                ) {
                    // Book Top Toolbar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "READING ROOM • PARCHMENT PREVIEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioColors.ParchmentGold,
                            letterSpacing = 1.6.sp
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close preview",
                                tint = StudioColors.ParchmentInk
                            )
                        }
                    }

                    HorizontalDivider(color = StudioColors.ParchmentGold.copy(alpha = 0.35f))

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 22.dp)
                    ) {
                        Text(
                            text = "${draft.category.uppercase()}  •  ${draft.status.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioColors.ParchmentGold,
                            letterSpacing = 1.4.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = draft.title.ifBlank { "Untitled Manuscript" },
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 27.sp,
                            lineHeight = 34.sp,
                            color = StudioColors.ParchmentInk
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "By Aftab Khan  •  ~$readMinutes min read  •  [${draft.visibility}]",
                            fontFamily = FontFamily.Serif,
                            fontSize = 13.sp,
                            color = StudioColors.ParchmentMuted
                        )

                        if (draft.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Surface(
                                color = StudioColors.ParchmentGold.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, StudioColors.ParchmentGold.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "“${draft.description}”",
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 15.5.sp,
                                    lineHeight = 23.sp,
                                    color = StudioColors.ParchmentInk,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "✦  ❖  ✦",
                                color = StudioColors.ParchmentGold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = draft.body.ifBlank { "Your manuscript prose will appear here on aged parchment." },
                            fontFamily = FontFamily.Serif,
                            fontSize = 16.5.sp,
                            lineHeight = 27.sp,
                            color = StudioColors.ParchmentInk
                        )

                        if (draft.credit.isNotBlank()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            HorizontalDivider(color = StudioColors.ParchmentGold.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Attribution & Thinkers: ${draft.credit}",
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.5.sp,
                                color = StudioColors.ParchmentMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}
