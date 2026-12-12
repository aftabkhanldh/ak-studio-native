package com.aftab.studio.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aftab.studio.data.AuthExpiredException
import com.aftab.studio.data.SessionManager
import com.aftab.studio.data.StudioConfig
import com.aftab.studio.data.SupabaseClient
import com.aftab.studio.data.model.ArchiveArticle
import com.aftab.studio.data.model.ArchiveArticlePayload
import com.aftab.studio.data.model.AuthSession
import com.aftab.studio.data.model.ChatMessage
import com.aftab.studio.data.model.ChatThread
import com.aftab.studio.data.model.GalleryItem
import com.aftab.studio.data.model.GalleryItemPayload
import com.aftab.studio.data.model.LocalArticleDraft
import com.aftab.studio.data.model.StudioBackupBundle
import com.aftab.studio.data.model.VoiceEntry
import com.aftab.studio.data.model.VoiceEntryPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class StudioTab {
    DASHBOARD,
    WRITE,
    MEDIA,
    INBOX,
    MANAGE
}

enum class MediaMode {
    VOICE,
    GALLERY
}

enum class ManageSection {
    ESSAYS,
    VOICE,
    GALLERY,
    VAULT
}

enum class AppGate {
    SPLASH,
    AUTH,
    BIOMETRIC_LOCK,
    WORKSPACE
}

data class StudioUiState(
    val gate: AppGate = AppGate.SPLASH,
    val session: AuthSession? = null,
    val biometricEnabled: Boolean = false,
    val authLoading: Boolean = false,
    val authError: String? = null,

    val currentTab: StudioTab = StudioTab.DASHBOARD,
    val mediaMode: MediaMode = MediaMode.VOICE,
    val manageSection: ManageSection = ManageSection.ESSAYS,

    val isOnline: Boolean = false,
    val isRefreshing: Boolean = false,
    val statusBanner: String? = null,
    val errorBanner: String? = null,

    val articles: List<ArchiveArticle> = emptyList(),
    val voiceEntries: List<VoiceEntry> = emptyList(),
    val galleryItems: List<GalleryItem> = emptyList(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val chatThreads: List<ChatThread> = emptyList(),
    val unreadChatCount: Int = 0,
    val selectedThreadUserId: String? = null,

    // Write Studio state
    val draft: LocalArticleDraft = LocalArticleDraft(),
    val hasLocalDraft: Boolean = false,
    val isPublishingArticle: Boolean = false,

    // Upload progress
    val isUploadingMedia: Boolean = false,
    val uploadProgress: Float = 0f,
    val isSendingChat: Boolean = false
)

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)
    private val supabase = SupabaseClient(sessionManager)

    private val _uiState = MutableStateFlow(
        StudioUiState(
            session = sessionManager.getSession(),
            biometricEnabled = sessionManager.isBiometricEnabled()
        )
    )
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    init {
        val savedDraft = sessionManager.loadDraft()
        if (savedDraft != null) {
            _uiState.update { it.copy(draft = savedDraft, hasLocalDraft = true) }
        }
    }

    fun onSplashComplete() {
        val session = sessionManager.getSession()
        val bioEnabled = sessionManager.isBiometricEnabled()
        val nextGate = when {
            session == null -> AppGate.AUTH
            bioEnabled -> AppGate.BIOMETRIC_LOCK
            else -> AppGate.WORKSPACE
        }
        _uiState.update {
            it.copy(
                gate = nextGate,
                session = session,
                biometricEnabled = bioEnabled
            )
        }
        if (nextGate == AppGate.WORKSPACE) {
            refreshAll()
        }
    }

    fun onBiometricUnlocked() {
        _uiState.update { it.copy(gate = AppGate.WORKSPACE) }
        refreshAll()
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null) }
            val result = supabase.signIn(email, password)
            result.fold(
                onSuccess = { session ->
                    _uiState.update {
                        it.copy(
                            authLoading = false,
                            authError = null,
                            session = session,
                            gate = AppGate.WORKSPACE
                        )
                    }
                    refreshAll()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            authLoading = false,
                            authError = err.message ?: "Authentication failed"
                        )
                    }
                }
            )
        }
    }

    fun signOut() {
        sessionManager.clearSession()
        _uiState.update {
            it.copy(
                session = null,
                gate = AppGate.AUTH,
                authError = null,
                selectedThreadUserId = null,
                articles = emptyList(),
                voiceEntries = emptyList(),
                galleryItems = emptyList(),
                chatMessages = emptyList(),
                chatThreads = emptyList(),
                unreadChatCount = 0
            )
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        sessionManager.setBiometricEnabled(enabled)
        _uiState.update {
            it.copy(
                biometricEnabled = enabled,
                statusBanner = if (enabled) {
                    "Biometric App Lock enabled"
                } else {
                    "Biometric App Lock disabled"
                }
            )
        }
    }

    fun navigateTo(
        tab: StudioTab,
        mediaMode: MediaMode? = null,
        manageSection: ManageSection? = null,
        threadUserId: String? = null
    ) {
        _uiState.update { state ->
            state.copy(
                currentTab = tab,
                mediaMode = mediaMode ?: state.mediaMode,
                manageSection = manageSection ?: state.manageSection,
                selectedThreadUserId = threadUserId ?: if (tab != StudioTab.INBOX) state.selectedThreadUserId else state.selectedThreadUserId
            )
        }
    }

    fun openThread(userId: String?) {
        _uiState.update {
            it.copy(
                currentTab = StudioTab.INBOX,
                selectedThreadUserId = userId
            )
        }
    }

    fun clearBanners() {
        _uiState.update { it.copy(statusBanner = null, errorBanner = null) }
    }

    fun refreshAll(silent: Boolean = false) {
        if (sessionManager.getSession() == null) return
        viewModelScope.launch {
            if (!silent) {
                _uiState.update { it.copy(isRefreshing = true, errorBanner = null) }
            }
            try {
                coroutineScope {
                    val articlesDef = async { supabase.getArticles() }
                    val voiceDef = async { supabase.getVoiceEntries() }
                    val galleryDef = async { supabase.getGalleryItems() }
                    val chatsDef = async { supabase.getChatMessages() }

                    val articles = articlesDef.await()
                    val voice = voiceDef.await()
                    val gallery = galleryDef.await()
                    val chats = chatsDef.await()
                    val threads = buildChatThreads(chats)

                    _uiState.update {
                        it.copy(
                            isOnline = true,
                            isRefreshing = false,
                            articles = articles,
                            voiceEntries = voice,
                            galleryItems = gallery,
                            chatMessages = chats,
                            chatThreads = threads,
                            unreadChatCount = threads.count { t -> t.hasUnread }
                        )
                    }
                }
            } catch (e: AuthExpiredException) {
                handleAuthExpired(e)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isOnline = false,
                        isRefreshing = false,
                        errorBanner = if (silent) it.errorBanner else (e.message ?: "Sync failed")
                    )
                }
            }
        }
    }

    fun refreshChatsOnly(silent: Boolean = true) {
        if (sessionManager.getSession() == null) return
        viewModelScope.launch {
            try {
                val chats = supabase.getChatMessages()
                val threads = buildChatThreads(chats)
                _uiState.update {
                    it.copy(
                        isOnline = true,
                        chatMessages = chats,
                        chatThreads = threads,
                        unreadChatCount = threads.count { t -> t.hasUnread }
                    )
                }
            } catch (e: AuthExpiredException) {
                handleAuthExpired(e)
            } catch (e: Exception) {
                if (!silent) {
                    _uiState.update { it.copy(errorBanner = e.message ?: "Chat sync failed") }
                }
            }
        }
    }

    // --- Write Studio Actions ---

    fun updateDraft(transform: (LocalArticleDraft) -> LocalArticleDraft) {
        val updated = transform(_uiState.value.draft).copy(savedAtMillis = System.currentTimeMillis())
        sessionManager.saveDraft(updated)
        _uiState.update { it.copy(draft = updated, hasLocalDraft = true) }
    }

    fun startNewEssay() {
        sessionManager.clearDraft()
        _uiState.update {
            it.copy(
                currentTab = StudioTab.WRITE,
                draft = LocalArticleDraft(),
                hasLocalDraft = false
            )
        }
    }

    fun editEssay(article: ArchiveArticle) {
        val draft = LocalArticleDraft(
            editingId = article.id,
            title = article.title,
            category = article.category.ifBlank { StudioConfig.CATEGORIES.first() },
            status = article.status.ifBlank { StudioConfig.ARTICLE_STATUSES.first() },
            description = article.description,
            credit = article.credit,
            body = article.body,
            visibility = article.visibility.ifBlank { "public" },
            isUniversal = article.isUniversal,
            aiApproved = article.aiApproved,
            savedAtMillis = System.currentTimeMillis()
        )
        sessionManager.saveDraft(draft)
        _uiState.update {
            it.copy(
                currentTab = StudioTab.WRITE,
                draft = draft,
                hasLocalDraft = true
            )
        }
    }

    fun clearLocalDraft() {
        sessionManager.clearDraft()
        _uiState.update {
            it.copy(
                draft = LocalArticleDraft(),
                hasLocalDraft = false,
                statusBanner = "Local draft cleared"
            )
        }
    }

    fun publishOrUpdateArticle() {
        val d = _uiState.value.draft
        if (d.title.isBlank() || d.body.isBlank()) {
            _uiState.update { it.copy(errorBanner = "Title and essay body are required.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isPublishingArticle = true, errorBanner = null) }
            try {
                val payload = ArchiveArticlePayload(
                    title = d.title.trim(),
                    category = d.category,
                    status = d.status,
                    description = d.description.trim(),
                    credit = d.credit.trim(),
                    body = d.body.trim(),
                    visibility = d.visibility,
                    isUniversal = d.isUniversal,
                    aiApproved = d.aiApproved
                )
                val editingId = d.editingId
                if (editingId.isNullOrBlank()) {
                    supabase.createArticle(payload)
                } else {
                    supabase.updateArticle(editingId, payload)
                }
                sessionManager.clearDraft()
                val articles = supabase.getArticles()
                _uiState.update {
                    it.copy(
                        isPublishingArticle = false,
                        articles = articles,
                        draft = LocalArticleDraft(),
                        hasLocalDraft = false,
                        statusBanner = if (editingId.isNullOrBlank()) {
                            "Essay published to Archive!"
                        } else {
                            "Essay updated!"
                        }
                    )
                }
            } catch (e: AuthExpiredException) {
                _uiState.update { it.copy(isPublishingArticle = false) }
                handleAuthExpired(e)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isPublishingArticle = false,
                        errorBanner = e.message ?: "Failed to save essay"
                    )
                }
            }
        }
    }

    fun toggleArticleVisibility(article: ArchiveArticle) {
        val nextVisibility = if (article.visibility == "public") "draft" else "public"
        viewModelScope.launch {
            try {
                val updated = supabase.patchArticleVisibility(article.id, nextVisibility)
                _uiState.update { state ->
                    state.copy(
                        articles = state.articles.map { if (it.id == article.id) updated else it },
                        statusBanner = "\"${article.title}\" marked $nextVisibility"
                    )
                }
            } catch (e: AuthExpiredException) {
                handleAuthExpired(e)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorBanner = e.message ?: "Failed to update visibility") }
            }
        }
    }

    fun deleteArticle(article: ArchiveArticle) {
        viewModelScope.launch {
            try {
                supabase.deleteArticle(article.id)
                _uiState.update { state ->
                    state.copy(
                        articles = state.articles.filterNot { it.id == article.id },
                        statusBanner = "Essay deleted"
                    )
                }
            } catch (e: AuthExpiredException) {
                handleAuthExpired(e)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorBanner = e.message ?: "Failed to delete essay") }
            }
        }
    }

    // --- Media Studio Actions ---

    fun uploadVoiceFromFile(
        file: File,
        title: String,
        category: String,
        duration: String,
        mediaType: String,
        transcript: String,
        mimeType: String,
        onComplete: () -> Unit
    ) {
        if (title.isBlank()) {
            _uiState.update { it.copy(errorBanner = "Please enter an episode title.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingMedia = true, uploadProgress = 0f, errorBanner = null) }
            try {
                val ext = file.extension.ifBlank { "m4a" }
                val remoteName = "voice_${System.currentTimeMillis()}.$ext"
                val url = supabase.uploadToStorage(
                    folder = "voice",
                    filename = remoteName,
                    mimeType = mimeType,
                    contentLength = file.length(),
                    openStream = { file.inputStream() },
                    onProgress = { progress ->
                        _uiState.update { it.copy(uploadProgress = progress) }
                    }
                )
                supabase.createVoiceEntry(
                    VoiceEntryPayload(
                        title = title.trim(),
                        category = category,
                        duration = duration.ifBlank { "00:00" },
                        mediaUrl = url,
                        mediaType = mediaType,
                        transcript = transcript.trim()
                    )
                )
                val voiceEntries = supabase.getVoiceEntries()
                _uiState.update {
                    it.copy(
                        isUploadingMedia = false,
                        uploadProgress = 0f,
                        voiceEntries = voiceEntries,
                        statusBanner = "Voice episode published!"
                    )
                }
                onComplete()
            } catch (e: AuthExpiredException) {
                _uiState.update { it.copy(isUploadingMedia = false, uploadProgress = 0f) }
                handleAuthExpired(e)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isUploadingMedia = false,
                        uploadProgress = 0f,
                        errorBanner = e.message ?: "Voice upload failed"
                    )
                }
            }
        }
    }

    fun uploadVoiceFromUri(
        context: Context,
        uri: Uri,
        title: String,
        category: String,
        duration: String,
        mediaType: String,
        transcript: String,
        onComplete: () -> Unit
    ) {
        if (title.isBlank()) {
            _uiState.update { it.copy(errorBanner = "Please enter an episode title.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingMedia = true, uploadProgress = 0f, errorBanner = null) }
            try {
                val resolver = context.contentResolver
                val mimeType = resolver.getType(uri)
                    ?: if (mediaType == "video") "video/mp4" else "audio/mp4"
                val (displayName, size) = queryUriMeta(context, uri)
                val ext = displayName.substringAfterLast('.', if (mediaType == "video") "mp4" else "m4a")
                val remoteName = "voice_${System.currentTimeMillis()}.$ext"

                val url = supabase.uploadToStorage(
                    folder = "voice",
                    filename = remoteName,
                    mimeType = mimeType,
                    contentLength = size,
                    openStream = {
                        resolver.openInputStream(uri) ?: error("Unable to read selected media file")
                    },
                    onProgress = { progress ->
                        _uiState.update { it.copy(uploadProgress = progress) }
                    }
                )
                supabase.createVoiceEntry(
                    VoiceEntryPayload(
                        title = title.trim(),
                        category = category,
                        duration = duration.ifBlank { "00:00" },
                        mediaUrl = url,
                        mediaType = mediaType,
                        transcript = transcript.trim()
                    )
                )
                val voiceEntries = supabase.getVoiceEntries()
                _uiState.update {
                    it.copy(
                        isUploadingMedia = false,
                        uploadProgress = 0f,
                        voiceEntries = voiceEntries,
                        statusBanner = "Voice episode published!"
                    )
                }
                onComplete()
            } catch (e: AuthExpiredException) {
                _uiState.update { it.copy(isUploadingMedia = false, uploadProgress = 0f) }
                handleAuthExpired(e)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isUploadingMedia = false,
                        uploadProgress = 0f,
                        errorBanner = e.message ?: "Media upload failed"
                    )
                }
            }
        }
    }

    fun deleteVoiceEntry(entry: VoiceEntry) {
        viewModelScope.launch {
            try {
                supabase.deleteVoiceEntry(entry.id)
                _uiState.update { state ->
                    state.copy(
                        voiceEntries = state.voiceEntries.filterNot { it.id == entry.id },
                        statusBanner = "Voice entry deleted"
                    )
                }
            } catch (e: AuthExpiredException) {
                handleAuthExpired(e)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorBanner = e.message ?: "Failed to delete voice entry") }
            }
        }
    }

    fun uploadGalleryImage(
        context: Context,
        uri: Uri,
        title: String,
        category: String,
        caption: String,
        credit: String,
        onComplete: () -> Unit
    ) {
        if (title.isBlank()) {
            _uiState.update { it.copy(errorBanner = "Please enter an artifact title.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingMedia = true, uploadProgress = 0f, errorBanner = null) }
            try {
                val resolver = context.contentResolver
                val mimeType = resolver.getType(uri) ?: "image/jpeg"
                val (displayName, size) = queryUriMeta(context, uri)
                val ext = displayName.substringAfterLast('.', "jpg")
                val remoteName = "gallery_${System.currentTimeMillis()}.$ext"

                val url = supabase.uploadToStorage(
                    folder = "gallery",
                    filename = remoteName,
                    mimeType = mimeType,
                    contentLength = size,
                    openStream = {
                        resolver.openInputStream(uri) ?: error("Unable to open selected image")
                    },
                    onProgress = { progress ->
                        _uiState.update { it.copy(uploadProgress = progress) }
                    }
                )
                supabase.createGalleryItem(
                    GalleryItemPayload(
                        title = title.trim(),
                        category = category,
                        caption = caption.trim(),
                        credit = credit.trim(),
                        imageUrl = url
                    )
                )
                val galleryItems = supabase.getGalleryItems()
                _uiState.update {
                    it.copy(
                        isUploadingMedia = false,
                        uploadProgress = 0f,
                        galleryItems = galleryItems,
                        statusBanner = "Visual artifact published!"
                    )
                }
                onComplete()
            } catch (e: AuthExpiredException) {
                _uiState.update { it.copy(isUploadingMedia = false, uploadProgress = 0f) }
                handleAuthExpired(e)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isUploadingMedia = false,
                        uploadProgress = 0f,
                        errorBanner = e.message ?: "Image upload failed"
                    )
                }
            }
        }
    }

    fun deleteGalleryItem(item: GalleryItem) {
        viewModelScope.launch {
            try {
                supabase.deleteGalleryItem(item.id)
                _uiState.update { state ->
                    state.copy(
                        galleryItems = state.galleryItems.filterNot { it.id == item.id },
                        statusBanner = "Gallery artifact deleted"
                    )
                }
            } catch (e: AuthExpiredException) {
                handleAuthExpired(e)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorBanner = e.message ?: "Failed to delete artifact") }
            }
        }
    }

    // --- Live Inbox Actions ---

    fun sendReply(thread: ChatThread, message: String) {
        val text = message.trim()
        if (text.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingChat = true, errorBanner = null) }
            try {
                supabase.sendAdminReply(
                    userId = thread.userId,
                    visitorName = thread.visitorName,
                    visitorEmail = thread.visitorEmail,
                    message = text
                )
                val chats = supabase.getChatMessages()
                val threads = buildChatThreads(chats)
                _uiState.update {
                    it.copy(
                        isSendingChat = false,
                        chatMessages = chats,
                        chatThreads = threads,
                        unreadChatCount = threads.count { t -> t.hasUnread }
                    )
                }
            } catch (e: AuthExpiredException) {
                _uiState.update { it.copy(isSendingChat = false) }
                handleAuthExpired(e)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSendingChat = false,
                        errorBanner = e.message ?: "Failed to send reply"
                    )
                }
            }
        }
    }

    fun deleteThread(userId: String) {
        viewModelScope.launch {
            try {
                supabase.deleteChatThread(userId)
                val chats = supabase.getChatMessages()
                val threads = buildChatThreads(chats)
                _uiState.update { state ->
                    state.copy(
                        chatMessages = chats,
                        chatThreads = threads,
                        unreadChatCount = threads.count { t -> t.hasUnread },
                        selectedThreadUserId = if (state.selectedThreadUserId == userId) null else state.selectedThreadUserId,
                        statusBanner = "Conversation deleted"
                    )
                }
            } catch (e: AuthExpiredException) {
                handleAuthExpired(e)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorBanner = e.message ?: "Failed to delete conversation") }
            }
        }
    }

    // --- Backup Export ---

    fun exportAndShareBackup(context: Context, includePrivateAndChats: Boolean) {
        viewModelScope.launch {
            try {
                val state = _uiState.value
                val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val fileDateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
                val now = Date()

                val articlesToExport = if (includePrivateAndChats) {
                    state.articles
                } else {
                    state.articles.filter { it.visibility == "public" }
                }

                val bundle = StudioBackupBundle(
                    exportedAt = isoFormat.format(now),
                    backupType = if (includePrivateAndChats) "full_private_backup" else "public_archive",
                    archiveArticles = articlesToExport,
                    voiceEntries = state.voiceEntries,
                    galleryItems = state.galleryItems,
                    chatMessages = if (includePrivateAndChats) state.chatMessages else null
                )

                val jsonString = supabase.json.encodeToString(bundle)
                val prefix = if (includePrivateAndChats) "ak-studio-full-backup" else "ak-archive-public"
                val fileName = "${prefix}_${fileDateFormat.format(now)}.json"

                val uri = withContext(Dispatchers.IO) {
                    val backupDir = File(context.cacheDir, "backups").apply { mkdirs() }
                    val outFile = File(backupDir, fileName)
                    outFile.writeText(jsonString, Charsets.UTF_8)
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        outFile
                    )
                }

                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "AK Studio Backup ($fileName)")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(shareIntent, "Export AK Studio JSON Backup").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                _uiState.update { it.copy(statusBanner = "Backup prepared: $fileName") }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorBanner = e.message ?: "Backup export failed") }
            }
        }
    }

    private fun handleAuthExpired(e: AuthExpiredException) {
        sessionManager.clearSession()
        _uiState.update {
            it.copy(
                session = null,
                gate = AppGate.AUTH,
                authError = e.message ?: "Session expired. Please sign in again."
            )
        }
    }

    private fun buildChatThreads(messages: List<ChatMessage>): List<ChatThread> {
        return messages
            .filter { it.userId.isNotBlank() }
            .groupBy { it.userId }
            .mapNotNull { (userId, msgs) ->
                val sorted = msgs.sortedBy { it.createdAt }
                val last = sorted.lastOrNull() ?: return@mapNotNull null
                val name = sorted.firstOrNull { it.visitorName.isNotBlank() }?.visitorName
                    ?: "Archive Visitor"
                val email = sorted.firstOrNull { it.visitorEmail.isNotBlank() }?.visitorEmail
                    ?: ""
                ChatThread(
                    userId = userId,
                    visitorName = name,
                    visitorEmail = email,
                    messages = sorted,
                    lastMessage = last,
                    hasUnread = last.sender.equals("visitor", ignoreCase = true)
                )
            }
            .sortedByDescending { it.lastMessage.createdAt }
    }

    private fun queryUriMeta(context: Context, uri: Uri): Pair<String, Long> {
        var name = "media_${System.currentTimeMillis()}"
        var size = -1L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) {
                    name = cursor.getString(nameIdx) ?: name
                }
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                    size = cursor.getLong(sizeIdx)
                }
            }
        }
        return name to size
    }
}
