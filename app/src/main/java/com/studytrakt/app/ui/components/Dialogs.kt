package com.studytrakt.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.studytrakt.app.data.LectureEntity
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.SubjectEntity
import com.studytrakt.app.ui.theme.BgCard
import com.studytrakt.app.ui.theme.BgElevated
import com.studytrakt.app.ui.theme.BgSurface
import com.studytrakt.app.ui.theme.BorderSubtle
import com.studytrakt.app.ui.theme.SubjectPosterPalette
import com.studytrakt.app.ui.theme.TextPrimary
import com.studytrakt.app.ui.theme.TextSecondary
import com.studytrakt.app.ui.theme.TraktRed
import com.studytrakt.app.ui.theme.accentColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectEditorDialog(
    initialSubject: SubjectEntity? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, description: String, teacher: String, semester: String, colorHex: Long) -> Unit
) {
    var name by remember { mutableStateOf(initialSubject?.name ?: "") }
    var description by remember { mutableStateOf(initialSubject?.description ?: "") }
    var teacher by remember { mutableStateOf(initialSubject?.teacherName ?: "") }
    var semester by remember { mutableStateOf(initialSubject?.semester ?: "") }
    var selectedColor by remember {
        mutableLongStateOf(initialSubject?.coverColorHex ?: SubjectPosterPalette.first())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurface,
        title = {
            Text(
                text = if (initialSubject == null) "New Subject" else "Edit Subject",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Subject Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = semester,
                    onValueChange = { semester = it },
                    label = { Text("Semester / Season (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = teacher,
                    onValueChange = { teacher = it },
                    label = { Text("Teacher (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Poster Color",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SubjectPosterPalette.forEach { hex ->
                        val isSelected = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) TextPrimary else BorderSubtle,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, description, teacher, semester, selectedColor) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = TraktRed)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun LectureEditorDialog(
    initialLecture: LectureEntity? = null,
    suggestedNumber: Int = 1,
    onDismiss: () -> Unit,
    onSave: (number: Int, title: String, durationMinutes: Int?) -> Unit
) {
    var numberText by remember {
        mutableStateOf((initialLecture?.number ?: suggestedNumber).toString())
    }
    var title by remember { mutableStateOf(initialLecture?.title ?: "") }
    var durationText by remember {
        mutableStateOf(initialLecture?.durationMinutes?.toString() ?: "")
    }

    val parsedNumber = numberText.toIntOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurface,
        title = {
            Text(
                text = if (initialLecture == null) "Add Lecture" else "Edit Lecture",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = numberText,
                    onValueChange = { numberText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Lecture Number *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Lecture Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Duration in minutes (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val num = parsedNumber ?: suggestedNumber
                    val dur = durationText.toIntOrNull()?.takeIf { it > 0 }
                    onSave(num, title, dur)
                },
                enabled = title.isNotBlank() && parsedNumber != null && parsedNumber > 0,
                colors = ButtonDefaults.buttonColors(containerColor = TraktRed)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurface,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = TraktRed)
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusPickerBottomSheet(
    lecture: LectureEntity,
    onDismiss: () -> Unit,
    onSelectStatus: (LectureStatus) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = BgSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "E${lecture.number.toString().padStart(2, '0')} · ${lecture.title}",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = "Update lecture status (logs a new history event)",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            LectureStatus.entries.forEach { status ->
                val isCurrent = lecture.status == status
                val accent = status.accentColor()
                Surface(
                    onClick = {
                        onSelectStatus(status)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCurrent) accent.copy(alpha = 0.16f) else BgCard,
                    border = BorderStroke(
                        1.dp,
                        if (isCurrent) accent else BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                            )
                            Column {
                                Text(
                                    text = status.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = statusDescription(status),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        if (isCurrent) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BgElevated
                            ) {
                                Text(
                                    text = "Current",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun statusDescription(status: LectureStatus): String = when (status) {
    LectureStatus.PLAN_TO_STUDY -> "Not started yet"
    LectureStatus.WATCHED -> "Attended or watched the lecture"
    LectureStatus.STUDIED -> "Reviewed notes and studied material"
    LectureStatus.COMPLETED -> "Finished studying and understood"
    LectureStatus.REWATCH -> "Needs another review session"
}
