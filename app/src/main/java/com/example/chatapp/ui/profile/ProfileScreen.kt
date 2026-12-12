package com.example.chatapp.ui.profile

import android.util.Log
import com.example.chatapp.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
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
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val hasError by viewModel.hasError.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.loadProfile() }

    Scaffold(
        containerColor = ScreenBg,
        bottomBar = {
            AppBottomBar(
                currentRoute = Routes.PROFILE,
                onItemClick = { navController.navigate(it) })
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
            Text(
                stringResource(R.string.profile),
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = FieldBorder)

            val data = profile
            if (data == null) {
                Spacer(Modifier.height(40.dp))
                if (hasError) {
                    Text(stringResource(R.string.error_load), color = TextLabel, fontSize = 14.sp)
                    TextButton(onClick = viewModel::loadProfile) {
                        Text(stringResource(R.string.retry), color = BrandLight)
                    }
                } else {
                    CircularProgressIndicator(color = BrandLight)
                }
                return@Column
            }

            Spacer(Modifier.height(24.dp))

            val user = data.user
            val initials = user.fullName.trim()
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("\u200C") { it.first().uppercase() }
            val imageUrl = profileImageUrl(data.image)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(SurfaceBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        initials,
                        color = TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (imageUrl != null) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = stringResource(R.string.profile_photo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            onError = {
                                Log.e(
                                    "Profile",
                                    "image failed: $imageUrl",
                                    it.result.throwable
                                )
                            }
                        )
                    }
                }

                Spacer(Modifier.width(16.dp))

                Column {
                    Text(
                        user.fullName,
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("@${user.username}", color = TextLabel, fontSize = 14.sp)
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brand)
                    .clickable { navController.navigate(Routes.PROFILE_DATA) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.edit_profile),
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PanelBg)
                    .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
            ) {
                Text(
                    stringResource(R.string.account_information),
                    color = TextHint,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 6.dp)
                )
                InfoRow(
                    icon = Icons.Filled.Mail,
                    label = stringResource(R.string.email),
                    value = user.email
                )
                HorizontalDivider(
                    color = FieldBorder,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                InfoRow(
                    icon = Icons.Filled.AlternateEmail,
                    label = stringResource(R.string.username),
                    value = "@${user.username}"
                )
                HorizontalDivider(
                    color = FieldBorder,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                InfoRow(
                    icon = Icons.Filled.Info,
                    label = stringResource(R.string.bio),
                    value = data.bio.orEmpty(),
                    isLast = true
                )
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    isLast: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ScreenBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = TextLabel, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(value, color = TextLabel, fontSize = 13.sp)
        }
    }
}