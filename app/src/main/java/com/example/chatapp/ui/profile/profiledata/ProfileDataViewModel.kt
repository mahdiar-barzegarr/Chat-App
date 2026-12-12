package com.example.chatapp.ui.profile.profiledata


import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatapp.R
import com.example.chatapp.repository.ApiRepository
import com.example.chatapp.ui.profile.profileImageUrl
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import jakarta.inject.Inject

data class ProfileDataUiState(
    val displayName: String = "",
    val username: String = "",
    val bio: String = "",
    val email: String = "",
    val imageUrl: String? = null,
    val selectedImage: Uri? = null,   // عکسی که انتخاب شده
    val isImageSaved: Boolean = false,
    val isUploading: Boolean = false,
    @StringRes val message: Int? = null,
    val isError: Boolean = false
)

@HiltViewModel
class ProfileDataViewModel @Inject constructor(
    private val repository: ApiRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileDataUiState())
    val state = _state.asStateFlow()

    init { loadProfile() }

    private fun loadProfile() {
        viewModelScope.launch {
            try {
                val response = repository.profile()
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    _state.update {
                        it.copy(
                            displayName = body.user.fullName,
                            username = body.user.username,
                            email = body.user.email,
                            bio = body.bio.orEmpty(),
                            imageUrl = profileImageUrl(body.image)
                        )
                    }
                } else {
                    showError(R.string.error_load)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Profile", "load failed", e)
                showError(R.string.error_load)
            }
        }
    }

    fun onDisplayNameChange(value: String) = _state.update { it.copy(displayName = value) }
    fun onUsernameChange(value: String) = _state.update { it.copy(username = value) }
    fun onBioChange(value: String) = _state.update { it.copy(bio = value) }

    fun onImageSelected(uri: Uri?) {
        if (uri == null || _state.value.isUploading) return
        _state.update { it.copy(selectedImage = uri, isImageSaved = false, message = null) }
    }

    fun uploadImage() {
        val uri = _state.value.selectedImage ?: return
        if (_state.value.isUploading) return

        _state.update { it.copy(isUploading = true, message = null) }

        viewModelScope.launch {
            try {
                val type = context.contentResolver.getType(uri)
                if (type != "image/jpeg" && type != "image/png") {
                    showError(R.string.error_image_type)
                    return@launch
                }

                val bytes = withContext(Dispatchers.IO) { readLimited(uri) }
                if (bytes == null) {
                    showError(R.string.error_image_size)
                    return@launch
                }

                val fileName = if (type == "image/png") "profile.png" else "profile.jpg"
                val part = MultipartBody.Part.createFormData(
                    "image",   // اسم فیلد باید دقیقا مثل Swagger باشه
                    fileName,
                    bytes.toRequestBody(type.toMediaType())
                )

                val response = repository.profile_mage(part)
                if (response.isSuccessful) {
                    _state.update {
                        it.copy(
                            isUploading = false,
                            isImageSaved = true,
                            message = R.string.photo_saved,
                            isError = false
                        )
                    }
                } else {
                    showError(
                        if (response.code() == 401) R.string.error_session
                        else R.string.error_upload
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Profile", "upload failed", e)
                showError(R.string.error_upload)
            }
        }
    }

    // اگه فایل بزرگ‌تر از ۵ مگابایت باشه null برمی‌گردونه
    private fun readLimited(uri: Uri): ByteArray? {
        val input = context.contentResolver.openInputStream(uri) ?: error("Cannot open image")
        input.use {
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8 * 1024)
            while (true) {
                val count = it.read(buffer)
                if (count == -1) break
                output.write(buffer, 0, count)
                if (output.size() > MAX_SIZE) return null
            }
            return output.toByteArray()
        }
    }

    private fun showError(@StringRes message: Int) {
        _state.update { it.copy(isUploading = false, message = message, isError = true) }
    }

    private companion object {
        const val MAX_SIZE = 5 * 1024 * 1024
    }
}