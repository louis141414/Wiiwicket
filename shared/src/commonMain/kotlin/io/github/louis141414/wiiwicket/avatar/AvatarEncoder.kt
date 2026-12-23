package io.github.louis141414.wiiwicket.avatar

/**
 * Encodes an AvatarData to a compact string for QR code export.
 * Format: faceShapeIdx,skinColorIdx,hairStyleIdx,hairColorIdx,eyeStyleIdx,eyeColorIdx,eyebrowStyleIdx,mouthStyleIdx,glassesStyleIdx,facialHairStyleIdx
 */
object AvatarEncoder {
    fun encode(avatar: AvatarData): String {
        return listOf(
            FaceShape.values().indexOf(avatar.faceShape),
            SkinTones.values.indexOf(avatar.skinColor),
            HairStyle.values().indexOf(avatar.hairStyle),
            HairColors.values.indexOf(avatar.hairColor),
            EyeStyle.values().indexOf(avatar.eyeStyle),
            EyeColors.values.indexOf(avatar.eyeColor),
            EyebrowStyle.values().indexOf(avatar.eyebrowStyle),
            MouthStyle.values().indexOf(avatar.mouthStyle),
            GlassesStyle.values().indexOf(avatar.glassesStyle),
            FacialHairStyle.values().indexOf(avatar.facialHairStyle)
        ).joinToString(",")
    }
    
    fun decode(encoded: String): AvatarData? {
        return try {
            val parts = encoded.split(",").map { it.toInt() }
            if (parts.size != 10) return null
            
            AvatarData(
                faceShape = FaceShape.values()[parts[0].coerceIn(0, FaceShape.values().size - 1)],
                skinColor = SkinTones.values.getOrElse(parts[1].coerceIn(0, SkinTones.values.size - 1)) { SkinTones.values[0] },
                hairStyle = HairStyle.values()[parts[2].coerceIn(0, HairStyle.values().size - 1)],
                hairColor = HairColors.values.getOrElse(parts[3].coerceIn(0, HairColors.values.size - 1)) { HairColors.values[0] },
                eyeStyle = EyeStyle.values()[parts[4].coerceIn(0, EyeStyle.values().size - 1)],
                eyeColor = EyeColors.values.getOrElse(parts[5].coerceIn(0, EyeColors.values.size - 1)) { EyeColors.values[0] },
                eyebrowStyle = EyebrowStyle.values()[parts[6].coerceIn(0, EyebrowStyle.values().size - 1)],
                mouthStyle = MouthStyle.values()[parts[7].coerceIn(0, MouthStyle.values().size - 1)],
                glassesStyle = GlassesStyle.values()[parts[8].coerceIn(0, GlassesStyle.values().size - 1)],
                facialHairStyle = FacialHairStyle.values()[parts[9].coerceIn(0, FacialHairStyle.values().size - 1)]
            )
        } catch (e: Exception) {
            null
        }
    }
}
