package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.UserProfileData
import com.example.ui.theme.*

/**
 * Badge discret affichant "🟢 En ligne" ou "🕒 Dernière connexion, il y a XX" sur les profils.
 */
@Composable
fun PresenceStatusPill(
    lastActiveAtMillis: Long,
    isOnline: Boolean,
    onDarkImage: Boolean = false,
    modifier: Modifier = Modifier
) {
    val label = PresenceHelper.formatPresence(lastActiveAtMillis, isOnline) ?: return
    val onlineNow = PresenceHelper.isRecentlyOnline(lastActiveAtMillis, isOnline)
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val bgColor = when {
        onDarkImage -> Color.Black.copy(alpha = 0.65f)
        onlineNow -> if (isDark) DarkModeTealContainer else Color(0xFFE8F5E9)
        else -> if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFF3F4F6)
    }
    val fgColor = when {
        onDarkImage -> if (onlineNow) Color(0xFFA5F3C4) else Color.White
        onlineNow -> if (isDark) DarkModeTealText else Color(0xFF1B5E20)
        else -> if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF374151)
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        modifier = modifier.testTag("presence_status_pill")
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = if (onlineNow) FontWeight.Bold else FontWeight.Medium,
            color = fgColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

/**
 * Bandeau discret sur l'accueil résumant les propositions de RDV en attente et messages non lus.
 */
@Composable
fun PendingActionsHomeBanner(
    pendingWalkProposalsCount: Int,
    unreadChatsCount: Int,
    onOpenChats: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (pendingWalkProposalsCount <= 0 && unreadChatsCount <= 0) return
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val bgColor = if (isDark) DarkModeAmberContainer else Color(0xFFFFF8E1)
    val fgColor = if (isDark) DarkModeAmberText else Color(0xFF7C4A00)

    val parts = buildList {
        if (pendingWalkProposalsCount > 0) {
            add("⏳ $pendingWalkProposalsCount RDV à valider")
        }
        if (unreadChatsCount > 0) {
            add("💬 $unreadChatsCount réponse(s) / message(s)")
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, fgColor.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenChats() }
            .testTag("home_pending_actions_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = parts.joinToString("  •  "),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = fgColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Voir",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = fgColor
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Ouvrir les discussions en attente",
                    tint = fgColor,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * Alerte contextuelle automatique canicule & coussinets affichée avant de lancer un Check-in.
 */
@Composable
fun PawHeatCheckBanner(
    canineWeather: CanineWeatherInfo,
    modifier: Modifier = Modifier
) {
    val result = PawHeatCheckHelper.evaluate(canineWeather)
    if (result.level == PawHeatAlertLevel.NONE) return

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val bgColor = when (result.level) {
        PawHeatAlertLevel.DANGER -> if (isDark) DarkModeCoralContainer else Color(0xFFFFEBEE)
        PawHeatAlertLevel.WARNING -> if (isDark) DarkModeAmberContainer else Color(0xFFFFF3E0)
        PawHeatAlertLevel.NONE -> Color.Transparent
    }
    val fgColor = when (result.level) {
        PawHeatAlertLevel.DANGER -> if (isDark) DarkModeCoralText else Color(0xFFB71C1C)
        PawHeatAlertLevel.WARNING -> if (isDark) DarkModeAmberText else Color(0xFFE65100)
        PawHeatAlertLevel.NONE -> Color.Unspecified
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.2.dp, fgColor.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("paw_heat_check_banner")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Thermostat,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = result.headline,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Black,
                    color = fgColor
                )
                Text(
                    text = result.advice,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = fgColor.copy(alpha = 0.92f)
                )
            }
        }
    }
}

/**
 * Fiche « Compatibilité avant rencontre » affichée dès qu'une balade est validée (CONFIRMEE),
 * comparant côte à côte les deux chiens : Ruban Jaune, allergies/friandises, réactivité en laisse.
 */
@Composable
fun WalkCompatibilityCard(
    userProfile: UserProfileData,
    partnerProfile: DatingProfile,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val cardBg = if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f) else Color(0xFFF4FBF9)
    val borderColor = if (isDark) DogTealSecondary.copy(alpha = 0.45f) else DogTealSecondary.copy(alpha = 0.35f)
    val accentFg = if (isDark) DarkModeTealText else DogTealDark

    val myDog = userProfile.activeWalkDog
    val myDogName = myDog?.name?.ifBlank { userProfile.dogName }?.ifBlank { "Mon chien" } ?: "Sans chien"
    val myRibbon = myDog?.yellowRibbon ?: userProfile.yellowRibbon
    val myAllergies = userProfile.carePassport.allergies.trim().ifBlank { "Aucune allergie signalée" }
    val myLeashNote = userProfile.carePassport.fearsAndTriggers.trim()
        .ifBlank {
            if (myDog != null) {
                "Enfants : ${if (myDog.goodWithKids) "OK" else "Prudence"} • ${myDog.energy.label}"
            } else "À l'écoute en balade"
        }

    val partnerDog = partnerProfile.dog
    val partnerDogName = if (partnerProfile.human.hasPet) partnerDog.name.ifBlank { "Son chien" } else "Sans chien"
    val partnerRibbon = partnerDog.yellowRibbon
    val partnerAllergies = partnerProfile.human.dogAllergiesNote.trim()
        .ifBlank { "Demander avant toute friandise" }
    val partnerLeashNote = partnerProfile.human.leashReactivityNote.trim()
        .ifBlank {
            buildString {
                append(if (partnerDog.goodWithKids) "OK enfants" else "Prudence enfants")
                if (partnerDog.temperament.isNotEmpty()) {
                    append(" • ")
                    append(partnerDog.temperament.take(2).joinToString(", "))
                }
            }
        }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cardBg,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("walk_compatibility_card_${partnerProfile.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "🤝 Compatibilité avant rencontre",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Black,
                    color = accentFg
                )
                Text(
                    text = "🔔 Rappel 1h avant actif",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentFg
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompatibilityDogColumn(
                    dogTitle = "🐾 $myDogName",
                    ribbonLabel = "${myRibbon.emoji} ${myRibbon.label}",
                    sizeAndEnergy = if (myDog != null) "${myDog.size.label} • ${myDog.playStyle.emoji} ${myDog.playStyle.label}" else "Accompagnant",
                    treatsInfo = "🦴 $myAllergies",
                    leashInfo = "🦮 $myLeashNote",
                    modifier = Modifier.weight(1f)
                )
                CompatibilityDogColumn(
                    dogTitle = "🐾 $partnerDogName",
                    ribbonLabel = "${partnerRibbon.emoji} ${partnerRibbon.label}",
                    sizeAndEnergy = if (partnerProfile.human.hasPet) "${partnerDog.size.label} • ${partnerDog.playStyle.emoji} ${partnerDog.playStyle.label}" else "Accompagnant",
                    treatsInfo = "🦴 $partnerAllergies",
                    leashInfo = "🦮 $partnerLeashNote",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CompatibilityDogColumn(
    dogTitle: String,
    ribbonLabel: String,
    sizeAndEnergy: String,
    treatsInfo: String,
    leashInfo: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = dogTitle,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = ribbonLabel,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sizeAndEnergy,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = treatsInfo,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = leashInfo,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
