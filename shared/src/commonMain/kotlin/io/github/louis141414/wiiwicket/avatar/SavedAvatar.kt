package io.github.louis141414.wiiwicket.avatar

import androidx.compose.runtime.Immutable

@Immutable
data class SavedAvatar(
    val id: String,
    val name: String,
    val avatarData: AvatarData,
    val createdAt: Long = 0L
)
