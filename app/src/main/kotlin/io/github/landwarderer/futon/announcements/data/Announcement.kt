package io.github.landwarderer.futon.announcements.data

import org.json.JSONObject

data class Announcement(
    val id: String,
    val title: String,
    val body: String,
    val category: String,
    val publishedAt: String,
    val expiresAt: String?,
    val url: String?,
    val audience: String,
) {
    companion object {
        fun fromJson(json: JSONObject) = Announcement(
            id = json.getString("id"),
            title = json.getString("title"),
            body = json.getString("body"),
            category = json.optString("category", "general").lowercase(),
            publishedAt = json.optString("published_at"),
            expiresAt = json.optString("expires_at").takeIf { it.isNotBlank() },
            url = json.optString("url").takeIf { it.isNotBlank() },
            audience = json.optString("audience", "all").lowercase().takeIf { it in setOf("all", "stable", "beta", "alpha") } ?: "all",
        )
    }
}
