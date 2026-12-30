package io.github.space4414.tsuki.scrobbling.common.domain.model

data class ScrobblerUser(
        val id: Long,
        val nickname: String,
        val avatar: String?,
        val coverImage: String?,
        val service: ScrobblerService,
)
