package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ArtistMediaItem
import com.example.model.ArtistMediaType
import com.example.model.CloudArtistProfile
import com.example.model.CloudArtistType
import com.example.model.CloudDramaGroup
import com.example.model.CommunityPost
import com.example.model.EntityReview
import com.example.model.GroupArtistCategory
import com.example.model.GroupArtistMember
import com.example.model.GroupMediaCategory
import com.example.model.GroupMediaItem
import com.example.model.MediaSourcePlatform
import com.example.model.PostCategory
import com.example.model.PostComment
import com.example.model.ReviewTargetType
import com.example.model.UserProfile
import com.example.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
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

class JahutaFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val docPath = "users/${user.uid}"
        return try {
            val uid = requireUserId()
            check(uid == user.uid) { "Authenticated user mismatch" }
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = (user.displayName?.trim().takeUnless { it.isNullOrBlank() } ?: "Jahuta Patron")
                    .take(60)
                val photoUrl = user.photoUrl?.toString()?.take(500)
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    put("role", UserRole.AUDIENCE.name)
                    put("bio", "Exploring Sri Lankan Jahuta Geetha Natya Kala")
                    if (!photoUrl.isNullOrBlank()) {
                        put("photoUrl", photoUrl)
                    }
                    put("favoriteSongIds", emptyList<String>())
                    put("favoriteDramaIds", emptyList<String>())
                    put("followedArtistIds", emptyList<String>())
                    put("followedGroupIds", emptyList<String>())
                    put("interestedEventIds", emptyList<String>())
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        userId: String,
        displayName: String,
        role: UserRole,
        bio: String
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile update" }
            val cleanName = displayName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty" }
            val cleanBio = bio.trim().take(240)
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "role" to role.name,
                    "bio" to cleanBio,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleUserListEntry(
        userId: String,
        field: String,
        itemId: String,
        currentlyPresent: Boolean
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user list update" }
            require(
                field in setOf(
                    "favoriteSongIds",
                    "favoriteDramaIds",
                    "followedArtistIds",
                    "followedGroupIds",
                    "interestedEventIds"
                )
            ) { "Unsupported list field: $field" }
            val mutation = if (currentlyPresent) {
                FieldValue.arrayRemove(itemId)
            } else {
                FieldValue.arrayUnion(itemId)
            }
            db.collection("users").document(uid).update(
                mapOf(
                    field to mutation,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeCommunityPosts(currentUserId: String): Flow<List<CommunityPost>> = flow {
        require(currentUserId.isNotBlank()) { "Authenticated UID required" }
        val path = "communityPosts"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommunityPost::class.java,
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

    suspend fun createCommunityPost(
        authorName: String,
        authorRole: UserRole,
        category: PostCategory,
        content: String,
        relatedTag: String?
    ): Result<Unit> {
        var docPath = "communityPosts"
        return try {
            val uid = requireUserId()
            val cleanContent = content.trim().take(500)
            require(cleanContent.isNotEmpty()) { "Post content cannot be empty" }
            val cleanAuthor = authorName.trim().take(60).ifEmpty { "Jahuta Patron" }
            val cleanTag = relatedTag?.trim()?.take(80)?.takeIf { it.isNotEmpty() }

            val docRef = db.collection("communityPosts").document()
            docPath = docRef.path
            val payload = buildMap<String, Any> {
                put("authorId", uid)
                put("authorName", cleanAuthor)
                put("authorRole", authorRole.name)
                put("category", category.name)
                put("content", cleanContent)
                if (cleanTag != null) {
                    put("relatedTag", cleanTag)
                }
                put("visibility", "PUBLIC")
                put("likedByUids", emptyList<String>())
                put("likeCount", 0L)
                put("commentCount", 0L)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun togglePostLike(postId: String): Result<Unit> {
        val docPath = "communityPosts/$postId"
        return try {
            val uid = requireUserId()
            require(postId.isNotBlank()) { "Post ID cannot be blank" }
            val postRef = db.collection("communityPosts").document(postId)
            db.runTransaction { transaction ->
                val snapshot = transaction.get(postRef)
                val currentLikes = (snapshot.get("likedByUids") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?.toMutableList() ?: mutableListOf()
                if (currentLikes.contains(uid)) {
                    currentLikes.remove(uid)
                } else {
                    currentLikes.add(uid)
                }
                transaction.update(
                    postRef,
                    mapOf(
                        "likedByUids" to currentLikes,
                        "likeCount" to currentLikes.size.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun deleteCommunityPost(postId: String): Result<Unit> {
        val docPath = "communityPosts/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank()) { "Post ID cannot be blank" }
            db.collection("communityPosts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeComments(postId: String, currentUserId: String): Flow<List<PostComment>> = flow {
        require(postId.isNotBlank()) { "Post ID cannot be blank" }
        val path = "communityPosts/$postId/comments"
        emitAll(
            db.collection("communityPosts").document(postId).collection("comments")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PostComment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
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

    suspend fun addComment(postId: String, authorName: String, text: String): Result<Unit> {
        var docPath = "communityPosts/$postId/comments"
        return try {
            val uid = requireUserId()
            require(postId.isNotBlank()) { "Post ID cannot be blank" }
            val cleanText = text.trim().take(300)
            require(cleanText.isNotEmpty()) { "Comment cannot be empty" }
            val cleanAuthor = authorName.trim().take(60).ifEmpty { "Jahuta Patron" }

            val postRef = db.collection("communityPosts").document(postId)
            val commentRef = postRef.collection("comments").document()
            docPath = commentRef.path

            val batch = db.batch()
            batch.set(
                commentRef,
                mapOf(
                    "postId" to postId,
                    "authorId" to uid,
                    "authorName" to cleanAuthor,
                    "text" to cleanText,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                postRef,
                mapOf(
                    "commentCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeDramaGroups(currentUserId: String): Flow<List<CloudDramaGroup>> = flow {
        require(currentUserId.isNotBlank()) { "Authenticated UID required" }
        val path = "dramaGroups"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudDramaGroup::class.java,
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

    fun observeGroupArtists(groupId: String, currentUserId: String): Flow<List<GroupArtistMember>> = flow {
        require(groupId.isNotBlank()) { "Group ID cannot be blank" }
        val path = "dramaGroups/$groupId/artists"
        emitAll(
            db.collection("dramaGroups").document(groupId).collection("artists")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GroupArtistMember::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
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

    fun observeGroupMedia(groupId: String, currentUserId: String): Flow<List<GroupMediaItem>> = flow {
        require(groupId.isNotBlank()) { "Group ID cannot be blank" }
        val path = "dramaGroups/$groupId/mediaItems"
        emitAll(
            db.collection("dramaGroups").document(groupId).collection("mediaItems")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GroupMediaItem::class.java,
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

    suspend fun saveDramaGroup(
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
        facebookLink: String?
    ): Result<String> {
        var docPath = "dramaGroups"
        return try {
            val uid = requireUserId()
            val cleanGroupName = groupName.trim().take(100)
            require(cleanGroupName.isNotEmpty()) { "Drama group name cannot be empty" }
            val cleanProvince = province.trim().take(80)
            require(cleanProvince.isNotEmpty()) { "Province/district cannot be empty" }
            val cleanDirectorName = directorName.trim().take(80)
            require(cleanDirectorName.isNotEmpty()) { "Director name cannot be empty" }

            val cleanDesc = description.trim().take(600)
            val cleanArtistCount = artistCount.coerceIn(1, 500).toLong()
            val cleanDirectorPhone = directorPhone.trim().take(30)
            val cleanBookingName = bookingContactName.trim().take(80)
            val cleanBookingPhone = bookingContactPhone.trim().take(30)
            val cleanPast = pastPerformances.map { it.trim().take(120) }.filter { it.isNotEmpty() }.take(30)
            val cleanUpcoming = upcomingLocations.map { it.trim().take(120) }.filter { it.isNotEmpty() }.take(30)

            val cleanBanner = bannerPhoto?.trim()?.take(700_000)?.takeIf { it.isNotEmpty() }
            val cleanDirectorPhoto = directorPhoto?.trim()?.take(180_000)?.takeIf { it.isNotEmpty() }
            val cleanWa = whatsappLink?.trim()?.take(300) ?: ""
            val cleanYt = youtubeLink?.trim()?.take(300) ?: ""
            val cleanTt = tiktokLink?.trim()?.take(300) ?: ""
            val cleanFb = facebookLink?.trim()?.take(300) ?: ""

            if (existingGroupId.isNullOrBlank()) {
                val docRef = db.collection("dramaGroups").document()
                docPath = docRef.path
                val payload = buildMap<String, Any> {
                    put("ownerId", uid)
                    put("visibility", "PUBLIC")
                    put("groupName", cleanGroupName)
                    put("province", cleanProvince)
                    if (cleanBanner != null) put("bannerPhoto", cleanBanner)
                    put("description", cleanDesc)
                    put("artistCount", cleanArtistCount)
                    put("directorName", cleanDirectorName)
                    put("directorPhone", cleanDirectorPhone)
                    if (cleanDirectorPhoto != null) put("directorPhoto", cleanDirectorPhoto)
                    put("bookingContactName", cleanBookingName)
                    put("bookingContactPhone", cleanBookingPhone)
                    put("pastPerformances", cleanPast)
                    put("upcomingLocations", cleanUpcoming)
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
                val docRef = db.collection("dramaGroups").document(existingGroupId)
                docPath = docRef.path
                val updates = buildMap<String, Any> {
                    put("groupName", cleanGroupName)
                    put("province", cleanProvince)
                    if (cleanBanner != null) put("bannerPhoto", cleanBanner)
                    put("description", cleanDesc)
                    put("artistCount", cleanArtistCount)
                    put("directorName", cleanDirectorName)
                    put("directorPhone", cleanDirectorPhone)
                    if (cleanDirectorPhoto != null) put("directorPhoto", cleanDirectorPhoto)
                    put("bookingContactName", cleanBookingName)
                    put("bookingContactPhone", cleanBookingPhone)
                    put("pastPerformances", cleanPast)
                    put("upcomingLocations", cleanUpcoming)
                    put("whatsappLink", cleanWa)
                    put("youtubeLink", cleanYt)
                    put("tiktokLink", cleanTt)
                    put("facebookLink", cleanFb)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
                Result.success(existingGroupId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (existingGroupId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun updateDramaGroupNextShow(
        groupId: String,
        town: String,
        village: String,
        showDate: String,
        showTime: String
    ): Result<Unit> {
        val docPath = "dramaGroups/$groupId"
        return try {
            requireUserId()
            require(groupId.isNotBlank()) { "Group ID cannot be blank" }
            val cleanTown = town.trim().take(80)
            val cleanVillage = village.trim().take(80)
            val cleanDate = showDate.trim().take(20)
            val cleanTime = showTime.trim().take(40)
            require(cleanTown.isNotEmpty() || cleanVillage.isNotEmpty()) { "Town or village required" }
            require(cleanDate.isNotEmpty()) { "Show date required" }

            db.collection("dramaGroups").document(groupId).update(
                mapOf(
                    "nextShowTown" to cleanTown,
                    "nextShowVillage" to cleanVillage,
                    "nextShowDate" to cleanDate,
                    "nextShowTime" to cleanTime,
                    "nextShowUpdatedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteDramaGroup(groupId: String): Result<Unit> {
        val docPath = "dramaGroups/$groupId"
        return try {
            requireUserId()
            require(groupId.isNotBlank()) { "Group ID cannot be blank" }
            db.collection("dramaGroups").document(groupId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addGroupArtist(
        groupId: String,
        name: String,
        roleCategory: GroupArtistCategory,
        roleTitle: String,
        photoUrl: String?
    ): Result<Unit> {
        var docPath = "dramaGroups/$groupId/artists"
        return try {
            val uid = requireUserId()
            require(groupId.isNotBlank()) { "Group ID cannot be blank" }
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Artist name cannot be empty" }
            val cleanRoleTitle = roleTitle.trim().take(60).ifEmpty { roleCategory.label.si }
            val cleanPhoto = photoUrl?.trim()?.take(170_000)?.takeIf { it.isNotEmpty() }

            val docRef = db.collection("dramaGroups").document(groupId).collection("artists").document()
            docPath = docRef.path
            val payload = buildMap<String, Any> {
                put("groupId", groupId)
                put("ownerId", uid)
                put("visibility", "PUBLIC")
                put("name", cleanName)
                put("roleCategory", roleCategory.name)
                put("roleTitle", cleanRoleTitle)
                if (cleanPhoto != null) put("photoUrl", cleanPhoto)
                put("createdAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGroupArtist(groupId: String, artistId: String): Result<Unit> {
        val docPath = "dramaGroups/$groupId/artists/$artistId"
        return try {
            requireUserId()
            require(groupId.isNotBlank() && artistId.isNotBlank()) { "IDs required" }
            db.collection("dramaGroups").document(groupId)
                .collection("artists").document(artistId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeDramaGroupFeed(currentUserId: String): Flow<List<GroupMediaItem>> = flow {
        require(currentUserId.isNotBlank()) { "Authenticated UID required" }
        val path = "dramaGroupFeed"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GroupMediaItem::class.java,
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

    suspend fun addGroupMediaItem(
        groupId: String,
        groupName: String,
        category: GroupMediaCategory,
        title: String,
        mediaUrl: String,
        chunks: List<String> = emptyList(),
        mimeType: String? = null
    ): Result<Unit> {
        var docPath = "dramaGroups/$groupId/mediaItems"
        return try {
            val uid = requireUserId()
            require(groupId.isNotBlank()) { "Group ID cannot be blank" }
            val cleanGroupName = groupName.trim().take(100).ifEmpty { "Jahuta Drama Group" }
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "Title cannot be empty" }

            val docRef = db.collection("dramaGroups").document(groupId).collection("mediaItems").document()
            val mediaId = docRef.id
            docPath = docRef.path

            val resolvedUrl = if (chunks.isNotEmpty()) {
                "chunked://group/$groupId/$mediaId"
            } else {
                mediaUrl.trim().take(720_000)
            }
            require(resolvedUrl.isNotEmpty()) { "Media link, poster, or MP3 cannot be empty" }
            val platform = if (chunks.isNotEmpty()) {
                MediaSourcePlatform.MP3
            } else {
                MediaSourcePlatform.detectFromUrl(resolvedUrl, category)
            }

            val payload = buildMap<String, Any> {
                put("groupId", groupId)
                put("groupName", cleanGroupName)
                put("ownerId", uid)
                put("visibility", "PUBLIC")
                put("category", category.name)
                put("title", cleanTitle)
                put("mediaUrl", resolvedUrl)
                put("sourcePlatform", platform.name)
                if (chunks.isNotEmpty()) {
                    put("chunkCount", chunks.size.toLong())
                }
                if (!mimeType.isNullOrBlank()) {
                    put("mimeType", mimeType.trim().take(80))
                }
                put("createdAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()

            chunks.forEachIndexed { index, chunkStr ->
                docRef.collection("chunks").document(index.toString()).set(
                    mapOf(
                        "parentId" to mediaId,
                        "ownerId" to uid,
                        "visibility" to "PUBLIC",
                        "chunkIndex" to index.toLong(),
                        "dataChunk" to chunkStr,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            db.collection("dramaGroupFeed").document(mediaId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchGroupMediaChunks(groupId: String, mediaId: String): Result<List<String>> {
        val docPath = "dramaGroups/$groupId/mediaItems/$mediaId/chunks"
        return try {
            requireUserId()
            val snap = db.collection("dramaGroups").document(groupId)
                .collection("mediaItems").document(mediaId)
                .collection("chunks")
                .whereEqualTo("visibility", "PUBLIC")
                .get()
                .await()
            val ordered = snap.documents
                .sortedBy { (it.get("chunkIndex") as? Number)?.toInt() ?: 0 }
                .mapNotNull { it.getString("dataChunk") }
            require(ordered.isNotEmpty()) { "No MP3 audio chunks found" }
            Result.success(ordered)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGroupMediaItem(groupId: String, mediaId: String): Result<Unit> {
        val docPath = "dramaGroups/$groupId/mediaItems/$mediaId"
        return try {
            requireUserId()
            require(groupId.isNotBlank() && mediaId.isNotBlank()) { "IDs required" }
            db.collection("dramaGroups").document(groupId)
                .collection("mediaItems").document(mediaId).delete().await()
            runCatching {
                db.collection("dramaGroupFeed").document(mediaId).delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeGroupReviews(groupId: String, currentUserId: String): Flow<List<EntityReview>> = flow {
        require(groupId.isNotBlank()) { "Group ID cannot be blank" }
        val path = "dramaGroups/$groupId/reviews"
        emitAll(
            db.collection("dramaGroups").document(groupId).collection("reviews")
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

    suspend fun submitDramaGroupReview(
        groupId: String,
        authorName: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        val docPath = "dramaGroups/$groupId/reviews"
        return try {
            val uid = requireUserId()
            require(groupId.isNotBlank()) { "Group ID cannot be blank" }
            val cleanRating = rating.coerceIn(1, 5).toLong()
            val cleanComment = comment.trim().take(300)
            val cleanAuthor = authorName.trim().take(60).ifEmpty { "Jahuta Patron" }

            val groupRef = db.collection("dramaGroups").document(groupId)
            val reviewRef = groupRef.collection("reviews").document(uid)

            db.runTransaction { tx ->
                val groupSnap = tx.get(groupRef)
                val reviewSnap = tx.get(reviewRef)

                val oldTotal = (groupSnap.get("ratingTotal") as? Number)?.toLong() ?: 0L
                val oldCount = (groupSnap.get("ratingCount") as? Number)?.toLong() ?: 0L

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
                            "targetType" to ReviewTargetType.DRAMA_GROUP.name,
                            "targetId" to groupId,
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
                    groupRef,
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

    fun observeCloudArtists(currentUserId: String): Flow<List<CloudArtistProfile>> = flow {
        require(currentUserId.isNotBlank()) { "Authenticated UID required" }
        val path = "artists"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudArtistProfile::class.java,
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

    fun observeArtistMedia(artistId: String, currentUserId: String): Flow<List<ArtistMediaItem>> = flow {
        require(artistId.isNotBlank()) { "Artist ID cannot be blank" }
        val path = "artists/$artistId/mediaItems"
        emitAll(
            db.collection("artists").document(artistId).collection("mediaItems")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ArtistMediaItem::class.java,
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

    fun observeArtistReviews(artistId: String, currentUserId: String): Flow<List<EntityReview>> = flow {
        require(artistId.isNotBlank()) { "Artist ID cannot be blank" }
        val path = "artists/$artistId/reviews"
        emitAll(
            db.collection("artists").document(artistId).collection("reviews")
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

    suspend fun saveCloudArtist(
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
        facebookLink: String?
    ): Result<String> {
        var docPath = "artists"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Artist name cannot be empty" }
            val cleanDistrict = district.trim().take(80)
            require(cleanDistrict.isNotEmpty()) { "District / province cannot be empty" }
            val cleanRoleTitle = roleTitle.trim().take(60).ifEmpty { artistType.label.si }
            val cleanPhone = contactPhone.trim().take(30)
            val cleanBio = bio.trim().take(500)
            val cleanPhoto = photoUrl?.trim()?.take(160_000)?.takeIf { it.isNotEmpty() }
            val cleanWa = whatsappLink?.trim()?.take(300) ?: ""
            val cleanYt = youtubeLink?.trim()?.take(300) ?: ""
            val cleanTt = tiktokLink?.trim()?.take(300) ?: ""
            val cleanFb = facebookLink?.trim()?.take(300) ?: ""

            if (existingArtistId.isNullOrBlank()) {
                val docRef = db.collection("artists").document()
                docPath = docRef.path
                val payload = buildMap<String, Any> {
                    put("ownerId", uid)
                    put("visibility", "PUBLIC")
                    put("name", cleanName)
                    put("artistType", artistType.name)
                    put("roleTitle", cleanRoleTitle)
                    put("district", cleanDistrict)
                    put("contactPhone", cleanPhone)
                    put("bio", cleanBio)
                    if (cleanPhoto != null) put("photoUrl", cleanPhoto)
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
                val docRef = db.collection("artists").document(existingArtistId)
                docPath = docRef.path
                val updates = buildMap<String, Any> {
                    put("name", cleanName)
                    put("artistType", artistType.name)
                    put("roleTitle", cleanRoleTitle)
                    put("district", cleanDistrict)
                    put("contactPhone", cleanPhone)
                    put("bio", cleanBio)
                    if (cleanPhoto != null) put("photoUrl", cleanPhoto)
                    put("whatsappLink", cleanWa)
                    put("youtubeLink", cleanYt)
                    put("tiktokLink", cleanTt)
                    put("facebookLink", cleanFb)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
                Result.success(existingArtistId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (existingArtistId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun deleteCloudArtist(artistId: String): Result<Unit> {
        val docPath = "artists/$artistId"
        return try {
            requireUserId()
            require(artistId.isNotBlank()) { "Artist ID cannot be blank" }
            db.collection("artists").document(artistId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addArtistMediaItem(
        artistId: String,
        mediaType: ArtistMediaType,
        title: String,
        mediaUrl: String
    ): Result<Unit> {
        var docPath = "artists/$artistId/mediaItems"
        return try {
            val uid = requireUserId()
            require(artistId.isNotBlank()) { "Artist ID cannot be blank" }
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "Title cannot be empty" }
            val cleanUrl = mediaUrl.trim().take(180_000)
            require(cleanUrl.isNotEmpty()) { "Link or photo cannot be empty" }
            val platform = MediaSourcePlatform.detectForArtistMedia(cleanUrl, mediaType)

            val docRef = db.collection("artists").document(artistId).collection("mediaItems").document()
            docPath = docRef.path
            val payload = mapOf(
                "artistId" to artistId,
                "ownerId" to uid,
                "visibility" to "PUBLIC",
                "mediaType" to mediaType.name,
                "title" to cleanTitle,
                "mediaUrl" to cleanUrl,
                "sourcePlatform" to platform.name,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteArtistMediaItem(artistId: String, mediaId: String): Result<Unit> {
        val docPath = "artists/$artistId/mediaItems/$mediaId"
        return try {
            requireUserId()
            require(artistId.isNotBlank() && mediaId.isNotBlank()) { "IDs required" }
            db.collection("artists").document(artistId)
                .collection("mediaItems").document(mediaId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitCloudArtistReview(
        artistId: String,
        authorName: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        val docPath = "artists/$artistId/reviews"
        return try {
            val uid = requireUserId()
            require(artistId.isNotBlank()) { "Artist ID cannot be blank" }
            val cleanRating = rating.coerceIn(1, 5).toLong()
            val cleanComment = comment.trim().take(300)
            val cleanAuthor = authorName.trim().take(60).ifEmpty { "Jahuta Patron" }

            val artistRef = db.collection("artists").document(artistId)
            val reviewRef = artistRef.collection("reviews").document(uid)

            db.runTransaction { tx ->
                val artistSnap = tx.get(artistRef)
                val reviewSnap = tx.get(reviewRef)

                val oldTotal = (artistSnap.get("ratingTotal") as? Number)?.toLong() ?: 0L
                val oldCount = (artistSnap.get("ratingCount") as? Number)?.toLong() ?: 0L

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
                            "targetType" to ReviewTargetType.ARTIST.name,
                            "targetId" to artistId,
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
                    artistRef,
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

    fun observeCatalogReviews(currentUserId: String): Flow<List<EntityReview>> = flow {
        require(currentUserId.isNotBlank()) { "Authenticated UID required" }
        val path = "catalogReviews"
        emitAll(
            db.collection(path)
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

    suspend fun submitCatalogReview(
        targetType: ReviewTargetType,
        targetId: String,
        authorName: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        var docPath = "catalogReviews"
        return try {
            val uid = requireUserId()
            require(targetId.isNotBlank()) { "Target ID cannot be blank" }
            val cleanRating = rating.coerceIn(1, 5).toLong()
            val cleanComment = comment.trim().take(300)
            val cleanAuthor = authorName.trim().take(60).ifEmpty { "Jahuta Patron" }

            val reviewId = "${targetType.name}_${targetId}_$uid"
            val docRef = db.collection("catalogReviews").document(reviewId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "authorName" to cleanAuthor,
                        "rating" to cleanRating,
                        "comment" to cleanComment,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "targetType" to targetType.name,
                        "targetId" to targetId,
                        "authorId" to uid,
                        "authorName" to cleanAuthor,
                        "rating" to cleanRating,
                        "comment" to cleanComment,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
