package com.example.model

import androidx.annotation.DrawableRes
import com.example.localization.AppLanguage
import com.example.localization.BilingualText

enum class SongCategory(val label: BilingualText) {
    SARASWATHI_POOJA(BilingualText("Saraswathi Pooja", "සරස්වතී පූජා")),
    ROYAL_COURT(BilingualText("Royal Court", "රාජ සභාව")),
    FOLK_DHOLKI(BilingualText("Folk & Dholki", "ඩොල්කි සහ ජන ගී")),
    MELODIC_ARIA(BilingualText("Melodic Aria", "විරහ හා ගීතාලංකාර")),
    COMEDY_WIKATA(BilingualText("Comedy / Wikata", "විකට ගීත"))
}

enum class DramaCategory(val label: BilingualText) {
    HISTORICAL(BilingualText("Historical Legend", "ඓතිහාසික")),
    MYTHOLOGICAL(BilingualText("Jataka & Myth", "ජාතක කතා")),
    RITUAL_DANCE(BilingualText("Saraswathi & Mudra", "පූජා සහ මුද්‍රා")),
    SATIRE_WIKATA(BilingualText("Wikata Satire", "විකට ජවනිකා"))
}

enum class DramaFormat(val label: BilingualText) {
    FULL_LENGTH(BilingualText("Full-Length", "සම්පූර්ණ නාට්‍ය")),
    SHORT_CLIP(BilingualText("Short Clip", "කෙටි දර්ශන"))
}

enum class ArtistRole(val label: BilingualText) {
    SINGER(BilingualText("Vocalist", "ගායක ශිල්පී")),
    MUSICIAN(BilingualText("Dholki & Bera", "වාද්‍ය ශිල්පී")),
    PERFORMER(BilingualText("Drama Artist", "රංගන ශිල්පී"))
}

data class JahutaSong(
    val id: String,
    val title: BilingualText,
    val artistId: String,
    val artistName: BilingualText,
    val category: SongCategory,
    val durationSeconds: Int,
    val tempoBpm: Int,
    val basePitchHz: Double,
    val instruments: BilingualText,
    val lyricsExcerpt: BilingualText,
    @DrawableRes val artworkRes: Int
) {
    fun durationFormatted(): String {
        val m = durationSeconds / 60
        val s = durationSeconds % 60
        return "%d:%02d".format(m, s)
    }
}

data class DramaChapter(
    val title: BilingualText,
    val timestampLabel: String,
    val description: BilingualText
)

data class DramaPerformance(
    val id: String,
    val title: BilingualText,
    val groupId: String,
    val groupName: BilingualText,
    val category: DramaCategory,
    val format: DramaFormat,
    val durationLabel: String,
    val synopsis: BilingualText,
    val castHighlight: BilingualText,
    val chapters: List<DramaChapter>,
    @DrawableRes val posterRes: Int,
    val isFeatured: Boolean = false
)

data class ArtistProfile(
    val id: String,
    val name: BilingualText,
    val role: ArtistRole,
    val district: BilingualText,
    val yearsActive: Int,
    val biography: BilingualText,
    val signatureWorks: List<BilingualText>,
    @DrawableRes val portraitRes: Int,
    val baseFollowers: Int,
    val contactPhone: String = "",
    val youtubeLink: String? = null,
    val facebookLink: String? = null,
    val baseRating: Double = 4.6,
    val baseRatingCount: Int = 14
)

data class SampleGroupArtist(
    val name: BilingualText,
    val roleCategory: GroupArtistCategory,
    @DrawableRes val portraitRes: Int
)

data class SampleGroupMedia(
    val id: String,
    val category: GroupMediaCategory,
    val title: BilingualText,
    val mediaUrl: String,
    val platform: MediaSourcePlatform
)

data class DramaGroup(
    val id: String,
    val name: BilingualText,
    val originDistrict: BilingualText,
    val foundedYear: Int,
    val artistCount: Int,
    val directorName: BilingualText,
    val directorPhone: String,
    @DrawableRes val directorPhotoRes: Int,
    val bookingContactName: BilingualText,
    val bookingContactPhone: String,
    val description: BilingualText,
    val members: List<BilingualText>,
    val featuredArtists: List<SampleGroupArtist>,
    val contactPhone: String,
    val contactEmail: String,
    val performanceHistory: List<BilingualText>,
    val upcomingLocations: List<BilingualText>,
    val whatsappLink: String? = null,
    val youtubeLink: String? = null,
    val tiktokLink: String? = null,
    val facebookLink: String? = null,
    val sampleMedia: List<SampleGroupMedia> = emptyList(),
    @DrawableRes val bannerRes: Int,
    val baseFollowers: Int,
    val baseRating: Double = 4.6,
    val baseRatingCount: Int = 18
)

data class CulturalEvent(
    val id: String,
    val title: BilingualText,
    val dateLabel: BilingualText,
    val timeLabel: BilingualText,
    val venue: BilingualText,
    val district: BilingualText,
    val featuringGroup: BilingualText,
    val organizerName: BilingualText,
    val organizerPhone: String,
    val description: BilingualText,
    @DrawableRes val posterRes: Int
)

fun <T> BilingualText.resolve(language: AppLanguage): String = get(language)
