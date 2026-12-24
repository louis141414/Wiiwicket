package io.github.louis141414.wiiwicket

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.louis141414.wiiwicket.avatar.AvatarData
import io.github.louis141414.wiiwicket.avatar.AvatarEditorScreen
import io.github.louis141414.wiiwicket.avatar.AvatarRepository
import io.github.louis141414.wiiwicket.avatar.GalleryScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App() {
    MaterialTheme {
        var selectedScreen by remember { mutableStateOf(0) }
        val repository = remember { AvatarRepository() }
        var editingAvatar by remember { mutableStateOf<AvatarData?>(null) }
        
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Text("✏️") },
                        label = { Text("Editor") },
                        selected = selectedScreen == 0,
                        onClick = {
                            selectedScreen = 0
                            editingAvatar = null
                        }
                    )
                    NavigationBarItem(
                        icon = { Text("🖼") },
                        label = { Text("Gallery") },
                        selected = selectedScreen == 1,
                        onClick = { selectedScreen = 1 }
                    )
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                when (selectedScreen) {
                    0 -> AvatarEditorScreen(
                        repository = repository,
                        initialAvatar = editingAvatar,
                        onAvatarSaved = { selectedScreen = 1 }
                    )
                    1 -> GalleryScreen(
                        repository = repository,
                        onEditAvatar = { avatar ->
                            editingAvatar = avatar
                            selectedScreen = 0
                        }
                    )
                }
            }
        }
    }
}
