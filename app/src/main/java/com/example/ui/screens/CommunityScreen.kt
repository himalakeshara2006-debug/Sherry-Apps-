package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalJahutaStrings
import com.example.model.CloudArtistProfile
import com.example.model.CloudDramaGroup
import com.example.model.CommunityPost
import com.example.model.PostCategory
import com.example.model.PostComment
import com.example.model.UiState
import com.example.ui.components.CulturalEmptyState
import com.example.ui.components.CulturalErrorBanner
import com.example.ui.components.CulturalFilterChip
import com.example.ui.theme.CeremonialCrimson
import com.example.ui.theme.CeremonialCrimsonBright
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.WarmSandInk
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    currentUserId: String,
    postsState: UiState<List<CommunityPost>>,
    commentsState: UiState<List<PostComment>>,
    selectedPostIdForComments: String?,
    cloudArtists: List<CloudArtistProfile>,
    cloudDramaGroups: List<CloudDramaGroup>,
    followedArtistIds: Set<String>,
    followedGroupIds: Set<String>,
    onToggleFollowArtist: (String) -> Unit,
    onToggleFollowGroup: (String) -> Unit,
    onCreatePost: (PostCategory, String, String?) -> Unit,
    onToggleLike: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onOpenComments: (String) -> Unit,
    onCloseComments: () -> Unit,
    onSubmitComment: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val strings = LocalJahutaStrings.current
    var showComposer by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<PostCategory?>(null) }
    var showFollowingOnly by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (cloudArtists.isNotEmpty() || cloudDramaGroups.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${strings.navArtists} & ${strings.navDramaGroups}",
                            style = MaterialTheme.typography.titleSmall,
                            color = KandyanGoldBright
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(cloudArtists.take(4), key = { "comm_artist_${it.id}" }) { artist ->
                                val isFollowing = artist.id in followedArtistIds
                                Surface(
                                    color = ObsidianCard,
                                    border = BorderStroke(1.dp, HairlineGold),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column {
                                            Text(artist.name, style = MaterialTheme.typography.labelLarge, color = IvoryInk)
                                            Text(
                                                artist.roleTitle.ifBlank { artist.artistTypeEnum().label.get(lang) },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = WarmSandInk
                                            )
                                        }
                                        FollowButton(
                                            isFollowing = isFollowing,
                                            onClick = { onToggleFollowArtist(artist.id) },
                                            testTag = "community_follow_${artist.id}"
                                        )
                                    }
                                }
                            }
                            items(cloudDramaGroups.take(4), key = { "comm_group_${it.id}" }) { group ->
                                val isFollowing = group.id in followedGroupIds
                                Surface(
                                    color = ObsidianCard,
                                    border = BorderStroke(1.dp, HairlineGold),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column {
                                            Text(group.groupName, style = MaterialTheme.typography.labelLarge, color = IvoryInk)
                                            Text(group.province, style = MaterialTheme.typography.labelSmall, color = WarmSandInk)
                                        }
                                        FollowButton(
                                            isFollowing = isFollowing,
                                            onClick = { onToggleFollowGroup(group.id) },
                                            testTag = "community_follow_${group.id}"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Filter row
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        CulturalFilterChip(
                            label = strings.allPostsFilter,
                            selected = !showFollowingOnly && selectedCategory == null,
                            onClick = {
                                showFollowingOnly = false
                                selectedCategory = null
                            },
                            testTag = "community_filter_all"
                        )
                    }
                    item {
                        CulturalFilterChip(
                            label = strings.followingFeedFilter,
                            selected = showFollowingOnly,
                            onClick = { showFollowingOnly = !showFollowingOnly },
                            testTag = "community_filter_following"
                        )
                    }
                    items(PostCategory.entries) { cat ->
                        CulturalFilterChip(
                            label = cat.label.get(lang),
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = if (selectedCategory == cat) null else cat
                            },
                            testTag = "community_cat_${cat.name.lowercase()}"
                        )
                    }
                }
            }

            when (postsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = KandyanGold)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        CulturalErrorBanner(message = postsState.message)
                    }
                }
                is UiState.Success -> {
                    val followedTags = buildSet {
                        cloudArtists.filter { it.id in followedArtistIds }.forEach {
                            add(it.name.lowercase())
                        }
                        cloudDramaGroups.filter { it.id in followedGroupIds }.forEach {
                            add(it.groupName.lowercase())
                        }
                    }
                    val posts = postsState.data.filter { post ->
                        val catOk = selectedCategory == null || post.categoryEnum() == selectedCategory
                        val followOk = !showFollowingOnly ||
                            post.authorId == currentUserId ||
                            (post.relatedTag?.lowercase()?.let { tag ->
                                followedTags.any { it.contains(tag) || tag.contains(it) }
                            } == true)
                        catOk && followOk
                    }

                    if (posts.isEmpty()) {
                        item {
                            CulturalEmptyState(
                                icon = Icons.Filled.Forum,
                                title = strings.emptyCommunityTitle,
                                subtitle = strings.emptyCommunityHint
                            )
                        }
                    } else {
                        items(posts, key = { it.id }) { post ->
                            CommunityPostCard(
                                post = post,
                                currentUserId = currentUserId,
                                onToggleLike = { onToggleLike(post.id) },
                                onOpenComments = { onOpenComments(post.id) },
                                onDelete = { onDeletePost(post.id) }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showComposer = true },
            containerColor = KandyanGold,
            contentColor = ObsidianBlack,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("community_compose_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = strings.sharePostTitle)
        }
    }

    if (showComposer) {
        ComposePostDialog(
            onDismiss = { showComposer = false },
            onPublish = { cat, content, tag ->
                onCreatePost(cat, content, tag)
                showComposer = false
            }
        )
    }

    if (selectedPostIdForComments != null) {
        CommentsBottomSheet(
            postId = selectedPostIdForComments,
            commentsState = commentsState,
            onSubmitComment = { text -> onSubmitComment(selectedPostIdForComments, text) },
            onDismiss = onCloseComments
        )
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPost,
    currentUserId: String,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onDelete: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val strings = LocalJahutaStrings.current
    val isLiked = currentUserId in post.likedByUids
    val isMine = post.authorId == currentUserId
    val dateFormatter = remember { SimpleDateFormat("MMM d • HH:mm", Locale.getDefault()) }
    val timeLabel = post.createdAt?.toDate()?.let { dateFormatter.format(it) } ?: "Just now"

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, HairlineGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("community_post_${post.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = post.authorName,
                        style = MaterialTheme.typography.titleSmall,
                        color = KandyanGoldBright
                    )
                    Text(
                        text = "${post.roleEnum().label.get(lang)} • $timeLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmSandInk
                    )
                }
                Surface(
                    color = CeremonialCrimson.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = post.categoryEnum().label.get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = KandyanGoldBright,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (isMine) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_post_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = strings.deletePost,
                            tint = WarmSandInk
                        )
                    }
                }
            }

            Text(
                text = post.content,
                style = MaterialTheme.typography.bodyLarge,
                color = IvoryInk
            )

            if (!post.relatedTag.isNullOrBlank()) {
                Surface(
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, HairlineGold),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "#${post.relatedTag}",
                        style = MaterialTheme.typography.labelSmall,
                        color = KandyanGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onToggleLike,
                    modifier = Modifier.testTag("like_post_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) CeremonialCrimsonBright else WarmSandInk,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${post.likeCount}",
                        color = if (isLiked) KandyanGoldBright else WarmSandInk
                    )
                }

                TextButton(
                    onClick = onOpenComments,
                    modifier = Modifier.testTag("comment_post_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChatBubbleOutline,
                        contentDescription = strings.commentsTitle,
                        tint = KandyanGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${post.commentCount} ${strings.commentsTitle}",
                        color = WarmSandInk
                    )
                }
            }
        }
    }
}

@Composable
private fun ComposePostDialog(
    onDismiss: () -> Unit,
    onPublish: (PostCategory, String, String?) -> Unit
) {
    val lang = LocalAppLanguage.current
    val strings = LocalJahutaStrings.current
    var category by remember { mutableStateOf(PostCategory.HERITAGE) }
    var content by remember { mutableStateOf("") }
    var relatedTag by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        titleContentColor = KandyanGoldBright,
        textContentColor = IvoryInk,
        title = { Text(strings.sharePostTitle, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PostCategory.entries) { cat ->
                        CulturalFilterChip(
                            label = cat.label.get(lang),
                            selected = category == cat,
                            onClick = { category = cat },
                            testTag = "compose_cat_${cat.name.lowercase()}"
                        )
                    }
                }
                OutlinedTextField(
                    value = content,
                    onValueChange = { if (it.length <= 500) content = it },
                    placeholder = { Text(strings.writePostHint, color = WarmSandInk) },
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KandyanGold,
                        unfocusedBorderColor = HairlineGold,
                        focusedTextColor = IvoryInk,
                        unfocusedTextColor = IvoryInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("compose_post_content")
                )
                OutlinedTextField(
                    value = relatedTag,
                    onValueChange = { if (it.length <= 80) relatedTag = it },
                    singleLine = true,
                    placeholder = { Text(strings.relatedTagHint, color = WarmSandInk) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KandyanGold,
                        unfocusedBorderColor = HairlineGold,
                        focusedTextColor = IvoryInk,
                        unfocusedTextColor = IvoryInk
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("compose_post_tag")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (content.trim().isNotEmpty()) {
                        onPublish(category, content.trim(), relatedTag.trim().takeIf { it.isNotEmpty() })
                    }
                },
                enabled = content.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KandyanGold,
                    contentColor = ObsidianBlack
                ),
                modifier = Modifier.testTag("publish_post_button")
            ) {
                Text(strings.publishPost)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = WarmSandInk)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentsBottomSheet(
    postId: String,
    commentsState: UiState<List<PostComment>>,
    onSubmitComment: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalJahutaStrings.current
    var draft by remember(postId) { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ObsidianSurface,
        contentColor = IvoryInk
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.commentsTitle,
                style = MaterialTheme.typography.titleLarge,
                color = KandyanGoldBright
            )

            when (commentsState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = KandyanGold)
                    }
                }
                is UiState.Error -> CulturalErrorBanner(message = commentsState.message)
                is UiState.Success -> {
                    if (commentsState.data.isEmpty()) {
                        Text(
                            text = strings.emptyCommunityHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandInk
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.height(220.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(commentsState.data, key = { it.id }) { comment ->
                                Surface(
                                    color = ObsidianCard,
                                    border = BorderStroke(1.dp, HairlineGold),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = comment.authorName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = KandyanGold
                                        )
                                        Text(
                                            text = comment.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = IvoryInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 300) draft = it },
                    singleLine = true,
                    placeholder = { Text(strings.writeCommentHint, color = WarmSandInk) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KandyanGold,
                        unfocusedBorderColor = HairlineGold,
                        focusedTextColor = IvoryInk,
                        unfocusedTextColor = IvoryInk
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input")
                )
                IconButton(
                    onClick = {
                        if (draft.trim().isNotEmpty()) {
                            onSubmitComment(draft.trim())
                            draft = ""
                        }
                    },
                    enabled = draft.trim().isNotEmpty(),
                    modifier = Modifier.testTag("send_comment_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = strings.sendComment,
                        tint = KandyanGoldBright
                    )
                }
            }
        }
    }
}
