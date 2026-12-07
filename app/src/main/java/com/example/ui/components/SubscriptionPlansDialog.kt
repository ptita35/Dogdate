package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.billing.PlayBillingUiState
import com.example.billing.SubscriptionCatalog
import com.example.ui.UserProfileData
import com.example.ui.theme.DogAmberDark
import com.example.ui.theme.DogAmberLight
import com.example.ui.theme.DogAmberTertiary
import com.example.ui.theme.DogCoralDark
import com.example.ui.theme.DogCoralLight
import com.example.ui.theme.DogCoralPrimary
import com.example.ui.theme.DogTealDark
import com.example.ui.theme.DogTealSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubscriptionPlansDialog(
    initialTab: Int = 0,
    userProfile: UserProfileData,
    billingState: PlayBillingUiState,
    statusNotice: String? = null,
    dailyLikesUsed: Int = 0,
    dailyLikesLimit: Int = 15,
    dailySuperWoofsUsed: Int = 0,
    dailySuperWoofsLimit: Int = 1,
    incomingLikesCount: Int = 0,
    onPurchaseSku: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    val scrollState = rememberScrollState()

    val isPremiumTab = selectedTab == 0
    val headerBrush = if (isPremiumTab) {
        Brush.linearGradient(listOf(DogCoralPrimary, Color(0xFFD97706)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF0F766E), Color(0xFF134E4A)))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 600.dp)
                .fillMaxHeight(0.92f)
                .testTag("subscription_plans_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBrush)
                        .padding(horizontal = 18.dp, vertical = 16.dp)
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
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPremiumTab) Icons.Default.AutoAwesome else Icons.Default.Work,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isPremiumTab) "DogDate Premium ✨" else "DogDate Pro Payant 💼",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    lineHeight = 22.sp
                                )
                                Text(
                                    text = if (isPremiumTab) {
                                        "Débloquez toutes les rencontres & voyez qui vous aime"
                                    } else {
                                        "Visibilité prioritaire & outils avancés pour Pet-Sitters"
                                    },
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("subscription_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fermer",
                                tint = Color.White
                            )
                        }
                    }
                }

                // Segmented tab switcher
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        icon = {},
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("subscription_tab_premium")
                    ) {
                        Text(
                            text = if (userProfile.isPremium) "✨ Premium (Actif)" else "✨ Premium",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        icon = {},
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("subscription_tab_pro")
                    ) {
                        Text(
                            text = if (userProfile.isProSubscribed) "💼 Pro (Actif)" else "💼 Compte Pro",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                    }
                }

                // Scrollable body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val activeFeedback = billingState.errorMessage
                        ?: billingState.statusMessage
                        ?: statusNotice
                    val isErrorNotice = billingState.errorMessage != null

                    if (!activeFeedback.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isErrorNotice) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                DogAmberLight.copy(alpha = 0.7f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isErrorNotice) MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                                else DogAmberTertiary.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("subscription_notice_banner")
                        ) {
                            Text(
                                text = activeFeedback,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isErrorNotice) MaterialTheme.colorScheme.onErrorContainer else DogAmberDark,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (isPremiumTab) {
                        // Active status card or remaining daily quotas
                        if (userProfile.isPremium) {
                            ActiveSubscriptionCard(
                                title = "Abonnement DogDate Premium actif ✨",
                                subtitle = "Likes illimités, 5 Coups de cœur/jour, « Qui m'a liké » débloqué, zéro publicité et IA illimitée.",
                                accentColor = DogCoralPrimary
                            )
                        } else {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = DogCoralLight.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, DogCoralPrimary.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Votre formule gratuite aujourd'hui",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = DogCoralDark
                                    )
                                    Text(
                                        text = "• Likes utilisés : $dailyLikesUsed / $dailyLikesLimit\n• Coups de cœur utilisés : $dailySuperWoofsUsed / $dailySuperWoofsLimit" +
                                            if (incomingLikesCount > 0) "\n• 💘 $incomingLikesCount personne(s) attendent votre retour dans « Qui m'a liké » !" else "",
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Plans Premium
                        val yearlyPrice = billingState.productPrices[SubscriptionCatalog.SKU_PREMIUM_YEARLY]
                            ?: SubscriptionCatalog.indicativePriceFor(SubscriptionCatalog.SKU_PREMIUM_YEARLY)
                        val monthlyPrice = billingState.productPrices[SubscriptionCatalog.SKU_PREMIUM_MONTHLY]
                            ?: SubscriptionCatalog.indicativePriceFor(SubscriptionCatalog.SKU_PREMIUM_MONTHLY)

                        SubscriptionOfferCard(
                            title = "DogDate Premium Annuel",
                            badge = "ÉCONOMISEZ ~48 %",
                            priceLabel = yearlyPrice,
                            isLiveStorePrice = billingState.liveStoreAvailable && billingState.productPrices.containsKey(SubscriptionCatalog.SKU_PREMIUM_YEARLY),
                            description = "Idéal pour faire des rencontres toute l'année sans aucune limite (soit ~4,16 €/mois).",
                            accentColor = DogCoralPrimary,
                            isAlreadyActive = userProfile.isPremium && userProfile.subscriptionProductId == SubscriptionCatalog.SKU_PREMIUM_YEARLY,
                            isBusy = billingState.isProcessingPurchase,
                            buttonTestTag = "buy_premium_yearly_button",
                            onSelect = { onPurchaseSku(SubscriptionCatalog.SKU_PREMIUM_YEARLY) }
                        )

                        SubscriptionOfferCard(
                            title = "DogDate Premium Mensuel",
                            badge = "FLEXIBLE",
                            priceLabel = monthlyPrice,
                            isLiveStorePrice = billingState.liveStoreAvailable && billingState.productPrices.containsKey(SubscriptionCatalog.SKU_PREMIUM_MONTHLY),
                            description = "Sans engagement longue durée : tous les avantages Premium renouvelés chaque mois.",
                            accentColor = Color(0xFFD97706),
                            isAlreadyActive = userProfile.isPremium && userProfile.subscriptionProductId == SubscriptionCatalog.SKU_PREMIUM_MONTHLY,
                            isBusy = billingState.isProcessingPurchase,
                            buttonTestTag = "buy_premium_monthly_button",
                            onSelect = { onPurchaseSku(SubscriptionCatalog.SKU_PREMIUM_MONTHLY) }
                        )

                        // Comparison card
                        FeatureComparisonCard(
                            title = "Pourquoi passer à DogDate Premium ?",
                            accentColor = DogCoralPrimary,
                            features = listOf(
                                "💘 Voir qui vous a liké" to "Découvrez instantanément les profils qui ont aimé votre duo",
                                "❤️ Likes & retours illimités" to "Plus de plafond de 15 likes/jour ni 1 retour arrière/jour",
                                "⚡ 5 Coups de cœur par jour" to "Démarquez-vous avec un message direct prioritaire (vs 1/jour)",
                                "🚫 Zéro publicité sponsorisée" to "Naviguez sans interruption sponsorisée tous les 20 swipes",
                                "✨ Rédaction IA illimitée" to "Générez autant d'accroches personnalisées Gemini que souhaité",
                                "🚀 Visibilité prioritaire" to "Votre carte apparaît plus haut avec le badge ✨ Premium"
                            )
                        )
                    } else {
                        // PRO PAYANT TAB
                        val proTeal = Color(0xFF0F766E)
                        if (userProfile.isProSubscribed) {
                            ActiveSubscriptionCard(
                                title = "Compte Pro Payant actif ⭐",
                                subtitle = "Offres illimitées, badge ⭐ PRO PRIORITAIRE en tête d'annuaire et rapports de garde en direct débloqués.",
                                accentColor = proTeal
                            )
                        } else {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = proTeal.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, proTeal.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (userProfile.isProAccount) "Statut actuel : Compte Pro Gratuit" else "Passez Pet-Sitter Pro sur DogDate",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = proTeal
                                    )
                                    Text(
                                        text = "Le Compte Pro gratuit permet de tester votre Carnet de RDV avec 1 offre active. L'abonnement Pro Payant débloque les offres illimitées et le placement en haut des recherches.",
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        val proYearlyPrice = billingState.productPrices[SubscriptionCatalog.SKU_PRO_YEARLY]
                            ?: SubscriptionCatalog.indicativePriceFor(SubscriptionCatalog.SKU_PRO_YEARLY)
                        val proMonthlyPrice = billingState.productPrices[SubscriptionCatalog.SKU_PRO_MONTHLY]
                            ?: SubscriptionCatalog.indicativePriceFor(SubscriptionCatalog.SKU_PRO_MONTHLY)

                        SubscriptionOfferCard(
                            title = "DogDate Pro Annuel",
                            badge = "MEILLEURE OFFRE (-33 %)",
                            priceLabel = proYearlyPrice,
                            isLiveStorePrice = billingState.liveStoreAvailable && billingState.productPrices.containsKey(SubscriptionCatalog.SKU_PRO_YEARLY),
                            description = "Rentabilisé dès votre première garde ! Visibilité ⭐ Prioritaire toute l'année (~9,99 €/mois).",
                            accentColor = proTeal,
                            isAlreadyActive = userProfile.isProSubscribed && userProfile.subscriptionProductId == SubscriptionCatalog.SKU_PRO_YEARLY,
                            isBusy = billingState.isProcessingPurchase,
                            buttonTestTag = "buy_pro_yearly_button",
                            onSelect = { onPurchaseSku(SubscriptionCatalog.SKU_PRO_YEARLY) }
                        )

                        SubscriptionOfferCard(
                            title = "DogDate Pro Mensuel",
                            badge = "PET-SITTERS & ÉDUCATEURS",
                            priceLabel = proMonthlyPrice,
                            isLiveStorePrice = billingState.liveStoreAvailable && billingState.productPrices.containsKey(SubscriptionCatalog.SKU_PRO_MONTHLY),
                            description = "Publiez vos offres de garde, balade & soirée en illimité avec suivi clients complet.",
                            accentColor = DogTealSecondary,
                            isAlreadyActive = userProfile.isProSubscribed && userProfile.subscriptionProductId == SubscriptionCatalog.SKU_PRO_MONTHLY,
                            isBusy = billingState.isProcessingPurchase,
                            buttonTestTag = "buy_pro_monthly_button",
                            onSelect = { onPurchaseSku(SubscriptionCatalog.SKU_PRO_MONTHLY) }
                        )

                        FeatureComparisonCard(
                            title = "Avantages Compte Pro Payant",
                            accentColor = proTeal,
                            features = listOf(
                                "⭐ Placement PRO PRIORITAIRE" to "Vos annonces s'affichent automatiquement en tête de l'onglet Pet-Sitting",
                                "💼 Offres & services illimités" to "Publiez promenades, visites à domicile et gardes de soirée sans plafond",
                                "📋 Rapports de garde en direct" to "Envoyez des bilans photo (repas, balade, humeur) aux propriétaires",
                                "🛡️ Confiance renforcée" to "Mise en valeur ACACED, RC Pro et avis clients vérifiés"
                            )
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFE8F5E9),
                            border = BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🏡 Engagement solidaire : les refuges SPA et les marches solidaires restent 100 % gratuits sur DogDate.",
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1B5E20),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Restore + Google Play Terms
                    OutlinedButton(
                        onClick = onRestorePurchases,
                        enabled = !billingState.isProcessingPurchase,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("restore_purchases_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Restaurer mes achats Google Play",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Paiement sécurisé via Google Play. L'abonnement est renouvelé automatiquement sauf annulation au moins 24 h avant la fin de la période en cours depuis Google Play > Paiements et abonnements.",
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveSubscriptionCard(
    title: String,
    subtitle: String,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(1.5.dp, accentColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = accentColor
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubscriptionOfferCard(
    title: String,
    badge: String,
    priceLabel: String,
    isLiveStorePrice: Boolean,
    description: String,
    accentColor: Color,
    isAlreadyActive: Boolean,
    isBusy: Boolean,
    buttonTestTag: String,
    onSelect: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accentColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = badge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = title,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = priceLabel,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        color = accentColor
                    )
                    if (!isLiveStorePrice) {
                        Text(
                            text = "Tarif indicatif Google Play",
                            fontSize = 9.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = description,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onSelect,
                enabled = !isBusy && !isAlreadyActive,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag(buttonTestTag)
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = when {
                        isAlreadyActive -> "Formule active ✅"
                        isBusy -> "Connexion Google Play..."
                        else -> "S'abonner • $priceLabel"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FeatureComparisonCard(
    title: String,
    accentColor: Color,
    features: List<Pair<String, String>>
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            features.forEach { (heading, detail) ->
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = heading,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = detail,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
