package com.example.chatapp.ui.profile.profiledata


import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import androidx.navigation.NavController
import com.example.chatapp.R

private val Bg = Color(0xFF0D0F13)
private val Panel = Color(0xFF12151B)
private val Surface1 = Color(0xFF171B23)
private val Navy = Color(0xFF33497A)
private val Line = Color(0xFF232935)
private val Line2 = Color(0xFF2C3340)
private val TextMain = Color(0xFFE7E9EE)
private val TextSub = Color(0xFF9AA2B1)
private val TextMuted = Color(0xFF6B7280)
private val Danger = Color(0xFFE0726B)
private val Ok = Color(0xFF5DB88A)
private val FocusRing = Color(0xFF4A6291)
private val AvatarBg = Color(0xFF2A3B3B)
private val AvatarText = Color(0xFFB5D5CF)

private val ButtonShape = RoundedCornerShape(10.dp)

@Composable
fun ProfileDataScreen(
    navController: NavController,
    viewModel: ProfileDataViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = viewModel::onImageSelected
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
    ) {
        Text(
            text = stringResource(R.string.profile),
            color = TextMain,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel)
                .padding(16.dp)
        )
        HorizontalDivider(color = Line)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ---------- عکس پروفایل ----------
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(AvatarBg),
                    contentAlignment = Alignment.Center
                ) {
                    val image: Any? = state.selectedImage ?: state.imageUrl
                    if (image != null) {
                        AsyncImage(
                            model = image,
                            contentDescription = stringResource(R.string.profile_photo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = initials(state.displayName),
                            color = AvatarText,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.width(20.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryButton(
                        enabled = !state.isUploading,
                        onClick = {
                            picker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        }
                    ) {
                        Icon(
                            Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.change_photo))
                    }

                    // دکمه ذخیره فقط بعد از انتخاب عکس ظاهر میشه
                    if (state.selectedImage != null && !state.isImageSaved) {
                        PrimaryButton(
                            enabled = !state.isUploading,
                            onClick = viewModel::uploadImage
                        ) {
                            if (state.isUploading) {
                                CircularProgressIndicator(
                                    color = TextMain,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Text(stringResource(R.string.save_photo))
                            }
                        }
                    }

                    Text(
                        text = stringResource(state.message ?: R.string.photo_hint),
                        color = when {
                            state.message == null -> TextMuted
                            state.isError -> Danger
                            else -> Ok
                        },
                        fontSize = 12.sp
                    )
                }
            }

            ProfileField(
                label = R.string.display_name,
                value = state.displayName,
                onValueChange = viewModel::onDisplayNameChange
            )
            ProfileField(
                label = R.string.username,
                value = state.username,
                onValueChange = viewModel::onUsernameChange,
                hint = R.string.username_hint,
                forceLtr = true
            )
            ProfileField(
                label = R.string.bio,
                value = state.bio,
                onValueChange = viewModel::onBioChange,
                minLines = 3
            )
            ProfileField(
                label = R.string.email,
                value = state.email,
                onValueChange = {},
                hint = R.string.email_hint,
                enabled = false,
                forceLtr = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // فعلا ای‌پی‌آی ویرایش اطلاعات رو نداریم
                SecondaryButton(enabled = false, onClick = {}) {
                    Text(stringResource(R.string.save_changes))
                }
                SecondaryButton(enabled = !state.isUploading, onClick = { navController.popBackStack() }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    }
}

@Composable
private fun ProfileField(
    label: Int,
    value: String,
    onValueChange: (String) -> Unit,
    hint: Int? = null,
    enabled: Boolean = true,
    minLines: Int = 1,
    forceLtr: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(label), color = TextSub, fontSize = 13.sp)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = minLines == 1,
            minLines = minLines,
            textStyle = TextStyle(
                textDirection = if (forceLtr) TextDirection.Ltr else TextDirection.Content
            ),
            shape = ButtonShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Surface1,
                unfocusedContainerColor = Surface1,
                disabledContainerColor = Panel,
                focusedTextColor = TextMain,
                unfocusedTextColor = TextMain,
                disabledTextColor = TextMuted,
                focusedBorderColor = FocusRing,
                unfocusedBorderColor = Line,
                disabledBorderColor = Line,
                cursorColor = TextMain
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (hint != null) {
            Text(stringResource(hint), color = TextMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun PrimaryButton(
    enabled: Boolean,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Navy,
            contentColor = TextMain,
            disabledContainerColor = Navy.copy(alpha = 0.6f),
            disabledContentColor = TextMain
        ),
        content = content
    )
}

@Composable
private fun SecondaryButton(
    enabled: Boolean,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = ButtonShape,
        border = BorderStroke(1.dp, Line2),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Surface1,
            contentColor = TextMain,
            disabledContentColor = TextMuted
        ),
        content = content
    )
}

private fun initials(name: String): String =
    name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("\u200C") { it.first().uppercase() }