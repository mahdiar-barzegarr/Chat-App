package com.example.chatapp.ui.chat.settings


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.chatapp.navigation.Routes
import com.example.chatapp.ui.components.*

@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val messageNotifications by viewModel.messageNotifications.collectAsStateWithLifecycle()
    val groupMentionsOnly by viewModel.groupMentionsOnly.collectAsStateWithLifecycle()
    val sounds by viewModel.sounds.collectAsStateWithLifecycle()
    val showOnlineStatus by viewModel.showOnlineStatus.collectAsStateWithLifecycle()
    val readReceipts by viewModel.readReceipts.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = ScreenBg,
        bottomBar = {
            AppBottomBar(currentRoute = Routes.SETTINGS, onItemClick = { navController.navigate(it) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ScreenBg)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(20.dp))
            Text("Settings", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))

            SettingsSection(title = "Account") {
                SettingsRow(
                    icon = Icons.Filled.Person,
                    title = "Profile",
                    subtitle = "Name, photo and bio",
                    trailing = { Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextLabel) },
                    onClick = { navController.navigate(Routes.PROFILE) }
                )
                SettingsRow(
                    icon = Icons.Filled.Mail,
                    title = "Email",
                    subtitle = "alex.morgan@mohandesi.app"
                )
                SettingsRow(
                    icon = Icons.Filled.AlternateEmail,
                    title = "Username",
                    subtitle = "@alexm",
                    trailing = { Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextLabel) },
                    onClick = { /* navController.navigate("edit_username") */ }
                )
            }

            Spacer(Modifier.height(20.dp))

            SettingsSection(title = "Appearance") {
                SettingsRow(
                    icon = Icons.Filled.DarkMode,
                    title = "Theme",
                    subtitle = "Dark is the only theme for now",
                    trailing = { AppChip("Dark") }
                )
            }

            Spacer(Modifier.height(20.dp))

            SettingsSection(title = "Notifications") {
                SettingsRow(
                    icon = Icons.Filled.Notifications,
                    title = "Message notifications",
                    subtitle = "Show alerts for new messages",
                    trailing = { AppToggle(messageNotifications, viewModel::onMessageNotificationsChanged) }
                )
                SettingsRow(
                    icon = Icons.Filled.Group,
                    title = "Group mentions only",
                    subtitle = "Mute group chats unless you're mentioned",
                    trailing = { AppToggle(groupMentionsOnly, viewModel::onGroupMentionsOnlyChanged) }
                )
                SettingsRow(
                    icon = Icons.Filled.Notifications,
                    title = "Sounds",
                    subtitle = "Play a sound for new messages",
                    trailing = { AppToggle(sounds, viewModel::onSoundsChanged) }
                )
            }

            Spacer(Modifier.height(20.dp))

            SettingsSection(title = "Privacy") {
                SettingsRow(
                    icon = Icons.Filled.Visibility,
                    title = "Show online status",
                    subtitle = "Let others see when you're online",
                    trailing = { AppToggle(showOnlineStatus, viewModel::onShowOnlineStatusChanged) }
                )
                SettingsRow(
                    icon = Icons.Filled.Check,
                    title = "Read receipts",
                    subtitle = "Let others see when you've read a message",
                    trailing = { AppToggle(readReceipts, viewModel::onReadReceiptsChanged) }
                )
                SettingsRow(
                    icon = Icons.Filled.Search,
                    title = "Who can find me by username",
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Everyone", color = TextLabel, fontSize = 13.sp)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextLabel)
                        }
                    },
                    onClick = { /* navController.navigate("who_can_find_me") */ }
                )
            }

            Spacer(Modifier.height(20.dp))

            SettingsSection(title = "Security") {
                SettingsRow(
                    icon = Icons.Filled.Lock,
                    title = "Password",
                    subtitle = "Change your password",
                    trailing = { Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextLabel) },
                    onClick = { /* navController.navigate("change_password") */ }
                )
                SettingsRow(
                    icon = Icons.Filled.Shield,
                    title = "Active sessions",
                    subtitle = "See where you're logged in",
                    trailing = { Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextLabel) },
                    onClick = { /* navController.navigate("active_sessions") */ }
                )
            }

            Spacer(Modifier.height(20.dp))

            SettingsSection(title = "Account actions") {
                SettingsRow(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    title = "Log out",
                    isDanger = true,
                    onClick = { /* logout logic */ }
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
            title,
            color = TextHint,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PanelBg)
                .border(1.dp, FieldBorder, RoundedCornerShape(12.dp)),
            content = content
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    isDanger: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val contentColor = if (isDanger) ErrorRed else TextPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Surface2Bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = contentColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = TextLabel, fontSize = 12.5.sp)
            }
        }
        trailing?.invoke()
    }
}