package io.github.louis141414.wiiwicket.avatar

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList

/**
 * In-memory repository for saved avatars.
 * TODO: Replace with persistent storage (SQLDelight, DataStore, or file-based)
 */
class AvatarRepository {
    private val _savedAvatars = mutableStateListOf<SavedAvatar>()
    val savedAvatars: SnapshotStateList<SavedAvatar> = _savedAvatars
    
    private var nextId = 1
    
    fun saveAvatar(avatar: AvatarData, name: String): SavedAvatar {
        val savedAvatar = SavedAvatar(
            id = "avatar_${nextId++}",
            name = name,
            avatarData = avatar
        )
        _savedAvatars.add(savedAvatar)
        return savedAvatar
    }
    
    fun deleteAvatar(id: String) {
        _savedAvatars.removeAll { it.id == id }
    }
    
    fun getAvatar(id: String): SavedAvatar? {
        return _savedAvatars.find { it.id == id }
    }
    
    fun updateAvatar(savedAvatar: SavedAvatar) {
        val index = _savedAvatars.indexOfFirst { it.id == savedAvatar.id }
        if (index >= 0) {
            _savedAvatars[index] = savedAvatar
        }
    }
}
