package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ViewCompact
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.DogCoralDark
import com.example.ui.theme.DogCoralLight
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealSecondary

private enum class PersonalizationStep(val index: Int, val label: String, val emoji: String) {
    MENU_LAYOUT(0, "Disposition du menu", "🧭"),
    APP_LOGO(1, "Logo de l'app", "🎨")
}

/**
 * Assistant affiché à la toute première utilisation de DogDate pour choisir
 * la disposition du menu (barre du bas + accès logo) ainsi que le logo de l'application.
 */
@Composable
fun FirstUsePersonalizationDialog(
    initialLogoId: String,
    initialMenuLayoutStyle: MenuLayoutStyle,
    onApplyPersonalization: (logoId: String, menuLayoutStyle: MenuLayoutStyle) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentStep by remember { mutableStateOf(PersonalizationStep.MENU_LAYOUT) }
    var chosenLogo by remember(initialLogoId) {
        mutableStateOf(
            AppLogoCatalog.LOGO_OPTIONS.find { it.id == initialLogoId }
                ?: AppLogoCatalog.LOGO_OPTIONS.first()
        )
    }
    var chosenLayout by remember(initialMenuLayoutStyle) {
        mutableStateOf(initialMenuLayoutStyle)
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(currentStep) {
        scrollState.scrollTo(0)
    }

    Dialog(
        onDismissRequest = onSkip,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 580.dp)
                .fillMaxHeight(0.90f)
                .clip(RoundedCornerShape(26.dp))
                .testTag("first_use_personalization_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // =========================================================
                // 1. EN-TÊTE & ÉTAPES DE PERSONNALISATION
                // =========================================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    DogCoralPrimary.copy(alpha = 0.14f),
                                    DogTealSecondary.copy(alpha = 0.10f)
                                )
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = DogCoralPrimary.copy(alpha = 0.16f),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("✨", fontSize = 22.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Personnalisez votre DogDate",
                                        fontSize = 18.sp,
                                        lineHeight = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Réglage rapide de bienvenue (modifiable à tout moment)",
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = onSkip,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("skip_personalization_button")
                                ) {
                                    Text(
                                        text = "Passer",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = onSkip,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Fermer",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Sélecteur direct entre les 2 choix (Disposition du menu / Logo)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PersonalizationStep.entries.forEach { step ->
                                val isSelected = currentStep == step
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) DogCoralPrimary else MaterialTheme.colorScheme.surface,
                                    border = if (isSelected) null else BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { currentStep = step }
                                        .testTag("personalization_tab_${step.name}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(step.emoji, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${step.index + 1}. ${step.label}",
                                            fontSize = 12.sp,
                                            lineHeight = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                // =========================================================
                // 2. CONTENU DE L'ÉTAPE COURANTE
                // =========================================================
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnimatedContent(
                        targetState = currentStep,
                        transitionSpec = {
                            val forward = targetState.index >= initialState.index
                            val slideIn = slideInHorizontally(tween(220)) { width ->
                                if (forward) width / 4 else -width / 4
                            } + fadeIn(tween(180))
                            val slideOut = slideOutHorizontally(tween(180)) { width ->
                                if (forward) -width / 4 else width / 4
                            } + fadeOut(tween(150))
                            slideIn togetherWith slideOut
                        },
                        label = "first_use_personalization_transition"
                    ) { step ->
                        when (step) {
                            PersonalizationStep.MENU_LAYOUT -> {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = DogTealSecondary.copy(alpha = 0.10f),
                                        border = BorderStroke(1.dp, DogTealSecondary.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ViewCompact,
                                                contentDescription = null,
                                                tint = DogTealSecondary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = "Choisissez la disposition de vos menus",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "Le menu rapide sur le logo reste toujours accessible en haut, et la barre du bas garde vos onglets essentiels.",
                                                    fontSize = 11.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    lineHeight = 15.sp
                                                )
                                            }
                                        }
                                    }

                                    MenuLayoutStyle.entries.forEach { style ->
                                        val isSelected = style == chosenLayout
                                        Card(
                                            shape = RoundedCornerShape(18.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) {
                                                    DogCoralLight.copy(alpha = 0.45f)
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                                }
                                            ),
                                            border = BorderStroke(
                                                width = if (isSelected) 2.2.dp else 1.dp,
                                                color = if (isSelected) DogCoralPrimary else MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(18.dp))
                                                .clickable { chosenLayout = style }
                                                .testTag("first_use_layout_${style.name}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(style.emoji, fontSize = 20.sp)
                                                        Spacer(modifier = Modifier.width(10.dp))
                                                        Column {
                                                            Text(
                                                                text = style.title,
                                                                fontSize = 14.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isSelected) DogCoralDark else MaterialTheme.colorScheme.onSurface
                                                            )
                                                            Text(
                                                                text = style.subtitle,
                                                                fontSize = 11.5.sp,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                    RadioButton(
                                                        selected = isSelected,
                                                        onClick = { chosenLayout = style }
                                                    )
                                                }

                                                MenuLayoutMiniPreview(
                                                    style = style,
                                                    isSelected = isSelected
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            PersonalizationStep.APP_LOGO -> {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    // Aperçu en direct du logo sélectionné
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = DogCoralPrimary.copy(alpha = 0.10f),
                                        border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Image(
                                                painter = painterResource(id = chosenLogo.drawableResId),
                                                contentDescription = chosenLogo.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(52.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .shadow(3.dp, RoundedCornerShape(14.dp))
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.Palette,
                                                        contentDescription = null,
                                                        tint = DogCoralPrimary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "Logo sélectionné : ${chosenLogo.title.substringAfter(": ")}",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        lineHeight = 16.sp,
                                                        color = DogCoralDark,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text(
                                                    text = "Ce logo s'affichera dans l'application et comme icône sur votre téléphone.",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    AppLogoCatalog.LOGO_OPTIONS.forEach { logoOption ->
                                        val isSelected = chosenLogo.id == logoOption.id
                                        Card(
                                            shape = RoundedCornerShape(18.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) {
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                }
                                            ),
                                            border = BorderStroke(
                                                width = if (isSelected) 2.2.dp else 1.dp,
                                                color = if (isSelected) DogCoralPrimary else MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(18.dp))
                                                .clickable { chosenLogo = logoOption }
                                                .testTag("first_use_logo_${logoOption.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Image(
                                                    painter = painterResource(id = logoOption.drawableResId),
                                                    contentDescription = logoOption.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(62.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .shadow(3.dp, RoundedCornerShape(14.dp))
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = Color(logoOption.primaryColorHex),
                                                        contentColor = Color.White
                                                    ) {
                                                        Text(
                                                            text = logoOption.tag,
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = logoOption.title.substringAfter(": "),
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = logoOption.subtitle,
                                                        fontSize = 11.5.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (isSelected) DogCoralPrimary else Color.Transparent,
                                                    border = BorderStroke(
                                                        2.dp,
                                                        if (isSelected) DogCoralPrimary else MaterialTheme.colorScheme.outline
                                                    ),
                                                    modifier = Modifier.size(26.dp)
                                                ) {
                                                    if (isSelected) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = Color.White,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                // =========================================================
                // 3. BARRE D'ACTION EN BAS
                // =========================================================
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Sélection actuelle : ${chosenLayout.shortLabel} • ${chosenLogo.title.substringAfter(": ")}",
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (currentStep == PersonalizationStep.APP_LOGO) {
                                OutlinedButton(
                                    onClick = { currentStep = PersonalizationStep.MENU_LAYOUT },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(0.36f)
                                        .heightIn(min = 48.dp)
                                        .testTag("personalization_prev_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Menus", fontSize = 12.sp)
                                }

                                Button(
                                    onClick = { onApplyPersonalization(chosenLogo.id, chosenLayout) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(0.64f)
                                        .heightIn(min = 48.dp)
                                        .testTag("personalization_confirm_button")
                                ) {
                                    Text(
                                        text = "Appliquer et continuer ✨",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { currentStep = PersonalizationStep.APP_LOGO },
                                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("personalization_next_button")
                                ) {
                                    Text(
                                        text = "Suivant : Choisir le logo",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
