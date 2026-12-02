package com.example.data

import com.example.R
import com.example.localization.BilingualText
import com.example.model.ArtistProfile
import com.example.model.ArtistRole
import com.example.model.CulturalEvent
import com.example.model.DramaCategory
import com.example.model.DramaChapter
import com.example.model.DramaFormat
import com.example.model.DramaGroup
import com.example.model.DramaPerformance
import com.example.model.GroupArtistCategory
import com.example.model.GroupMediaCategory
import com.example.model.JahutaSong
import com.example.model.MediaSourcePlatform
import com.example.model.SampleGroupArtist
import com.example.model.SampleGroupMedia
import com.example.model.SongCategory

object SampleCulturalCatalog {

    val artists: List<ArtistProfile> = listOf(
        ArtistProfile(
            id = "artist_wimalarathna",
            name = BilingualText("Panadaragama Wimalarathna", "පනාදරගම විමලරත්න"),
            role = ArtistRole.SINGER,
            district = BilingualText("Wariyapola, Kurunegala", "වාරියපොළ, කුරුණෑගල"),
            yearsActive = 38,
            biography = BilingualText(
                "Renowned Wayamba Geetha Natya maestro celebrating four decades of overnight Saraswathi Pooja invocations and royal court vocals.",
                "වසර හතළිහකට ආසන්න කාලයක් වයඹ පළාතේ සරස්වතී පූජා ගායනා සහ රාජ සභා ගීත නාට්‍ය කලාව පෝෂණය කළ ප්‍රවීණ ගායන ශිල්පියෙකි."
            ),
            signatureWorks = listOf(
                BilingualText("Saraswathi Pooja Vandana", "සරස්වතී පූජා වන්දනා"),
                BilingualText("Siri Sangabo Raja Geethaya", "සිරි සඟබෝ රාජ ගීතය")
            ),
            portraitRes = R.drawable.img_jahuta_drama_scene,
            baseFollowers = 1420,
            contactPhone = "+94 77 226 8410",
            youtubeLink = "https://www.youtube.com/results?search_query=jahuta+geetha+natya",
            baseRating = 4.9,
            baseRatingCount = 28
        ),
        ArtistProfile(
            id = "artist_bandara",
            name = BilingualText("D.M. Karunaratne Bandara", "ඩී.එම්. කරුණාරත්න බණ්ඩාර"),
            role = ArtistRole.MUSICIAN,
            district = BilingualText("Nikaweratiya, Wayamba", "නිකවැරටිය, වයඹ"),
            yearsActive = 31,
            biography = BilingualText(
                "Master Dholki and Gatabera percussionist known for lightning-fast Kasthiram tempo transitions during all-night folk stages.",
                "එළිමහන් රාත්‍රී ජහුටා වේදිකාවේ වේගවත් කස්තිරම් සහ ඩොල්කි තාල වාදනයෙන් ප්‍රේක්ෂකයන් මන්මත් කරන ප්‍රවීණ වාද්‍ය ශිල්පියෙකි."
            ),
            signatureWorks = listOf(
                BilingualText("Wayamba Dholki Talaya", "වයඹ ඩොල්කි තාලය"),
                BilingualText("Sardhapathi Adaw Nada", "සර්ධාපති අඩව් නාද")
            ),
            portraitRes = R.drawable.img_jahuta_dholki_music,
            baseFollowers = 1185,
            contactPhone = "+94 71 226 1192",
            baseRating = 4.8,
            baseRatingCount = 21
        ),
        ArtistProfile(
            id = "artist_kumarihamy",
            name = BilingualText("Ranjani Kumarihamy", "රංජනී කුමාරිහාමි"),
            role = ArtistRole.PERFORMER,
            district = BilingualText("Anuradhapura, Rajarata", "අනුරාධපුර, රජරට"),
            yearsActive = 24,
            biography = BilingualText(
                "Classical mudra dancer and lead queen protagonist blending Kandyan elegance with North Central lyrical dialogue.",
                "උඩරට මුද්‍රා නර්තනය හා රජරට ගැමි දෙබස් කථනය මුසු කරමින් රැජින චරිතයට ජීවය දෙන ප්‍රමුඛ රංගන ශිල්පිනියකි."
            ),
            signatureWorks = listOf(
                BilingualText("Saraswathi Pooja Mudra", "සරස්වතී පූජා මුද්‍රා"),
                BilingualText("Madri Devi Vilapaya", "මද්‍රි දේවී විලාපය")
            ),
            portraitRes = R.drawable.img_jahuta_stage_hero,
            baseFollowers = 1650,
            contactPhone = "+94 71 904 5521",
            baseRating = 4.9,
            baseRatingCount = 32
        ),
        ArtistProfile(
            id = "artist_somasiri",
            name = BilingualText("H.A. Somasiri Perera", "එච්.ඒ. සෝමසිරි පෙරේරා"),
            role = ArtistRole.PERFORMER,
            district = BilingualText("Kurunegala", "කුරුණෑගල"),
            yearsActive = 29,
            biography = BilingualText(
                "Beloved Wikata court jester and improvisational folk satirist bringing laughter to midnight audiences across rural Sri Lanka.",
                "මැදියම් රැයේ ප්‍රේක්ෂකයන් සිනා සාගරයක ගිල්වන සම්ප්‍රදායික විකට මන්ත්‍රී චරිත නිරූපණයේ දක්ෂ ශිල්පියෙකි."
            ),
            signatureWorks = listOf(
                BilingualText("Wikata Mantri Sinaha", "විකට මන්ත්‍රී සිනහා"),
                BilingualText("Adhikarana Wikata Jawani", "අධිකරණ විකට ජවනිකාව")
            ),
            portraitRes = R.drawable.img_jahuta_drama_scene,
            baseFollowers = 1310,
            contactPhone = "+94 77 482 1930",
            baseRating = 4.7,
            baseRatingCount = 19
        ),
        ArtistProfile(
            id = "artist_jayasena",
            name = BilingualText("K.G. Jayasena", "කේ.ජී. ජයසේන"),
            role = ArtistRole.MUSICIAN,
            district = BilingualText("Kandy", "මහනුවර"),
            yearsActive = 27,
            biography = BilingualText(
                "Harmonium and flute accompanist preserving authentic North Indian ragas adapted for Sri Lankan Jahuta Geetha Natya.",
                "ජහුටා ගීත නාට්‍යයට ආවේණික සර්පිනා සහ බටනලා රාගධාරී තනු සම්ප්‍රදාය රැකගන්නා ප්‍රවීණ සංගීතඥයෙකි."
            ),
            signatureWorks = listOf(
                BilingualText("Kumarayage Viraha Geethaya", "කුමාරයාගේ විරහ ගීතය"),
                BilingualText("Arunalu Pahana", "අරුණළු පහන")
            ),
            portraitRes = R.drawable.img_jahuta_dholki_music,
            baseFollowers = 940,
            contactPhone = "+94 77 615 8820",
            baseRating = 4.6,
            baseRatingCount = 15
        ),
        ArtistProfile(
            id = "artist_tilakaratne",
            name = BilingualText("Sujatha Tilakaratne", "සුජාතා තිලකරත්න"),
            role = ArtistRole.SINGER,
            district = BilingualText("Pannala, Wayamba", "පන්නල, වයඹ"),
            yearsActive = 19,
            biography = BilingualText(
                "High-register folk soprano renowned for dawn finale blessings and royal duet ballads.",
                "අරුණළු උදාවන තෙක් පැවැත්වෙන ජහුටා රංගනයන්හි මධුර ගායනා ඉදිරිපත් කරන ජනප්‍රිය ගායන ශිල්පිනියකි."
            ),
            signatureWorks = listOf(
                BilingualText("Arunalu Pahana", "අරුණළු පහන"),
                BilingualText("Saraswathi Pooja Vandana", "සරස්වතී පූජා වන්දනා")
            ),
            portraitRes = R.drawable.img_jahuta_event_poster,
            baseFollowers = 1090,
            contactPhone = "+94 76 318 4402",
            baseRating = 4.8,
            baseRatingCount = 17
        )
    )

    val songs: List<JahutaSong> = listOf(
        JahutaSong(
            id = "song_saraswathi_pooja",
            title = BilingualText("Saraswathi Pooja Vandana", "සරස්වතී පූජා වන්දනා"),
            artistId = "artist_wimalarathna",
            artistName = BilingualText("Panadaragama Wimalarathna", "පනාදරගම විමලරත්න"),
            category = SongCategory.SARASWATHI_POOJA,
            durationSeconds = 214,
            tempoBpm = 96,
            basePitchHz = 261.63,
            instruments = BilingualText("Dholki • Harmonium • Thalampata", "ඩොල්කි • සර්පිනා • තාලම්පට"),
            lyricsExcerpt = BilingualText(
                "Veena pusthaka dharini, bless this sacred stage before the oil lamps glow...",
                "වීණා පුස්තක ධාරිණී සරස්වතී මෑණියනේ, මේ රංග මණ්ඩපයට ආශීර්වාද කළ මැනව..."
            ),
            artworkRes = R.drawable.img_jahuta_dholki_music
        ),
        JahutaSong(
            id = "song_raja_sabhava",
            title = BilingualText("Raja Sabhava Giri Nadha", "රාජ සභාව ගිරි නාද"),
            artistId = "artist_wimalarathna",
            artistName = BilingualText("Panadaragama Wimalarathna", "පනාදරගම විමලරත්න"),
            category = SongCategory.ROYAL_COURT,
            durationSeconds = 188,
            tempoBpm = 114,
            basePitchHz = 293.66,
            instruments = BilingualText("Gatabera • Dholki • Horanawa", "ගැටබෙර • ඩොල්කි • හොරණෑ"),
            lyricsExcerpt = BilingualText(
                "Herald the golden throne of Wayamba, ministers assemble at royal command...",
                "වයඹ රන් සිහසුන අභියස ඇමති මඩුල්ල රැස්වෙති, රාජ අණ පරිදි..."
            ),
            artworkRes = R.drawable.img_jahuta_stage_hero
        ),
        JahutaSong(
            id = "song_wayamba_dholki",
            title = BilingualText("Wayamba Dholki Talaya", "වයඹ ඩොල්කි තාලය"),
            artistId = "artist_bandara",
            artistName = BilingualText("D.M. Karunaratne Bandara", "ඩී.එම්. කරුණාරත්න බණ්ඩාර"),
            category = SongCategory.FOLK_DHOLKI,
            durationSeconds = 162,
            tempoBpm = 138,
            basePitchHz = 329.63,
            instruments = BilingualText("Double Dholki • Yak Bera • Cymbals", "ඩොල්කි • යක් බෙර • කයිතාලම්"),
            lyricsExcerpt = BilingualText(
                "Thaka dhon thakita dhon — village footsteps dance beneath the starry Banyan tree.",
                "තක දොං තකිට දොං — නුග රුක යට ගැමි පාද තාලයට නැටවෙයි."
            ),
            artworkRes = R.drawable.img_jahuta_dholki_music
        ),
        JahutaSong(
            id = "song_viraha_geethaya",
            title = BilingualText("Kumarayage Viraha Geethaya", "කුමාරයාගේ විරහ ගීතය"),
            artistId = "artist_jayasena",
            artistName = BilingualText("K.G. Jayasena", "කේ.ජී. ජයසේන"),
            category = SongCategory.MELODIC_ARIA,
            durationSeconds = 245,
            tempoBpm = 78,
            basePitchHz = 220.0,
            instruments = BilingualText("Harmonium • Flute • Soft Dholki", "සර්පිනා • බටනලා • මෘදු ඩොල්කි"),
            lyricsExcerpt = BilingualText(
                "O gentle moon above the paddy fields, carry my longing across the palace gates...",
                "කෙත් යායට ඉහළින් පෑයූ සඳවතියේ, මාගේ විරහ ගීය රජ වාසලට ගෙන යන්න..."
            ),
            artworkRes = R.drawable.img_jahuta_drama_scene
        ),
        JahutaSong(
            id = "song_wikata_mantri",
            title = BilingualText("Wikata Mantri Sinaha", "විකට මන්ත්‍රී සිනහා"),
            artistId = "artist_somasiri",
            artistName = BilingualText("H.A. Somasiri Perera", "එච්.ඒ. සෝමසිරි පෙරේරා"),
            category = SongCategory.COMEDY_WIKATA,
            durationSeconds = 154,
            tempoBpm = 126,
            basePitchHz = 349.23,
            instruments = BilingualText("Dholki • Rabana • Comic Bells", "ඩොල්කි • රබන් • ගෙජ්ජි"),
            lyricsExcerpt = BilingualText(
                "When the minister forgets the royal decree, even the palace guards burst into song!",
                "මන්ත්‍රීතුමාට රාජ නියෝගය අමතක වූ කල මුළු රාජ සභාවම සිනාසෙයි!"
            ),
            artworkRes = R.drawable.img_jahuta_drama_scene
        ),
        JahutaSong(
            id = "song_arunalu_pahana",
            title = BilingualText("Arunalu Pahana", "අරුණළු පහන"),
            artistId = "artist_tilakaratne",
            artistName = BilingualText("Sujatha Tilakaratne", "සුජාතා තිලකරත්න"),
            category = SongCategory.SARASWATHI_POOJA,
            durationSeconds = 202,
            tempoBpm = 88,
            basePitchHz = 246.94,
            instruments = BilingualText("Harmonium • Dholki • Temple Bells", "සර්පිනා • ඩොල්කි • ඝණ්ටාර"),
            lyricsExcerpt = BilingualText(
                "As dawn gilds the Kurunegala hills, may peace and harvest bless every home.",
                "කුරුණෑගල කඳු මුදුනට අරුණළු වැටෙන විට සැම නිවසකටම සෙත් ශාන්තිය උදා වේවා."
            ),
            artworkRes = R.drawable.img_jahuta_event_poster
        )
    )

    val dramaGroups: List<DramaGroup> = listOf(
        DramaGroup(
            id = "group_wariyapola",
            name = BilingualText("Wariyapola Kala Sangamaya", "වාරියපොළ කලා සංගමය"),
            originDistrict = BilingualText("Wayamba • Wariyapola, Kurunegala", "වයඹ පළාත • වාරියපොළ, කුරුණෑගල"),
            foundedYear = 1968,
            artistCount = 26,
            directorName = BilingualText("Panadaragama Wimalarathna", "පනාදරගම විමලරත්න"),
            directorPhone = "+94 77 226 8410",
            directorPhotoRes = R.drawable.img_jahuta_drama_scene,
            bookingContactName = BilingualText("M.B. Herath (Organizer)", "එම්.බී. හේරත් (සංවිධායක)"),
            bookingContactPhone = "+94 77 482 1930",
            description = BilingualText(
                "Pioneering rural Geetha Natya troupe preserving classical Sardhapathi choreography, overnight royal dramas, and Dholki mastery.",
                "සර්ධාපති සම්ප්‍රදාය හා එළිමහන් රාත්‍රී ගීත නාට්‍ය කලාව අඛණ්ඩව රැකගෙන එන පුරෝගාමී කලා සංගමයකි."
            ),
            members = listOf(
                BilingualText("Panadaragama Wimalarathna (Director & Lead Vocal)", "පනාදරගම විමලරත්න (අධ්‍යක්ෂක හා ප්‍රධාන ගායන)"),
                BilingualText("H.A. Somasiri Perera (Wikata Comedian)", "එච්.ඒ. සෝමසිරි පෙරේරා (විකට රංගන ශිල්පී)"),
                BilingualText("D.M. Karunaratne Bandara (Dholki)", "ඩී.එම්. කරුණාරත්න බණ්ඩාර (ඩොල්කි)")
            ),
            featuredArtists = listOf(
                SampleGroupArtist(BilingualText("H.A. Somasiri Perera", "එච්.ඒ. සෝමසිරි පෙරේරා"), GroupArtistCategory.COMEDY, R.drawable.img_jahuta_drama_scene),
                SampleGroupArtist(BilingualText("Upali Disanayake", "උපාලි දිසානායක"), GroupArtistCategory.DIALOGUE, R.drawable.img_jahuta_stage_hero),
                SampleGroupArtist(BilingualText("D.M. Karunaratne", "ඩී.එම්. කරුණාරත්න"), GroupArtistCategory.MUSICIAN, R.drawable.img_jahuta_dholki_music),
                SampleGroupArtist(BilingualText("Ranjani Kumarihamy", "රංජනී කුමාරිහාමි"), GroupArtistCategory.FEMALE_ARTIST, R.drawable.img_jahuta_event_poster)
            ),
            contactPhone = "+94 37 226 8410",
            contactEmail = "booking@wariyapolajahuta.lk",
            performanceHistory = listOf(
                BilingualText("2025 • Kurunegala Esala Perahera Cultural Stage", "2025 • කුරුණෑගල ඇසළ සංස්කෘතික වේදිකාව"),
                BilingualText("2024 • National Folk Theatre Festival, Colombo", "2024 • ජාතික ජන නාට්‍ය උළෙල, කොළඹ"),
                BilingualText("2023 • Wariyapola Sri Sumangala Grounds", "2023 • වාරියපොළ ශ්‍රී සුමංගල ක්‍රීඩාංගණය")
            ),
            upcomingLocations = listOf(
                BilingualText("Dec 19 • Wariyapola Sri Sumangala Grounds", "දෙසැම්බර් 19 • වාරියපොළ ශ්‍රී සුමංගල ක්‍රීඩාංගණය"),
                BilingualText("Jan 16 • Kuliyapitiya Town Hall Stage", "ජනවාරි 16 • කුලියාපිටිය නගර ශාලා වේදිකාව")
            ),
            whatsappLink = "https://wa.me/94772268410",
            youtubeLink = "https://www.youtube.com/results?search_query=sri+lanka+jahuta+geetha+natya",
            tiktokLink = "https://www.tiktok.com/search?q=jahuta%20natya",
            facebookLink = "https://www.facebook.com/search/top/?q=jahuta%20geetha%20natya",
            sampleMedia = listOf(
                SampleGroupMedia("m1", GroupMediaCategory.SARASWATHI_POOJA, BilingualText("Saraswathi Pooja Oil Lamp Invocation", "සරස්වතී පූජා පහන් ආශීර්වාදය"), "https://www.youtube.com/results?search_query=saraswathi+pooja+jahuta", MediaSourcePlatform.WEB),
                SampleGroupMedia("m2", GroupMediaCategory.DRAMA_SONGS, BilingualText("Siri Sangabo Raja Geethaya", "සිරි සඟබෝ රාජ ගීතය"), "https://www.youtube.com/results?search_query=jahuta+geetha", MediaSourcePlatform.WEB),
                SampleGroupMedia("m3", GroupMediaCategory.DRAMA_SCENES, BilingualText("Wikata Minister Court Dialogue", "විකට මන්ත්‍රී රාජ සභා දෙබස්"), "https://www.youtube.com/results?search_query=jahuta+wikata", MediaSourcePlatform.WEB)
            ),
            bannerRes = R.drawable.img_jahuta_stage_hero,
            baseFollowers = 2480,
            baseRating = 4.8,
            baseRatingCount = 34
        ),
        DramaGroup(
            id = "group_sardhapathi",
            name = BilingualText("Wayamba Sardhapathi Natya Mandapaya", "වයඹ සර්ධාපති නාට්‍ය මණ්ඩපය"),
            originDistrict = BilingualText("Wayamba • Nikaweratiya, Kurunegala", "වයඹ පළාත • නිකවැරටිය, කුරුණෑගල"),
            foundedYear = 1979,
            artistCount = 22,
            directorName = BilingualText("Nimal Wijesinghe", "නිමල් විජේසිංහ"),
            directorPhone = "+94 71 226 1192",
            directorPhotoRes = R.drawable.img_jahuta_dholki_music,
            bookingContactName = BilingualText("P. Wijeratne (Secretary)", "පී. විජේරත්න (ලේකම්)"),
            bookingContactPhone = "+94 76 318 4402",
            description = BilingualText(
                "Dedicated to 1940s-era Wayamba Adaw and Kasthiram rhythmic footwork blended with traditional Jataka musical dramas.",
                "1940 දශකයේ වයඹ අඩව් හා කස්තිරම් නර්තන ශෛලීන් ජාතක කතා ගීත නාට්‍ය සමඟ ඉදිරිපත් කරන කණ්ඩායමකි."
            ),
            members = listOf(
                BilingualText("Nimal Wijesinghe (Stage Director)", "නිමල් විජේසිංහ (වේදිකා අධ්‍යක්ෂ)"),
                BilingualText("Sujatha Tilakaratne (Vocalist)", "සුජාතා තිලකරත්න (ගායන)"),
                BilingualText("D.M. Karunaratne Bandara (Percussion)", "ඩී.එම්. කරුණාරත්න බණ්ඩාර (වාද්‍ය)")
            ),
            featuredArtists = listOf(
                SampleGroupArtist(BilingualText("Sujatha Tilakaratne", "සුජාතා තිලකරත්න"), GroupArtistCategory.FEMALE_ARTIST, R.drawable.img_jahuta_event_poster),
                SampleGroupArtist(BilingualText("Nimal Wijesinghe", "නිමල් විජේසිංහ"), GroupArtistCategory.DIALOGUE, R.drawable.img_jahuta_drama_scene),
                SampleGroupArtist(BilingualText("Sumith Bandara", "සුමිත් බණ්ඩාර"), GroupArtistCategory.KARANAM, R.drawable.img_jahuta_stage_hero)
            ),
            contactPhone = "+94 37 226 1192",
            contactEmail = "info@sardhapathimandapaya.lk",
            performanceHistory = listOf(
                BilingualText("2025 • Nikaweratiya Maha Vihara Night Festival", "2025 • නිකවැරටිය මහා විහාර රාත්‍රී උළෙල"),
                BilingualText("2024 • Panduwasnuwara Heritage Evening", "2024 • පඬුවස්නුවර උරුම සන්ධ්‍යාව")
            ),
            upcomingLocations = listOf(
                BilingualText("Jan 09 • Nikaweratiya Town Courtyard", "ජනවාරි 09 • නිකවැරටිය නගර මළුව")
            ),
            whatsappLink = "https://wa.me/94712261192",
            facebookLink = "https://www.facebook.com/search/top/?q=sardhapathi+jahuta",
            bannerRes = R.drawable.img_jahuta_drama_scene,
            baseFollowers = 1890,
            baseRating = 4.7,
            baseRatingCount = 24
        ),
        DramaGroup(
            id = "group_rajarata",
            name = BilingualText("Rajarata Geetha Nataka Kandaayama", "රජරට ගීත නාටක කණ්ඩායම"),
            originDistrict = BilingualText("North Central • Anuradhapura", "උතුරු මැද පළාත • අනුරාධපුර"),
            foundedYear = 1986,
            artistCount = 20,
            directorName = BilingualText("Upali Disanayake", "උපාලි දිසානායක"),
            directorPhone = "+94 71 904 5521",
            directorPhotoRes = R.drawable.img_jahuta_stage_hero,
            bookingContactName = BilingualText("S.K. Bandara", "එස්.කේ. බණ්ඩාර"),
            bookingContactPhone = "+94 25 222 4780",
            description = BilingualText(
                "North Central ensemble famous for grand historical epics, vibrant crimson costumes, and harvest-season village stages.",
                "අස්වනු නෙළන සමයේ රජරට ගම්මානවල ඓතිහාසික ගීත නාට්‍ය රඟදක්වන ප්‍රසිද්ධ කණ්ඩායමකි."
            ),
            members = listOf(
                BilingualText("Upali Disanayake (Director & King Role)", "උපාලි දිසානායක (අධ්‍යක්ෂක හා රජු චරිතය)"),
                BilingualText("Ranjani Kumarihamy (Lead Queen)", "රංජනී කුමාරිහාමි (ප්‍රධාන නිළි)")
            ),
            featuredArtists = listOf(
                SampleGroupArtist(BilingualText("Ranjani Kumarihamy", "රංජනී කුමාරිහාමි"), GroupArtistCategory.FEMALE_ARTIST, R.drawable.img_jahuta_stage_hero),
                SampleGroupArtist(BilingualText("W.M. Senaratne", "ඩබ්.එම්. සේනාරත්න"), GroupArtistCategory.DIALOGUE, R.drawable.img_jahuta_drama_scene)
            ),
            contactPhone = "+94 25 222 4780",
            contactEmail = "rajarata.nataka@example.lk",
            performanceHistory = listOf(
                BilingualText("2025 • Mihintale Poson Cultural Stage", "2025 • මිහින්තලේ පොසොන් සංස්කෘතික වේදිකාව"),
                BilingualText("2024 • Kala Wewa Harvest Festival", "2024 • කලා වැව අස්වනු මංගල්‍යය")
            ),
            upcomingLocations = listOf(
                BilingualText("Dec 26 • Kala Wewa Tank Bund Stage", "දෙසැම්බර් 26 • කලා වැව වැව් තාවුල්ල වේදිකාව")
            ),
            whatsappLink = "https://wa.me/94719045521",
            bannerRes = R.drawable.img_jahuta_event_poster,
            baseFollowers = 1620,
            baseRating = 4.6,
            baseRatingCount = 19
        ),
        DramaGroup(
            id = "group_senkadagala",
            name = BilingualText("Senkadagala Mudra Kala Pirisaya", "සෙංකඩගල මුද්‍රා කලා පිරිස"),
            originDistrict = BilingualText("Central • Kandy", "මධ්‍යම පළාත • මහනුවර"),
            foundedYear = 1994,
            artistCount = 18,
            directorName = BilingualText("K.G. Jayasena", "කේ.ජී. ජයසේන"),
            directorPhone = "+94 77 615 8820",
            directorPhotoRes = R.drawable.img_jahuta_dholki_music,
            bookingContactName = BilingualText("Chaminda Herath", "චමින්ද හේරත්"),
            bookingContactPhone = "+94 81 223 9054",
            description = BilingualText(
                "Bridging classical Kandyan temple dance traditions with North Indian harmonium ragas for contemporary youth workshops.",
                "සාම්ප්‍රදායික උඩරට නර්තන අංග සහ රාගධාරී සංගීතය නව පරපුර වෙත සමීප කරන කලා පිරිසකි."
            ),
            members = listOf(
                BilingualText("K.G. Jayasena (Director & Music)", "කේ.ජී. ජයසේන (අධ්‍යක්ෂක හා සංගීත)"),
                BilingualText("Chaminda Herath (Mudra Lead)", "චමින්ද හේරත් (මුද්‍රා නර්තන)")
            ),
            featuredArtists = listOf(
                SampleGroupArtist(BilingualText("Chaminda Herath", "චමින්ද හේරත්"), GroupArtistCategory.KARANAM, R.drawable.img_jahuta_stage_hero),
                SampleGroupArtist(BilingualText("Ananda Wijesooriya", "ආනන්ද විජේසූරිය"), GroupArtistCategory.SINGER, R.drawable.img_jahuta_dholki_music)
            ),
            contactPhone = "+94 81 223 9054",
            contactEmail = "senkadagala.mudra@example.lk",
            performanceHistory = listOf(
                BilingualText("2025 • Kandy Lake Club Heritage Night", "2025 • මහනුවර වැව රවුම උරුම රාත්‍රිය")
            ),
            upcomingLocations = listOf(
                BilingualText("Jan 23 • Kandy Heritage Amphitheatre", "ජනවාරි 23 • මහනුවර සංස්කෘතික රංග පීඨය")
            ),
            youtubeLink = "https://www.youtube.com/results?search_query=kandyan+mudra+natya",
            bannerRes = R.drawable.img_jahuta_dholki_music,
            baseFollowers = 1240,
            baseRating = 4.5,
            baseRatingCount = 16
        )
    )

    val dramas: List<DramaPerformance> = listOf(
        DramaPerformance(
            id = "drama_siri_sangabo",
            title = BilingualText("Siri Sangabo Geetha Natyaya", "සිරි සඟබෝ ගීත නාට්‍යය"),
            groupId = "group_wariyapola",
            groupName = BilingualText("Wariyapola Kala Sangamaya", "වාරියපොළ කලා සංගමය"),
            category = DramaCategory.HISTORICAL,
            format = DramaFormat.FULL_LENGTH,
            durationLabel = "1h 48m",
            synopsis = BilingualText(
                "A full-length traditional Wayamba musical drama depicting King Siri Sangabo's compassion, opening with Saraswathi Pooja oil-lamp blessings.",
                "සරස්වතී පූජා පහන් දැල්වීමෙන් ඇරඹෙන, සිරි සඟබෝ රජතුමාගේ දැහැමි පරිත්‍යාගය නිරූපණය කෙරෙන සම්පූර්ණ ජහුටා ගීත නාට්‍යයකි."
            ),
            castHighlight = BilingualText("Panadaragama Wimalarathna • H.A. Somasiri", "පනාදරගම විමලරත්න • එච්.ඒ. සෝමසිරි"),
            chapters = listOf(
                DramaChapter(BilingualText("Saraswathi Pooja Invocation", "සරස්වතී පූජා ආරම්භය"), "00:00", BilingualText("Sacred blessing dance and Dholki prelude", "දේව ආශීර්වාද නර්තනය හා ඩොල්කි වාදනය")),
                DramaChapter(BilingualText("Royal Court Assembly", "රාජ සභාව රැස්වීම"), "18:40", BilingualText("King and ministers debate kingdom peace", "රජු සහ ඇමතිවරුන්ගේ රාජ්‍ය සාකච්ඡාව")),
                DramaChapter(BilingualText("Wikata Jester Interlude", "විකට මන්ත්‍රී ජවනිකාව"), "54:15", BilingualText("Comedic village relief before dawn", "ප්‍රේක්ෂක සිනහව උපදවන හාස්‍යජනක අංගය")),
                DramaChapter(BilingualText("Dawn Sacrificial Finale", "අරුණළු අවසන් දර්ශනය"), "1:32:00", BilingualText("Climax aria and final blessing", "උත්කර්ෂවත් අවසන් ගීතය හා සෙත් පැතීම"))
            ),
            posterRes = R.drawable.img_jahuta_stage_hero,
            isFeatured = true
        ),
        DramaPerformance(
            id = "drama_saraswathi_mudra",
            title = BilingualText("Saraswathi Pooja & Mudra Natuma", "සරස්වතී පූජා මුද්‍රා නැටුම"),
            groupId = "group_sardhapathi",
            groupName = BilingualText("Wayamba Sardhapathi Natya Mandapaya", "වයඹ සර්ධාපති නාට්‍ය මණ්ඩපය"),
            category = DramaCategory.RITUAL_DANCE,
            format = DramaFormat.SHORT_CLIP,
            durationLabel = "08:20",
            synopsis = BilingualText(
                "Captivating opening ritual dance combining Kandyan Adaw and Malakkam spins under flickering brass Pahana lamps.",
                "දැල්වෙන පිත්තල පහන් ආලෝකය මැද උඩරට අඩව් සහ මාලක්කම් රංගනයන්ගෙන් සමන්විත සරස්වතී පූජා කෙටි දර්ශනය."
            ),
            castHighlight = BilingualText("Ranjani Kumarihamy • D.M. Karunaratne", "රංජනී කුමාරිහාමි • ඩී.එම්. කරුණාරත්න"),
            chapters = listOf(
                DramaChapter(BilingualText("Lamp Lighting & Chants", "පහන් දැල්වීම හා ස්තෝත්‍ර"), "00:00", BilingualText("Harmonium drone and invocation", "සර්පිනා නාදය හා ශ්ලෝක ගායනය")),
                DramaChapter(BilingualText("Kasthiram Footwork", "කස්තිරම් නර්තනය"), "04:10", BilingualText("Fast Dholki tempo sequence", "වේගවත් ඩොල්කි තාල අංගය"))
            ),
            posterRes = R.drawable.img_jahuta_drama_scene,
            isFeatured = true
        ),
        DramaPerformance(
            id = "drama_wessanthara",
            title = BilingualText("Wessanthara Raja Kathawa", "වෙස්සන්තර රජ කතාව"),
            groupId = "group_rajarata",
            groupName = BilingualText("Rajarata Geetha Nataka Kandaayama", "රජරට ගීත නාටක කණ්ඩායම"),
            category = DramaCategory.MYTHOLOGICAL,
            format = DramaFormat.FULL_LENGTH,
            durationLabel = "2h 15m",
            synopsis = BilingualText(
                "Beloved all-night Jataka musical drama famed across Anuradhapura for its emotional Madri Devi arias.",
                "අනුරාධපුර ප්‍රදේශයේ ඉතා ජනප්‍රිය මද්‍රි දේවී විලාප ගීත ඇතුළත් සම්පූර්ණ වෙස්සන්තර ජාතක ගීත නාට්‍යය."
            ),
            castHighlight = BilingualText("Ranjani Kumarihamy • K.G. Jayasena", "රංජනී කුමාරිහාමි • කේ.ජී. ජයසේන"),
            chapters = listOf(
                DramaChapter(BilingualText("Royal Elephant Gift", "ඇත් රාජ දානය"), "00:00", BilingualText("Opening palace dialogue", "රාජ වාසල ආරම්භක දෙබස්")),
                DramaChapter(BilingualText("Wanka Giriya Forest", "වංකගිරි වනාන්තරය"), "48:00", BilingualText("Lyrical flute and lament duet", "බටනලා නාදය සහ විරහ ගීතය"))
            ),
            posterRes = R.drawable.img_jahuta_event_poster,
            isFeatured = false
        ),
        DramaPerformance(
            id = "drama_wikata_jawani",
            title = BilingualText("Adhikarana Wikata Jawani", "අධිකරණ විකට ජවනිකාව"),
            groupId = "group_wariyapola",
            groupName = BilingualText("Wariyapola Kala Sangamaya", "වාරියපොළ කලා සංගමය"),
            category = DramaCategory.SATIRE_WIKATA,
            format = DramaFormat.SHORT_CLIP,
            durationLabel = "06:45",
            synopsis = BilingualText(
                "Sharp-witted satirical courtroom comedy where the court jester outsmarts a pompous minister with rhythmic puns.",
                "උද්දච්ච ඇමතිවරයෙකු විකට මන්ත්‍රීවරයාගේ උපහාසාත්මක ගීතමය දෙබස් හමුවේ පරාජය වන හාස්‍යජනක කෙටි නාට්‍ය අංගය."
            ),
            castHighlight = BilingualText("H.A. Somasiri Perera", "එච්.ඒ. සෝමසිරි පෙරේරා"),
            chapters = listOf(
                DramaChapter(BilingualText("Minister's Proclamation", "ඇමති ප්‍රකාශය"), "00:00", BilingualText("Satirical court entrance", "උපහාසාත්මක රාජ සභා පිවිසුම")),
                DramaChapter(BilingualText("Dholki Riddle Duel", "ඩොල්කි ප්‍රහේලිකා ගැටුම"), "03:15", BilingualText("Rapid rhythmic call and response", "වේගවත් ගීතමය ප්‍රශ්නෝත්තර"))
            ),
            posterRes = R.drawable.img_jahuta_drama_scene,
            isFeatured = false
        ),
        DramaPerformance(
            id = "drama_dutugemunu",
            title = BilingualText("Dutugemunu Maha Natakaya", "දුටුගැමුණු මහා නාටකය"),
            groupId = "group_senkadagala",
            groupName = BilingualText("Senkadagala Mudra Kala Pirisaya", "සෙංකඩගල මුද්‍රා කලා පිරිස"),
            category = DramaCategory.HISTORICAL,
            format = DramaFormat.FULL_LENGTH,
            durationLabel = "1h 55m",
            synopsis = BilingualText(
                "Heroic stage opera showcasing traditional warrior mudra formations and roaring Gatabera percussion.",
                "ගැටබෙර නාදය සහ වීර රසයෙන් පිරි ඓතිහාසික දුටුගැමුණු මහා ගීත නාට්‍ය දර්ශනය."
            ),
            castHighlight = BilingualText("Chaminda Herath • K.G. Jayasena", "චමින්ද හේරත් • කේ.ජී. ජයසේන"),
            chapters = listOf(
                DramaChapter(BilingualText("Ten Giant Warriors", "දස මහා යෝධයෝ"), "00:00", BilingualText("Warrior martial dance", "රණශූර මුද්‍රා නර්තනය")),
                DramaChapter(BilingualText("Ruwanwelisaya Blessing", "රුවන්වැලිසෑ ආශීර්වාදය"), "1:20:00", BilingualText("Choral finale", "සමූහ ගායන අවසානය"))
            ),
            posterRes = R.drawable.img_jahuta_stage_hero,
            isFeatured = false
        )
    )

    val events: List<CulturalEvent> = listOf(
        CulturalEvent(
            id = "event_wariyapola_night",
            title = BilingualText("Wayamba Mahotsava Overnight Jahuta", "වයඹ මහෝත්සව රාත්‍රී ජහුටා රංගනය"),
            dateLabel = BilingualText("Dec 19, 2026", "2026 දෙසැම්බර් 19"),
            timeLabel = BilingualText("8:30 PM – Dawn", "රාත්‍රී 8:30 සිට පහන් වන තුරු"),
            venue = BilingualText("Sri Sumangala Public Grounds, Wariyapola", "ශ්‍රී සුමංගල මහජන ක්‍රීඩාංගණය, වාරියපොළ"),
            district = BilingualText("Kurunegala", "කුරුණෑගල"),
            featuringGroup = BilingualText("Wariyapola Kala Sangamaya", "වාරියපොළ කලා සංගමය"),
            organizerName = BilingualText("M.B. Herath (Cultural Secretary)", "එම්.බී. හේරත් (සංස්කෘතික ලේකම්)"),
            organizerPhone = "+94 77 482 1930",
            description = BilingualText(
                "Traditional open-air overnight Jahuta festival opening with 108 brass oil lamps and Saraswathi Pooja.",
                "පිත්තල පහන් 108ක් දල්වා සරස්වතී පූජාවෙන් ආරම්භ කෙරෙන සම්ප්‍රදායික එළිමහන් රාත්‍රී ජහුටා මහා සංදර්ශනය."
            ),
            posterRes = R.drawable.img_jahuta_event_poster
        ),
        CulturalEvent(
            id = "event_anuradhapura_harvest",
            title = BilingualText("Rajarata Aswanu Geetha Natya Night", "රජරට අස්වනු ගීත නාට්‍ය රාත්‍රිය"),
            dateLabel = BilingualText("Dec 26, 2026", "2026 දෙසැම්බර් 26"),
            timeLabel = BilingualText("9:00 PM – 5:30 AM", "රාත්‍රී 9:00 – අලුයම 5:30"),
            venue = BilingualText("Kala Wewa Tank Bund Open Stage", "කලා වැව වැව් තාවුල්ල එළිමහන් වේදිකාව"),
            district = BilingualText("Anuradhapura", "අනුරාධපුර"),
            featuringGroup = BilingualText("Rajarata Geetha Nataka Kandaayama", "රජරට ගීත නාටක කණ්ඩායම"),
            organizerName = BilingualText("S.K. Bandara (Village Committee)", "එස්.කේ. බණ්ඩාර (ගම් කමිටුව)"),
            organizerPhone = "+94 71 904 5521",
            description = BilingualText(
                "Annual post-harvest community gathering featuring Wessanthara Raja Kathawa and live Dholki duels.",
                "අස්වනු මංගල්‍යය නිමිත්තෙන් වෙස්සන්තර රජ කතාව සහ ඩොල්කි වාදන ඇතුළත් සම්ප්‍රදායික රාත්‍රී උළෙල."
            ),
            posterRes = R.drawable.img_jahuta_stage_hero
        ),
        CulturalEvent(
            id = "event_nikaweratiya_sardhapathi",
            title = BilingualText("Sardhapathi Tribute Cultural Evening", "සර්ධාපති උපහාර සංස්කෘතික සැඳෑව"),
            dateLabel = BilingualText("Jan 09, 2027", "2027 ජනවාරි 09"),
            timeLabel = BilingualText("7:30 PM – 3:00 AM", "රාත්‍රී 7:30 – අලුයම 3:00"),
            venue = BilingualText("Nikaweratiya Town Hall Courtyard", "නිකවැරටිය නගර ශාලා එළිමහන් මළුව"),
            district = BilingualText("Kurunegala", "කුරුණෑගල"),
            featuringGroup = BilingualText("Wayamba Sardhapathi Natya Mandapaya", "වයඹ සර්ධාපති නාට්‍ය මණ්ඩපය"),
            organizerName = BilingualText("P. Wijeratne (Heritage Trust)", "පී. විජේරත්න (උරුම භාරය)"),
            organizerPhone = "+94 76 318 4402",
            description = BilingualText(
                "Tribute to the 1940s pioneers of Sri Lankan Jahuta Geetha Natya Kala with senior percussionists.",
                "1940 දශකයේ ජහුටා ගීත නාට්‍ය පුරෝගාමීන් සිහිපත් කරමින් පැවැත්වෙන විශේෂ ගීත හා නර්තන සැඳෑව."
            ),
            posterRes = R.drawable.img_jahuta_dholki_music
        ),
        CulturalEvent(
            id = "event_kandy_workshop",
            title = BilingualText("Kandyan Mudra & Dholki Heritage Stage", "උඩරට මුද්‍රා හා ඩොල්කි උරුම වේදිකාව"),
            dateLabel = BilingualText("Jan 23, 2027", "2027 ජනවාරි 23"),
            timeLabel = BilingualText("6:30 PM – 11:30 PM", "සවස 6:30 – රාත්‍රී 11:30"),
            venue = BilingualText("Kandy Heritage Amphitheatre", "මහනුවර සංස්කෘතික රංග පීඨය"),
            district = BilingualText("Kandy", "මහනුවර"),
            featuringGroup = BilingualText("Senkadagala Mudra Kala Pirisaya", "සෙංකඩගල මුද්‍රා කලා පිරිස"),
            organizerName = BilingualText("K.G. Jayasena (Kala Kendra)", "කේ.ජී. ජයසේන (කලා කේන්ද්‍රය)"),
            organizerPhone = "+94 77 615 8820",
            description = BilingualText(
                "An evening demonstration and live performance introducing young performers to Jahuta rhythms and dialogue.",
                "නව පරපුරේ ශිල්පීන්ට ජහුටා ගීත නාට්‍ය තාල සහ රංගනය හඳුන්වා දෙන සජීවී සංස්කෘතික වැඩසටහන."
            ),
            posterRes = R.drawable.img_jahuta_drama_scene
        )
    )

    fun songById(id: String): JahutaSong? = songs.firstOrNull { it.id == id }
    fun dramaById(id: String): DramaPerformance? = dramas.firstOrNull { it.id == id }
    fun artistById(id: String): ArtistProfile? = artists.firstOrNull { it.id == id }
    fun groupById(id: String): DramaGroup? = dramaGroups.firstOrNull { it.id == id }
    fun eventById(id: String): CulturalEvent? = events.firstOrNull { it.id == id }
}
