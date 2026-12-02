package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Poem
import com.example.data.PoemBackground
import com.example.data.PoemCategory
import com.example.data.PoemRepository
import com.example.ui.components.KavyaFlourishDivider
import com.example.ui.components.PoemArtSurface
import com.example.ui.theme.AntiqueGoldAccent
import com.example.ui.theme.RoyalMaroonDeep
import com.example.ui.theme.TiroPoetryFont
import com.example.viewmodel.RachnakarDraftState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun RachnakarScreen(
    isUnlocked: Boolean,
    poems: List<Poem>,
    draftState: RachnakarDraftState,
    onVerifyPasscode: (String) -> Boolean,
    onLock: () -> Unit,
    onTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onCategoryChange: (PoemCategory) -> Unit,
    onBackgroundChange: (PoemBackground) -> Unit,
    onSavePoem: () -> Unit,
    onPreviewDraft: () -> Unit,
    onCancelEdit: () -> Unit,
    onEditPoem: (Poem) -> Unit,
    onDeletePoem: (Poem) -> Unit,
    onReadPoem: (Poem) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = isUnlocked,
        label = "rachnakar_lock_transition",
        modifier = modifier.fillMaxSize()
    ) { unlocked ->
        if (!unlocked) {
            RachnakarPasscodeGate(
                onVerifyPasscode = onVerifyPasscode
            )
        } else {
            RachnakarStudio(
                poems = poems,
                draftState = draftState,
                onLock = onLock,
                onTitleChange = onTitleChange,
                onAuthorChange = onAuthorChange,
                onContentChange = onContentChange,
                onCategoryChange = onCategoryChange,
                onBackgroundChange = onBackgroundChange,
                onSavePoem = onSavePoem,
                onPreviewDraft = onPreviewDraft,
                onCancelEdit = onCancelEdit,
                onEditPoem = onEditPoem,
                onDeletePoem = onDeletePoem,
                onReadPoem = onReadPoem
            )
        }
    }
}

@Composable
private fun RachnakarPasscodeGate(
    onVerifyPasscode: (String) -> Boolean
) {
    var enteredPin by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    fun submitPin(code: String) {
        if (onVerifyPasscode(code)) {
            showError = false
            enteredPin = ""
        } else {
            showError = true
            enteredPin = ""
        }
    }

    fun appendDigit(digit: String) {
        if (enteredPin.length < 6) {
            showError = false
            val updated = enteredPin + digit
            enteredPin = updated
            if (updated.length == 6) {
                submitPin(updated)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            border = BorderStroke(1.2.dp, AntiqueGoldAccent.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .testTag("rachnakar_lock_card")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                RoyalMaroonDeep,
                                Color(0xFF330C18),
                                Color(0xFF220710)
                            )
                        )
                    )
                    .padding(horizontal = 22.dp, vertical = 28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AntiqueGoldAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.5.dp, AntiqueGoldAccent),
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = stringResource(R.string.rachnakar_title),
                                tint = AntiqueGoldAccent,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.rachnakar_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFFFFF6E8)
                    )

                    Text(
                        text = stringResource(R.string.rachnakar_locked_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = AntiqueGoldAccent
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.rachnakar_locked_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFEBD9C5),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // 6-Dot PIN Indicator
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.testTag("rachnakar_pin_dots")
                    ) {
                        repeat(6) { index ->
                            val filled = index < enteredPin.length
                            Surface(
                                shape = CircleShape,
                                color = if (filled) AntiqueGoldAccent else Color.Transparent,
                                border = BorderStroke(
                                    width = 1.5.dp,
                                    color = if (showError) Color(0xFFFF8A8A) else AntiqueGoldAccent
                                ),
                                modifier = Modifier.size(18.dp)
                            ) {}
                        }
                    }

                    if (showError) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            color = Color(0x40FF5252),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFFF8A8A))
                        ) {
                            Text(
                                text = stringResource(R.string.rachnakar_wrong_pin),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFD8D8),
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("rachnakar_pin_error")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Tactile Numeric Keypad (1-9, C, 0, Backspace)
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9")
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        rows.forEach { rowDigits ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                rowDigits.forEach { digit ->
                                    KeypadDigitButton(
                                        label = digit,
                                        onClick = { appendDigit(digit) },
                                        modifier = Modifier.testTag("pin_key_$digit")
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Clear Button
                            Surface(
                                shape = CircleShape,
                                color = Color(0x22FFFFFF),
                                border = BorderStroke(1.dp, AntiqueGoldAccent.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        enteredPin = ""
                                        showError = false
                                    }
                                    .testTag("pin_key_clear")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = stringResource(R.string.cd_clear_pin),
                                        tint = Color(0xFFFFE5B8),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            KeypadDigitButton(
                                label = "0",
                                onClick = { appendDigit("0") },
                                modifier = Modifier.testTag("pin_key_0")
                            )

                            // Backspace Button
                            Surface(
                                shape = CircleShape,
                                color = Color(0x22FFFFFF),
                                border = BorderStroke(1.dp, AntiqueGoldAccent.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        if (enteredPin.isNotEmpty()) {
                                            enteredPin = enteredPin.dropLast(1)
                                            showError = false
                                        }
                                    }
                                    .testTag("pin_key_backspace")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = stringResource(R.string.cd_backspace),
                                        tint = Color(0xFFFFE5B8),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { submitPin(enteredPin) },
                        enabled = enteredPin.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueGoldAccent,
                            contentColor = RoyalMaroonDeep
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("rachnakar_unlock_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LockOpen,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.rachnakar_unlock_btn),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadDigitButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = Color(0x26FFFFFF),
        border = BorderStroke(1.dp, AntiqueGoldAccent.copy(alpha = 0.45f)),
        modifier = modifier
            .size(64.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFFFF8EC)
            )
        }
    }
}

@Composable
private fun RachnakarStudio(
    poems: List<Poem>,
    draftState: RachnakarDraftState,
    onLock: () -> Unit,
    onTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onCategoryChange: (PoemCategory) -> Unit,
    onBackgroundChange: (PoemBackground) -> Unit,
    onSavePoem: () -> Unit,
    onPreviewDraft: () -> Unit,
    onCancelEdit: () -> Unit,
    onEditPoem: (Poem) -> Unit,
    onDeletePoem: (Poem) -> Unit,
    onReadPoem: (Poem) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var poemPendingDelete by remember { mutableStateOf<Poem?>(null) }
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    if (poemPendingDelete != null) {
        val target = poemPendingDelete!!
        AlertDialog(
            onDismissRequest = { poemPendingDelete = null },
            title = { Text(stringResource(R.string.rachnakar_delete_title)) },
            text = { Text(stringResource(R.string.rachnakar_delete_msg, target.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePoem(target)
                        poemPendingDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_poem_button")
                ) {
                    Text(
                        text = stringResource(R.string.rachnakar_delete_action),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { poemPendingDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("rachnakar_studio")
    ) {
        // Studio Header with Lock Control
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(R.string.rachnakar_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LockOpen,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.rachnakar_unlocked_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            OutlinedButton(
                onClick = onLock,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("rachnakar_lock_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.rachnakar_lock_btn))
            }
        }

        // Compose vs Manage Switcher
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp)
        ) {
            SegmentedButton(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("rachnakar_tab_compose")
            ) {
                Text(
                    text = if (draftState.editingPoemId != null) {
                        stringResource(R.string.rachnakar_tab_edit_mode)
                    } else {
                        stringResource(R.string.rachnakar_tab_write)
                    }
                )
            }
            SegmentedButton(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("rachnakar_tab_manage")
            ) {
                Text(stringResource(R.string.rachnakar_tab_manage, poems.size))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (selectedTab == 0) {
            PoemComposerForm(
                draftState = draftState,
                onTitleChange = onTitleChange,
                onAuthorChange = onAuthorChange,
                onContentChange = onContentChange,
                onCategoryChange = onCategoryChange,
                onBackgroundChange = onBackgroundChange,
                onSavePoem = onSavePoem,
                onPreviewDraft = onPreviewDraft,
                onCancelEdit = onCancelEdit
            )
        } else {
            ManagePoemsList(
                poems = poems,
                dateFormatter = dateFormatter,
                onReadPoem = onReadPoem,
                onEditPoem = { poem ->
                    onEditPoem(poem)
                    selectedTab = 0
                },
                onRequestDelete = { poem -> poemPendingDelete = poem }
            )
        }
    }
}

@Composable
private fun PoemComposerForm(
    draftState: RachnakarDraftState,
    onTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onCategoryChange: (PoemCategory) -> Unit,
    onBackgroundChange: (PoemBackground) -> Unit,
    onSavePoem: () -> Unit,
    onPreviewDraft: () -> Unit,
    onCancelEdit: () -> Unit
) {
    val activeBg = draftState.background

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (draftState.editingPoemId != null) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.rachnakar_tab_edit_mode),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    TextButton(
                        onClick = onCancelEdit,
                        modifier = Modifier.testTag("rachnakar_cancel_edit_button")
                    ) {
                        Text(stringResource(R.string.rachnakar_cancel_edit))
                    }
                }
            }
        }

        // Title Input
        OutlinedTextField(
            value = draftState.title,
            onValueChange = onTitleChange,
            label = { Text(stringResource(R.string.rachnakar_field_title)) },
            placeholder = { Text(stringResource(R.string.rachnakar_field_title_hint)) },
            supportingText = {
                Text("${draftState.title.length}/${PoemRepository.MAX_TITLE_LENGTH}")
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("poem_title_input")
        )

        // Poet / Author Input
        OutlinedTextField(
            value = draftState.authorName,
            onValueChange = onAuthorChange,
            label = { Text(stringResource(R.string.rachnakar_field_author)) },
            placeholder = { Text(stringResource(R.string.rachnakar_field_author_hint)) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("poem_author_input")
        )

        // Category / Mood Selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.rachnakar_field_category),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PoemCategory.entries, key = { it.key }) { cat ->
                    val selected = draftState.category == cat
                    FilterChip(
                        selected = selected,
                        onClick = { onCategoryChange(cat) },
                        label = { Text(cat.hindiLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("composer_cat_${cat.key}")
                    )
                }
            }
        }

        // Visual Artistic Background Picker
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.rachnakar_field_background),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(PoemBackground.entries, key = { it.key }) { bg ->
                    val selected = draftState.background == bg
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = if (selected) 5.dp else 1.dp
                        ),
                        modifier = Modifier
                            .width(106.dp)
                            .height(114.dp)
                            .clickable { onBackgroundChange(bg) }
                            .testTag("composer_bg_${bg.key}")
                    ) {
                        PoemArtSurface(
                            background = bg,
                            scrimAlpha = 0.72f,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                if (selected) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .align(Alignment.TopEnd)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    color = if (bg.isDark) Color(0x990C1322) else Color(0xB8FFFDF8),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                ) {
                                    Text(
                                        text = bg.hindiName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = bg.inkColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Artistic Poetry Writing Canvas
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.rachnakar_field_content),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                val lineCount = remember(draftState.content) {
                    if (draftState.content.isBlank()) 0 else draftState.content.lines().count { it.isNotBlank() }
                }
                Text(
                    text = "$lineCount पंक्तियाँ",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, activeBg.accentColor.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PoemArtSurface(
                    background = activeBg,
                    scrimAlpha = 0.92f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        KavyaFlourishDivider(
                            color = activeBg.accentColor.copy(alpha = 0.7f),
                            modifier = Modifier
                                .fillMaxWidth(0.42f)
                                .align(Alignment.CenterHorizontally)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = draftState.content,
                            onValueChange = onContentChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.rachnakar_field_content_hint),
                                    color = activeBg.secondaryInkColor.copy(alpha = 0.7f),
                                    fontFamily = TiroPoetryFont,
                                    fontSize = 18.sp
                                )
                            },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = TiroPoetryFont,
                                fontSize = 19.sp,
                                lineHeight = 32.sp,
                                color = activeBg.inkColor
                            ),
                            minLines = 7,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedBorderColor = activeBg.accentColor.copy(alpha = 0.6f),
                                unfocusedBorderColor = activeBg.accentColor.copy(alpha = 0.25f),
                                cursorColor = activeBg.accentColor
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("poem_content_input")
                        )
                    }
                }
            }
        }

        // Action Buttons (Preview + Save)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onPreviewDraft,
                enabled = draftState.title.isNotBlank() || draftState.content.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(0.42f)
                    .height(54.dp)
                    .testTag("preview_poem_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("प्रीव्यू")
            }

            Button(
                onClick = onSavePoem,
                enabled = !draftState.isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(0.58f)
                    .height(54.dp)
                    .testTag("save_poem_button")
            ) {
                if (draftState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (draftState.editingPoemId != null) {
                            stringResource(R.string.rachnakar_update_btn)
                        } else {
                            stringResource(R.string.rachnakar_save_btn)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ManagePoemsList(
    poems: List<Poem>,
    dateFormatter: SimpleDateFormat,
    onReadPoem: (Poem) -> Unit,
    onEditPoem: (Poem) -> Unit,
    onRequestDelete: (Poem) -> Unit
) {
    if (poems.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.kavita_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("rachnakar_manage_list")
    ) {
        items(poems, key = { it.id }) { poem ->
            val bg = poem.backgroundEnum
            Card(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, bg.accentColor.copy(alpha = 0.3f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PoemArtSurface(
                    background = bg,
                    scrimAlpha = 0.96f,
                    showOrnamentalArcs = false,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onReadPoem(poem) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = poem.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = bg.inkColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${poem.categoryEnum.hindiLabel} • ${bg.hindiName} • ${formatPoemDate(poem, dateFormatter)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = bg.secondaryInkColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onEditPoem(poem) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("edit_poem_${poem.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = stringResource(R.string.rachnakar_edit_action),
                                    tint = bg.accentColor
                                )
                            }
                            IconButton(
                                onClick = { onRequestDelete(poem) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("delete_poem_${poem.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = stringResource(R.string.rachnakar_delete_action),
                                    tint = if (bg.isDark) Color(0xFFFF9B9B) else Color(0xFFB3261E)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
