package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealSecondary

data class AppLogoOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val tag: String,
    val drawableResId: Int,
    val primaryColorHex: Long
)

object AppLogoCatalog {
    val LOGO_OPTIONS = listOf(
        AppLogoOption(
            id = "duo_heart",
            title = "Option 1 : Cœur Duo & Complicité",
            subtitle = "Silhouette complice maître & chien",
            description = "Design moderne et minimaliste où le toutou et son humain forment un cœur enlacé. Épuré, élégant et chaleureux.",
            tag = "Recommandé ❤️",
            drawableResId = R.drawable.ic_logo_duo_heart,
            primaryColorHex = 0xFFFF6B6B
        ),
        AppLogoOption(
            id = "playful_dog",
            title = "Option 2 : Toutou Stylé DogDate",
            subtitle = "Mascotte canin souriante avec lunettes",
            description = "Golden Retriever rayonnant avec lunettes de soleil et médaille cœur-patte DogDate. Populaire, amusant et très accrocheur !",
            tag = "Mascotte Fun 🕶️",
            drawableResId = R.drawable.ic_logo_playful_dog,
            primaryColorHex = 0xFFFF5252
        ),
        AppLogoOption(
            id = "walk_sunset",
            title = "Option 3 : Balade au Grand Air",
            subtitle = "Écusson communauté de promenade",
            description = "Badge médaillon moderne illustrant la promenade complice sous un soleil doré avec empreintes de pattes sur le sentier.",
            tag = "Esprit Balade 🐾",
            drawableResId = R.drawable.ic_logo_walk_sunset,
            primaryColorHex = 0xFFE0533C
        ),
        AppLogoOption(
            id = "geom_heart",
            title = "Option 4 : Cœur Géométrique Stylisé",
            subtitle = "Ligne continue et cœur chaleureux",
            description = "Design contemporain épuré aux lignes géométriques précises, combinant un profil canin noble et un cœur lumineux au centre.",
            tag = "Minimaliste Chic ✨",
            drawableResId = R.drawable.ic_logo_geom_heart,
            primaryColorHex = 0xFFFF6B6B
        ),
        AppLogoOption(
            id = "paw_highfive",
            title = "Option 5 : High-Five Patte & Main",
            subtitle = "Complicité immédiate humain & toutou",
            description = "Un geste chaleureux de high-five entre la main du maître et la patte du chien, formant un cœur central bienveillant.",
            tag = "Duo Complice 🤝",
            drawableResId = R.drawable.ic_logo_paw_highfive,
            primaryColorHex = 0xFFFF7043
        ),
        AppLogoOption(
            id = "frenchie_heart",
            title = "Option 6 : Bouledogue & Oreilles Cœur",
            subtitle = "Mascotte attachante et joyeuse",
            description = "Un bouledogue français ultra mignon avec des motifs cœurs dans les oreilles et sur la truffe. Adorable et immédiatement mémorable !",
            tag = "Coup de Cœur 🐶",
            drawableResId = R.drawable.ic_logo_frenchie_heart,
            primaryColorHex = 0xFFE91E63
        ),
        AppLogoOption(
            id = "crest_dating",
            title = "Option 7 : DogDate Duo Club Écusson",
            subtitle = "Médaillon royal aux chiens dorés",
            description = "Blason prestige illustrant deux chiens complices se saluant avec couronne de lauriers et cœur d'or. Très haut de gamme.",
            tag = "Choix Officiel 🏆",
            drawableResId = R.drawable.ic_logo_crest_dating,
            primaryColorHex = 0xFFD84315
        )
    )
}

@Composable
fun LogoSelectionDialog(
    selectedLogoId: String,
    onSelectLogo: (AppLogoOption) -> Unit,
    onDismiss: () -> Unit
) {
    var currentChoice by remember(selectedLogoId) {
        mutableStateOf(AppLogoCatalog.LOGO_OPTIONS.find { it.id == selectedLogoId } ?: AppLogoCatalog.LOGO_OPTIONS.first())
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("logo_selection_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎨", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Choisir le Logo de l'App",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "7 propositions uniques conçues pour DogDate Duo",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_logo_dialog_button")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // List of logo proposals
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(AppLogoCatalog.LOGO_OPTIONS) { logoOption ->
                        val isSelected = currentChoice.id == logoOption.id

                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                }
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) DogCoralPrimary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentChoice = logoOption
                                    onSelectLogo(logoOption)
                                }
                                .testTag("logo_option_card_${logoOption.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Visual Logo Image Preview
                                    Box(
                                        modifier = Modifier
                                            .size(80.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .shadow(4.dp, RoundedCornerShape(18.dp))
                                    ) {
                                        Image(
                                            painter = painterResource(id = logoOption.drawableResId),
                                            contentDescription = logoOption.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    // Details & Badge
                                    Column(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(logoOption.primaryColorHex),
                                            contentColor = Color.White
                                        ) {
                                            Text(
                                                text = logoOption.tag,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = logoOption.title,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Text(
                                            text = logoOption.subtitle,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    // Selection Radio Indicator
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) DogCoralPrimary else Color.Transparent,
                                        border = androidx.compose.foundation.BorderStroke(
                                            2.dp,
                                            if (isSelected) DogCoralPrimary else MaterialTheme.colorScheme.outline
                                        ),
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        if (isSelected) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = logoOption.description,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action validation button
                Button(
                    onClick = {
                        onSelectLogo(currentChoice)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("apply_selected_logo_button")
                ) {
                    Text(
                        text = "Appliquer ce logo : ${currentChoice.title.substringBefore(" :")}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
