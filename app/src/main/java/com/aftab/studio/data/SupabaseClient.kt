package com.aftab.studio.data

import com.aftab.studio.data.model.ArchiveArticle
import com.aftab.studio.data.model.ArchiveArticlePayload
import com.aftab.studio.data.model.AuthSession
import com.aftab.studio.data.model.ChatMessage
import com.aftab.studio.data.model.ChatMessagePayload
import com.aftab.studio.data.model.GalleryItem
import com.aftab.studio.data.model.GalleryItemPayload
import com.aftab.studio.data.model.VoiceEntry
import com.aftab.studio.data.model.VoiceEntryPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.BufferedSink
import org.json.JSONObject
import java.io.InputStream
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

class AuthExpiredException(message: String) : Exception(message)

class SupabaseClient(private val sessionManager: SessionManager) {

    val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun signIn(email: String, password: String): Result<AuthSession> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmedEmail = email.trim()
            if (!trimmedEmail.equals(StudioConfig.OWNER_EMAIL, ignoreCase = true)) {
                error("Access Denied: Only ${StudioConfig.OWNER_EMAIL} is authorized to enter AK Studio.")
            }

            val payload = JSONObject().apply {
                put("email", trimmedEmail)
                put("password", password)
            }.toString()

            val request = Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/auth/v1/token?grant_type=password")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Content-Type", "application/json")
                .post(payload.toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val message = parseSupabaseError(rawBody, "Sign in failed (${response.code})")
                    error(message)
                }

                val root = json.parseToJsonElement(rawBody).jsonObject
                val accessToken = root["access_token"]?.jsonPrimitive?.content
                    ?: error("Missing access token in auth response")
                val refreshToken = root["refresh_token"]?.jsonPrimitive?.content.orEmpty()
                val userEmail = root["user"]?.jsonObject?.get("email")?.jsonPrimitive?.content
                    ?: trimmedEmail

                if (!userEmail.equals(StudioConfig.OWNER_EMAIL, ignoreCase = true)) {
                    error("Access Denied: Account $userEmail is not the Studio Owner.")
                }

                val session = AuthSession(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    email = userEmail
                )
                sessionManager.saveSession(session)
                session
            }
        }
    }

    suspend fun refreshSession(): Result<AuthSession> = withContext(Dispatchers.IO) {
        runCatching {
            val current = sessionManager.getSession()
                ?: throw AuthExpiredException("No active session found")
            if (current.refreshToken.isBlank()) {
                throw AuthExpiredException("Session expired. Please sign in again.")
            }

            val payload = JSONObject().apply {
                put("refresh_token", current.refreshToken)
            }.toString()

            val request = Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/auth/v1/token?grant_type=refresh_token")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Content-Type", "application/json")
                .post(payload.toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    sessionManager.clearSession()
                    throw AuthExpiredException(parseSupabaseError(rawBody, "Session expired"))
                }

                val root = json.parseToJsonElement(rawBody).jsonObject
                val accessToken = root["access_token"]?.jsonPrimitive?.content
                    ?: throw AuthExpiredException("Invalid refresh response")
                val refreshToken = root["refresh_token"]?.jsonPrimitive?.content ?: current.refreshToken
                val userEmail = root["user"]?.jsonObject?.get("email")?.jsonPrimitive?.content
                    ?: current.email

                if (!userEmail.equals(StudioConfig.OWNER_EMAIL, ignoreCase = true)) {
                    sessionManager.clearSession()
                    throw AuthExpiredException("Unauthorized email")
                }

                val refreshed = AuthSession(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                    email = userEmail
                )
                sessionManager.saveSession(refreshed)
                refreshed
            }
        }
    }

    suspend fun checkConnection(): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            executeAuthed { token ->
                Request.Builder()
                    .url("${StudioConfig.SUPABASE_URL}/rest/v1/archive_articles?select=id&limit=1")
                    .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                    .addHeader("Authorization", "Bearer $token")
                    .get()
                    .build()
            }
            true
        }.getOrDefault(false)
    }

    // --- Archive Articles ---

    suspend fun getArticles(): List<ArchiveArticle> = withContext(Dispatchers.IO) {
        val raw = executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/archive_articles?select=*&order=created_at.desc")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Prefer", "return=representation")
                .get()
                .build()
        }
        json.decodeFromString(raw)
    }

    suspend fun createArticle(payload: ArchiveArticlePayload): ArchiveArticle = withContext(Dispatchers.IO) {
        val bodyStr = json.encodeToString(payload)
        val raw = executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/archive_articles")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .post(bodyStr.toRequestBody(jsonMediaType))
                .build()
        }
        json.decodeFromString<List<ArchiveArticle>>(raw).first()
    }

    suspend fun updateArticle(id: String, payload: ArchiveArticlePayload): ArchiveArticle = withContext(Dispatchers.IO) {
        val bodyStr = json.encodeToString(payload)
        val encodedId = encodeFilterValue(id)
        val raw = executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/archive_articles?id=eq.$encodedId")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .patch(bodyStr.toRequestBody(jsonMediaType))
                .build()
        }
        json.decodeFromString<List<ArchiveArticle>>(raw).first()
    }

    suspend fun patchArticleVisibility(id: String, visibility: String): ArchiveArticle = withContext(Dispatchers.IO) {
        val bodyStr = JSONObject().apply { put("visibility", visibility) }.toString()
        val encodedId = encodeFilterValue(id)
        val raw = executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/archive_articles?id=eq.$encodedId")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .patch(bodyStr.toRequestBody(jsonMediaType))
                .build()
        }
        json.decodeFromString<List<ArchiveArticle>>(raw).first()
    }

    suspend fun deleteArticle(id: String) = withContext(Dispatchers.IO) {
        val encodedId = encodeFilterValue(id)
        executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/archive_articles?id=eq.$encodedId")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Prefer", "return=representation")
                .delete()
                .build()
        }
        Unit
    }

    // --- Voice Entries ---

    suspend fun getVoiceEntries(): List<VoiceEntry> = withContext(Dispatchers.IO) {
        val raw = executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/voice_entries?select=*&order=created_at.desc")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Prefer", "return=representation")
                .get()
                .build()
        }
        json.decodeFromString(raw)
    }

    suspend fun createVoiceEntry(payload: VoiceEntryPayload): VoiceEntry = withContext(Dispatchers.IO) {
        val bodyStr = json.encodeToString(payload)
        val raw = executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/voice_entries")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .post(bodyStr.toRequestBody(jsonMediaType))
                .build()
        }
        json.decodeFromString<List<VoiceEntry>>(raw).first()
    }

    suspend fun deleteVoiceEntry(id: String) = withContext(Dispatchers.IO) {
        val encodedId = encodeFilterValue(id)
        executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/voice_entries?id=eq.$encodedId")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Prefer", "return=representation")
                .delete()
                .build()
        }
        Unit
    }

    // --- Gallery Items ---

    suspend fun getGalleryItems(): List<GalleryItem> = withContext(Dispatchers.IO) {
        val raw = executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/gallery_items?select=*&order=created_at.desc")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Prefer", "return=representation")
                .get()
                .build()
        }
        json.decodeFromString(raw)
    }

    suspend fun createGalleryItem(payload: GalleryItemPayload): GalleryItem = withContext(Dispatchers.IO) {
        val bodyStr = json.encodeToString(payload)
        val raw = executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/gallery_items")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .post(bodyStr.toRequestBody(jsonMediaType))
                .build()
        }
        json.decodeFromString<List<GalleryItem>>(raw).first()
    }

    suspend fun deleteGalleryItem(id: String) = withContext(Dispatchers.IO) {
        val encodedId = encodeFilterValue(id)
        executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/gallery_items?id=eq.$encodedId")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Prefer", "return=representation")
                .delete()
                .build()
        }
        Unit
    }

    // --- Chat Messages ---

    suspend fun getChatMessages(): List<ChatMessage> = withContext(Dispatchers.IO) {
        val raw = executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/chat_messages?select=*&order=created_at.asc")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Prefer", "return=representation")
                .get()
                .build()
        }
        json.decodeFromString(raw)
    }

    suspend fun sendAdminReply(
        userId: String,
        visitorName: String,
        visitorEmail: String,
        message: String
    ): ChatMessage = withContext(Dispatchers.IO) {
        val payload = ChatMessagePayload(
            userId = userId,
            visitorName = visitorName,
            visitorEmail = visitorEmail,
            message = message,
            sender = "admin"
        )
        val bodyStr = json.encodeToString(payload)
        val raw = executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/chat_messages")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .post(bodyStr.toRequestBody(jsonMediaType))
                .build()
        }
        json.decodeFromString<List<ChatMessage>>(raw).first()
    }

    suspend fun deleteChatThread(userId: String) = withContext(Dispatchers.IO) {
        val encodedUserId = encodeFilterValue(userId)
        executeAuthed { token ->
            Request.Builder()
                .url("${StudioConfig.SUPABASE_URL}/rest/v1/chat_messages?user_id=eq.$encodedUserId")
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Prefer", "return=representation")
                .delete()
                .build()
        }
        Unit
    }

    // --- Storage Upload ---

    suspend fun uploadToStorage(
        folder: String,
        filename: String,
        mimeType: String,
        contentLength: Long,
        openStream: () -> InputStream,
        onProgress: (Float) -> Unit
    ): String = withContext(Dispatchers.IO) {
        val cleanFolder = folder.trim('/')
        val cleanName = filename.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val uploadUrl =
            "${StudioConfig.SUPABASE_URL}/storage/v1/object/${StudioConfig.STORAGE_BUCKET}/$cleanFolder/$cleanName"
        val publicUrl =
            "${StudioConfig.SUPABASE_URL}/storage/v1/object/public/${StudioConfig.STORAGE_BUCKET}/$cleanFolder/$cleanName"

        val mediaType = mimeType.toMediaType()

        executeAuthed { token ->
            val requestBody = object : RequestBody() {
                override fun contentType() = mediaType
                override fun contentLength(): Long = contentLength
                override fun writeTo(sink: BufferedSink) {
                    openStream().use { input ->
                        val buffer = ByteArray(8192)
                        var uploaded = 0L
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            sink.write(buffer, 0, read)
                            uploaded += read
                            if (contentLength > 0) {
                                onProgress((uploaded.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                        onProgress(1f)
                    }
                }
            }

            Request.Builder()
                .url(uploadUrl)
                .addHeader("apikey", StudioConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Content-Type", mimeType)
                .addHeader("x-upsert", "false")
                .post(requestBody)
                .build()
        }

        publicUrl
    }

    private suspend fun executeAuthed(buildRequest: (accessToken: String) -> Request): String {
        val session = sessionManager.getSession()
            ?: throw AuthExpiredException("Not signed in")

        val initialRequest = buildRequest(session.accessToken)
        client.newCall(initialRequest).execute().use { response ->
            val bodyStr = response.body?.string().orEmpty()
            if (response.isSuccessful) {
                return bodyStr
            }

            if (response.code == 401 && session.refreshToken.isNotBlank()) {
                val refreshed = refreshSession().getOrElse { throw it }
                val retryRequest = buildRequest(refreshed.accessToken)
                client.newCall(retryRequest).execute().use { retryResp ->
                    val retryBody = retryResp.body?.string().orEmpty()
                    if (retryResp.isSuccessful) {
                        return retryBody
                    }
                    if (retryResp.code == 401) {
                        sessionManager.clearSession()
                        throw AuthExpiredException("Session expired. Please sign in again.")
                    }
                    error(parseSupabaseError(retryBody, "Request failed (${retryResp.code})"))
                }
            }

            if (response.code == 401) {
                sessionManager.clearSession()
                throw AuthExpiredException("Session expired. Please sign in again.")
            }

            error(parseSupabaseError(bodyStr, "Request failed (${response.code})"))
        }
    }

    private fun parseSupabaseError(rawBody: String, fallback: String): String {
        if (rawBody.isBlank()) return fallback
        return runCatching {
            val element = json.parseToJsonElement(rawBody)
            if (element is JsonObject) {
                element["error_description"]?.jsonPrimitive?.content
                    ?: element["message"]?.jsonPrimitive?.content
                    ?: element["msg"]?.jsonPrimitive?.content
                    ?: element["error"]?.jsonPrimitive?.content
                    ?: fallback
            } else {
                fallback
            }
        }.getOrDefault(fallback)
    }

    private fun encodeFilterValue(value: String): String {
        return URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20")
    }
}
