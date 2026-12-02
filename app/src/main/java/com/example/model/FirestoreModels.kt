package com.example.model

import androidx.annotation.Keep
import com.example.localization.AppLanguage
import com.example.localization.BilingualText
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole(val label: BilingualText) {
    AUDIENCE(BilingualText("Cultural Patron", "රසික සාමාජික")),
    PERFORMER(BilingualText("Drama Performer", "නාට්‍ය ශිල්පී")),
    MUSICIAN(BilingualText("Dholki / Musician", "වාද්‍ය ශිල්පී")),
    ORGANIZER(BilingualText("Event Organizer / Director", "සංවිධායක / අධ්‍යක්ෂක"));

    companion object {
        fun safeFrom(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: AUDIENCE
    }
}

enum class PostCategory(val label: BilingualText) {
    PERFORMANCE(BilingualText("Performance", "රංගනය")),
    MUSIC(BilingualText("Music & Rhythm", "ගීත හා තාල")),
    EVENT(BilingualText("Festival", "උත්සව")),
    HERITAGE(BilingualText("Heritage", "උරුමය"));

    companion object {
        fun safeFrom(raw: String?): PostCategory =
            entries.firstOrNull { it.name == raw } ?: HERITAGE
    }
}

enum class GroupArtistCategory(val label: BilingualText) {
    DIALOGUE(BilingualText("Dialogue Artist", "දෙබස් කථන ශිල්පී")),
    COMEDY(BilingualText("Comedy / Wikata", "විකට රංගන ශිල්පී")),
    SINGER(BilingualText("Vocalist", "ගායන ශිල්පී")),
    MUSICIAN(BilingualText("Musician / Dholki", "වාද්‍ය ශිල්පී")),
    KARANAM(BilingualText("Karanam Artist", "කරණම් ශිල්පී")),
    FEMALE_ARTIST(BilingualText("Female Artist", "කලා ශිල්පිනිය")),
    OTHER(BilingualText("Stage Artist", "රංගන ශිල්පී"));

    companion object {
        fun safeFrom(raw: String?): GroupArtistCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class GroupMediaCategory(val label: BilingualText) {
    SARASWATHI_POOJA(BilingualText("1. Saraswathi Pooja", "1. සරසවි පූජා")),
    DRAMA_SONGS(BilingualText("2. Drama Songs", "2. නාට්‍ය ගීත")),
    DRAMA_SCENES(BilingualText("3. Drama Scenes", "3. නාට්‍ය කොටස්")),
    PHOTOS(BilingualText("4. Photos", "4. ඡායාරූප")),
    POSTERS(BilingualText("5. Show Posters", "5. සංදර්ශන පෝස්ටර්")),
    MP3_AUDIO(BilingualText("6. Drama Songs (MP3)", "6. MP3 නාට්‍ය ගීත"));

    companion object {
        fun safeFrom(raw: String?): GroupMediaCategory =
            entries.firstOrNull { it.name == raw } ?: DRAMA_SCENES
    }
}

enum class MediaSourcePlatform(val badgeLabel: String) {
    YOUTUBE("YouTube"),
    FACEBOOK("Facebook"),
    TIKTOK("TikTok"),
    IMAGE("Photo"),
    MP3("MP3 Audio"),
    WEB("Video Link");

    companion object {
        fun safeFrom(raw: String?): MediaSourcePlatform =
            entries.firstOrNull { it.name == raw } ?: WEB

        fun detectFromUrl(url: String, category: GroupMediaCategory): MediaSourcePlatform {
            val lower = url.trim().lowercase()
            return when {
                lower.startsWith("data:image/") -> IMAGE
                lower.startsWith("chunked://") || lower.startsWith("data:audio/") || lower.endsWith(".mp3") -> MP3
                category == GroupMediaCategory.MP3_AUDIO -> MP3
                lower.contains("youtube.com") || lower.contains("youtu.be") -> YOUTUBE
                lower.contains("facebook.com") || lower.contains("fb.watch") || lower.contains("fb.com") -> FACEBOOK
                lower.contains("tiktok.com") || lower.contains("vm.tiktok.com") -> TIKTOK
                (category == GroupMediaCategory.PHOTOS || category == GroupMediaCategory.POSTERS) -> IMAGE
                else -> WEB
            }
        }

        fun detectForArtistMedia(url: String, mediaType: ArtistMediaType): MediaSourcePlatform {
            val lower = url.trim().lowercase()
            return when {
                lower.startsWith("data:image/") -> IMAGE
                mediaType == ArtistMediaType.PHOTO -> IMAGE
                lower.contains("youtube.com") || lower.contains("youtu.be") -> YOUTUBE
                lower.contains("facebook.com") || lower.contains("fb.watch") || lower.contains("fb.com") -> FACEBOOK
                lower.contains("tiktok.com") || lower.contains("vm.tiktok.com") -> TIKTOK
                else -> WEB
            }
        }
    }
}

enum class CloudArtistType(val label: BilingualText) {
    SINGER(BilingualText("Vocalist", "ගායන ශිල්පී")),
    MUSICIAN(BilingualText("Dholki / Musician", "වාද්‍ය ශිල්පී")),
    PERFORMER(BilingualText("Stage Performer", "රංගන ශිල්පී")),
    DIALOGUE(BilingualText("Dialogue Artist", "දෙබස් කථන ශිල්පී")),
    COMEDY(BilingualText("Comedy / Wikata", "විකට රංගන ශිල්පී")),
    KARANAM(BilingualText("Karanam Artist", "කරණම් ශිල්පී")),
    FEMALE_ARTIST(BilingualText("Female Artist", "කලා ශිල්පිනිය")),
    DIRECTOR(BilingualText("Drama Director", "නාට්‍ය අධ්‍යක්ෂක"));

    companion object {
        fun safeFrom(raw: String?): CloudArtistType =
            entries.firstOrNull { it.name == raw } ?: PERFORMER
    }
}

enum class ArtistMediaType(val label: BilingualText) {
    VIDEO(BilingualText("Video Link", "වීඩියෝ සබැඳිය")),
    PHOTO(BilingualText("Photo", "ඡායාරූපය"));

    companion object {
        fun safeFrom(raw: String?): ArtistMediaType =
            entries.firstOrNull { it.name == raw } ?: VIDEO
    }
}

enum class ReviewTargetType {
    DRAMA_GROUP,
    ARTIST,
    SOUND_PROVIDER
}

enum class ShowcaseMediaType(val label: BilingualText) {
    HD_PHOTO(BilingualText("HD Photo", "HD ඡායාරූපය")),
    VIDEO_20S(BilingualText("30s Video", "තත්. 30 වීඩියෝ"));

    companion object {
        fun safeFrom(raw: String?): ShowcaseMediaType =
            entries.firstOrNull { it.name == raw } ?: HD_PHOTO
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val role: String = UserRole.AUDIENCE.name,
    val bio: String = "",
    val photoUrl: String? = null,
    val favoriteSongIds: List<String> = emptyList(),
    val favoriteDramaIds: List<String> = emptyList(),
    val followedArtistIds: List<String> = emptyList(),
    val followedGroupIds: List<String> = emptyList(),
    val interestedEventIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun roleEnum(): UserRole = UserRole.safeFrom(role)
}

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorRole: String = UserRole.AUDIENCE.name,
    val category: String = PostCategory.HERITAGE.name,
    val content: String = "",
    val relatedTag: String? = null,
    val visibility: String = "PUBLIC",
    val likedByUids: List<String> = emptyList(),
    val likeCount: Long = 0L,
    val commentCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): PostCategory = PostCategory.safeFrom(category)
    fun roleEnum(): UserRole = UserRole.safeFrom(authorRole)
}

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val text: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudDramaGroup(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val visibility: String = "PUBLIC",
    val groupName: String = "",
    val province: String = "",
    val bannerPhoto: String? = null,
    val description: String = "",
    val artistCount: Long = 1L,
    val directorName: String = "",
    val directorPhone: String = "",
    val directorPhoto: String? = null,
    val bookingContactName: String = "",
    val bookingContactPhone: String = "",
    val pastPerformances: List<String> = emptyList(),
    val upcomingLocations: List<String> = emptyList(),
    val whatsappLink: String? = null,
    val youtubeLink: String? = null,
    val tiktokLink: String? = null,
    val facebookLink: String? = null,
    val nextShowTown: String = "",
    val nextShowVillage: String = "",
    val nextShowDate: String = "",
    val nextShowTime: String = "",
    @ServerTimestamp val nextShowUpdatedAt: Timestamp? = null,
    val ratingTotal: Long = 0L,
    val ratingCount: Long = 0L,
    val ratingAverage: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun hasNextShow(): Boolean =
        nextShowDate.isNotBlank() && (nextShowTown.isNotBlank() || nextShowVillage.isNotBlank())
}

@Keep
@IgnoreExtraProperties
data class GroupArtistMember(
    @DocumentId val id: String = "",
    val groupId: String = "",
    val ownerId: String = "",
    val visibility: String = "PUBLIC",
    val name: String = "",
    val roleCategory: String = GroupArtistCategory.OTHER.name,
    val roleTitle: String = "",
    val photoUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun roleCategoryEnum(): GroupArtistCategory = GroupArtistCategory.safeFrom(roleCategory)
}

@Keep
@IgnoreExtraProperties
data class GroupMediaItem(
    @DocumentId val id: String = "",
    val groupId: String = "",
    val groupName: String = "",
    val ownerId: String = "",
    val visibility: String = "PUBLIC",
    val category: String = GroupMediaCategory.DRAMA_SCENES.name,
    val title: String = "",
    val mediaUrl: String = "",
    val sourcePlatform: String = MediaSourcePlatform.WEB.name,
    val chunkCount: Long = 0L,
    val mimeType: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun categoryEnum(): GroupMediaCategory = GroupMediaCategory.safeFrom(category)
    fun platformEnum(): MediaSourcePlatform = MediaSourcePlatform.safeFrom(sourcePlatform)
}

@Keep
@IgnoreExtraProperties
data class CloudArtistProfile(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val visibility: String = "PUBLIC",
    val name: String = "",
    val artistType: String = CloudArtistType.PERFORMER.name,
    val roleTitle: String = "",
    val district: String = "",
    val contactPhone: String = "",
    val bio: String = "",
    val photoUrl: String? = null,
    val whatsappLink: String? = null,
    val youtubeLink: String? = null,
    val tiktokLink: String? = null,
    val facebookLink: String? = null,
    val ratingTotal: Long = 0L,
    val ratingCount: Long = 0L,
    val ratingAverage: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun artistTypeEnum(): CloudArtistType = CloudArtistType.safeFrom(artistType)
}

@Keep
@IgnoreExtraProperties
data class ArtistMediaItem(
    @DocumentId val id: String = "",
    val artistId: String = "",
    val ownerId: String = "",
    val visibility: String = "PUBLIC",
    val mediaType: String = ArtistMediaType.VIDEO.name,
    val title: String = "",
    val mediaUrl: String = "",
    val sourcePlatform: String = MediaSourcePlatform.WEB.name,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun mediaTypeEnum(): ArtistMediaType = ArtistMediaType.safeFrom(mediaType)
    fun platformEnum(): MediaSourcePlatform = MediaSourcePlatform.safeFrom(sourcePlatform)
}

@Keep
@IgnoreExtraProperties
data class EntityReview(
    @DocumentId val id: String = "",
    val targetType: String = ReviewTargetType.DRAMA_GROUP.name,
    val targetId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudSoundProvider(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val visibility: String = "PUBLIC",
    val companyName: String = "",
    val province: String = "",
    val bannerPhoto: String? = null,
    val equipmentTypes: List<String> = emptyList(),
    val equipmentDetails: String = "",
    val transportFee: String = "",
    val dailyRate: String = "",
    val contactPhone: String = "",
    val whatsappLink: String? = null,
    val youtubeLink: String? = null,
    val tiktokLink: String? = null,
    val facebookLink: String? = null,
    val ratingTotal: Long = 0L,
    val ratingCount: Long = 0L,
    val ratingAverage: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SoundEquipmentPhoto(
    @DocumentId val id: String = "",
    val providerId: String = "",
    val ownerId: String = "",
    val visibility: String = "PUBLIC",
    val title: String = "",
    val photoUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ShowcaseMediaItem(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val authorGroupName: String? = null,
    val visibility: String = "PUBLIC",
    val mediaType: String = ShowcaseMediaType.HD_PHOTO.name,
    val title: String = "",
    val description: String = "",
    val durationSeconds: Long = 0L,
    val previewData: String = "",
    val chunkCount: Long = 0L,
    val mimeType: String = "image/jpeg",
    val localFileSizeBytes: Long = 0L,
    val likedByUids: List<String> = emptyList(),
    val likeCount: Long = 0L,
    val commentCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun mediaTypeEnum(): ShowcaseMediaType = ShowcaseMediaType.safeFrom(mediaType)
}

@Keep
@IgnoreExtraProperties
data class ShowcaseMediaComment(
    @DocumentId val id: String = "",
    val mediaId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val text: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicUserSummary(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val role: String = UserRole.AUDIENCE.name,
    val photoUrl: String? = null,
    val groupName: String? = null,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun roleEnum(): UserRole = UserRole.safeFrom(role)
}

@Keep
@IgnoreExtraProperties
data class ChatConversation(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val participant1Id: String = "",
    val participant1Name: String = "",
    val participant1Photo: String? = null,
    val participant1Group: String? = null,
    val participant2Id: String = "",
    val participant2Name: String = "",
    val participant2Photo: String? = null,
    val participant2Group: String? = null,
    val lastMessage: String = "",
    val lastSenderId: String = "",
    @ServerTimestamp val lastMessageAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun peerId(currentUserId: String): String =
        if (participant1Id == currentUserId) participant2Id else participant1Id

    fun peerName(currentUserId: String): String =
        if (participant1Id == currentUserId) participant2Name else participant1Name

    fun peerPhoto(currentUserId: String): String? =
        if (participant1Id == currentUserId) participant2Photo else participant1Photo

    fun peerGroup(currentUserId: String): String? =
        if (participant1Id == currentUserId) participant2Group else participant1Group
}

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val chatId: String = "",
    val participantIds: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class AppPreferences(
    val language: AppLanguage = AppLanguage.EN,
    val eventNotificationsEnabled: Boolean = true,
    val communityNotificationsEnabled: Boolean = true,
    val publicProfileVisible: Boolean = true,
    val savedUserEmail: String? = null,
    val savedUserName: String? = null,
    val hasSignedOutManually: Boolean = false,
    val notifiedShowKeys: Set<String> = emptySet()
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
