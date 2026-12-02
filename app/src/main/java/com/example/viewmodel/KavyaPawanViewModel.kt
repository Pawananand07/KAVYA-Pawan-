package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Poem
import com.example.data.PoemBackground
import com.example.data.PoemCategory
import com.example.data.PoemRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class RachnakarDraftState(
    val editingPoemId: String? = null,
    val title: String = "",
    val content: String = "",
    val authorName: String = "",
    val category: PoemCategory = PoemCategory.PREM,
    val background: PoemBackground = PoemBackground.PARCHMENT,
    val isSaving: Boolean = false
)

class KavyaPawanViewModel(
    private val repository: PoemRepository,
    private val currentUserId: String,
    defaultAuthorName: String
) : ViewModel() {

    private val fallbackAuthor = defaultAuthorName.ifBlank { "काव्य पवन" }

    val poemsState: StateFlow<UiState<List<Poem>>> = repository.observePoems(currentUserId)
        .map<List<Poem>, UiState<List<Poem>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing poems", rootError)
            emit(UiState.Error(rootError.message ?: "कविताएँ लोड करने में समस्या आई।"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    // Kavita Section Filters
    private val _selectedCategoryKey = MutableStateFlow<String?>(null)
    val selectedCategoryKey: StateFlow<String?> = _selectedCategoryKey.asStateFlow()

    private val _showFavoritesOnly = MutableStateFlow(false)
    val showFavoritesOnly: StateFlow<Boolean> = _showFavoritesOnly.asStateFlow()

    val filteredKavitaPoems: StateFlow<List<Poem>> = combine(
        poemsState,
        selectedCategoryKey,
        showFavoritesOnly
    ) { state, categoryKey, favOnly ->
        val poems = (state as? UiState.Success)?.data.orEmpty()
        poems.filter { poem ->
            val matchesFav = !favOnly || poem.favorite
            val matchesCategory = categoryKey == null || poem.category == categoryKey
            matchesFav && matchesCategory
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    // Search Section State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<Poem>> = combine(
        poemsState,
        searchQuery
    ) { state, query ->
        val poems = (state as? UiState.Success)?.data.orEmpty()
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            poems
        } else {
            val normalized = trimmed.lowercase()
            poems.filter { poem ->
                poem.title.lowercase().contains(normalized) ||
                    poem.content.lowercase().contains(normalized) ||
                    poem.authorName.lowercase().contains(normalized) ||
                    poem.categoryEnum.hindiLabel.lowercase().contains(normalized) ||
                    poem.categoryEnum.englishHint.lowercase().contains(normalized)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    // Rachnakar Admin Passcode Gate
    private val _isRachnakarUnlocked = MutableStateFlow(false)
    val isRachnakarUnlocked: StateFlow<Boolean> = _isRachnakarUnlocked.asStateFlow()

    private val _draftState = MutableStateFlow(
        RachnakarDraftState(authorName = fallbackAuthor)
    )
    val draftState: StateFlow<RachnakarDraftState> = _draftState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    fun selectCategory(categoryKey: String?) {
        _showFavoritesOnly.value = false
        _selectedCategoryKey.value = categoryKey
    }

    fun selectFavoritesFilter() {
        _selectedCategoryKey.value = null
        _showFavoritesOnly.value = true
    }

    fun clearFilters() {
        _selectedCategoryKey.value = null
        _showFavoritesOnly.value = false
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun verifyRachnakarPasscode(enteredCode: String): Boolean {
        val unlocked = enteredCode.trim() == RACHNAKAR_PASSCODE
        if (unlocked) {
            _isRachnakarUnlocked.value = true
        }
        return unlocked
    }

    fun lockRachnakar() {
        _isRachnakarUnlocked.value = false
        resetDraft()
    }

    fun updateDraftTitle(value: String) {
        if (value.length <= PoemRepository.MAX_TITLE_LENGTH) {
            _draftState.value = _draftState.value.copy(title = value)
        }
    }

    fun updateDraftContent(value: String) {
        if (value.length <= PoemRepository.MAX_CONTENT_LENGTH) {
            _draftState.value = _draftState.value.copy(content = value)
        }
    }

    fun updateDraftAuthor(value: String) {
        if (value.length <= PoemRepository.MAX_AUTHOR_LENGTH) {
            _draftState.value = _draftState.value.copy(authorName = value)
        }
    }

    fun updateDraftCategory(category: PoemCategory) {
        _draftState.value = _draftState.value.copy(category = category)
    }

    fun updateDraftBackground(background: PoemBackground) {
        _draftState.value = _draftState.value.copy(background = background)
    }

    fun startEditingPoem(poem: Poem) {
        if (!_isRachnakarUnlocked.value) return
        _draftState.value = RachnakarDraftState(
            editingPoemId = poem.id,
            title = poem.title,
            content = poem.content,
            authorName = poem.authorName.ifBlank { fallbackAuthor },
            category = poem.categoryEnum,
            background = poem.backgroundEnum,
            isSaving = false
        )
    }

    fun resetDraft() {
        _draftState.value = RachnakarDraftState(authorName = fallbackAuthor)
    }

    fun savePoem(
        onSavedSuccess: () -> Unit = {}
    ) {
        if (!_isRachnakarUnlocked.value) {
            _messages.tryEmit("कविता सहेजने के लिए रचनाकार पासवर्ड आवश्यक है।")
            return
        }
        val draft = _draftState.value
        if (draft.isSaving) return

        val title = draft.title.trim()
        val content = draft.content.trim()
        val author = draft.authorName.trim().ifBlank { fallbackAuthor }

        if (title.isEmpty()) {
            _messages.tryEmit("कृपया कविता का शीर्षक लिखें।")
            return
        }
        if (content.isEmpty()) {
            _messages.tryEmit("कृपया कविता की पंक्तियाँ लिखें।")
            return
        }

        viewModelScope.launch {
            _draftState.value = draft.copy(isSaving = true)
            val editingId = draft.editingPoemId
            val result = if (editingId == null) {
                repository.addPoem(
                    userId = currentUserId,
                    title = title,
                    content = content,
                    authorName = author,
                    category = draft.category,
                    background = draft.background
                ).map { Unit }
            } else {
                repository.updatePoem(
                    userId = currentUserId,
                    poemId = editingId,
                    title = title,
                    content = content,
                    authorName = author,
                    category = draft.category,
                    background = draft.background
                )
            }

            result.fold(
                onSuccess = {
                    val msg = if (editingId == null) {
                        "कविता सफलतापूर्वक सहेजी गई!"
                    } else {
                        "कविता सफलतापूर्वक अपडेट की गई!"
                    }
                    resetDraft()
                    _messages.tryEmit(msg)
                    onSavedSuccess()
                },
                onFailure = { error ->
                    _draftState.value = _draftState.value.copy(isSaving = false)
                    _messages.tryEmit(error.localizedMessage ?: "कविता सहेजने में त्रुटि हुई।")
                }
            )
        }
    }

    fun toggleFavorite(poem: Poem) {
        if (poem.id.isBlank()) return
        viewModelScope.launch {
            repository.toggleFavorite(
                userId = currentUserId,
                poemId = poem.id,
                favorite = !poem.favorite
            ).onFailure { error ->
                _messages.tryEmit(error.localizedMessage ?: "पसंदीदा अपडेट नहीं हो सका।")
            }
        }
    }

    fun deletePoem(poem: Poem) {
        if (!_isRachnakarUnlocked.value || poem.id.isBlank()) return
        viewModelScope.launch {
            repository.deletePoem(currentUserId, poem.id).fold(
                onSuccess = {
                    if (_draftState.value.editingPoemId == poem.id) {
                        resetDraft()
                    }
                    _messages.tryEmit("कविता हटा दी गई।")
                },
                onFailure = { error ->
                    _messages.tryEmit(error.localizedMessage ?: "कविता हटाने में त्रुटि हुई।")
                }
            )
        }
    }

    fun findPoemById(poemId: String): Poem? {
        val list = (poemsState.value as? UiState.Success)?.data.orEmpty()
        return list.firstOrNull { it.id == poemId }
    }

    companion object {
        private const val TAG = "KavyaPawanVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L
        const val RACHNAKAR_PASSCODE = "857466"
    }
}
