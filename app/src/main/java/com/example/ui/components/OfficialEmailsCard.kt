package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utils.BackgroundEmailHelper

private fun iconForOfficialEmail(email: String, isNoReply: Boolean): ImageVector {
    return when {
        isNoReply -> Icons.Outlined.Lock
        email.equals(BackgroundEmailHelper.DOGDATE_TECH_SUPPORT_EMAIL, ignoreCase = true) -> Icons.Outlined.SupportAgent
        email.equals(BackgroundEmailHelper.DOGDATE_PRO_EMAIL, ignoreCase = true) -> Icons.Outlined.BusinessCenter
        email.equals(BackgroundEmailHelper.DOGDATE_RENNES_EMAIL, ignoreCase = true) -> Icons.Outlined.LocationOn
        email.equals(BackgroundEmailHelper.DOGDATE_FRANCE_EMAIL, ignoreCase = true) -> Icons.Outlined.Map
        else -> Icons.Outlined.Email
    }
}

@Composable
fun OfficialEmailsDirectoryList(
    modifier: Modifier = Modifier,
    title: String = "Adresses e-mail officielles",
    includeNoReply: Boolean = true,
    showDividers: Boolean = true
) {
    val context = LocalContext.current
    val entries = if (includeNoReply) {
        BackgroundEmailHelper.OFFICIAL_EMAIL_DIRECTORY
    } else {
        BackgroundEmailHelper.OFFICIAL_EMAIL_DIRECTORY.filterNot { it.isNoReply }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("official_emails_directory_card")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.size(6.dp))
            entries.forEachIndexed { index, entry ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (!entry.isNoReply) {
                                Modifier.clickable {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    clipboard?.setPrimaryClip(ClipData.newPlainText("DogDate email", entry.email))
                                    Toast.makeText(context, "Adresse copiée : ${entry.email}", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Modifier
                            }
                        )
                        .heightIn(min = 48.dp)
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                        .testTag("official_email_row_${entry.email.substringBefore('@')}")
                ) {
                    Icon(
                        imageVector = iconForOfficialEmail(entry.email, entry.isNoReply),
                        contentDescription = entry.label,
                        tint = if (entry.isNoReply) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = entry.label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = entry.email,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                color = if (entry.isNoReply) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                            )
                            if (entry.isNoReply) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "Automatique",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = entry.description,
                            fontSize = 10.sp,
                            lineHeight = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!entry.isNoReply) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copier ${entry.email}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                if (showDividers && index < entries.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                }
            }
        }
    }
}
