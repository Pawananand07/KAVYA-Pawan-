package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Poem
import com.example.data.PoemCategory
import com.example.ui.components.KavyaFlourishDivider
import com.example.ui.components.PoemArtSurface
import com.example.ui.theme.AntiqueGoldAccent
import com.example.ui.theme.RoyalMaroonDeep
import com.example.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun KavitaScreen(
    poemsState: UiState<List<Poem>>,
    filteredPoems: List<Poem>,
    selectedCategoryKey: String?,
    showFavoritesOnly: Boolean,
    onSelectCategory: (String?) -> Unit,
    onSelectFavorites: () -> Unit,
    onOpenPoem: (Poem) -> Unit,
    onToggleFavorite: (Poem) -> Unit,
    onGoToRachnakar: () -> Unit,
    onSignOutRequested: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allPoems = (poemsState as? UiState.Success)?.data.orEmpty()
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 680.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("kavita_list"),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Literary Brand Header
            item(key = "header") {
                KavyaBrandHeader(
                    totalCount = allPoems.size,
                    onSignOutRequested = onSignOutRequested
                )
            }

            // Category & Favorites Filter Row
            if (allPoems.isNotEmpty()) {
                item(key = "filters") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                    ) {
                        item(key = "all") {
                            FilterChip(
                                selected = selectedCategoryKey == null && !showFavoritesOnly,
                                onClick = { onSelectCategory(null) },
                                label = { Text(stringResource(R.string.kavita_all_poems)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("filter_all")
                            )
                        }
                        item(key = "favorites") {
                            FilterChip(
                                selected = showFavoritesOnly,
                                onClick = onSelectFavorites,
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (showFavoritesOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(stringResource(R.string.kavita_favorites_filter)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("filter_favorites")
                            )
                        }
                        items(PoemCategory.entries, key = { it.key }) { category ->
                            val selected = selectedCategoryKey == category.key && !showFavoritesOnly
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category.key) },
                                label = { Text(category.hindiLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("filter_${category.key}")
                            )
                        }
                    }
                }
            }

            when (poemsState) {
                is UiState.Loading -> {
                    item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                is UiState.Error -> {
                    item(key = "error") {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 24.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = poemsState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                is UiState.Success -> {
                    if (allPoems.isEmpty()) {
                        item(key = "empty_library") {
                            EmptyKavitaLibraryCard(
                                onGoToRachnakar = onGoToRachnakar,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                            )
                        }
                    } else if (filteredPoems.isEmpty()) {
                        item(key = "empty_filter") {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 24.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = stringResource(R.string.kavita_no_filter_match),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        // Featured Top Poem Card
                        val featured = filteredPoems.first()
                        val remaining = filteredPoems.drop(1)

                        item(key = "featured_${featured.id}") {
                            FeaturedPoemCard(
                                poem = featured,
                                dateText = formatPoemDate(featured, dateFormatter),
                                onClick = { onOpenPoem(featured) },
                                onToggleFavorite = { onToggleFavorite(featured) },
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                            )
                        }

                        if (remaining.isNotEmpty()) {
                            item(key = "section_divider") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 22.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = stringResource(R.string.kavita_subtitle),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = stringResource(R.string.kavita_count_format, filteredPoems.size),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (isWideScreen) {
                                val rows = remaining.chunked(2)
                                items(rows, key = { row -> row.joinToString("_") { it.id } }) { pair ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        pair.forEach { poem ->
                                            PoemGalleryCard(
                                                poem = poem,
                                                dateText = formatPoemDate(poem, dateFormatter),
                                                onClick = { onOpenPoem(poem) },
                                                onToggleFavorite = { onToggleFavorite(poem) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                items(remaining, key = { it.id }) { poem ->
                                    PoemGalleryCard(
                                        poem = poem,
                                        dateText = formatPoemDate(poem, dateFormatter),
                                        onClick = { onOpenPoem(poem) },
                                        onToggleFavorite = { onToggleFavorite(poem) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 8.dp)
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

@Composable
private fun KavyaBrandHeader(
    totalCount: Int,
    onSignOutRequested: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = RoyalMaroonDeep,
                border = BorderStroke(1.5.dp, AntiqueGoldAccent),
                shadowElevation = 4.dp,
                modifier = Modifier.size(46.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_kavya_pawan_icon_1796175811662),
                    contentDescription = stringResource(R.string.cd_app_emblem),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.brand_hindi),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (totalCount > 0) {
                        "KAVYA PAWAN  •  ${stringResource(R.string.kavita_count_format, totalCount)}"
                    } else {
                        "KAVYA PAWAN"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        IconButton(
            onClick = onSignOutRequested,
            modifier = Modifier
                .size(48.dp)
                .testTag("sign_out_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = stringResource(R.string.auth_sign_out),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FeaturedPoemCard(
    poem: Poem,
    dateText: String,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = poem.backgroundEnum

    Card(
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        border = BorderStroke(1.dp, bg.accentColor.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("featured_poem_card")
    ) {
        PoemArtSurface(
            background = bg,
            scrimAlpha = 0.92f,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = bg.accentColor.copy(alpha = if (bg.isDark) 0.28f else 0.16f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.75.dp, bg.accentColor.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = stringResource(R.string.kavita_featured_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (bg.isDark) bg.accentColor else bg.accentColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = bg.inkColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = poem.categoryEnum.hindiLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = bg.inkColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("favorite_featured_${poem.id}")
                    ) {
                        Icon(
                            imageVector = if (poem.favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (poem.favorite) {
                                stringResource(R.string.reader_favorite_remove)
                            } else {
                                stringResource(R.string.reader_favorite_add)
                            },
                            tint = if (poem.favorite) Color(0xFFD93848) else bg.inkColor.copy(alpha = 0.78f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = poem.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = bg.inkColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                KavyaFlourishDivider(
                    color = bg.accentColor,
                    modifier = Modifier.fillMaxWidth(0.45f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = poem.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = bg.inkColor.copy(alpha = 0.9f),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "— ${poem.authorName}",
                            style = MaterialTheme.typography.titleSmall,
                            color = bg.secondaryInkColor
                        )
                        if (dateText.isNotEmpty()) {
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelSmall,
                                color = bg.secondaryInkColor.copy(alpha = 0.78f)
                            )
                        }
                    }

                    Surface(
                        color = bg.accentColor,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoStories,
                                contentDescription = null,
                                tint = if (bg.isDark) Color(0xFF1C1208) else Color(0xFFFFFBF4),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.kavita_read_now),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (bg.isDark) Color(0xFF1C1208) else Color(0xFFFFFBF4)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PoemGalleryCard(
    poem: Poem,
    dateText: String,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    matchedSnippet: String? = null
) {
    val bg = poem.backgroundEnum

    Card(
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, bg.accentColor.copy(alpha = 0.28f)),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("poem_card_${poem.id}")
    ) {
        PoemArtSurface(
            background = bg,
            scrimAlpha = 0.96f,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = bg.accentColor.copy(alpha = if (bg.isDark) 0.24f else 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${poem.categoryEnum.hindiLabel}  •  ${bg.hindiName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = bg.accentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("favorite_poem_${poem.id}")
                    ) {
                        Icon(
                            imageVector = if (poem.favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (poem.favorite) {
                                stringResource(R.string.reader_favorite_remove)
                            } else {
                                stringResource(R.string.reader_favorite_add)
                            },
                            tint = if (poem.favorite) Color(0xFFD93848) else bg.inkColor.copy(alpha = 0.72f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = poem.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = bg.inkColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = matchedSnippet ?: poem.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = bg.inkColor.copy(alpha = 0.86f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "— ${poem.authorName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = bg.secondaryInkColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (dateText.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.labelSmall,
                            color = bg.secondaryInkColor.copy(alpha = 0.76f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyKavitaLibraryCard(
    onGoToRachnakar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, AntiqueGoldAccent.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        PoemArtSurface(
            background = com.example.data.PoemBackground.PARCHMENT,
            scrimAlpha = 0.9f,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = RoyalMaroonDeep.copy(alpha = 0.12f),
                    modifier = Modifier.size(68.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = null,
                            tint = RoyalMaroonDeep,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.kavita_empty_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = RoyalMaroonDeep,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                KavyaFlourishDivider(
                    color = AntiqueGoldAccent,
                    modifier = Modifier.fillMaxWidth(0.45f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.kavita_empty_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF4A372D),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onGoToRachnakar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalMaroonDeep,
                        contentColor = Color(0xFFFFF8F0)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("empty_go_rachnakar_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.EditNote,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.kavita_go_to_rachnakar),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

internal fun formatPoemDate(poem: Poem, formatter: SimpleDateFormat): String {
    val date: Date = (poem.updatedAt ?: poem.createdAt)?.toDate() ?: return ""
    return formatter.format(date)
}
