package io.github.louis141414.wiiwicket.avatar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AvatarEditorScreen(
    repository: AvatarRepository? = null,
    initialAvatar: AvatarData? = null,
    onAvatarSaved: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var avatar by remember {
        mutableStateOf(initialAvatar ?: AvatarData())
    }
    var selectedTab by remember { mutableStateOf(0) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var avatarName by remember { mutableStateOf("") }
    var importCode by remember { mutableStateOf("") }
    
    val tabs = listOf("Face", "Hair", "Eyes", "Mouth", "Extras")
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar Preview
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                AvatarCanvas(
                    avatar = avatar,
                    size = 250.dp
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Action Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { avatar = AvatarData.random() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Random")
            }
            
            Button(
                onClick = { showExportDialog = true },
                modifier = Modifier.weight(1f)
            ) {
                Text("Export")
            }
            
            Button(
                onClick = { showImportDialog = true },
                modifier = Modifier.weight(1f)
            ) {
                Text("Import")
            }
            
            if (repository != null) {
                Button(
                    onClick = { showSaveDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Tab Row
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier.fillMaxWidth()
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    text = { Text(title) },
                    selected = selectedTab == index,
                    onClick = { selectedTab = index }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Tab Content
        when (selectedTab) {
            0 -> FaceControls(avatar, { avatar = it })
            1 -> HairControls(avatar, { avatar = it })
            2 -> EyesControls(avatar, { avatar = it })
            3 -> MouthControls(avatar, { avatar = it })
            4 -> ExtrasControls(avatar, { avatar = it })
        }
    }
    
    // Save Dialog
    if (showSaveDialog && repository != null) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Avatar") },
            text = {
                OutlinedTextField(
                    value = avatarName,
                    onValueChange = { avatarName = it },
                    label = { Text("Avatar Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (avatarName.isNotBlank()) {
                            repository.saveAvatar(avatar, avatarName)
                            avatarName = ""
                            showSaveDialog = false
                            onAvatarSaved?.invoke()
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    // Export Dialog
    if (showExportDialog) {
        val encoded = AvatarEncoder.encode(avatar)
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Export Avatar") },
            text = {
                Column {
                    Text("Scan this code or share the text:")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        encoded,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("QR Code: [To be implemented]")
                }
            },
            confirmButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
    
    // Import Dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import Avatar") },
            text = {
                OutlinedTextField(
                    value = importCode,
                    onValueChange = { importCode = it },
                    label = { Text("Paste avatar code") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val decoded = AvatarEncoder.decode(importCode)
                        if (decoded != null) {
                            avatar = decoded
                            importCode = ""
                            showImportDialog = false
                        }
                    }
                ) {
                    Text("Import")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    importCode = ""
                    showImportDialog = false
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun FaceControls(avatar: AvatarData, onAvatarChange: (AvatarData) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Face Shape", style = MaterialTheme.typography.titleMedium)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(FaceShape.values()) { shape ->
                FilterChip(
                    selected = avatar.faceShape == shape,
                    onClick = { onAvatarChange(avatar.copy(faceShape = shape)) },
                    label = { Text(shape.displayName) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Skin Tone", style = MaterialTheme.typography.titleMedium)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SkinTones.values) { color ->
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = MaterialTheme.shapes.small,
                    color = color,
                    border = if (avatar.skinColor == color) {
                        androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    } else null,
                    onClick = { onAvatarChange(avatar.copy(skinColor = color)) }
                ) {}
            }
        }
    }
}

@Composable
fun HairControls(avatar: AvatarData, onAvatarChange: (AvatarData) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Hair Style", style = MaterialTheme.typography.titleMedium)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(HairStyle.values()) { style ->
                FilterChip(
                    selected = avatar.hairStyle == style,
                    onClick = { onAvatarChange(avatar.copy(hairStyle = style)) },
                    label = { Text(style.displayName) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Hair Color", style = MaterialTheme.typography.titleMedium)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(HairColors.values) { color ->
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = MaterialTheme.shapes.small,
                    color = color,
                    border = if (avatar.hairColor == color) {
                        androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    } else null,
                    onClick = { onAvatarChange(avatar.copy(hairColor = color)) }
                ) {}
            }
        }
    }
}

@Composable
fun EyesControls(avatar: AvatarData, onAvatarChange: (AvatarData) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Eye Style", style = MaterialTheme.typography.titleMedium)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(EyeStyle.values()) { style ->
                FilterChip(
                    selected = avatar.eyeStyle == style,
                    onClick = { onAvatarChange(avatar.copy(eyeStyle = style)) },
                    label = { Text(style.displayName) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Eye Color", style = MaterialTheme.typography.titleMedium)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(EyeColors.values) { color ->
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = MaterialTheme.shapes.small,
                    color = color,
                    border = if (avatar.eyeColor == color) {
                        androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    } else null,
                    onClick = { onAvatarChange(avatar.copy(eyeColor = color)) }
                ) {}
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Eyebrows", style = MaterialTheme.typography.titleMedium)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(EyebrowStyle.values()) { style ->
                FilterChip(
                    selected = avatar.eyebrowStyle == style,
                    onClick = { onAvatarChange(avatar.copy(eyebrowStyle = style)) },
                    label = { Text(style.displayName) }
                )
            }
        }
    }
}

@Composable
fun MouthControls(avatar: AvatarData, onAvatarChange: (AvatarData) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Mouth Style", style = MaterialTheme.typography.titleMedium)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MouthStyle.values()) { style ->
                FilterChip(
                    selected = avatar.mouthStyle == style,
                    onClick = { onAvatarChange(avatar.copy(mouthStyle = style)) },
                    label = { Text(style.displayName) }
                )
            }
        }
    }
}

@Composable
fun ExtrasControls(avatar: AvatarData, onAvatarChange: (AvatarData) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Glasses", style = MaterialTheme.typography.titleMedium)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(GlassesStyle.values()) { style ->
                FilterChip(
                    selected = avatar.glassesStyle == style,
                    onClick = { onAvatarChange(avatar.copy(glassesStyle = style)) },
                    label = { Text(style.displayName) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Facial Hair", style = MaterialTheme.typography.titleMedium)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(FacialHairStyle.values()) { style ->
                FilterChip(
                    selected = avatar.facialHairStyle == style,
                    onClick = { onAvatarChange(avatar.copy(facialHairStyle = style)) },
                    label = { Text(style.displayName) }
                )
            }
        }
    }
}
