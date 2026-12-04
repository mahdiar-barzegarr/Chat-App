package com.example.chatapp.ui.chat.chatList

import com.example.chatapp.R
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.chatapp.models.ChatPreview
import com.example.chatapp.navigation.Routes
import com.example.chatapp.ui.components.*
import kotlinx.coroutines.delay

@Composable
fun ChatListScreen(
    navController: NavController,
    viewModel: ChatListViewModel = hiltViewModel(),
)
{
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val tab by viewModel.selectedTab.collectAsStateWithLifecycle()

    var isSearchExpanded by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isSearchExpanded) {
        if (isSearchExpanded) {
            delay(50)
            focusRequester.requestFocus()
        }
    }

    Scaffold(
        containerColor = ScreenBg,
        bottomBar = {
            AppBottomBar(currentRoute = Routes.CHATS, onItemClick = { navController.navigate(it) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ScreenBg)
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MohandesiHeader()

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.search),
                        tint = TextLabel,
                        modifier = Modifier.clickable {
                            isSearchExpanded = !isSearchExpanded
                            if (!isSearchExpanded) viewModel.onSearchChanged("")
                        }
                    )
                    Spacer(Modifier.width(16.dp))
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.new_chat),
                        tint = TextLabel,
                        modifier = Modifier.clickable { navController.navigate(Routes.NEW_CHAT) }
                    )
                }
            }

            AnimatedVisibility(
                visible = isSearchExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = viewModel::onSearchChanged,
                        placeholder = { Text(stringResource(R.string.search_chats), color = TextHint) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TabChip(stringResource(R.string.tab_all), tab == ChatTab.ALL) { viewModel.onTabSelected(ChatTab.ALL) }
                TabChip(stringResource(R.string.tab_direct), tab == ChatTab.DIRECT) { viewModel.onTabSelected(ChatTab.DIRECT) }
                TabChip(stringResource(R.string.tab_groups), tab == ChatTab.GROUPS) { viewModel.onTabSelected(ChatTab.GROUPS) }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(chats, key = { it.id }) { chat ->
                    ChatRow(chat) { /* navController.navigate("chat/${chat.id}") */ }
                }
            }
        }
    }
}

@Composable
private fun TabChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Surface2Bg else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(label, color = if (selected) TextPrimary else TextHint, fontSize = 13.sp)
    }
}

@Composable
private fun ChatRow(chat: ChatPreview, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(44.dp) // طبق .item avatar 44px
                    .clip(if (chat.isGroup) RoundedCornerShape(percent = 30) else CircleShape)
                    .background(Color(chat.avatarColor)),
                contentAlignment = Alignment.Center
            ) {
                Text(chat.avatarInitials, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            if (chat.isOnline) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(OkGreen)
                        .border(2.dp, PanelBg, CircleShape) // طبق .dot border=panel
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                chat.name,
                color = TextPrimary,
                fontSize = 14.5.sp,
                fontWeight = if (chat.unreadCount > 0) FontWeight.Bold else FontWeight.Medium
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = chat.lastMessage,
                color = if (chat.isTyping) LinkColor else TextLabel,
                fontSize = 13.sp,
                maxLines = 1
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                chat.time,
                color = if (chat.unreadCount > 0) LinkColor else TextHint,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(6.dp))
            if (chat.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                        .clip(RoundedCornerShape(50)) // pill، نه دایره‌ی ثابت
                        .background(BadgeBg)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(chat.unreadCount.toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}