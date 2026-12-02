package com.example.localization

enum class AppLanguage(val code: String, val nativeLabel: String) {
    EN("en", "English"),
    SI("si", "සිංහල");

    fun toggled(): AppLanguage = if (this == EN) SI else EN

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

data class BilingualText(
    val en: String,
    val si: String
) {
    fun get(language: AppLanguage): String = if (language == AppLanguage.SI) si else en
}
