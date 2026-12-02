package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Poem
import com.example.data.PoemBackground
import com.example.ui.components.KavyaFlourishDivider
import com.example.ui.components.PoemArtSurface
import com.example.ui.theme.TiroPoetryFont
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun PoemReaderScreen(
    poem: Poem,
    isPreviewMode: Boolean = false,
    onBack: () -> Unit,
    onToggleFavorite: (() -> Unit)? = null,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val dateFormatter = remember { SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()) }

    var activeBackground by remember(poem.id, poem.backgroundTheme) {
        mutableStateOf(poem.backgroundEnum)
    }
    var fontSizeSp by remember { mutableFloatStateOf(21f) }
    var centeredAlignment by remember { mutableStateOf(true) }

    val scrollState = rememberScrollState()
    val barSurfaceColor = if (activeBackground.isDark) {
        Color(0xB80E1526)
    } else {
        Color(0xD8FFFBF4)
    }
    val barBorderColor = activeBackground.accentColor.copy(alpha = 0.35f)
    val barContentColor = activeBackground.inkColor

    PoemArtSurface(
        background = activeBackground,
        scrimAlpha = if (activeBackground.isDark) 0.78f else 0.72f,
        modifier = modifier
            .fillMaxSize()
            .testTag("poem_reader_screen")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Scrollable Poetry Manuscript Canvas
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(top = 82.dp, bottom = 104.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 620.dp),
                    horizontalAlignment = if (centeredAlignment) Alignment.CenterHorizontally else Alignment.Start
                ) {
                    // Category & Background Label Pill
                    Surface(
                        color = activeBackground.accentColor.copy(alpha = if (activeBackground.isDark) 0.25f else 0.14f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.75.dp, activeBackground.accentColor.copy(alpha = 0.45f)),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = if (isPreviewMode) {
                                "${poem.categoryEnum.hindiLabel}  •  प्रीव्यू"
                            } else {
                                "${poem.categoryEnum.hindiLabel}  •  ${activeBackground.hindiName}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = activeBackground.accentColor,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Poem Title
                    Text(
                        text = poem.title.ifBlank { "शीर्षकहीन कविता" },
                        style = MaterialTheme.typography.displayMedium,
                        color = activeBackground.inkColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    KavyaFlourishDivider(
                        color = activeBackground.accentColor,
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(26.dp))

                    // Reading Body Card (Soft frosted breathing veil behind verses for effortless legibility)
                    Surface(
                        color = if (activeBackground.isDark) {
                            Color(0x4A0B1222)
                        } else {
                            Color(0x5AFFFDF9)
                        },
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(
                            width = 0.75.dp,
                            color = activeBackground.accentColor.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = poem.content,
                            fontFamily = TiroPoetryFont,
                            fontSize = fontSizeSp.sp,
                            lineHeight = (fontSizeSp * 1.78f).sp,
                            color = activeBackground.inkColor,
                            textAlign = if (centeredAlignment) TextAlign.Center else TextAlign.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 26.dp)
                                .testTag("reader_poem_content")
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    KavyaFlourishDivider(
                        color = activeBackground.accentColor.copy(alpha = 0.8f),
                        modifier = Modifier
                            .fillMaxWidth(0.36f)
                            .align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Poet Signature & Date
                    Text(
                        text = "— ${poem.authorName.ifBlank { "काव्य पवन" }}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                        color = activeBackground.secondaryInkColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val dateText = formatPoemDate(poem, dateFormatter)
                    if (dateText.isNotEmpty() && !isPreviewMode) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.labelSmall,
                            color = activeBackground.secondaryInkColor.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Floating Translucent Top Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = barSurfaceColor,
                    border = BorderStroke(1.dp, barBorderColor),
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.reader_back),
                            tint = barContentColor
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = barSurfaceColor,
                    border = BorderStroke(1.dp, barBorderColor),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        if (!isPreviewMode && onToggleFavorite != null) {
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("reader_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (poem.favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = if (poem.favorite) {
                                        stringResource(R.string.reader_favorite_remove)
                                    } else {
                                        stringResource(R.string.reader_favorite_add)
                                    },
                                    tint = if (poem.favorite) Color(0xFFD93848) else barContentColor
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                copyPoemToClipboard(context, poem)
                                onShowMessage(context.getString(R.string.reader_copied_msg))
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("reader_copy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = stringResource(R.string.reader_copy),
                                tint = barContentColor
                            )
                        }

                        IconButton(
                            onClick = { sharePoemText(context, poem) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("reader_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = stringResource(R.string.reader_share),
                                tint = barContentColor
                            )
                        }
                    }
                }
            }

            // Floating Frosted Bottom Comfort Bar (Font Size, Alignment, Ambient Theme)
            Surface(
                shape = RoundedCornerShape(50),
                color = barSurfaceColor,
                border = BorderStroke(1.dp, barBorderColor),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp, start = 20.dp, end = 20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    IconButton(
                        onClick = { fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(16f) },
                        enabled = fontSizeSp > 16f,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reader_font_decrease")
                    ) {
                        Text(
                            text = "अ-",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (fontSizeSp > 16f) barContentColor else barContentColor.copy(alpha = 0.35f)
                        )
                    }

                    Text(
                        text = "${fontSizeSp.toInt()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = activeBackground.accentColor
                    )

                    IconButton(
                        onClick = { fontSizeSp = (fontSizeSp + 2f).coerceAtMost(28f) },
                        enabled = fontSizeSp < 28f,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reader_font_increase")
                    ) {
                        Text(
                            text = "अ+",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (fontSizeSp < 28f) barContentColor else barContentColor.copy(alpha = 0.35f)
                        )
                    }

                    IconButton(
                        onClick = { centeredAlignment = !centeredAlignment },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reader_align_button")
                    ) {
                        Icon(
                            imageVector = if (centeredAlignment) {
                                Icons.Filled.FormatAlignCenter
                            } else {
                                Icons.AutoMirrored.Filled.FormatAlignLeft
                            },
                            contentDescription = stringResource(R.string.reader_align_toggle),
                            tint = barContentColor
                        )
                    }

                    IconButton(
                        onClick = {
                            val allThemes = PoemBackground.entries
                            val nextIdx = (allThemes.indexOf(activeBackground) + 1) % allThemes.size
                            activeBackground = allThemes[nextIdx]
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reader_theme_cycle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = stringResource(R.string.reader_theme_switch),
                            tint = activeBackground.accentColor
                        )
                    }
                }
            }
        }
    }
}

private fun formatShareText(poem: Poem): String = buildString {
    append(poem.title)
    append("\n\n")
    append(poem.content)
    append("\n\n— ")
    append(poem.authorName.ifBlank { "काव्य पवन" })
    append("\n(काव्य पवन)")
}

private fun copyPoemToClipboard(context: Context, poem: Poem) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val clip = ClipData.newPlainText(poem.title, formatShareText(poem))
    clipboard?.setPrimaryClip(clip)
}

private fun sharePoemText(context: Context, poem: Poem) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, poem.title)
        putExtra(Intent.EXTRA_TEXT, formatShareText(poem))
    }
    val chooser = Intent.createChooser(sendIntent, context.getString(R.string.reader_share_chooser))
    context.startActivity(chooser)
}
