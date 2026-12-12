package com.aftab.studio.data

object StudioConfig {
    const val SUPABASE_URL = "https://kwzooyccektnjoboiifw.supabase.co"
    const val SUPABASE_ANON_KEY = "sb_publishable_S1LcoJqTZIXcD0HXJtMd9A_qnSlHo-I"
    const val OWNER_EMAIL = "help.24x7.ak@gmail.com"
    const val PUBLIC_SITE_URL = "https://the-aftab-archive.vercel.app"
    const val STORAGE_BUCKET = "archive-media"

    val CATEGORIES = listOf(
        "Quantum Physics",
        "Cosmology & Singularity",
        "Philosophy & Existence",
        "Neuroscience & Consciousness",
        "Human Psychology",
        "Artificial Intelligence",
        "Religion, Belief & Reality",
        "My Own Theories & Thoughts"
    )

    val ARTICLE_STATUSES = listOf(
        "Research-backed",
        "Personal perspective",
        "Hypothesis",
        "Open question",
        "Speculation"
    )

    val VISIBILITY_OPTIONS = listOf("public", "draft", "private")

    val QUICK_REPLY_CHIPS = listOf(
        "Shukriya message karne ke liye!",
        "Bahut gehra sawaal hai — jald detail mein jawab dunga.",
        "Is par maine Library mein ek essay likha hai, zaroor padhna.",
        "Aapka nazariya kaafi dilchasp hai!"
    )
}
