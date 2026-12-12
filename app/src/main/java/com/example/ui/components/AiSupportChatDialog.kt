package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*
import com.example.utils.BackgroundEmailHelper
import kotlinx.coroutines.launch

data class SupportChatMessage(
    val id: String,
    val sender: String, // "USER" or "AI"
    val text: String,
    val timestamp: String = "À l'instant"
)

/**
 * Ouvre l'application d'e-mail favorite de l'utilisateur avec l'adresse régionale adaptée pré-remplie.
 * Si aucun client e-mail n'est installé ou disponible, copie l'adresse dans le presse-papier avec un Toast.
 */
fun openSupportEmail(
    context: Context,
    subject: String = "Support Dogdate - Assistance",
    body: String = "",
    targetEmail: String = com.example.utils.BackgroundEmailHelper.DOGDATE_TECH_SUPPORT_EMAIL
) {
    try {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$targetEmail")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(targetEmail))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            if (body.isNotBlank()) {
                putExtra(Intent.EXTRA_TEXT, body)
            }
        }
        val chooser = Intent.createChooser(intent, "Envoyer un mail au support Dogdate")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    } catch (e: Exception) {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clip = ClipData.newPlainText("Support Dogdate", targetEmail)
            clipboard?.setPrimaryClip(clip)
            Toast.makeText(context, "Adresse copiée : $targetEmail", Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            Toast.makeText(context, "Contact : $targetEmail", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun AiSupportChatDialog(
    contextPage: String, // "LOGIN" or "PROFILE"
    userName: String = "Utilisateur Dogdate",
    userEmail: String = "",
    dogName: String = "",
    senderUserId: String = "",
    userLocality: String = "",
    userLatitude: Double? = null,
    userLongitude: Double? = null,
    onDismiss: () -> Unit,
    onAskAi: suspend (question: String, history: List<SupportChatMessage>) -> String
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var isEmailComposerOpen by remember { mutableStateOf(false) }
    var emailSubject by remember {
        mutableStateOf("Support DogDate (${if (contextPage == "LOGIN") "Connexion" else "Compte & Profil"})")
    }
    var emailBody by remember { mutableStateOf("") }
    var emailContactAddress by remember {
        mutableStateOf(if (userEmail.contains("@") && !userEmail.equals(BackgroundEmailHelper.ADMIN_GMAIL_ACCOUNT, ignoreCase = true)) userEmail else "")
    }

    val welcomeMessage = remember(contextPage) {
        if (contextPage == "LOGIN") {
            "Bonjour ! Je suis l'assistant de support DogDate IA 🐾.\nVous rencontrez un souci pour vous connecter ou créer votre compte ? Posez-moi votre question ou choisissez une suggestion rapide ci-dessous.\n\nSi besoin, vous pouvez également envoyer une demande directe à notre support technique sur dogdate-assistance@netc.fr sans quitter l'application."
        } else {
            "Bonjour ! Je suis l'assistant support DogDate IA 🐕.\nBesoin d'aide pour personnaliser votre profil, ajouter des photos, certifier votre compte maître ou comprendre les balades ? Je suis là pour vous guider !\n\nVous pouvez aussi écrire directement à notre support technique dogdate-assistance@netc.fr (via Gmail API) depuis ce support."
        }
    }

    var messages by remember {
        mutableStateOf(
            listOf(
                SupportChatMessage(
                    id = "msg_welcome",
                    sender = "AI",
                    text = welcomeMessage
                )
            )
        )
    }

    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val quickQuestions = remember(contextPage) {
        if (contextPage == "LOGIN") {
            listOf(
                "✉️ Écrire au support par mail (dogdate-assistance@netc.fr)",
                "🔑 Comment me connecter avec Google ?",
                "📱 Connexion sans compte Google",
                "🛡️ Pourquoi créer un profil DogDate ?",
                "🐶 Comment enregistrer mon chien ?"
            )
        } else {
            listOf(
                "✉️ Écrire au support par mail (dogdate-assistance@netc.fr)",
                "🛡️ Comment devenir 'Maître Certifié' ?",
                "📸 Comment ajouter plusieurs photos ?",
                "⭐ Comment fonctionne l'envoi secret en favoris ?",
                "🌳 Comment planifier une balade et donner un avis ?",
                "🌙 Comment activer le mode sombre ?"
            )
        }
    }

    fun sendMessage(questionText: String) {
        if (questionText.isBlank() || isLoading) return
        val userMsg = SupportChatMessage(
            id = "msg_user_${System.currentTimeMillis()}",
            sender = "USER",
            text = questionText.trim()
        )
        val currentHistory = messages + userMsg
        messages = currentHistory
        inputText = ""
        isLoading = true

        coroutineScope.launch {
            try {
                listState.animateScrollToItem(messages.size - 1)
            } catch (_: Exception) {}

            val aiResponse = onAskAi(questionText.trim(), currentHistory)
            val aiMsg = SupportChatMessage(
                id = "msg_ai_${System.currentTimeMillis()}",
                sender = "AI",
                text = aiResponse
            )
            messages = messages + aiMsg
            isLoading = false
            try {
                listState.animateScrollToItem(messages.size - 1)
            } catch (_: Exception) {}
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .testTag("ai_support_chat_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = DogCoralPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🤖", fontSize = 22.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Assistant Support IA",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color.White.copy(alpha = 0.25f)
                                    ) {
                                        Text(
                                            text = if (contextPage == "LOGIN") "Connexion" else "Profil & Compte",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Support en direct 24/7 • DogDate France",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_ai_support_dialog")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fermer le support",
                                tint = Color.White
                            )
                        }
                    }
                }

                // Dedicated Support Email Banner
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Besoin d'aide humaine ?",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Support technique : dogdate-assistance@netc.fr • API officielle Gmail",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val lastUserMsg = messages.filter { it.sender == "USER" }.lastOrNull()?.text ?: ""
                                if (lastUserMsg.isNotBlank() && emailBody.isBlank()) {
                                    emailBody = lastUserMsg
                                }
                                isEmailComposerOpen = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("support_send_email_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Envoyer un mail",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Chat Messages Body
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages) { message ->
                        val isUser = message.sender == "USER"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            if (!isUser) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(DogCoralLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🤖", fontSize = 16.sp)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            val isWarning = message.text.contains("⚠️")
                            val suggestsEmail = !isUser && (
                                message.text.contains("dogdate-assistance@netc.fr", ignoreCase = true) ||
                                message.text.contains("dogdate@netc.fr", ignoreCase = true) ||
                                message.text.contains("mail", ignoreCase = true) ||
                                message.text.contains("email", ignoreCase = true) ||
                                message.text.contains("ne peux pas", ignoreCase = true) ||
                                message.text.contains("impossible", ignoreCase = true) ||
                                message.text.contains("notre équipe", ignoreCase = true) ||
                                message.text.contains("boîte mail", ignoreCase = true) ||
                                isWarning
                            )

                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 4.dp,
                                    bottomEnd = if (isUser) 4.dp else 16.dp
                                ),
                                color = when {
                                    isUser -> DogCoralPrimary
                                    isWarning -> Color(0xFFFFF3E0)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                border = if (isWarning) androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFF57C00)) else null,
                                modifier = Modifier.widthIn(max = 300.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    if (isWarning) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(bottom = 6.dp)
                                        ) {
                                            Text("⚠️", fontSize = 16.sp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Avertissement : Utilisation hors périmètre",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = Color(0xFFE65100)
                                            )
                                        }
                                    }
                                    Text(
                                        text = message.text,
                                        fontSize = 13.sp,
                                        color = when {
                                            isUser -> Color.White
                                            isWarning -> Color(0xFFBF360C)
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        lineHeight = 18.sp
                                    )

                                    if (suggestsEmail) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = {
                                                val lastUserMsg = messages.filter { it.sender == "USER" }.lastOrNull()?.text ?: ""
                                                if (lastUserMsg.isNotBlank()) {
                                                    emailBody = lastUserMsg
                                                }
                                                isEmailComposerOpen = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("send_email_from_ai_msg_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Email,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = Color.White
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "✉️ Envoyer un mail (dogdate-assistance@netc.fr)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isLoading) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(DogCoralLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🤖", fontSize = 16.sp)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 2.dp,
                                            color = DogCoralPrimary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "L'IA réfléchit...",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Questions Chips
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(quickQuestions) { question ->
                        val isEmailChip = question.startsWith("✉️")
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isEmailChip) DogCoralLight else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            border = if (isEmailChip) androidx.compose.foundation.BorderStroke(1.dp, DogCoralPrimary) else null,
                            modifier = Modifier.clickable {
                                if (isEmailChip) {
                                    val lastUserMsg = messages.filter { it.sender == "USER" }.lastOrNull()?.text ?: ""
                                    if (lastUserMsg.isNotBlank() && emailBody.isBlank()) {
                                        emailBody = lastUserMsg
                                    }
                                    isEmailComposerOpen = true
                                } else {
                                    sendMessage(question)
                                }
                            }
                        ) {
                            Text(
                                text = question,
                                fontSize = 11.sp,
                                fontWeight = if (isEmailChip) FontWeight.Bold else FontWeight.Medium,
                                color = if (isEmailChip) DogCoralPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Input Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Posez votre question...", fontSize = 13.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_support_input"),
                        shape = RoundedCornerShape(20.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DogCoralPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { sendMessage(inputText) },
                        enabled = inputText.isNotBlank() && !isLoading,
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                if (inputText.isNotBlank() && !isLoading) DogCoralPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            )
                            .testTag("ai_support_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Envoyer",
                            tint = if (inputText.isNotBlank() && !isLoading) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    if (isEmailComposerOpen) {
        val resolvedChannel = remember(userLocality, userLatitude, userLongitude) {
            com.example.utils.BackgroundEmailHelper.resolveSupportChannelForLocation(
                locality = userLocality,
                latitude = userLatitude,
                longitude = userLongitude
            )
        }
        val contactSummary = remember(userLocality, userLatitude, userLongitude) {
            com.example.utils.BackgroundEmailHelper.formatSupportContactSummary(
                locality = userLocality,
                latitude = userLatitude,
                longitude = userLongitude
            )
        }
        val effectiveChannel = resolvedChannel ?: com.example.utils.BackgroundEmailHelper.FRANCE_CHANNEL
        AlertDialog(
            onDismissRequest = { isEmailComposerOpen = false },
            title = {
                Text(
                    text = "Envoyer un message au support",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (resolvedChannel != null) {
                            "Votre demande est transmise à ${resolvedChannel.label} (${resolvedChannel.email}) et suivie dans notre messagerie intégrée."
                        } else {
                            "Votre demande est transmise à notre équipe support ($contactSummary) et suivie dans notre messagerie intégrée."
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = emailContactAddress,
                        onValueChange = { emailContactAddress = it },
                        label = { Text("Votre e-mail de réponse") },
                        placeholder = { Text("exemple@mail.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("ai_support_email_reply_input")
                    )
                    OutlinedTextField(
                        value = emailSubject,
                        onValueChange = { emailSubject = it },
                        label = { Text("Objet") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("ai_support_email_subject_input")
                    )
                    OutlinedTextField(
                        value = emailBody,
                        onValueChange = { emailBody = it },
                        label = { Text("Votre message") },
                        placeholder = { Text("Décrivez votre question ou souci...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("ai_support_email_body_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (emailBody.isBlank()) {
                            Toast.makeText(context, "Veuillez rédiger votre message.", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val senderReply = emailContactAddress.trim().ifBlank { userEmail }
                        com.example.utils.BackgroundEmailHelper.sendHumanVerificationRequest(
                            context = context,
                            userName = userName,
                            userEmail = senderReply,
                            dogName = dogName,
                            senderUserId = senderUserId,
                            requestType = "ASSISTANCE_HUMAINE",
                            subject = emailSubject.ifBlank { "Assistance Dogdate" },
                            messageDetails = emailBody.trim(),
                            photoUri = null,
                            showFeedbackToast = true,
                            locality = userLocality,
                            latitude = userLatitude,
                            longitude = userLongitude,
                            targetRecipientEmail = BackgroundEmailHelper.DOGDATE_TECH_SUPPORT_EMAIL
                        )
                        messages = messages + SupportChatMessage(
                            id = "msg_ai_sent_${System.currentTimeMillis()}",
                            sender = "AI",
                            text = "📩 Demande transmise à ${BackgroundEmailHelper.TECH_SUPPORT_CHANNEL.label} (${BackgroundEmailHelper.TECH_SUPPORT_CHANNEL.email}) !\nObjet : $emailSubject"
                        )
                        emailBody = ""
                        isEmailComposerOpen = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DogCoralPrimary),
                    modifier = Modifier.testTag("ai_support_email_submit_button")
                ) {
                    Text("Envoyer à dogdate-assistance@netc.fr", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            openSupportEmail(
                                context = context,
                                subject = emailSubject,
                                body = emailBody
                            )
                        }
                    ) {
                        Text("Appli mail")
                    }
                    TextButton(onClick = { isEmailComposerOpen = false }) {
                        Text("Annuler")
                    }
                }
            }
        )
    }
}
