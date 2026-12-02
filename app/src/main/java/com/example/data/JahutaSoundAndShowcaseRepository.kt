package com.example.data

import com.example.model.CloudSoundProvider
import com.example.model.EntityReview
import com.example.model.ReviewTargetType
import com.example.model.ShowcaseMediaComment
import com.example.model.ShowcaseMediaItem
import com.example.model.ShowcaseMediaType
import com.example.model.SoundEquipmentPhoto
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class JahutaSoundAndShowcaseRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeSoundProviders(currentUserId: String): Flow<List<CloudSoundProvider>> = flow {
        require(currentUserId.isNotBlank()) { "Authenticated UID required" }
        val path = "soundProviders"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudSoundProvider::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSoundProviderPhotos(providerId: String, currentUserId: String): Flow<List<SoundEquipmentPhoto>> = flow {
        require(providerId.isNotBlank()) { "Provider ID cannot be blank" }
        val path = "soundProviders/$providerId/photos"
        emitAll(
            db.collection("soundProviders").document(providerId).collection("photos")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SoundEquipmentPhoto::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSoundProviderReviews(providerId: String, currentUserId: String): Flow<List<EntityReview>> = flow {
        require(providerId.isNotBlank()) { "Provider ID cannot be blank" }
        val path = "soundProviders/$providerId/reviews"
        emitAll(
            db.collection("soundProviders").document(providerId).collection("reviews")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        EntityReview::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveSoundProvider(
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
        facebookLink: String?
    ): Result<String> {
        var docPath = "soundProviders"
        return try {
            val uid = requireUserId()
            val cleanName = companyName.trim().take(100)
            require(cleanName.isNotEmpty()) { "Sound service name cannot be empty" }
            val cleanProvince = province.trim().take(80)
            require(cleanProvince.isNotEmpty()) { "Province/district cannot be empty" }
            val cleanTypes = equipmentTypes.map { it.trim().take(40) }.filter { it.isNotEmpty() }.distinct().take(20)
            val cleanDetails = equipmentDetails.trim().take(600)
            val cleanTransport = transportFee.trim().take(80)
            val cleanDailyRate = dailyRate.trim().take(80)
            val cleanPhone = contactPhone.trim().take(30)
            val cleanBanner = bannerPhoto?.trim()?.take(700_000)?.takeIf { it.isNotEmpty() }
            val cleanWa = whatsappLink?.trim()?.take(300) ?: ""
            val cleanYt = youtubeLink?.trim()?.take(300) ?: ""
            val cleanTt = tiktokLink?.trim()?.take(300) ?: ""
            val cleanFb = facebookLink?.trim()?.take(300) ?: ""

            if (existingProviderId.isNullOrBlank()) {
                val docRef = db.collection("soundProviders").document()
                docPath = docRef.path
                val payload = buildMap<String, Any> {
                    put("ownerId", uid)
                    put("visibility", "PUBLIC")
                    put("companyName", cleanName)
                    put("province", cleanProvince)
                    if (cleanBanner != null) put("bannerPhoto", cleanBanner)
                    put("equipmentTypes", cleanTypes)
                    put("equipmentDetails", cleanDetails)
                    put("transportFee", cleanTransport)
                    put("dailyRate", cleanDailyRate)
                    put("contactPhone", cleanPhone)
                    if (cleanWa.isNotEmpty()) put("whatsappLink", cleanWa)
                    if (cleanYt.isNotEmpty()) put("youtubeLink", cleanYt)
                    if (cleanTt.isNotEmpty()) put("tiktokLink", cleanTt)
                    if (cleanFb.isNotEmpty()) put("facebookLink", cleanFb)
                    put("ratingTotal", 0L)
                    put("ratingCount", 0L)
                    put("ratingAverage", 0.0)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
                Result.success(docRef.id)
            } else {
                val docRef = db.collection("soundProviders").document(existingProviderId)
                docPath = docRef.path
                val updates = buildMap<String, Any> {
                    put("companyName", cleanName)
                    put("province", cleanProvince)
                    if (cleanBanner != null) put("bannerPhoto", cleanBanner)
                    put("equipmentTypes", cleanTypes)
                    put("equipmentDetails", cleanDetails)
                    put("transportFee", cleanTransport)
                    put("dailyRate", cleanDailyRate)
                    put("contactPhone", cleanPhone)
                    put("whatsappLink", cleanWa)
                    put("youtubeLink", cleanYt)
                    put("tiktokLink", cleanTt)
                    put("facebookLink", cleanFb)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
                Result.success(existingProviderId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (existingProviderId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun deleteSoundProvider(providerId: String): Result<Unit> {
        val docPath = "soundProviders/$providerId"
        return try {
            requireUserId()
            require(providerId.isNotBlank()) { "Provider ID cannot be blank" }
            db.collection("soundProviders").document(providerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addSoundEquipmentPhoto(
        providerId: String,
        title: String,
        photoUrl: String
    ): Result<Unit> {
        var docPath = "soundProviders/$providerId/photos"
        return try {
            val uid = requireUserId()
            require(providerId.isNotBlank()) { "Provider ID cannot be blank" }
            val cleanTitle = title.trim().take(100).ifEmpty { "Equipment Photo" }
            val cleanPhoto = photoUrl.trim().take(700_000)
            require(cleanPhoto.isNotEmpty()) { "Photo cannot be empty" }

            val docRef = db.collection("soundProviders").document(providerId).collection("photos").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "providerId" to providerId,
                    "ownerId" to uid,
                    "visibility" to "PUBLIC",
                    "title" to cleanTitle,
                    "photoUrl" to cleanPhoto,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSoundEquipmentPhoto(providerId: String, photoId: String): Result<Unit> {
        val docPath = "soundProviders/$providerId/photos/$photoId"
        return try {
            requireUserId()
            db.collection("soundProviders").document(providerId)
                .collection("photos").document(photoId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitSoundProviderReview(
        providerId: String,
        authorName: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        val docPath = "soundProviders/$providerId/reviews"
        return try {
            val uid = requireUserId()
            require(providerId.isNotBlank()) { "Provider ID cannot be blank" }
            val cleanRating = rating.coerceIn(1, 5).toLong()
            val cleanComment = comment.trim().take(300)
            val cleanAuthor = authorName.trim().take(60).ifEmpty { "Jahuta Patron" }

            val providerRef = db.collection("soundProviders").document(providerId)
            val reviewRef = providerRef.collection("reviews").document(uid)

            db.runTransaction { tx ->
                val providerSnap = tx.get(providerRef)
                val reviewSnap = tx.get(reviewRef)

                val oldTotal = (providerSnap.get("ratingTotal") as? Number)?.toLong() ?: 0L
                val oldCount = (providerSnap.get("ratingCount") as? Number)?.toLong() ?: 0L

                val newTotal: Long
                val newCount: Long
                if (reviewSnap.exists()) {
                    val prevRating = (reviewSnap.get("rating") as? Number)?.toLong() ?: 0L
                    newTotal = (oldTotal - prevRating + cleanRating).coerceAtLeast(cleanRating)
                    newCount = oldCount.coerceAtLeast(1L)
                    tx.update(
                        reviewRef,
                        mapOf(
                            "authorName" to cleanAuthor,
                            "rating" to cleanRating,
                            "comment" to cleanComment,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    newTotal = oldTotal + cleanRating
                    newCount = oldCount + 1L
                    tx.set(
                        reviewRef,
                        mapOf(
                            "targetType" to ReviewTargetType.SOUND_PROVIDER.name,
                            "targetId" to providerId,
                            "authorId" to uid,
                            "authorName" to cleanAuthor,
                            "rating" to cleanRating,
                            "comment" to cleanComment,
                            "visibility" to "PUBLIC",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                val newAvg = if (newCount > 0L) {
                    Math.round((newTotal.toDouble() / newCount.toDouble()) * 10.0) / 10.0
                } else {
                    0.0
                }
                tx.update(
                    providerRef,
                    mapOf(
                        "ratingTotal" to newTotal,
                        "ratingCount" to newCount,
                        "ratingAverage" to newAvg,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeShowcaseMedia(currentUserId: String): Flow<List<ShowcaseMediaItem>> = flow {
        require(currentUserId.isNotBlank()) { "Authenticated UID required" }
        val path = "mediaShowcase"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ShowcaseMediaItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun uploadShowcasePhoto(
        authorName: String,
        authorPhotoUrl: String? = null,
        authorGroupName: String? = null,
        title: String,
        description: String,
        hdPhotoDataUri: String
    ): Result<String> {
        var docPath = "mediaShowcase"
        return try {
            val uid = requireUserId()
            val cleanAuthor = authorName.trim().take(60).ifEmpty { "Jahuta Member" }
            val cleanAuthorPhoto = authorPhotoUrl?.trim()?.take(500)?.takeIf { it.isNotEmpty() }
            val cleanAuthorGroup = authorGroupName?.trim()?.take(100)?.takeIf { it.isNotEmpty() }
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Title cannot be empty" }
            val cleanDesc = description.trim().take(30)
            val cleanPhoto = hdPhotoDataUri.trim().take(720_000)
            require(cleanPhoto.isNotEmpty()) { "Photo cannot be empty" }

            val docRef = db.collection("mediaShowcase").document()
            docPath = docRef.path
            val payload = buildMap<String, Any> {
                put("authorId", uid)
                put("authorName", cleanAuthor)
                if (cleanAuthorPhoto != null) put("authorPhotoUrl", cleanAuthorPhoto)
                if (cleanAuthorGroup != null) put("authorGroupName", cleanAuthorGroup)
                put("visibility", "PUBLIC")
                put("mediaType", ShowcaseMediaType.HD_PHOTO.name)
                put("title", cleanTitle)
                put("description", cleanDesc)
                put("durationSeconds", 0L)
                put("previewData", cleanPhoto)
                put("chunkCount", 0L)
                put("mimeType", "image/jpeg")
                put("likedByUids", emptyList<String>())
                put("likeCount", 0L)
                put("commentCount", 0L)
                put("createdAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun uploadShowcaseVideo(
        authorName: String,
        authorPhotoUrl: String? = null,
        authorGroupName: String? = null,
        title: String,
        description: String,
        durationSeconds: Int,
        previewData: String,
        mimeType: String,
        chunks: List<String>,
        localFileSizeBytes: Long = 0L
    ): Result<String> {
        var docPath = "mediaShowcase"
        return try {
            val uid = requireUserId()
            val cleanAuthor = authorName.trim().take(60).ifEmpty { "Jahuta Member" }
            val cleanAuthorPhoto = authorPhotoUrl?.trim()?.take(500)?.takeIf { it.isNotEmpty() }
            val cleanAuthorGroup = authorGroupName?.trim()?.take(100)?.takeIf { it.isNotEmpty() }
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Title cannot be empty" }
            val cleanDesc = description.trim().take(30)
            val cleanDuration = durationSeconds.coerceIn(1, 30).toLong()
            require(chunks.isNotEmpty() && chunks.size <= 40) { "Invalid video chunk count" }

            val docRef = db.collection("mediaShowcase").document()
            val itemId = docRef.id
            docPath = docRef.path

            val payload = buildMap<String, Any> {
                put("authorId", uid)
                put("authorName", cleanAuthor)
                if (cleanAuthorPhoto != null) put("authorPhotoUrl", cleanAuthorPhoto)
                if (cleanAuthorGroup != null) put("authorGroupName", cleanAuthorGroup)
                put("visibility", "PUBLIC")
                put("mediaType", ShowcaseMediaType.VIDEO_20S.name)
                put("title", cleanTitle)
                put("description", cleanDesc)
                put("durationSeconds", cleanDuration)
                put("previewData", previewData.trim().take(720_000))
                put("chunkCount", chunks.size.toLong())
                put("mimeType", mimeType.trim().take(80).ifEmpty { "video/mp4" })
                if (localFileSizeBytes > 0L) put("localFileSizeBytes", localFileSizeBytes)
                put("likedByUids", emptyList<String>())
                put("likeCount", 0L)
                put("commentCount", 0L)
                put("createdAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()

            chunks.forEachIndexed { index, chunkStr ->
                docRef.collection("chunks").document(index.toString()).set(
                    mapOf(
                        "parentId" to itemId,
                        "ownerId" to uid,
                        "visibility" to "PUBLIC",
                        "chunkIndex" to index.toLong(),
                        "dataChunk" to chunkStr,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(itemId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleShowcaseMediaLike(itemId: String): Result<Unit> {
        val docPath = "mediaShowcase/$itemId"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank()) { "Item ID cannot be blank" }
            val docRef = db.collection("mediaShowcase").document(itemId)
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) throw IllegalStateException("Media item not found")
                @Suppress("UNCHECKED_CAST")
                val currentLiked = (snap.get("likedByUids") as? List<*>)
                    ?.mapNotNull { it as? String }
                    ?.distinct()
                    ?: emptyList()
                val updatedLiked = if (uid in currentLiked) {
                    currentLiked.filterNot { it == uid }
                } else {
                    currentLiked + uid
                }
                tx.update(
                    docRef,
                    mapOf(
                        "likedByUids" to updatedLiked,
                        "likeCount" to updatedLiked.size.toLong()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeShowcaseMediaComments(
        itemId: String,
        currentUserId: String
    ): Flow<List<ShowcaseMediaComment>> = flow {
        require(itemId.isNotBlank()) { "Item ID cannot be blank" }
        val path = "mediaShowcase/$itemId/comments"
        emitAll(
            db.collection("mediaShowcase").document(itemId).collection("comments")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ShowcaseMediaComment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addShowcaseMediaComment(
        itemId: String,
        authorName: String,
        text: String
    ): Result<Unit> {
        val docPath = "mediaShowcase/$itemId/comments"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank()) { "Item ID cannot be blank" }
            val cleanText = text.trim().take(300)
            require(cleanText.isNotEmpty()) { "Comment cannot be empty" }
            val cleanAuthor = authorName.trim().take(60).ifEmpty { "Jahuta Member" }

            val itemRef = db.collection("mediaShowcase").document(itemId)
            val commentRef = itemRef.collection("comments").document()

            db.runTransaction { tx ->
                val parentSnap = tx.get(itemRef)
                if (!parentSnap.exists()) throw IllegalStateException("Media item not found")
                val oldCount = (parentSnap.get("commentCount") as? Number)?.toLong() ?: 0L
                tx.set(
                    commentRef,
                    mapOf(
                        "mediaId" to itemId,
                        "authorId" to uid,
                        "authorName" to cleanAuthor,
                        "text" to cleanText,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    itemRef,
                    mapOf("commentCount" to (oldCount + 1L))
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchShowcaseVideoChunks(itemId: String): Result<List<String>> {
        val docPath = "mediaShowcase/$itemId/chunks"
        return try {
            requireUserId()
            val snap = db.collection("mediaShowcase").document(itemId)
                .collection("chunks")
                .whereEqualTo("visibility", "PUBLIC")
                .get()
                .await()
            val ordered = snap.documents
                .sortedBy { (it.get("chunkIndex") as? Number)?.toInt() ?: 0 }
                .mapNotNull { it.getString("dataChunk") }
            require(ordered.isNotEmpty()) { "No video chunks found" }
            Result.success(ordered)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteShowcaseMediaItem(itemId: String): Result<Unit> {
        val docPath = "mediaShowcase/$itemId"
        return try {
            requireUserId()
            require(itemId.isNotBlank()) { "Item ID cannot be blank" }
            db.collection("mediaShowcase").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
