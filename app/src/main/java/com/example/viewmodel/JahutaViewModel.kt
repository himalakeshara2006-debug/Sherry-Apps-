package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.JahutaChatRepository
import com.example.data.JahutaFirestoreRepository
import com.example.data.JahutaSoundAndShowcaseRepository
import com.example.data.PreferencesRepository
import com.example.localization.AppLanguage
import com.example.media.AudioPlayerState
import com.example.media.TraditionalAudioEngine
import com.example.model.AppPreferences
import com.example.model.ArtistMediaItem
import com.example.model.ArtistMediaType
import com.example.model.ChatConversation
import com.example.model.ChatMessage
import com.example.model.CloudArtistProfile
import com.example.model.CloudArtistType
import com.example.model.CloudDramaGroup
import com.example.model.CloudSoundProvider
import com.example.model.CommunityPost
import com.example.model.EntityReview
import com.example.model.GroupArtistCategory
import com.example.model.GroupArtistMember
import com.example.model.GroupMediaCategory
import com.example.model.GroupMediaItem
import com.example.model.JahutaSong
import com.example.model.PostCategory
import com.example.model.PostComment
import com.example.model.PublicUserSummary
import com.example.model.ReviewTargetType
import com.example.model.ShowcaseMediaComment
import com.example.model.ShowcaseMediaItem
import com.example.model.SoundEquipmentPhoto
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.getCachedMediaFile
import com.example.ui.components.promoteLocalVideoToPersistent
import com.example.ui.components.saveChunksToCacheFile
import com.example.ui.components.saveVideoFileToDownloads
import com.example.ui.components.writeFileToUri
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class JahutaViewModel(
    private val repository: JahutaFirestoreRepository,
    private val soundAndShowcaseRepository: JahutaSoundAndShowcaseRepository,
    private val chatRepository: JahutaChatRepository,
    private val preferencesRepository: PreferencesRepository,
    private val audioEngine: TraditionalAudioEngine,
    private val currentUserId: String,
    private val firebaseUser: FirebaseUser
) : ViewModel() {

    val preferences: StateFlow<AppPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AppPreferences()
        )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing user profile", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load profile"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val communityPostsState: StateFlow<UiState<List<CommunityPost>>> =
        repository.observeCommunityPosts(currentUserId)
            .map<List<CommunityPost>, UiState<List<CommunityPost>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing community posts", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load community feed"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private val _selectedPostIdForComments = MutableStateFlow<String?>(null)
    val selectedPostIdForComments: StateFlow<String?> = _selectedPostIdForComments.asStateFlow()

    val commentsState: StateFlow<UiState<List<PostComment>>> =
        _selectedPostIdForComments.flatMapLatest { postId ->
            if (postId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeComments(postId, currentUserId)
                    .map<List<PostComment>, UiState<List<PostComment>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing comments", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load comments"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Success(emptyList())
        )

    val cloudDramaGroupsState: StateFlow<UiState<List<CloudDramaGroup>>> =
        repository.observeDramaGroups(currentUserId)
            .map<List<CloudDramaGroup>, UiState<List<CloudDramaGroup>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing drama groups", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load drama groups"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private val _selectedCloudGroupId = MutableStateFlow<String?>(null)
    val selectedCloudGroupId: StateFlow<String?> = _selectedCloudGroupId.asStateFlow()

    val selectedGroupArtistsState: StateFlow<UiState<List<GroupArtistMember>>> =
        _selectedCloudGroupId.flatMapLatest { groupId ->
            if (groupId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeGroupArtists(groupId, currentUserId)
                    .map<List<GroupArtistMember>, UiState<List<GroupArtistMember>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing group artists", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load troupe artists"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Success(emptyList())
        )

    val selectedGroupMediaState: StateFlow<UiState<List<GroupMediaItem>>> =
        _selectedCloudGroupId.flatMapLatest { groupId ->
            if (groupId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeGroupMedia(groupId, currentUserId)
                    .map<List<GroupMediaItem>, UiState<List<GroupMediaItem>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing group media", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load media links"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Success(emptyList())
        )

    val selectedGroupReviewsState: StateFlow<UiState<List<EntityReview>>> =
        _selectedCloudGroupId.flatMapLatest { groupId ->
            if (groupId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeGroupReviews(groupId, currentUserId)
                    .map<List<EntityReview>, UiState<List<EntityReview>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing group reviews", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load group reviews"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Success(emptyList())
        )

    val cloudArtistsState: StateFlow<UiState<List<CloudArtistProfile>>> =
        repository.observeCloudArtists(currentUserId)
            .map<List<CloudArtistProfile>, UiState<List<CloudArtistProfile>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing cloud artists", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load artists"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private val _selectedCloudArtistId = MutableStateFlow<String?>(null)
    val selectedCloudArtistId: StateFlow<String?> = _selectedCloudArtistId.asStateFlow()

    val selectedArtistMediaState: StateFlow<UiState<List<ArtistMediaItem>>> =
        _selectedCloudArtistId.flatMapLatest { artistId ->
            if (artistId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeArtistMedia(artistId, currentUserId)
                    .map<List<ArtistMediaItem>, UiState<List<ArtistMediaItem>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing artist media", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load artist media"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Success(emptyList())
        )

    val selectedArtistReviewsState: StateFlow<UiState<List<EntityReview>>> =
        _selectedCloudArtistId.flatMapLatest { artistId ->
            if (artistId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeArtistReviews(artistId, currentUserId)
                    .map<List<EntityReview>, UiState<List<EntityReview>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing artist reviews", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load artist reviews"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Success(emptyList())
        )

    val catalogReviewsState: StateFlow<UiState<List<EntityReview>>> =
        repository.observeCatalogReviews(currentUserId)
            .map<List<EntityReview>, UiState<List<EntityReview>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing catalog reviews", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load reviews"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Success(emptyList())
            )

    val dramaGroupFeedState: StateFlow<UiState<List<GroupMediaItem>>> =
        repository.observeDramaGroupFeed(currentUserId)
            .map<List<GroupMediaItem>, UiState<List<GroupMediaItem>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing drama group feed", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load group feed"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Success(emptyList())
            )

    val soundProvidersState: StateFlow<UiState<List<CloudSoundProvider>>> =
        soundAndShowcaseRepository.observeSoundProviders(currentUserId)
            .map<List<CloudSoundProvider>, UiState<List<CloudSoundProvider>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing sound providers", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load sound services"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private val _selectedSoundProviderId = MutableStateFlow<String?>(null)

    val selectedSoundProviderPhotosState: StateFlow<UiState<List<SoundEquipmentPhoto>>> =
        _selectedSoundProviderId.flatMapLatest { providerId ->
            if (providerId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                soundAndShowcaseRepository.observeSoundProviderPhotos(providerId, currentUserId)
                    .map<List<SoundEquipmentPhoto>, UiState<List<SoundEquipmentPhoto>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing sound photos", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load equipment photos"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Success(emptyList())
        )

    val selectedSoundProviderReviewsState: StateFlow<UiState<List<EntityReview>>> =
        _selectedSoundProviderId.flatMapLatest { providerId ->
            if (providerId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                soundAndShowcaseRepository.observeSoundProviderReviews(providerId, currentUserId)
                    .map<List<EntityReview>, UiState<List<EntityReview>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing sound reviews", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load sound reviews"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Success(emptyList())
        )

    val showcaseMediaState: StateFlow<UiState<List<ShowcaseMediaItem>>> =
        soundAndShowcaseRepository.observeShowcaseMedia(currentUserId)
            .map<List<ShowcaseMediaItem>, UiState<List<ShowcaseMediaItem>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing showcase media", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load media showcase"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Success(emptyList())
            )

    private val _selectedMediaIdForComments = MutableStateFlow<String?>(null)
    val selectedMediaIdForComments: StateFlow<String?> = _selectedMediaIdForComments.asStateFlow()

    val showcaseCommentsState: StateFlow<UiState<List<ShowcaseMediaComment>>> =
        _selectedMediaIdForComments.flatMapLatest { mediaId ->
            if (mediaId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                soundAndShowcaseRepository.observeShowcaseMediaComments(mediaId, currentUserId)
                    .map<List<ShowcaseMediaComment>, UiState<List<ShowcaseMediaComment>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing showcase comments", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load media comments"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Success(emptyList())
        )

    val publicUsersState: StateFlow<UiState<List<PublicUserSummary>>> =
        chatRepository.observePublicUsers(currentUserId)
            .map<List<PublicUserSummary>, UiState<List<PublicUserSummary>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing public users", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load accounts"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val chatsState: StateFlow<UiState<List<ChatConversation>>> =
        chatRepository.observeChatsForUser(currentUserId)
            .map<List<ChatConversation>, UiState<List<ChatConversation>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing chats", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load messages"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Success(emptyList())
            )

    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatId: StateFlow<String?> = _activeChatId.asStateFlow()

    val activeChatMessagesState: StateFlow<UiState<List<ChatMessage>>> =
        _activeChatId.flatMapLatest { chatId ->
            if (chatId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                chatRepository.observeMessages(chatId, currentUserId)
                    .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing chat messages", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load conversation"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Success(emptyList())
        )

    val audioState: StateFlow<AudioPlayerState> = audioEngine.state

    private val _feedbackMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val feedbackMessages: SharedFlow<String> = _feedbackMessages.asSharedFlow()

    private var lastSyncedPublicUserKey: String? = null

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(firebaseUser)
                .onFailure { e ->
                    _feedbackMessages.tryEmit(e.localizedMessage ?: "Could not sync user profile")
                }

            combine(userProfileState, cloudDramaGroupsState) { profState, groupsState ->
                Pair(profState, groupsState)
            }.collect { (profState, groupsState) ->
                val profile = (profState as? UiState.Success)?.data ?: return@collect
                val groups = (groupsState as? UiState.Success)?.data
                val ownGroupName = groups?.firstOrNull { it.ownerId == currentUserId }?.groupName
                val photoUrl = profile.photoUrl ?: firebaseUser.photoUrl?.toString()
                val syncKey = "${profile.displayName}|${profile.role}|${photoUrl.orEmpty()}|${ownGroupName.orEmpty()}"
                if (syncKey != lastSyncedPublicUserKey) {
                    chatRepository.syncPublicUser(
                        userId = currentUserId,
                        displayName = profile.displayName,
                        role = profile.roleEnum(),
                        photoUrl = photoUrl,
                        groupName = ownGroupName
                    ).onSuccess {
                        lastSyncedPublicUserKey = syncKey
                    }
                }
            }
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = preferences.value.language.toggled()
            preferencesRepository.setLanguage(next)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
        }
    }

    fun setEventNotifications(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setEventNotifications(enabled) }
    }

    fun setCommunityNotifications(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setCommunityNotifications(enabled) }
    }

    fun setPublicProfileVisible(visible: Boolean) {
        viewModelScope.launch { preferencesRepository.setPublicProfileVisible(visible) }
    }

    suspend fun markManualSignOut() {
        preferencesRepository.markManualSignOut()
    }

    fun updateProfile(displayName: String, role: UserRole, bio: String) {
        viewModelScope.launch {
            repository.updateUserProfile(currentUserId, displayName, role, bio)
                .onSuccess { _feedbackMessages.tryEmit("Profile updated") }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to update profile") }
        }
    }

    fun toggleFavoriteSong(songId: String) {
        val current = (userProfileState.value as? UiState.Success)?.data?.favoriteSongIds.orEmpty()
        viewModelScope.launch {
            repository.toggleUserListEntry(currentUserId, "favoriteSongIds", songId, songId in current)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Could not update favorite") }
        }
    }

    fun toggleFavoriteDrama(dramaId: String) {
        val current = (userProfileState.value as? UiState.Success)?.data?.favoriteDramaIds.orEmpty()
        viewModelScope.launch {
            repository.toggleUserListEntry(currentUserId, "favoriteDramaIds", dramaId, dramaId in current)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Could not update favorite") }
        }
    }

    fun toggleFollowArtist(artistId: String) {
        val current = (userProfileState.value as? UiState.Success)?.data?.followedArtistIds.orEmpty()
        viewModelScope.launch {
            repository.toggleUserListEntry(currentUserId, "followedArtistIds", artistId, artistId in current)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Could not update follow") }
        }
    }

    fun toggleFollowGroup(groupId: String) {
        val current = (userProfileState.value as? UiState.Success)?.data?.followedGroupIds.orEmpty()
        viewModelScope.launch {
            repository.toggleUserListEntry(currentUserId, "followedGroupIds", groupId, groupId in current)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Could not update follow") }
        }
    }

    fun toggleEventInterest(eventId: String) {
        val current = (userProfileState.value as? UiState.Success)?.data?.interestedEventIds.orEmpty()
        viewModelScope.launch {
            repository.toggleUserListEntry(currentUserId, "interestedEventIds", eventId, eventId in current)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Could not update RSVP") }
        }
    }

    fun createPost(category: PostCategory, content: String, relatedTag: String?) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val authorName = profile?.displayName?.ifBlank { "Jahuta Patron" } ?: "Jahuta Patron"
        val authorRole = if (preferences.value.publicProfileVisible) {
            profile?.roleEnum() ?: UserRole.AUDIENCE
        } else {
            UserRole.AUDIENCE
        }
        viewModelScope.launch {
            repository.createCommunityPost(authorName, authorRole, category, content, relatedTag)
                .onSuccess { _feedbackMessages.tryEmit("Shared with JAHUTA community") }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to publish post") }
        }
    }

    fun togglePostLike(postId: String) {
        viewModelScope.launch {
            repository.togglePostLike(postId)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Could not update like") }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deleteCommunityPost(postId)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Could not delete post") }
        }
    }

    fun openComments(postId: String) {
        _selectedPostIdForComments.value = postId
    }

    fun closeComments() {
        _selectedPostIdForComments.value = null
    }

    fun submitComment(postId: String, text: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val authorName = profile?.displayName?.ifBlank { "Jahuta Patron" } ?: "Jahuta Patron"
        viewModelScope.launch {
            repository.addComment(postId, authorName, text)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to send comment") }
        }
    }

    fun selectCloudGroup(groupId: String?) {
        _selectedCloudGroupId.value = groupId
    }

    fun saveCloudDramaGroup(
        existingGroupId: String?,
        groupName: String,
        province: String,
        bannerPhoto: String?,
        description: String,
        artistCount: Int,
        directorName: String,
        directorPhone: String,
        directorPhoto: String?,
        bookingContactName: String,
        bookingContactPhone: String,
        pastPerformances: List<String>,
        upcomingLocations: List<String>,
        whatsappLink: String?,
        youtubeLink: String?,
        tiktokLink: String?,
        facebookLink: String?,
        onSaved: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.saveDramaGroup(
                existingGroupId = existingGroupId,
                groupName = groupName,
                province = province,
                bannerPhoto = bannerPhoto,
                description = description,
                artistCount = artistCount,
                directorName = directorName,
                directorPhone = directorPhone,
                directorPhoto = directorPhoto,
                bookingContactName = bookingContactName,
                bookingContactPhone = bookingContactPhone,
                pastPerformances = pastPerformances,
                upcomingLocations = upcomingLocations,
                whatsappLink = whatsappLink,
                youtubeLink = youtubeLink,
                tiktokLink = tiktokLink,
                facebookLink = facebookLink
            ).onSuccess { savedId ->
                _selectedCloudGroupId.value = savedId
                _feedbackMessages.tryEmit("Drama group saved to JAHUTA")
                onSaved(savedId)
            }.onFailure { e ->
                _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to save drama group")
            }
        }
    }

    fun deleteCloudDramaGroup(groupId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteDramaGroup(groupId)
                .onSuccess {
                    if (_selectedCloudGroupId.value == groupId) {
                        _selectedCloudGroupId.value = null
                    }
                    _feedbackMessages.tryEmit("Drama group deleted")
                    onDeleted()
                }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to delete drama group") }
        }
    }

    fun addArtistToCloudGroup(
        groupId: String,
        name: String,
        roleCategory: GroupArtistCategory,
        roleTitle: String,
        photoUrl: String?
    ) {
        viewModelScope.launch {
            repository.addGroupArtist(groupId, name, roleCategory, roleTitle, photoUrl)
                .onSuccess { _feedbackMessages.tryEmit("Artist added to troupe") }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to add artist") }
        }
    }

    fun deleteArtistFromCloudGroup(groupId: String, artistId: String) {
        viewModelScope.launch {
            repository.deleteGroupArtist(groupId, artistId)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to remove artist") }
        }
    }

    fun addMediaToCloudGroup(
        groupId: String,
        groupName: String,
        category: GroupMediaCategory,
        title: String,
        mediaUrl: String,
        chunks: List<String> = emptyList(),
        mimeType: String? = null
    ) {
        viewModelScope.launch {
            repository.addGroupMediaItem(
                groupId = groupId,
                groupName = groupName,
                category = category,
                title = title,
                mediaUrl = mediaUrl,
                chunks = chunks,
                mimeType = mimeType
            )
                .onSuccess { _feedbackMessages.tryEmit("Added to drama group & home feed") }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to add media") }
        }
    }

    fun updateDramaGroupNextShow(
        groupId: String,
        town: String,
        village: String,
        showDate: String,
        showTime: String
    ) {
        viewModelScope.launch {
            repository.updateDramaGroupNextShow(groupId, town, village, showDate, showTime)
                .onSuccess { _feedbackMessages.tryEmit("Next show schedule updated") }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to update next show") }
        }
    }

    fun playGroupMp3(context: Context, item: GroupMediaItem) {
        val appCtx = context.applicationContext
        viewModelScope.launch {
            if (item.mediaUrl.startsWith("chunked://")) {
                val cached = getCachedMediaFile(appCtx, "mp3_${item.id}", "mp3")
                if (cached != null) {
                    audioEngine.playExternalMp3(
                        id = item.id,
                        title = item.title,
                        groupOrArtistName = item.groupName.ifBlank { "Jahuta Drama Group" },
                        sourcePathOrUrl = cached.absolutePath,
                        openSheet = true
                    )
                } else {
                    _feedbackMessages.tryEmit("Loading MP3 audio...")
                    repository.fetchGroupMediaChunks(item.groupId, item.id)
                        .onSuccess { chunks ->
                            val file = saveChunksToCacheFile(appCtx, "mp3_${item.id}", "mp3", chunks)
                            audioEngine.playExternalMp3(
                                id = item.id,
                                title = item.title,
                                groupOrArtistName = item.groupName.ifBlank { "Jahuta Drama Group" },
                                sourcePathOrUrl = file.absolutePath,
                                openSheet = true
                            )
                        }
                        .onFailure { e ->
                            _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to load MP3")
                        }
                }
            } else {
                audioEngine.playExternalMp3(
                    id = item.id,
                    title = item.title,
                    groupOrArtistName = item.groupName.ifBlank { "Jahuta Drama Group" },
                    sourcePathOrUrl = item.mediaUrl,
                    openSheet = true
                )
            }
        }
    }

    fun deleteMediaFromCloudGroup(groupId: String, mediaId: String) {
        viewModelScope.launch {
            repository.deleteGroupMediaItem(groupId, mediaId)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to remove item") }
        }
    }

    fun submitDramaGroupReview(groupId: String, rating: Int, comment: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val authorName = profile?.displayName?.ifBlank { "Jahuta Patron" } ?: "Jahuta Patron"
        viewModelScope.launch {
            repository.submitDramaGroupReview(groupId, authorName, rating, comment)
                .onSuccess { _feedbackMessages.tryEmit("Rating saved") }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to submit rating") }
        }
    }

    fun selectSoundProvider(providerId: String?) {
        _selectedSoundProviderId.value = providerId
    }

    fun saveSoundProvider(
        existingProviderId: String?,
        companyName: String,
        province: String,
        bannerPhoto: String?,
        equipmentTypes: List<String>,
        equipmentDetails: String,
        transportFee: String,
        dailyRate: String,
        contactPhone: String,
        whatsappLink: String?,
        youtubeLink: String?,
        tiktokLink: String?,
        facebookLink: String?,
        onSaved: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            soundAndShowcaseRepository.saveSoundProvider(
                existingProviderId = existingProviderId,
                companyName = companyName,
                province = province,
                bannerPhoto = bannerPhoto,
                equipmentTypes = equipmentTypes,
                equipmentDetails = equipmentDetails,
                transportFee = transportFee,
                dailyRate = dailyRate,
                contactPhone = contactPhone,
                whatsappLink = whatsappLink,
                youtubeLink = youtubeLink,
                tiktokLink = tiktokLink,
                facebookLink = facebookLink
            ).onSuccess { savedId ->
                _selectedSoundProviderId.value = savedId
                _feedbackMessages.tryEmit("Sound service page saved")
                onSaved(savedId)
            }.onFailure { e ->
                _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to save sound service")
            }
        }
    }

    fun deleteSoundProvider(providerId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            soundAndShowcaseRepository.deleteSoundProvider(providerId)
                .onSuccess {
                    if (_selectedSoundProviderId.value == providerId) {
                        _selectedSoundProviderId.value = null
                    }
                    _feedbackMessages.tryEmit("Sound service deleted")
                    onDeleted()
                }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to delete sound service") }
        }
    }

    fun addSoundEquipmentPhoto(providerId: String, title: String, photoUrl: String) {
        viewModelScope.launch {
            soundAndShowcaseRepository.addSoundEquipmentPhoto(providerId, title, photoUrl)
                .onSuccess { _feedbackMessages.tryEmit("Equipment photo added") }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to add photo") }
        }
    }

    fun deleteSoundEquipmentPhoto(providerId: String, photoId: String) {
        viewModelScope.launch {
            soundAndShowcaseRepository.deleteSoundEquipmentPhoto(providerId, photoId)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to delete photo") }
        }
    }

    fun submitSoundProviderReview(providerId: String, rating: Int, comment: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val authorName = profile?.displayName?.ifBlank { "Jahuta Patron" } ?: "Jahuta Patron"
        viewModelScope.launch {
            soundAndShowcaseRepository.submitSoundProviderReview(providerId, authorName, rating, comment)
                .onSuccess { _feedbackMessages.tryEmit("Rating saved") }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to submit rating") }
        }
    }

    fun uploadShowcasePhoto(
        title: String,
        description: String,
        hdPhotoDataUri: String,
        onSuccess: () -> Unit = {}
    ) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val authorName = profile?.displayName?.ifBlank { "Jahuta Member" } ?: "Jahuta Member"
        val authorPhoto = profile?.photoUrl ?: firebaseUser.photoUrl?.toString()
        val authorGroup = (cloudDramaGroupsState.value as? UiState.Success)?.data
            ?.firstOrNull { it.ownerId == currentUserId }?.groupName
        viewModelScope.launch {
            soundAndShowcaseRepository.uploadShowcasePhoto(
                authorName = authorName,
                authorPhotoUrl = authorPhoto,
                authorGroupName = authorGroup,
                title = title,
                description = description,
                hdPhotoDataUri = hdPhotoDataUri
            ).onSuccess {
                _feedbackMessages.tryEmit("HD Photo uploaded")
                onSuccess()
            }.onFailure { e ->
                _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to upload photo")
            }
        }
    }

    fun uploadShowcaseVideo(
        context: Context,
        title: String,
        description: String,
        durationSeconds: Int,
        previewData: String,
        mimeType: String,
        chunks: List<String>,
        localFilePath: String,
        localSizeBytes: Long,
        onSuccess: () -> Unit = {}
    ) {
        val appCtx = context.applicationContext
        val profile = (userProfileState.value as? UiState.Success)?.data
        val authorName = profile?.displayName?.ifBlank { "Jahuta Member" } ?: "Jahuta Member"
        val authorPhoto = profile?.photoUrl ?: firebaseUser.photoUrl?.toString()
        val authorGroup = (cloudDramaGroupsState.value as? UiState.Success)?.data
            ?.firstOrNull { it.ownerId == currentUserId }?.groupName
        viewModelScope.launch {
            soundAndShowcaseRepository.uploadShowcaseVideo(
                authorName = authorName,
                authorPhotoUrl = authorPhoto,
                authorGroupName = authorGroup,
                title = title,
                description = description,
                durationSeconds = durationSeconds,
                previewData = previewData,
                mimeType = mimeType,
                chunks = chunks,
                localFileSizeBytes = localSizeBytes
            ).onSuccess { savedId ->
                if (localFilePath.isNotBlank()) {
                    withContext(Dispatchers.IO) {
                        promoteLocalVideoToPersistent(appCtx, localFilePath, savedId)
                    }
                }
                _feedbackMessages.tryEmit("Video uploaded & saved on phone")
                onSuccess()
            }.onFailure { e ->
                _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to upload video")
            }
        }
    }

    fun toggleShowcaseMediaLike(mediaId: String) {
        viewModelScope.launch {
            soundAndShowcaseRepository.toggleShowcaseMediaLike(mediaId)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Could not update heart") }
        }
    }

    fun openShowcaseComments(mediaId: String) {
        _selectedMediaIdForComments.value = mediaId
    }

    fun closeShowcaseComments() {
        _selectedMediaIdForComments.value = null
    }

    fun submitShowcaseComment(mediaId: String, text: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val authorName = profile?.displayName?.ifBlank { "Jahuta Member" } ?: "Jahuta Member"
        viewModelScope.launch {
            soundAndShowcaseRepository.addShowcaseMediaComment(mediaId, authorName, text)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to post comment") }
        }
    }

    fun loadShowcaseVideoFile(
        context: Context,
        item: ShowcaseMediaItem,
        onLoaded: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val appCtx = context.applicationContext
        viewModelScope.launch {
            val cached = withContext(Dispatchers.IO) {
                getCachedMediaFile(appCtx, "vid_${item.id}", "mp4")
            }
            if (cached != null) {
                onLoaded(cached.absolutePath)
                return@launch
            }
            soundAndShowcaseRepository.fetchShowcaseVideoChunks(item.id)
                .onSuccess { chunks ->
                    val file = withContext(Dispatchers.IO) {
                        saveChunksToCacheFile(appCtx, "vid_${item.id}", "mp4", chunks)
                    }
                    onLoaded(file.absolutePath)
                }
                .onFailure { e ->
                    onError(e.localizedMessage ?: "Could not load video")
                }
        }
    }

    fun downloadShowcaseVideo(
        context: Context,
        item: ShowcaseMediaItem,
        onNeedSafUri: (file: File, suggestedName: String) -> Unit
    ) {
        val appCtx = context.applicationContext
        viewModelScope.launch {
            _feedbackMessages.tryEmit("Preparing video download...")
            val cached = withContext(Dispatchers.IO) {
                getCachedMediaFile(appCtx, "vid_${item.id}", "mp4")
            }
            val fileResult = if (cached != null) {
                Result.success(cached)
            } else {
                soundAndShowcaseRepository.fetchShowcaseVideoChunks(item.id).map { chunks ->
                    withContext(Dispatchers.IO) {
                        saveChunksToCacheFile(appCtx, "vid_${item.id}", "mp4", chunks)
                    }
                }
            }
            fileResult.onSuccess { file ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    withContext(Dispatchers.IO) {
                        saveVideoFileToDownloads(appCtx, file, item.title)
                    }.onSuccess { savedName ->
                        _feedbackMessages.tryEmit("Saved video: $savedName")
                    }.onFailure { e ->
                        _feedbackMessages.tryEmit(e.localizedMessage ?: "Could not save video")
                    }
                } else {
                    val safeName = item.title.trim().replace(Regex("[^a-zA-Z0-9_\\- ]"), "_")
                        .trim('_').ifEmpty { "jahuta_video" }.take(40) + ".mp4"
                    onNeedSafUri(file, safeName)
                }
            }.onFailure { e ->
                _feedbackMessages.tryEmit(e.localizedMessage ?: "Could not download video")
            }
        }
    }

    fun completeSafVideoDownload(context: Context, sourcePath: String, destUri: Uri) {
        val appCtx = context.applicationContext
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                writeFileToUri(appCtx, File(sourcePath), destUri)
            }.onSuccess {
                _feedbackMessages.tryEmit("Video saved to device")
            }.onFailure { e ->
                _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to save video")
            }
        }
    }

    fun deleteShowcaseMediaItem(itemId: String) {
        viewModelScope.launch {
            soundAndShowcaseRepository.deleteShowcaseMediaItem(itemId)
                .onSuccess { _feedbackMessages.tryEmit("Item removed") }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to remove item") }
        }
    }

    fun startChatWithPeer(
        peerUid: String,
        peerName: String,
        peerPhoto: String?,
        peerGroup: String?,
        onChatReady: (String) -> Unit
    ) {
        if (peerUid.isBlank() || peerUid == currentUserId) return
        val profile = (userProfileState.value as? UiState.Success)?.data
        val myName = profile?.displayName?.ifBlank { "Jahuta Member" } ?: (firebaseUser.displayName ?: "Jahuta Member")
        val myPhoto = profile?.photoUrl ?: firebaseUser.photoUrl?.toString()
        val myGroup = (cloudDramaGroupsState.value as? UiState.Success)?.data
            ?.firstOrNull { it.ownerId == currentUserId }?.groupName
        viewModelScope.launch {
            chatRepository.openOrCreateChat(
                myName = myName,
                myPhoto = myPhoto,
                myGroup = myGroup,
                peerUid = peerUid,
                peerName = peerName,
                peerPhoto = peerPhoto,
                peerGroup = peerGroup
            ).onSuccess { chatId ->
                _activeChatId.value = chatId
                onChatReady(chatId)
            }.onFailure { e ->
                _feedbackMessages.tryEmit(e.localizedMessage ?: "Could not open chat")
            }
        }
    }

    fun selectChat(chatId: String?) {
        _activeChatId.value = chatId
    }

    fun sendChatMessage(chatId: String, participantIds: List<String>, text: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val senderName = profile?.displayName?.ifBlank { "Jahuta Member" } ?: (firebaseUser.displayName ?: "Jahuta Member")
        viewModelScope.launch {
            chatRepository.sendMessage(chatId, participantIds, senderName, text)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to send message") }
        }
    }

    fun markShowNotified(showKey: String) {
        viewModelScope.launch {
            preferencesRepository.markShowNotified(showKey)
        }
    }

    fun selectCloudArtist(artistId: String?) {
        _selectedCloudArtistId.value = artistId
    }

    fun saveCloudArtist(
        existingArtistId: String?,
        name: String,
        artistType: CloudArtistType,
        roleTitle: String,
        district: String,
        contactPhone: String,
        bio: String,
        photoUrl: String?,
        whatsappLink: String?,
        youtubeLink: String?,
        tiktokLink: String?,
        facebookLink: String?,
        onSaved: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.saveCloudArtist(
                existingArtistId = existingArtistId,
                name = name,
                artistType = artistType,
                roleTitle = roleTitle,
                district = district,
                contactPhone = contactPhone,
                bio = bio,
                photoUrl = photoUrl,
                whatsappLink = whatsappLink,
                youtubeLink = youtubeLink,
                tiktokLink = tiktokLink,
                facebookLink = facebookLink
            ).onSuccess { savedId ->
                _selectedCloudArtistId.value = savedId
                _feedbackMessages.tryEmit("Artist profile saved")
                onSaved(savedId)
            }.onFailure { e ->
                _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to save artist profile")
            }
        }
    }

    fun deleteCloudArtist(artistId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteCloudArtist(artistId)
                .onSuccess {
                    if (_selectedCloudArtistId.value == artistId) {
                        _selectedCloudArtistId.value = null
                    }
                    _feedbackMessages.tryEmit("Artist profile deleted")
                    onDeleted()
                }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to delete artist") }
        }
    }

    fun addMediaToCloudArtist(
        artistId: String,
        mediaType: ArtistMediaType,
        title: String,
        mediaUrl: String
    ) {
        viewModelScope.launch {
            repository.addArtistMediaItem(artistId, mediaType, title, mediaUrl)
                .onSuccess { _feedbackMessages.tryEmit("Media added to artist profile") }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to add media") }
        }
    }

    fun deleteMediaFromCloudArtist(artistId: String, mediaId: String) {
        viewModelScope.launch {
            repository.deleteArtistMediaItem(artistId, mediaId)
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to remove media") }
        }
    }

    fun submitCloudArtistReview(artistId: String, rating: Int, comment: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val authorName = profile?.displayName?.ifBlank { "Jahuta Patron" } ?: "Jahuta Patron"
        viewModelScope.launch {
            repository.submitCloudArtistReview(artistId, authorName, rating, comment)
                .onSuccess { _feedbackMessages.tryEmit("Rating saved") }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to submit rating") }
        }
    }

    fun submitCatalogReview(targetType: ReviewTargetType, targetId: String, rating: Int, comment: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val authorName = profile?.displayName?.ifBlank { "Jahuta Patron" } ?: "Jahuta Patron"
        viewModelScope.launch {
            repository.submitCatalogReview(targetType, targetId, authorName, rating, comment)
                .onSuccess { _feedbackMessages.tryEmit("Rating saved") }
                .onFailure { e -> _feedbackMessages.tryEmit(e.localizedMessage ?: "Failed to submit rating") }
        }
    }

    fun playSong(song: JahutaSong, openSheet: Boolean = false) {
        audioEngine.playSong(song, openSheet)
    }

    fun togglePlayPause() = audioEngine.togglePlayPause()
    fun seekAudio(seconds: Int) = audioEngine.seekTo(seconds)
    fun skipNext() = audioEngine.skipNext()
    fun skipPrevious() = audioEngine.skipPrevious()
    fun setAudioSheetOpen(open: Boolean) = audioEngine.setSheetOpen(open)

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }

    private companion object {
        const val TAG = "JahutaVM"
    }
}
