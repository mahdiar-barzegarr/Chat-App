package com.example.chatapp.ui.chat.profile


import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.chatapp.navigation.Routes
import com.example.chatapp.ui.components.*
import com.example.chatapp.utilities.setLanguage
import kotlinx.coroutines.delay
import com.example.chatapp.R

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
    val profile by viewModel.profile.collectAsStateWithLifecycle()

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
            Text(stringResource(R.string.settings), color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))

            SettingsSection(title = stringResource(R.string.account)) {
                SettingsRow(
                    icon = Icons.Filled.Person,
                    title = stringResource(R.string.profile),
                    subtitle = stringResource(R.string.profile_description),
                    trailing = { Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextLabel) },
                    onClick = { navController.navigate(Routes.PROFILE) }
                )
                SettingsRow(
                    icon = Icons.Filled.Mail,
                    title = stringResource(R.string.email_address),
                    subtitle = profile?.email ?: "…"
                )
                SettingsRow(
                    icon = Icons.Filled.AlternateEmail,
                    title = stringResource(R.string.username_label),
                    subtitle = profile?.username?.let { "@$it" } ?: "…",
                    trailing = { Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextLabel) },
                    onClick = { /* navController.navigate("edit_username") */ }
                )
            }

            Spacer(Modifier.height(20.dp))

            SettingsSection(title = stringResource(R.string.appearance)) {
                SettingsRow(
                    icon = Icons.Filled.Language,
                    title = stringResource(R.string.language),
                    subtitle = stringResource(R.string.language_description),
                    trailing = { LanguageToggle() }
                )
            }

            Spacer(Modifier.height(20.dp))

            SettingsSection(title = stringResource(R.string.notifications)) {
                SettingsRow(
                    icon = Icons.Filled.Notifications,
                    title = stringResource(R.string.message_notifications),
                    subtitle = stringResource(R.string.message_notifications_description),
                    trailing = { AppToggle(messageNotifications, viewModel::onMessageNotificationsChanged) }
                )
                SettingsRow(
                    icon = Icons.Filled.Group,
                    title = stringResource(R.string.group_mentions_only),
                    subtitle = stringResource(R.string.group_mentions_description),
                    trailing = { AppToggle(groupMentionsOnly, viewModel::onGroupMentionsOnlyChanged) }
                )
                SettingsRow(
                    icon = Icons.Filled.Notifications,
                    title = stringResource(R.string.sounds),
                    subtitle = stringResource(R.string.sounds_description),
                    trailing = { AppToggle(sounds, viewModel::onSoundsChanged) }
                )
            }

            Spacer(Modifier.height(20.dp))

            SettingsSection(title = stringResource(R.string.privacy)) {
                SettingsRow(
                    icon = Icons.Filled.Visibility,
                    title = stringResource(R.string.show_online_status),
                    subtitle = stringResource(R.string.online_status_description),
                    trailing = { AppToggle(showOnlineStatus, viewModel::onShowOnlineStatusChanged) }
                )
                SettingsRow(
                    icon = Icons.Filled.Check,
                    title = stringResource(R.string.read_receipts),
                    subtitle = stringResource(R.string.read_receipts_description),
                    trailing = { AppToggle(readReceipts, viewModel::onReadReceiptsChanged) }
                )
                SettingsRow(
                    icon = Icons.Filled.Search,
                    title = stringResource(R.string.who_can_find_me),
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.everyone), color = TextLabel, fontSize = 13.sp)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextLabel)
                        }
                    },
                    onClick = { /* navController.navigate("who_can_find_me") */ }
                )
            }

            Spacer(Modifier.height(20.dp))

            SettingsSection(title = stringResource(R.string.security)) {
                SettingsRow(
                    icon = Icons.Filled.Lock,
                    title = stringResource(R.string.change_password_btn),
                    subtitle = stringResource(R.string.change_password_description),
                    trailing = { Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextLabel) },
                    onClick = {  navController.navigate(Routes.CHANGE_PASSWORD)  }
                )
                SettingsRow(
                    icon = Icons.Filled.Shield,
                    title = stringResource(R.string.active_sessions),
                    subtitle = stringResource(R.string.active_sessions_description),
                    trailing = { Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextLabel) },
                    onClick = { /* navController.navigate("active_sessions") */ }
                )
            }

            Spacer(Modifier.height(20.dp))

            SettingsSection(title = stringResource(R.string.account_actions)) {
                SettingsRow(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    title = stringResource(R.string.logout),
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
)
{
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

@Composable
fun LanguageToggle() {
    val current = if (LocalConfiguration.current.locales[0].language == "fa") "fa" else "en"
    var selected by remember(current) { mutableStateOf(current) }

    // اول انیمیشن اجرا شود، بعد زبان عوض شود
    LaunchedEffect(selected) {
        if (selected != current) {
            delay(350)
            setLanguage(selected)
        }
    }

    val thumbOffset by animateDpAsState(
        targetValue = if (selected == "fa") 64.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "thumb"
    )

    // جای دکمه‌ها در هر دو زبان ثابت بماند
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Surface2Bg)
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(width = 64.dp, height = 32.dp)
                    .clip(CircleShape)
                    .background(BadgeBg)
            )
            Row {
                LanguageOption("EN", selected == "en") { selected = "en" }
                LanguageOption("فا", selected == "fa") { selected = "fa" }
            }
        }
    }
}

@Composable
private fun LanguageOption(label: String, isSelected: Boolean, onClick: () -> Unit) {
    val color by animateColorAsState(if (isSelected) Color.White else TextLabel, label = "color")
    val scale by animateFloatAsState(if (isSelected) 1.12f else 1f, label = "scale")

    Box(
        modifier = Modifier
            .size(width = 64.dp, height = 32.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.scale(scale)
        )
    }
}