package com.aftab.studio.data.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.jsonPrimitive

/**
 * Handles Supabase primary keys seamlessly whether the column is UUID (String) or bigint/serial (Number).
 */
object FlexibleIdSerializer : KSerializer<String> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleId", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): String {
        return if (decoder is JsonDecoder) {
            val element = decoder.decodeJsonElement()
            element.jsonPrimitive.content
        } else {
            decoder.decodeString()
        }
    }

    override fun serialize(encoder: Encoder, value: String) {
        encoder.encodeString(value)
    }
}

@Serializable
data class ArchiveArticle(
    @Serializable(with = FlexibleIdSerializer::class)
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val status: String = "Research-backed",
    val description: String = "",
    val credit: String = "",
    val body: String = "",
    val visibility: String = "draft",
    @SerialName("is_universal")
    val isUniversal: Boolean = false,
    @SerialName("ai_approved")
    val aiApproved: Boolean = false,
    @SerialName("created_at")
    val createdAt: String = ""
)

@Serializable
data class ArchiveArticlePayload(
    val title: String,
    val category: String,
    val status: String,
    val description: String,
    val credit: String,
    val body: String,
    val visibility: String,
    @SerialName("is_universal")
    val isUniversal: Boolean,
    @SerialName("ai_approved")
    val aiApproved: Boolean
)

@Serializable
data class VoiceEntry(
    @Serializable(with = FlexibleIdSerializer::class)
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val duration: String = "",
    @SerialName("media_url")
    val mediaUrl: String = "",
    @SerialName("media_type")
    val mediaType: String = "audio",
    val transcript: String = "",
    @SerialName("created_at")
    val createdAt: String = ""
)

@Serializable
data class VoiceEntryPayload(
    val title: String,
    val category: String,
    val duration: String,
    @SerialName("media_url")
    val mediaUrl: String,
    @SerialName("media_type")
    val mediaType: String,
    val transcript: String
)

@Serializable
data class GalleryItem(
    @Serializable(with = FlexibleIdSerializer::class)
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val caption: String = "",
    val credit: String = "",
    @SerialName("image_url")
    val imageUrl: String = "",
    @SerialName("created_at")
    val createdAt: String = ""
)

@Serializable
data class GalleryItemPayload(
    val title: String,
    val category: String,
    val caption: String,
    val credit: String,
    @SerialName("image_url")
    val imageUrl: String
)

@Serializable
data class ChatMessage(
    @Serializable(with = FlexibleIdSerializer::class)
    val id: String = "",
    @SerialName("user_id")
    val userId: String = "",
    @SerialName("visitor_name")
    val visitorName: String = "",
    @SerialName("visitor_email")
    val visitorEmail: String = "",
    val message: String = "",
    val sender: String = "visitor",
    @SerialName("created_at")
    val createdAt: String = ""
)

@Serializable
data class ChatMessagePayload(
    @SerialName("user_id")
    val userId: String,
    @SerialName("visitor_name")
    val visitorName: String,
    @SerialName("visitor_email")
    val visitorEmail: String,
    val message: String,
    val sender: String = "admin"
)

data class ChatThread(
    val userId: String,
    val visitorName: String,
    val visitorEmail: String,
    val messages: List<ChatMessage>,
    val lastMessage: ChatMessage,
    val hasUnread: Boolean
)

data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val email: String
)

data class LocalArticleDraft(
    val editingId: String? = null,
    val title: String = "",
    val category: String = "Quantum Physics",
    val status: String = "Research-backed",
    val description: String = "",
    val credit: String = "",
    val body: String = "",
    val visibility: String = "public",
    val isUniversal: Boolean = false,
    val aiApproved: Boolean = false,
    val savedAtMillis: Long = 0L
)

@Serializable
data class StudioBackupBundle(
    @SerialName("exported_at")
    val exportedAt: String,
    @SerialName("backup_type")
    val backupType: String,
    @SerialName("archive_articles")
    val archiveArticles: List<ArchiveArticle>,
    @SerialName("voice_entries")
    val voiceEntries: List<VoiceEntry>,
    @SerialName("gallery_items")
    val galleryItems: List<GalleryItem>,
    @SerialName("chat_messages")
    val chatMessages: List<ChatMessage>? = null
)
