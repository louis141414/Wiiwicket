package io.github.louis141414.wiiwicket.avatar

import androidx.compose.ui.graphics.Color

// Face shapes enum
enum class FaceShape(val displayName: String) {
    ROUND("Round"),
    OVAL("Oval"),
    SQUARE("Square"),
    HEART("Heart"),
    DIAMOND("Diamond")
}

// Hair styles enum
enum class HairStyle(val displayName: String) {
    NONE("None"),
    SHORT("Short"),
    MEDIUM("Medium"),
    LONG("Long"),
    CURLY("Curly"),
    SPIKY("Spiky"),
    PONYTAIL("Ponytail"),
    BALD("Bald")
}

// Eye styles enum
enum class EyeStyle(val displayName: String) {
    ROUND("Round"),
    OVAL("Oval"),
    HAPPY("Happy"),
    ANGRY("Angry"),
    SAD("Sad"),
    SURPRISED("Surprised")
}

// Eyebrow styles enum
enum class EyebrowStyle(val displayName: String) {
    NONE("None"),
    THIN("Thin"),
    THICK("Thick"),
    ARCHED("Arched"),
    ANGRY("Angry")
}

// Mouth styles enum
enum class MouthStyle(val displayName: String) {
    SMILE("Smile"),
    NEUTRAL("Neutral"),
    SAD("Sad"),
    SURPRISED("Surprised"),
    GRIN("Grin"),
    FROWN("Frown")
}

// Glasses styles enum
enum class GlassesStyle(val displayName: String) {
    NONE("None"),
    ROUND("Round"),
    SQUARE("Square"),
    SUNGLASSES("Sunglasses"),
    READING("Reading")
}

// Facial hair styles enum
enum class FacialHairStyle(val displayName: String) {
    NONE("None"),
    MUSTACHE("Mustache"),
    BEARD("Beard"),
    GOATEE("Goatee"),
    STUBBLE("Stubble")
}

// Skin tones
object SkinTones {
    val values = listOf(
        Color(0xFFFFDBAC), // Light
        Color(0xFFF1C27D), // Light Medium
        Color(0xFFE0AC69), // Medium
        Color(0xFFC68642), // Tan
        Color(0xFF8D5524), // Brown
        Color(0xFF5C3317)  // Dark
    )
}

// Hair colors
object HairColors {
    val values = listOf(
        Color(0xFF000000), // Black
        Color(0xFF4B2E2E), // Dark Brown
        Color(0xFF8B4513), // Brown
        Color(0xFFDAA520), // Blonde
        Color(0xFFFFD700), // Gold
        Color(0xFF808080), // Gray
        Color(0xFFFFFFFF), // White
        Color(0xFF8B0000), // Red
        Color(0xFF0000FF), // Blue
        Color(0xFFFF1493)  // Pink
    )
}

// Eye colors
object EyeColors {
    val values = listOf(
        Color(0xFF4B2E2E), // Brown
        Color(0xFF0000FF), // Blue
        Color(0xFF008000), // Green
        Color(0xFF808080), // Gray
        Color(0xFF000000)  // Black
    )
}

// Data class representing a complete avatar/Mii
data class AvatarData(
    val faceShape: FaceShape = FaceShape.ROUND,
    val skinColor: Color = SkinTones.values[0],
    val hairStyle: HairStyle = HairStyle.SHORT,
    val hairColor: Color = HairColors.values[0],
    val eyeStyle: EyeStyle = EyeStyle.ROUND,
    val eyeColor: Color = EyeColors.values[0],
    val eyebrowStyle: EyebrowStyle = EyebrowStyle.THIN,
    val mouthStyle: MouthStyle = MouthStyle.SMILE,
    val glassesStyle: GlassesStyle = GlassesStyle.NONE,
    val facialHairStyle: FacialHairStyle = FacialHairStyle.NONE
) {
    companion object {
        fun random(): AvatarData {
            return AvatarData(
                faceShape = FaceShape.values().random(),
                skinColor = SkinTones.values.random(),
                hairStyle = HairStyle.values().random(),
                hairColor = HairColors.values.random(),
                eyeStyle = EyeStyle.values().random(),
                eyeColor = EyeColors.values.random(),
                eyebrowStyle = EyebrowStyle.values().random(),
                mouthStyle = MouthStyle.values().random(),
                glassesStyle = GlassesStyle.values().random(),
                facialHairStyle = FacialHairStyle.values().random()
            )
        }
    }
}
