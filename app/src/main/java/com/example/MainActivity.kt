package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.Poem
import com.example.data.PoemRepository
import com.example.ui.screens.KavitaScreen
import com.example.ui.screens.PoemReaderScreen
import com.example.ui.screens.RachnakarScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.KavyaPawanTheme
import com.example.viewmodel.KavyaPawanViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class KavyaSection(val route: String) {
    KAVITA("kavita"),
    SEARCH("search"),
    RACHNAKAR("rachnakar")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KavyaPawanTheme {
                KavyaPawanAppEntry()
            }
        }
    }
}

@Composable
private fun KavyaPawanAppEntry() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        val uid = user.uid
        val displayName = user.displayName.orEmpty()
        key(uid) {
            AuthenticatedKavyaPawanApp(
                currentUserId = uid,
                defaultAuthorName = displayName
            )
        }
    }
}

@Composable
private fun AuthenticatedKavyaPawanApp(
    currentUserId: String,
    defaultAuthorName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: KavyaPawanViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                KavyaPawanViewModel(
                    repository = PoemRepository(db),
                    currentUserId = currentUserId,
                    defaultAuthorName = defaultAuthorName
                )
            }
        }
    )

    val poemsState by viewModel.poemsState.collectAsStateWithLifecycle()
    val filteredKavitaPoems by viewModel.filteredKavitaPoems.collectAsStateWithLifecycle()
    val selectedCategoryKey by viewModel.selectedCategoryKey.collectAsStateWithLifecycle()
    val showFavoritesOnly by viewModel.showFavoritesOnly.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isRachnakarUnlocked by viewModel.isRachnakarUnlocked.collectAsStateWithLifecycle()
    val draftState by viewModel.draftState.collectAsStateWithLifecycle()

    var currentSection by rememberSaveable { mutableStateOf(KavyaSection.KAVITA) }
    var readingPoemId by rememberSaveable { mutableStateOf<String?>(null) }
    var isPreviewingDraft by rememberSaveable { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = currentSection != KavyaSection.KAVITA && !isPreviewingDraft && readingPoemId == null) {
        currentSection = KavyaSection.KAVITA
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val allPoems = (poemsState as? UiState.Success)?.data.orEmpty()
    val activeReadingPoem: Poem? = remember(readingPoemId, isPreviewingDraft, allPoems, draftState) {
        when {
            isPreviewingDraft -> Poem(
                id = "draft_preview",
                userId = currentUserId,
                title = draftState.title.trim().ifBlank { "शीर्षकहीन कविता" },
                content = draftState.content.trim(),
                authorName = draftState.authorName.trim().ifBlank { defaultAuthorName.ifBlank { "काव्य पवन" } },
                category = draftState.category.key,
                backgroundTheme = draftState.background.key,
                favorite = false
            )
            readingPoemId != null -> allPoems.firstOrNull { it.id == readingPoemId }
            else -> null
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text(stringResource(R.string.auth_sign_out_confirm_title)) },
            text = { Text(stringResource(R.string.auth_sign_out_confirm_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        signOut(credentialManager = credentialManager, scope = scope)
                    },
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) {
                    Text(
                        text = stringResource(R.string.auth_sign_out),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            val navItems = listOf(
                NavDestinationItem(
                    section = KavyaSection.KAVITA,
                    label = stringResource(R.string.nav_kavita),
                    selectedIcon = Icons.Filled.AutoStories,
                    unselectedIcon = Icons.Outlined.AutoStories,
                    testTag = "nav_kavita"
                ),
                NavDestinationItem(
                    section = KavyaSection.SEARCH,
                    label = stringResource(R.string.nav_search),
                    selectedIcon = Icons.Filled.Search,
                    unselectedIcon = Icons.Outlined.Search,
                    testTag = "nav_search"
                ),
                NavDestinationItem(
                    section = KavyaSection.RACHNAKAR,
                    label = stringResource(R.string.nav_rachnakar),
                    selectedIcon = if (isRachnakarUnlocked) Icons.Filled.EditNote else Icons.Filled.Lock,
                    unselectedIcon = if (isRachnakarUnlocked) Icons.Outlined.EditNote else Icons.Outlined.Lock,
                    testTag = "nav_rachnakar"
                )
            )

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            tonalElevation = 3.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = currentSection == item.section
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentSection = item.section },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            navItems.forEach { item ->
                                val selected = currentSection == item.section
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentSection = item.section },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (currentSection) {
                            KavyaSection.KAVITA -> {
                                KavitaScreen(
                                    poemsState = poemsState,
                                    filteredPoems = filteredKavitaPoems,
                                    selectedCategoryKey = selectedCategoryKey,
                                    showFavoritesOnly = showFavoritesOnly,
                                    onSelectCategory = viewModel::selectCategory,
                                    onSelectFavorites = viewModel::selectFavoritesFilter,
                                    onOpenPoem = { poem ->
                                        isPreviewingDraft = false
                                        readingPoemId = poem.id
                                    },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onGoToRachnakar = { currentSection = KavyaSection.RACHNAKAR },
                                    onSignOutRequested = { showSignOutDialog = true }
                                )
                            }

                            KavyaSection.SEARCH -> {
                                SearchScreen(
                                    searchQuery = searchQuery,
                                    searchResults = searchResults,
                                    hasAnyPoems = allPoems.isNotEmpty(),
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onOpenPoem = { poem ->
                                        isPreviewingDraft = false
                                        readingPoemId = poem.id
                                    },
                                    onToggleFavorite = viewModel::toggleFavorite
                                )
                            }

                            KavyaSection.RACHNAKAR -> {
                                RachnakarScreen(
                                    isUnlocked = isRachnakarUnlocked,
                                    poems = allPoems,
                                    draftState = draftState,
                                    onVerifyPasscode = viewModel::verifyRachnakarPasscode,
                                    onLock = viewModel::lockRachnakar,
                                    onTitleChange = viewModel::updateDraftTitle,
                                    onAuthorChange = viewModel::updateDraftAuthor,
                                    onContentChange = viewModel::updateDraftContent,
                                    onCategoryChange = viewModel::updateDraftCategory,
                                    onBackgroundChange = viewModel::updateDraftBackground,
                                    onSavePoem = {
                                        viewModel.savePoem(
                                            onSavedSuccess = {
                                                currentSection = KavyaSection.KAVITA
                                            }
                                        )
                                    },
                                    onPreviewDraft = {
                                        readingPoemId = null
                                        isPreviewingDraft = true
                                    },
                                    onCancelEdit = viewModel::resetDraft,
                                    onEditPoem = viewModel::startEditingPoem,
                                    onDeletePoem = viewModel::deletePoem,
                                    onReadPoem = { poem ->
                                        isPreviewingDraft = false
                                        readingPoemId = poem.id
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Full-Screen Reading Room Overlay
        AnimatedVisibility(
            visible = activeReadingPoem != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            activeReadingPoem?.let { poem ->
                PoemReaderScreen(
                    poem = poem,
                    isPreviewMode = isPreviewingDraft,
                    onBack = {
                        readingPoemId = null
                        isPreviewingDraft = false
                    },
                    onToggleFavorite = if (isPreviewingDraft) {
                        null
                    } else {
                        { viewModel.toggleFavorite(poem) }
                    },
                    onShowMessage = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    }
                )
            }
        }
    }
}

private data class NavDestinationItem(
    val section: KavyaSection,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)
