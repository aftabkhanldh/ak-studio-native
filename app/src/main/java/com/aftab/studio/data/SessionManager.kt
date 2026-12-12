package com.aftab.studio.data

import android.content.Context
import android.content.SharedPreferences
import com.aftab.studio.data.model.AuthSession
import com.aftab.studio.data.model.LocalArticleDraft

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(session: AuthSession) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, session.accessToken)
            .putString(KEY_REFRESH_TOKEN, session.refreshToken)
            .putString(KEY_EMAIL, session.email)
            .apply()
    }

    fun getSession(): AuthSession? {
        val access = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
        val refresh = prefs.getString(KEY_REFRESH_TOKEN, "") ?: ""
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        if (access.isBlank() || !email.equals(StudioConfig.OWNER_EMAIL, ignoreCase = true)) {
            return null
        }
        return AuthSession(accessToken = access, refreshToken = refresh, email = email)
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_EMAIL)
            .apply()
    }

    fun isBiometricEnabled(): Boolean = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false)

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    fun saveDraft(draft: LocalArticleDraft) {
        prefs.edit()
            .putString(KEY_DRAFT_EDITING_ID, draft.editingId)
            .putString(KEY_DRAFT_TITLE, draft.title)
            .putString(KEY_DRAFT_CATEGORY, draft.category)
            .putString(KEY_DRAFT_STATUS, draft.status)
            .putString(KEY_DRAFT_DESCRIPTION, draft.description)
            .putString(KEY_DRAFT_CREDIT, draft.credit)
            .putString(KEY_DRAFT_BODY, draft.body)
            .putString(KEY_DRAFT_VISIBILITY, draft.visibility)
            .putBoolean(KEY_DRAFT_UNIVERSAL, draft.isUniversal)
            .putBoolean(KEY_DRAFT_AI_APPROVED, draft.aiApproved)
            .putLong(KEY_DRAFT_SAVED_AT, draft.savedAtMillis)
            .apply()
    }

    fun loadDraft(): LocalArticleDraft? {
        val savedAt = prefs.getLong(KEY_DRAFT_SAVED_AT, 0L)
        if (savedAt == 0L) return null
        val title = prefs.getString(KEY_DRAFT_TITLE, "") ?: ""
        val body = prefs.getString(KEY_DRAFT_BODY, "") ?: ""
        val description = prefs.getString(KEY_DRAFT_DESCRIPTION, "") ?: ""
        if (title.isBlank() && body.isBlank() && description.isBlank()) return null

        return LocalArticleDraft(
            editingId = prefs.getString(KEY_DRAFT_EDITING_ID, null),
            title = title,
            category = prefs.getString(KEY_DRAFT_CATEGORY, StudioConfig.CATEGORIES.first())
                ?: StudioConfig.CATEGORIES.first(),
            status = prefs.getString(KEY_DRAFT_STATUS, StudioConfig.ARTICLE_STATUSES.first())
                ?: StudioConfig.ARTICLE_STATUSES.first(),
            description = description,
            credit = prefs.getString(KEY_DRAFT_CREDIT, "") ?: "",
            body = body,
            visibility = prefs.getString(KEY_DRAFT_VISIBILITY, "public") ?: "public",
            isUniversal = prefs.getBoolean(KEY_DRAFT_UNIVERSAL, false),
            aiApproved = prefs.getBoolean(KEY_DRAFT_AI_APPROVED, false),
            savedAtMillis = savedAt
        )
    }

    fun clearDraft() {
        prefs.edit()
            .remove(KEY_DRAFT_EDITING_ID)
            .remove(KEY_DRAFT_TITLE)
            .remove(KEY_DRAFT_CATEGORY)
            .remove(KEY_DRAFT_STATUS)
            .remove(KEY_DRAFT_DESCRIPTION)
            .remove(KEY_DRAFT_CREDIT)
            .remove(KEY_DRAFT_BODY)
            .remove(KEY_DRAFT_VISIBILITY)
            .remove(KEY_DRAFT_UNIVERSAL)
            .remove(KEY_DRAFT_AI_APPROVED)
            .remove(KEY_DRAFT_SAVED_AT)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "ak_studio_prefs"
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_EMAIL = "owner_email"
        const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"

        const val KEY_DRAFT_EDITING_ID = "draft_editing_id"
        const val KEY_DRAFT_TITLE = "draft_title"
        const val KEY_DRAFT_CATEGORY = "draft_category"
        const val KEY_DRAFT_STATUS = "draft_status"
        const val KEY_DRAFT_DESCRIPTION = "draft_description"
        const val KEY_DRAFT_CREDIT = "draft_credit"
        const val KEY_DRAFT_BODY = "draft_body"
        const val KEY_DRAFT_VISIBILITY = "draft_visibility"
        const val KEY_DRAFT_UNIVERSAL = "draft_universal"
        const val KEY_DRAFT_AI_APPROVED = "draft_ai_approved"
        const val KEY_DRAFT_SAVED_AT = "draft_saved_at"
    }
}
