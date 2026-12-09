package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealSecondary
import java.net.URLDecoder
import java.net.URLEncoder
import kotlin.random.Random

enum class AvatarBgStyle(val label: String) {
    GRADIENT("Dégradé"),
    RADIAL("Halo"),
    PASTEL("Doux"),
    SOLID("Uni")
}

enum class AvatarFrameStyle(val label: String) {
    NONE("Épuré"),
    RING("Anneau"),
    SPARKLE("Étoiles ✨"),
    PAW("Empreinte 🐾")
}

data class AvatarColorPreset(
    val id: String,
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long
)

data class CustomAvatarConfig(
    val mainEmoji: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val bgStyle: AvatarBgStyle = AvatarBgStyle.GRADIENT,
    val frameStyle: AvatarFrameStyle = AvatarFrameStyle.RING,
    val accentBadge: String = ""
)

object AvatarStudioHelper {
    const val AVATAR_URI_PREFIX = "dogdate_avatar://v1"

    val COLOR_PRESETS = listOf(
        AvatarColorPreset("coral", "Corail", 0xFFFF6B6B, 0xFFFFB347),
        AvatarColorPreset("teal", "Lagon", 0xFF00897B, 0xFF80CBC4),
        AvatarColorPreset("lavender", "Lavande", 0xFF7E57C2, 0xFFCE93D8),
        AvatarColorPreset("sun", "Soleil", 0xFFF57C00, 0xFFFFE082),
        AvatarColorPreset("ocean", "Océan", 0xFF1976D2, 0xFF64B5F6),
        AvatarColorPreset("forest", "Forêt", 0xFF2E7D32, 0xFFA5D6A7),
        AvatarColorPreset("rose", "Rose", 0xFFEC407A, 0xFFF8BBD0),
        AvatarColorPreset("night", "Nuit", 0xFF37474F, 0xFF78909C)
    )

    val HUMAN_EMOJIS = listOf(
        "😊", "😎", "🥰", "🤗", "🏃‍♀️", "🏃‍♂️",
        "🌿", "🥾", "☕", "🎧", "🌟", "💚",
        "🧑‍🌾", "👩", "👨", "🧔", "🧑", "🫶"
    )

    val DUO_EMOJIS = listOf(
        "🐾", "🐕", "🐶", "🦮", "🐕‍🦺", "🐩",
        "🫶", "💚", "🌿", "🥾", "☀️", "🏡",
        "🦊", "🧸"
    )

    val DOG_EMOJIS = listOf(
        "🐕", "🐶", "🦮", "🐕‍🦺", "🐩", "🦴",
        "🐾", "🦊", "🐺", "🧸", "⚡", "🏆"
    )

    val ACCENT_BADGES = listOf("", "🐾", "💚", "✨", "🌸", "☀️", "🌿", "🦴", "❤️", "🏔️")

    fun isAvatarUri(uri: String?): Boolean =
        uri?.startsWith("dogdate_avatar://") == true

    fun encode(config: CustomAvatarConfig): String {
        val emojiEnc = URLEncoder.encode(config.mainEmoji, "UTF-8")
        val badgeEnc = URLEncoder.encode(config.accentBadge, "UTF-8")
        val c1 = config.primaryColorHex.toString(16)
        val c2 = config.secondaryColorHex.toString(16)
        return "$AVATAR_URI_PREFIX?emoji=$emojiEnc&bg=$c1&bg2=$c2&style=${config.bgStyle.name}&frame=${config.frameStyle.name}&badge=$badgeEnc"
    }

    fun decode(uri: String?): CustomAvatarConfig? {
        if (!isAvatarUri(uri) || uri == null) return null
        val queryStart = uri.indexOf('?')
        if (queryStart == -1 || queryStart == uri.lastIndex) {
            return defaultConfig(isDogMode = false)
        }
        val params = mutableMapOf<String, String>()
        uri.substring(queryStart + 1).split('&').forEach { pair ->
            val idx = pair.indexOf('=')
            if (idx > 0) {
                val key = pair.substring(0, idx)
                val rawVal = pair.substring(idx + 1)
                val decoded = runCatching { URLDecoder.decode(rawVal, "UTF-8") }.getOrDefault(rawVal)
                params[key] = decoded
            }
        }
        val emoji = params["emoji"]?.takeIf { it.isNotBlank() } ?: "🐾"
        val bg1 = params["bg"]?.toLongOrNull(16) ?: COLOR_PRESETS.first().primaryHex
        val bg2 = params["bg2"]?.toLongOrNull(16) ?: COLOR_PRESETS.first().secondaryHex
        val bgStyle = params["style"]?.let { name ->
            AvatarBgStyle.entries.firstOrNull { it.name == name }
        } ?: AvatarBgStyle.GRADIENT
        val frameStyle = params["frame"]?.let { name ->
            AvatarFrameStyle.entries.firstOrNull { it.name == name }
        } ?: AvatarFrameStyle.RING
        val badge = params["badge"].orEmpty()

        return CustomAvatarConfig(
            mainEmoji = emoji,
            primaryColorHex = bg1,
            secondaryColorHex = bg2,
            bgStyle = bgStyle,
            frameStyle = frameStyle,
            accentBadge = badge
        )
    }

    fun defaultConfig(isDogMode: Boolean, isDuoMode: Boolean = false): CustomAvatarConfig {
        val preset = if (isDogMode) COLOR_PRESETS[3] else if (isDuoMode) COLOR_PRESETS[0] else COLOR_PRESETS[1]
        val emoji = when {
            isDogMode -> "🐕"
            isDuoMode -> "🐾"
            else -> "😊"
        }
        return CustomAvatarConfig(
            mainEmoji = emoji,
            primaryColorHex = preset.primaryHex,
            secondaryColorHex = preset.secondaryHex,
            bgStyle = AvatarBgStyle.GRADIENT,
            frameStyle = AvatarFrameStyle.RING,
            accentBadge = if (isDuoMode) "💚" else ""
        )
    }

    fun randomAvatar(isDogMode: Boolean, isDuoMode: Boolean = false): CustomAvatarConfig {
        val pool = when {
            isDogMode -> DOG_EMOJIS
            isDuoMode -> DUO_EMOJIS
            else -> HUMAN_EMOJIS
        }
        val preset = COLOR_PRESETS[Random.nextInt(COLOR_PRESETS.size)]
        val style = AvatarBgStyle.entries[Random.nextInt(AvatarBgStyle.entries.size)]
        val frame = AvatarFrameStyle.entries[Random.nextInt(AvatarFrameStyle.entries.size)]
        val badge = ACCENT_BADGES[Random.nextInt(ACCENT_BADGES.size)]
        return CustomAvatarConfig(
            mainEmoji = pool[Random.nextInt(pool.size)],
            primaryColorHex = preset.primaryHex,
            secondaryColorHex = preset.secondaryHex,
            bgStyle = style,
            frameStyle = frame,
            accentBadge = badge
        )
    }
}

@Composable
fun AvatarOrPhotoImage(
    model: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val avatarConfig = remember(model) { AvatarStudioHelper.decode(model) }
    if (avatarConfig != null) {
        CustomAvatarGraphic(
            config = avatarConfig,
            modifier = modifier
        )
    } else {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
fun CustomAvatarGraphic(
    config: CustomAvatarConfig,
    modifier: Modifier = Modifier
) {
    val c1 = Color(config.primaryColorHex)
    val c2 = Color(config.secondaryColorHex)

    BoxWithConstraints(modifier = modifier) {
        val minDim = min(maxWidth, maxHeight)
        val emojiFontSize = (minDim.value * 0.46f).coerceIn(16f, 108f).sp
        val badgeFontSize = (minDim.value * 0.16f).coerceIn(10f, 30f).sp

        val bgBrush = when (config.bgStyle) {
            AvatarBgStyle.GRADIENT -> Brush.linearGradient(listOf(c1, c2))
            AvatarBgStyle.RADIAL -> Brush.radialGradient(listOf(c2, c1))
            AvatarBgStyle.PASTEL -> Brush.verticalGradient(listOf(c2.copy(alpha = 0.72f), c1.copy(alpha = 0.85f)))
            AvatarBgStyle.SOLID -> Brush.verticalGradient(listOf(c1, c1))
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val minPx = kotlin.math.min(size.width, size.height)
                when (config.frameStyle) {
                    AvatarFrameStyle.NONE -> Unit
                    AvatarFrameStyle.RING -> {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.28f),
                            radius = minPx * 0.39f,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = (minPx * 0.03f).coerceAtLeast(2f))
                        )
                    }
                    AvatarFrameStyle.SPARKLE -> {
                        val dotColor = Color.White.copy(alpha = 0.35f)
                        drawCircle(dotColor, radius = minPx * 0.045f, center = Offset(size.width * 0.22f, size.height * 0.24f))
                        drawCircle(dotColor, radius = minPx * 0.035f, center = Offset(size.width * 0.78f, size.height * 0.22f))
                        drawCircle(dotColor, radius = minPx * 0.04f, center = Offset(size.width * 0.20f, size.height * 0.74f))
                        drawCircle(dotColor, radius = minPx * 0.03f, center = Offset(size.width * 0.76f, size.height * 0.72f))
                    }
                    AvatarFrameStyle.PAW -> {
                        val haloColor = Color.White.copy(alpha = 0.16f)
                        drawCircle(haloColor, radius = minPx * 0.36f)
                    }
                }
            }

            Text(
                text = config.mainEmoji,
                fontSize = emojiFontSize
            )

            val cornerBadge = when {
                config.accentBadge.isNotBlank() -> config.accentBadge
                config.frameStyle == AvatarFrameStyle.PAW -> "🐾"
                else -> ""
            }
            if (cornerBadge.isNotBlank() && minDim >= 40.dp) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.88f),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding((minDim * 0.07f).coerceIn(2.dp, 14.dp))
                ) {
                    Text(
                        text = cornerBadge,
                        fontSize = badgeFontSize,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvatarAndEmojiPickerDialog(
    title: String,
    initialUri: String? = null,
    isDogMode: Boolean = false,
    isDuoMode: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var config by remember(initialUri, isDogMode, isDuoMode) {
        mutableStateOf(
            AvatarStudioHelper.decode(initialUri)
                ?: AvatarStudioHelper.defaultConfig(isDogMode = isDogMode, isDuoMode = isDuoMode)
        )
    }

    val emojiPool = remember(isDogMode, isDuoMode) {
        when {
            isDogMode -> AvatarStudioHelper.DOG_EMOJIS
            isDuoMode -> AvatarStudioHelper.DUO_EMOJIS + AvatarStudioHelper.HUMAN_EMOJIS
            else -> AvatarStudioHelper.HUMAN_EMOJIS + AvatarStudioHelper.DUO_EMOJIS
        }.distinct()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp)
                .testTag("avatar_picker_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Sans photo requise : choisissez un emoji ou créez un avatar unique",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                // Aperçu en direct + Aléatoire
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, DogCoralPrimary, CircleShape)
                    ) {
                        CustomAvatarGraphic(
                            config = config,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 76.dp, height = 92.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    ) {
                        CustomAvatarGraphic(
                            config = config,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    FilledTonalButton(
                        onClick = { config = AvatarStudioHelper.randomAvatar(isDogMode, isDuoMode) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("avatar_random_button")
                    ) {
                        Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Aléatoire", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Emoji principal
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "1. Choisir un emoji :",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            emojiPool.forEach { emoji ->
                                val isSelected = config.mainEmoji == emoji
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = if (isSelected) BorderStroke(2.dp, DogCoralPrimary) else null,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clickable { config = config.copy(mainEmoji = emoji) }
                                        .testTag("avatar_emoji_option_$emoji")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(emoji, fontSize = 24.sp)
                                    }
                                }
                            }
                        }
                    }

                    // 2. Couleur & Style de fond
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "2. Couleur et fond de l'avatar :",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(AvatarStudioHelper.COLOR_PRESETS) { preset ->
                                val isSel = config.primaryColorHex == preset.primaryHex
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(preset.primaryHex), Color(preset.secondaryHex))
                                            )
                                        )
                                        .border(
                                            width = if (isSel) 3.dp else 1.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.White,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            config = config.copy(
                                                primaryColorHex = preset.primaryHex,
                                                secondaryColorHex = preset.secondaryHex
                                            )
                                        }
                                        .testTag("avatar_color_${preset.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSel) {
                                        Icon(Icons.Default.Check, contentDescription = preset.label, tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AvatarBgStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = config.bgStyle == style,
                                    onClick = { config = config.copy(bgStyle = style) },
                                    label = { Text(style.label, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    // 3. Cadre & Badge décoratif
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "3. Cadre & petit badge (optionnel) :",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AvatarFrameStyle.entries.forEach { frame ->
                                FilterChip(
                                    selected = config.frameStyle == frame,
                                    onClick = { config = config.copy(frameStyle = frame) },
                                    label = { Text(frame.label, fontSize = 11.sp) }
                                )
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(AvatarStudioHelper.ACCENT_BADGES) { badge ->
                                val isSel = config.accentBadge == badge
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSel) DogTealSecondary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = if (isSel) BorderStroke(1.5.dp, DogTealSecondary) else null,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clickable { config = config.copy(accentBadge = badge) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (badge.isEmpty()) "∅" else badge,
                                            fontSize = 18.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Annuler")
                    }
                    Button(
                        onClick = { onConfirm(AvatarStudioHelper.encode(config)) },
                        colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 48.dp)
                            .testTag("avatar_picker_confirm_button")
                    ) {
                        Text("Valider ✨", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
