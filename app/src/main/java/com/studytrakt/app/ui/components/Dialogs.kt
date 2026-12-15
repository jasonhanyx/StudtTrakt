package com.studytrakt.app.ui.components

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.studytrakt.app.data.LectureEntity
import com.studytrakt.app.data.LectureStatus
import com.studytrakt.app.data.SeasonEntity
import com.studytrakt.app.data.SourceLinkEntity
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
import kotlin.math.roundToInt

@Composable
fun ImagePickerField(
    label: String,
    value: String?,
    fallbackColor: Color = TraktRed,
    showPreview: Boolean = false,
    onValueChange: (String?) -> Unit
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            onValueChange(uri.toString())
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        if (showPreview && !value.isNullOrBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.size(width = 64.dp, height = 92.dp)
                ) {
                    TraktAsyncImage(
                        imageUri = value,
                        fallbackColor = fallbackColor,
                        contentDescription = "Poster preview",
                        targetWidthPx = 220,
                        targetHeightPx = 320,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { launcher.launch(arrayOf("image/*")) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Replace")
                    }
                    TextButton(onClick = { onValueChange(null) }) {
                        Text("Remove", color = TraktRed)
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = value ?: "",
                onValueChange = { onValueChange(it.ifBlank { null }) },
                placeholder = { Text("Image URL or pick from device") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                trailingIcon = {
                    if (!value.isNullOrBlank()) {
                        IconButton(onClick = { onValueChange(null) }) {
                            Icon(Icons.Default.Close, contentDescription = "Remove image")
                        }
                    }
                }
            )
            OutlinedButton(
                onClick = { launcher.launch(arrayOf("image/*")) },
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Image, contentDescription = "Pick image", modifier = Modifier.size(18.dp))
            }
        }
    }
}

/**
 * Simplified New Subject dialog: ONLY Subject Name (required), Poster Image, and Accent Color.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddSubjectDialog(
    initialSubject: SubjectEntity? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, posterUri: String?, colorHex: Long) -> Unit
) {
    var name by remember { mutableStateOf(initialSubject?.name ?: "") }
    var posterUri by remember { mutableStateOf(initialSubject?.posterUri) }
    var selectedColor by remember {
        mutableLongStateOf(initialSubject?.coverColorHex ?: SubjectPosterPalette.first())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurface.copy(alpha = 0.95f),
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = if (initialSubject == null) "New Subject" else "Edit Subject",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Subject Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ImagePickerField(
                    label = "Poster Image (optional)",
                    value = posterUri,
                    fallbackColor = Color(selectedColor),
                    showPreview = true,
                    onValueChange = { posterUri = it }
                )
                Text(
                    text = "Accent Color",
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
                                .size(30.dp)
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
                onClick = { onSave(name, posterUri, selectedColor) },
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectMetadataDialog(
    subject: SubjectEntity,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        description: String,
        teacher: String,
        assistant: String,
        department: String,
        semester: String,
        colorHex: Long
    ) -> Unit
) {
    var name by remember { mutableStateOf(subject.name) }
    var description by remember { mutableStateOf(subject.description) }
    var teacher by remember { mutableStateOf(subject.teacherName) }
    var assistant by remember { mutableStateOf(subject.assistantName) }
    var department by remember { mutableStateOf(subject.department) }
    var semester by remember { mutableStateOf(subject.semester) }
    var selectedColor by remember { mutableLongStateOf(subject.coverColorHex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurface.copy(alpha = 0.95f),
        shape = RoundedCornerShape(28.dp),
        title = { Text("Edit Subject Details", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Subject Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = teacher,
                    onValueChange = { teacher = it },
                    label = { Text("Doctor / Instructor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = assistant,
                    onValueChange = { assistant = it },
                    label = { Text("Assistant / TA") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Department / Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = semester,
                    onValueChange = { semester = it },
                    label = { Text("Academic Year / Semester") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Overview") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Accent Color", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SubjectPosterPalette.forEach { hex ->
                        val isSelected = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(28.dp)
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
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, description, teacher, assistant, department, semester, selectedColor) },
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
fun SubjectPosterDialog(
    initialPosterUri: String?,
    fallbackColor: Color,
    onDismiss: () -> Unit,
    onSave: (String?) -> Unit
) {
    var posterUri by remember { mutableStateOf(initialPosterUri) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurface.copy(alpha = 0.95f),
        shape = RoundedCornerShape(28.dp),
        title = { Text("Subject Poster", style = MaterialTheme.typography.titleLarge) },
        text = {
            ImagePickerField(
                label = "Used for both Poster and Backdrop",
                value = posterUri,
                fallbackColor = fallbackColor,
                showPreview = true,
                onValueChange = { posterUri = it }
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(posterUri) },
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
fun MoveTargetDialog(
    title: String,
    targets: List<Pair<Long, String>>,
    onDismiss: () -> Unit,
    onSelectTarget: (Long) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurface.copy(alpha = 0.95f),
        shape = RoundedCornerShape(28.dp),
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            if (targets.isEmpty()) {
                Text("No destination targets available.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    targets.forEach { (id, label) ->
                        Surface(
                            onClick = { onSelectTarget(id) },
                            shape = RoundedCornerShape(12.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun SeasonEditorDialog(
    initialSeason: SeasonEntity? = null,
    suggestedNumber: Int = 1,
    onDismiss: () -> Unit,
    onSave: (number: Int, title: String, description: String, posterUri: String?) -> Unit
) {
    var numberText by remember { mutableStateOf((initialSeason?.number ?: suggestedNumber).toString()) }
    var title by remember { mutableStateOf(initialSeason?.title ?: "Season $suggestedNumber") }
    var description by remember { mutableStateOf(initialSeason?.description ?: "") }
    var posterUri by remember { mutableStateOf(initialSeason?.posterUri) }
    val parsedNum = numberText.toIntOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurface.copy(alpha = 0.95f),
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = if (initialSeason == null) "New Season" else "Edit Season",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = numberText,
                    onValueChange = { numberText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Season Number *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Season Title *") },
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
                ImagePickerField(
                    label = "Season Poster (optional)",
                    value = posterUri,
                    showPreview = true,
                    onValueChange = { posterUri = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(parsedNum ?: suggestedNumber, title, description, posterUri) },
                enabled = title.isNotBlank() && parsedNum != null && parsedNum > 0,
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
    onSave: (
        number: Int,
        title: String,
        durationMinutes: Int?,
        overview: String,
        instructor: String,
        assistant: String,
        thumbnailUri: String?,
        attachmentNote: String
    ) -> Unit
) {
    var numberText by remember {
        mutableStateOf((initialLecture?.number ?: suggestedNumber).toString())
    }
    var title by remember { mutableStateOf(initialLecture?.title ?: "") }
    var durationText by remember {
        mutableStateOf(initialLecture?.durationMinutes?.toString() ?: "")
    }
    var overview by remember { mutableStateOf(initialLecture?.overview ?: "") }
    var instructor by remember { mutableStateOf(initialLecture?.instructorName ?: "") }
    var assistant by remember { mutableStateOf(initialLecture?.assistantName ?: "") }
    var thumbnailUri by remember { mutableStateOf(initialLecture?.thumbnailUri) }
    var attachmentNote by remember { mutableStateOf(initialLecture?.attachmentNote ?: "") }

    val parsedNumber = numberText.toIntOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurface.copy(alpha = 0.95f),
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = if (initialLecture == null) "Add Episode" else "Edit Episode",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = numberText,
                    onValueChange = { numberText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Episode Number *") },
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
                OutlinedTextField(
                    value = overview,
                    onValueChange = { overview = it },
                    label = { Text("Overview (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = instructor,
                    onValueChange = { instructor = it },
                    label = { Text("Doctor / Instructor (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = assistant,
                    onValueChange = { assistant = it },
                    label = { Text("Assistant / TA (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ImagePickerField(
                    label = "Episode Thumbnail (optional)",
                    value = thumbnailUri,
                    onValueChange = { thumbnailUri = it }
                )
                OutlinedTextField(
                    value = attachmentNote,
                    onValueChange = { attachmentNote = it },
                    label = { Text("Attachment / File ref (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val num = parsedNumber ?: suggestedNumber
                    val dur = durationText.toIntOrNull()?.takeIf { it > 0 }
                    onSave(num, title, dur, overview, instructor, assistant, thumbnailUri, attachmentNote)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SourceLinkEditorDialog(
    initialLink: SourceLinkEntity? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, url: String, kind: String) -> Unit
) {
    var title by remember { mutableStateOf(initialLink?.title ?: "") }
    var url by remember { mutableStateOf(initialLink?.url ?: "") }
    var kind by remember { mutableStateOf(initialLink?.kind ?: "VIDEO") }
    val kinds = listOf("VIDEO", "PDF", "SLIDES", "WEB", "LINK")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurface.copy(alpha = 0.95f),
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = if (initialLink == null) "Add Source Link" else "Edit Source Link",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (e.g. Lecture Video, Slides) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL *") },
                    placeholder = { Text("https://...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Type", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    kinds.forEach { k ->
                        FilterChip(
                            selected = kind == k,
                            onClick = { kind = k },
                            label = { Text(k) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, url, kind) },
                enabled = title.isNotBlank() && url.isNotBlank(),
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
fun RatingAndNotesDialog(
    title: String,
    initialRating: Float?,
    initialNotes: String,
    onDismiss: () -> Unit,
    onSave: (rating: Float?, notes: String) -> Unit
) {
    var hasRating by remember { mutableStateOf(initialRating != null) }
    var sliderValue by remember { mutableFloatStateOf(initialRating ?: 8f) }
    var notes by remember { mutableStateOf(initialNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgSurface.copy(alpha = 0.95f),
        shape = RoundedCornerShape(28.dp),
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hasRating) "Rating: ${(sliderValue * 2).roundToInt() / 2f} / 10" else "Unrated",
                        style = MaterialTheme.typography.titleMedium
                    )
                    TextButton(onClick = { hasRating = !hasRating }) {
                        Text(if (hasRating) "Clear" else "Set Rating")
                    }
                }
                if (hasRating) {
                    Slider(
                        value = sliderValue,
                        onValueChange = { sliderValue = it },
                        valueRange = 0f..10f,
                        steps = 19,
                        colors = SliderDefaults.colors(thumbColor = TraktRed, activeTrackColor = TraktRed)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Personal Notes") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalRating = if (hasRating) (sliderValue * 2).roundToInt() / 2f else null
                    onSave(finalRating, notes)
                },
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
        containerColor = BgSurface.copy(alpha = 0.95f),
        shape = RoundedCornerShape(28.dp),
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
    val orderedStatuses = listOf(
        LectureStatus.UP_TO,
        LectureStatus.DONE,
        LectureStatus.CANCELED,
        LectureStatus.NOT_STARTED
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = BgSurface.copy(alpha = 0.96f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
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
                text = "Select lecture status",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            orderedStatuses.forEach { status ->
                val isCurrent = lecture.status == status
                val accent = status.accentColor()
                Surface(
                    onClick = {
                        onSelectStatus(status)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCurrent) accent.copy(alpha = 0.16f) else BgCard,
                    border = BorderStroke(1.dp, if (isCurrent) accent else BorderSubtle),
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
                            Surface(shape = RoundedCornerShape(6.dp), color = BgElevated) {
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
    LectureStatus.UP_TO -> "Latest reached point (moves subject UP TO marker)"
    LectureStatus.DONE -> "Studied and completed"
    LectureStatus.CANCELED -> "Excluded from syllabus and completion math"
    LectureStatus.NOT_STARTED -> "Reset to unstarted"
}
