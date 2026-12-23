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
    modifier: Modifier = Modifier
) {
    var avatar by remember { mutableStateOf(AvatarData()) }
    var selectedTab by remember { mutableStateOf(0) }
    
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
        
        // Randomize Button
        Button(
            onClick = { avatar = AvatarData.random() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Randomize")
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
}

@Composable
fun FaceControls(avatar: AvatarData, onAvatarChange: (AvatarData) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Face Shape", style = MaterialTheme.typography.titleMedium)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(FaceShape.values.toList()) { shape ->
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
            items(HairStyle.values.toList()) { style ->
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
            items(EyeStyle.values.toList()) { style ->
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
            items(EyebrowStyle.values.toList()) { style ->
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
            items(MouthStyle.values.toList()) { style ->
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
            items(GlassesStyle.values.toList()) { style ->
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
            items(FacialHairStyle.values.toList()) { style ->
                FilterChip(
                    selected = avatar.facialHairStyle == style,
                    onClick = { onAvatarChange(avatar.copy(facialHairStyle = style)) },
                    label = { Text(style.displayName) }
                )
            }
        }
    }
}
