package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.model.ChatConversation
import com.example.model.ChatMessage
import com.example.model.PublicUserSummary
import com.example.model.UiState
import com.example.ui.components.CulturalEmptyState
import com.example.ui.components.CulturalErrorBanner
import com.example.ui.components.CulturalMediaImage
import com.example.ui.components.CulturalSearchBar
import com.example.ui.components.JahutaSectionHeader
import com.example.ui.theme.CeremonialCrimson
import com.example.ui.theme.HairlineGold
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.KandyanGoldSubtle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.WarmSandInk
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ChatScreen(
    currentUserId: String,
    publicUsersState: UiState<List<PublicUserSummary>>,
    chatsState: UiState<List<ChatConversation>>,
    activeChatId: String?,
    activeMessagesState: UiState<List<ChatMessage>>,
    onSelectChat: (String?) -> Unit,
    onStartChatWithUser: (PublicUserSummary) -> Unit,
    onSendMessage: (chatId: String, participantIds: List<String>, text: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val isSi = lang == AppLanguage.SI

    val chats = (chatsState as? UiState.Success)?.data.orEmpty()
    val publicUsers = (publicUsersState as? UiState.Success)?.data.orEmpty()
    val activeConversation = remember(chats, activeChatId) {
        activeChatId?.let { id -> chats.firstOrNull { it.id == id } }
    }

    if (activeChatId != null && activeConversation != null) {
        BackHandler { onSelectChat(null) }
        ChatThreadView(
            currentUserId = currentUserId,
            conversation = activeConversation,
            publicUsers = publicUsers,
            messagesState = activeMessagesState,
            isSi = isSi,
            onBack = { onSelectChat(null) },
            onSendMessage = { text ->
                onSendMessage(activeConversation.id, activeConversation.participantIds, text)
            },
            modifier = modifier
        )
    } else {
        ChatInboxAndDirectoryView(
            currentUserId = currentUserId,
            publicUsersState = publicUsersState,
            chats = chats,
            isSi = isSi,
            onOpenConversation = { onSelectChat(it.id) },
            onStartChatWithUser = onStartChatWithUser,
            modifier = modifier
        )
    }
}

@Composable
private fun ChatInboxAndDirectoryView(
    currentUserId: String,
    publicUsersState: UiState<List<PublicUserSummary>>,
    chats: List<ChatConversation>,
    isSi: Boolean,
    onOpenConversation: (ChatConversation) -> Unit,
    onStartChatWithUser: (PublicUserSummary) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    var searchQuery by remember { mutableStateOf("") }
    val q = searchQuery.trim()

    val filteredChats = remember(chats, q, currentUserId) {
        if (q.isEmpty()) chats
        else chats.filter { chat ->
            chat.peerName(currentUserId).contains(q, ignoreCase = true) ||
                chat.peerGroup(currentUserId)?.contains(q, ignoreCase = true) == true
        }
    }

    val allPeers = remember(publicUsersState, currentUserId, q) {
        (publicUsersState as? UiState.Success)?.data.orEmpty()
            .filter { it.userId != currentUserId }
            .filter { user ->
                q.isEmpty() ||
                    user.displayName.contains(q, ignoreCase = true) ||
                    user.groupName?.contains(q, ignoreCase = true) == true
            }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CulturalSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = if (isSi) "කලාශිල්පීන් හෝ ගිණුම් සොයන්න..." else "Search artists or accounts to chat...",
                testTag = "chat_search_input"
            )
        }

        if (filteredChats.isNotEmpty()) {
            item {
                JahutaSectionHeader(
                    title = if (isSi) "මෑත සංවාද" else "Recent Conversations"
                )
            }
            items(filteredChats, key = { "chat_${it.id}" }) { chat ->
                val peerName = chat.peerName(currentUserId)
                val peerPhoto = chat.peerPhoto(currentUserId)
                val peerGroup = chat.peerGroup(currentUserId)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, KandyanGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenConversation(chat) }
                        .testTag("chat_conversation_${chat.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        UserAvatarCircle(photoUrl = peerPhoto, name = peerName, sizeDp = 48)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = peerName,
                                style = MaterialTheme.typography.titleSmall,
                                color = KandyanGoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!peerGroup.isNullOrBlank()) {
                                Text(
                                    text = peerGroup,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KandyanGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = chat.lastMessage.ifBlank {
                                    if (isSi) "සංවාදය අරඹන්න..." else "Start chatting..."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmSandInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Chat,
                            contentDescription = if (isSi) "විවෘත කරන්න" else "Open Chat",
                            tint = KandyanGoldBright
                        )
                    }
                }
            }
        }

        item {
            JahutaSectionHeader(
                title = if (isSi) "සම්බන්ධ විය හැකි කලාශිල්පීන් සහ ගිණුම්" else "Registered Artists & Accounts"
            )
        }

        when (publicUsersState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = KandyanGold)
                    }
                }
            }
            is UiState.Error -> {
                item { CulturalErrorBanner(message = publicUsersState.message) }
            }
            is UiState.Success -> {
                if (allPeers.isEmpty()) {
                    item {
                        CulturalEmptyState(
                            icon = Icons.Filled.Chat,
                            title = if (isSi) "තවම වෙනත් ගිණුම් හමු නොවීය" else "No Other Accounts Yet",
                            subtitle = if (isSi) {
                                "වෙනත් කලාශිල්පීන් හෝ රසිකයින් පිවිසි පසු ඔබට ඔවුන් සමඟ මෙහි මැසෙජ් කළ හැක."
                            } else {
                                "Once other artists or members sign in, you can message them directly here."
                            }
                        )
                    }
                } else {
                    items(allPeers, key = { "peer_${it.userId}" }) { peer ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                            border = BorderStroke(1.dp, HairlineGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chat_peer_${peer.userId}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                UserAvatarCircle(photoUrl = peer.photoUrl, name = peer.displayName, sizeDp = 46)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = peer.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IvoryInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = peer.roleEnum().label.get(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmSandInk
                                    )
                                    if (!peer.groupName.isNullOrBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.TheaterComedy,
                                                contentDescription = null,
                                                tint = KandyanGoldBright,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = peer.groupName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = KandyanGoldBright,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                Button(
                                    onClick = { onStartChatWithUser(peer) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = KandyanGold,
                                        contentColor = ObsidianBlack
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("start_chat_${peer.userId}")
                                ) {
                                    Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (isSi) "මැසෙජ්" else "Message",
                                        style = MaterialTheme.typography.labelMedium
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
private fun ChatThreadView(
    currentUserId: String,
    conversation: ChatConversation,
    publicUsers: List<PublicUserSummary>,
    messagesState: UiState<List<ChatMessage>>,
    isSi: Boolean,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val peerId = conversation.peerId(currentUserId)
    val livePeer = remember(publicUsers, peerId) { publicUsers.firstOrNull { it.userId == peerId } }
    val peerName = livePeer?.displayName?.ifBlank { null } ?: conversation.peerName(currentUserId)
    val peerPhoto = livePeer?.photoUrl ?: conversation.peerPhoto(currentUserId)
    val peerGroup = livePeer?.groupName?.takeIf { it.isNotBlank() } ?: conversation.peerGroup(currentUserId)

    var draft by remember(conversation.id) { mutableStateOf("") }
    val listState = rememberLazyListState()
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Thread header
        Surface(
            color = ObsidianSurface,
            border = BorderStroke(1.dp, HairlineGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("chat_thread_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (isSi) "ආපසු" else "Back",
                        tint = KandyanGoldBright
                    )
                }
                UserAvatarCircle(photoUrl = peerPhoto, name = peerName, sizeDp = 40)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = peerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = KandyanGoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!peerGroup.isNullOrBlank()) {
                        Text(
                            text = peerGroup,
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmSandInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Messages list
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (messagesState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = KandyanGold)
                    }
                }
                is UiState.Error -> {
                    Column(modifier = Modifier.padding(16.dp)) {
                        CulturalErrorBanner(message = messagesState.message)
                    }
                }
                is UiState.Success -> {
                    if (messages.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CulturalEmptyState(
                                icon = Icons.Filled.Chat,
                                title = if (isSi) "සංවාදය අරඹන්න" else "Say Ayubowan!",
                                subtitle = if (isSi) {
                                    "$peerName වෙත පළමු පණිවිඩය යවන්න."
                                } else {
                                    "Send the first message to $peerName."
                                }
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(messages, key = { it.id }) { msg ->
                                val isMine = msg.senderId == currentUserId
                                val timeText = msg.createdAt?.toDate()?.let { timeFormatter.format(it) } ?: ""
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                                ) {
                                    Surface(
                                        color = if (isMine) KandyanGoldSubtle else ObsidianCard,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isMine) KandyanGold else HairlineGold
                                        ),
                                        shape = RoundedCornerShape(
                                            topStart = 16.dp,
                                            topEnd = 16.dp,
                                            bottomStart = if (isMine) 16.dp else 4.dp,
                                            bottomEnd = if (isMine) 4.dp else 16.dp
                                        ),
                                        modifier = Modifier.widthIn(max = 290.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = msg.text,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = IvoryInk
                                            )
                                            if (timeText.isNotEmpty()) {
                                                Text(
                                                    text = timeText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isMine) KandyanGoldBright else WarmSandInk,
                                                    modifier = Modifier.align(Alignment.End)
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
        }

        // Message composer
        Surface(
            color = ObsidianElevated,
            border = BorderStroke(1.dp, HairlineGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 1000) draft = it },
                    placeholder = {
                        Text(
                            text = if (isSi) "පණිවිඩයක් ලියන්න..." else "Type a message...",
                            color = WarmSandInk
                        )
                    },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KandyanGold,
                        unfocusedBorderColor = HairlineGold,
                        focusedTextColor = IvoryInk,
                        unfocusedTextColor = IvoryInk,
                        cursorColor = KandyanGoldBright
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input")
                )
                FilledIconButton(
                    onClick = {
                        val trimmed = draft.trim()
                        if (trimmed.isNotEmpty()) {
                            onSendMessage(trimmed)
                            draft = ""
                        }
                    },
                    enabled = draft.trim().isNotEmpty(),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = KandyanGold,
                        contentColor = ObsidianBlack,
                        disabledContainerColor = ObsidianCard,
                        disabledContentColor = WarmSandInk
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_chat_message_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = if (isSi) "යවන්න" else "Send"
                    )
                }
            }
        }
    }
}

@Composable
private fun UserAvatarCircle(
    photoUrl: String?,
    name: String,
    sizeDp: Int
) {
    if (!photoUrl.isNullOrBlank()) {
        CulturalMediaImage(
            imageSource = photoUrl,
            fallbackRes = R.drawable.img_jahuta_drama_scene,
            contentDescription = name,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .border(1.2.dp, KandyanGold, CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(CeremonialCrimson.copy(alpha = 0.4f))
                .border(1.2.dp, KandyanGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = name,
                tint = KandyanGoldBright,
                modifier = Modifier.size((sizeDp / 2).dp)
            )
        }
    }
}
