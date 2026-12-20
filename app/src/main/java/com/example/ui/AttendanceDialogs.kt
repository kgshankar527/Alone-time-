package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CompanyProfile
import com.example.data.ConflictChoice
import com.example.data.PendingRestore
import com.example.data.Worker
import com.example.ui.theme.ActionDeleteRed
import com.example.ui.theme.BrandRose
import com.example.ui.theme.InkDark
import com.example.ui.theme.MutedText

@Composable
fun WorkerEditorDialog(
    existing: Worker?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, card: String, address: String) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var card by remember { mutableStateOf(existing?.card.orEmpty()) }
    var address by remember { mutableStateOf(existing?.address.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "नया वर्कर जोड़ें" else "वर्कर विवरण बदलें",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 120) name = it },
                    label = { Text("वर्कर का नाम (Worker Name)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("worker_name_input")
                )
                OutlinedTextField(
                    value = card,
                    onValueChange = { if (it.length <= 60) card = it },
                    label = { Text("Card No. / ID") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("worker_card_input")
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { if (it.length <= 240) address = it },
                    label = { Text("वर्कर का पता (Address)") },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("worker_addr_input")
                )
            }
        },
        confirmButton = {
            RaisedPillButton(
                label = stringResource(R.string.btn_save),
                bgColor = MaterialTheme.colorScheme.primary,
                visualHeight = 34.dp,
                fontSize = 11.sp,
                onClick = { onConfirm(name, card, address) },
                modifier = Modifier
                    .width(96.dp)
                    .testTag("worker_save_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}

@Composable
fun CompanyEditorDialog(
    profile: CompanyProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, addr: String, authSign: String, workerSignLabel: String, authSignLabel: String) -> Unit
) {
    var name by remember { mutableStateOf(profile.companyName) }
    var addr by remember { mutableStateOf(profile.companyAddr) }
    var authSign by remember { mutableStateOf(profile.authSign) }
    var workerSignLabel by remember { mutableStateOf(profile.workerSignLabel) }
    var authSignLabel by remember { mutableStateOf(profile.authSignLabel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("कंपनी विवरण बदलें", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 120) name = it },
                    label = { Text("कंपनी का नाम") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("company_name_input")
                )
                OutlinedTextField(
                    value = addr,
                    onValueChange = { if (it.length <= 240) addr = it },
                    label = { Text("कंपनी का पता") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = authSign,
                    onValueChange = { if (it.length <= 100) authSign = it },
                    label = { Text("Authorized Signature") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = workerSignLabel,
                    onValueChange = { if (it.length <= 60) workerSignLabel = it },
                    label = { Text("Worker Signature Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = authSignLabel,
                    onValueChange = { if (it.length <= 60) authSignLabel = it },
                    label = { Text("Authorized Signature Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            RaisedPillButton(
                label = stringResource(R.string.btn_save),
                bgColor = MaterialTheme.colorScheme.primary,
                visualHeight = 34.dp,
                fontSize = 11.sp,
                onClick = { onSave(name, addr, authSign, workerSignLabel, authSignLabel) },
                modifier = Modifier
                    .width(96.dp)
                    .testTag("company_save_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}

@Composable
fun SignatureEditorDialog(
    title: String,
    initialValue: String,
    labelHint: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 100) text = it },
                label = { Text(labelHint) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            RaisedPillButton(
                label = stringResource(R.string.btn_save),
                bgColor = MaterialTheme.colorScheme.primary,
                visualHeight = 34.dp,
                fontSize = 11.sp,
                onClick = { onSave(text) },
                modifier = Modifier.width(96.dp)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmText: String,
    isDestructive: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            RaisedPillButton(
                label = confirmText,
                bgColor = if (isDestructive) ActionDeleteRed else MaterialTheme.colorScheme.primary,
                visualHeight = 34.dp,
                fontSize = 11.sp,
                onClick = onConfirm,
                modifier = Modifier.width(104.dp)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}

@Composable
fun ConflictResolutionDialog(
    pending: PendingRestore,
    onChoiceChange: (key: String, choice: ConflictChoice) -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "☁️ ${stringResource(R.string.conflict_title)}",
                color = BrandRose,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "${pending.sourceLabel} में ${pending.conflicts.size} जगह अंतर मिला। प्रत्येक के लिए चुनें:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText
                )
                Spacer(modifier = Modifier.height(10.dp))
                pending.conflicts.forEach { item ->
                    HorizontalDivider()
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        ConflictRadioRow(
                            selected = item.choice == ConflictChoice.KEEP_CURRENT,
                            label = "वर्तमान रखें: ${item.currentSummary}",
                            onClick = { onChoiceChange(item.key, ConflictChoice.KEEP_CURRENT) }
                        )
                        ConflictRadioRow(
                            selected = item.choice == ConflictChoice.USE_INCOMING,
                            label = "${pending.sourceLabel} लें: ${item.incomingSummary}",
                            onClick = { onChoiceChange(item.key, ConflictChoice.USE_INCOMING) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            RaisedPillButton(
                label = stringResource(R.string.conflict_apply),
                bgColor = BrandRose,
                visualHeight = 36.dp,
                fontSize = 10.5.sp,
                onClick = onApply,
                modifier = Modifier
                    .width(156.dp)
                    .testTag("conflict_apply_button")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}

@Composable
private fun ConflictRadioRow(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(6.dp),
        color = if (selected) BrandRose.copy(alpha = 0.08f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, BrandRose.copy(alpha = 0.35f)) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = InkDark
            )
        }
    }
}
