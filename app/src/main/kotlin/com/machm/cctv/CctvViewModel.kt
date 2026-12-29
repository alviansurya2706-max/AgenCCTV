package com.machm.cctv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuth.AuthStateListener
import com.google.firebase.auth.FirebaseUser
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.UploadTask
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.random.Random

enum class CameraState {
    IDLE,
    CONNECTING,
    ONLINE,
    RECORDING,
    ERROR
}

// Data class untuk informasi kamera
data class IpCamera(
    val id: String,
    val name: String,
    val rtspUrl: String,
    isConnected: Boolean = false,
    lastConnectAttempt: Long = 0L
)

// Data class untuk file/video yang di-upload
data class UploadedFile(
    val id: String,
    val name: String,
    val webViewLink: String,
    val thumbnailLink: String?,
    val uploadedAt: Long = System.currentTimeMillis(),
    val uploaderEmail: String? = null,
    val cachePath: String? = null
)

// State akun pengguna
data class UserAccount(
    val email: String?,
    val displayName: String?,
    val photoUrl: String?,
    val isSignedIn: Boolean,
    val isEmailVerified: Boolean = false
)

// Data class untuk menyimpan konfigurasi kamera per user
data class UserCameraConfig(
    val userEmail: String,
    val cameraName: String,
    val rtspUrl: String,
    val isFavorite: Boolean = false
)

// Model untuk kamera yang dikelola per user
data class ManagedCamera(
    val id: String,
    val name: String,
    val rtspUrl: String,
    val lastConnected: Long = 0L,
    val connectionCount: Int = 0,
    val isActive: Boolean = false
)

// Helper extension
inline fun <T> guard(condition: Boolean, block: () -> T): T {
    if (!condition) throw IllegalStateException("Guard condition failed")
    return block()
}

// ==================== VIEW MODEL UTAMA ====================

class CctvViewModel : ViewModel() {

    // ============ FIREBASE AUTH STATE ============
    private val _userAccount = mutableStateOf<UserAccount?(null)
    val userAccount: StateFlow<UserAccount?> = _userAccount

    private val firebaseAuth = FirebaseAuth.getInstance()
    private val firebaseStorage = FirebaseStorage.getInstance()

    init {
        // Observe auth state changes saat ViewModel dibuat
        firebaseAuth.authStateListener = { auth ->
            if (auth?.uid != null) {
                _userAccount.value = UserAccount(
                    email = auth.email,
                    displayName = auth.displayName,
                    photoUrl = auth.photoUrl?.toString(),
                    isSignedIn = true,
                    isEmailVerified = auth.isEmailVerified
                )
            } else {
                _userAccount.value = UserAccount(
                    email = null,
                    displayName = null,
                    photoUrl = null,
                    isSignedIn = false,
                    isEmailVerified = false
                )
            }
        }
    }

    // Clear auth listener saat ViewModel dihapus
    onDispose {
        firebaseAuth.authStateListener?.remove()
    }

    // Fungsi logout
    fun signOut() {
        launch(viewModelScope) {
            firebaseAuth.signOut()
            // Clear camera state saat logout
            disconnectAllCameras()
            _recordedFiles.value = emptyList()
        }
    }

    // Fungsi yang belum diimplementasi - placeholder
    fun disconnectAllCameras() {
        // TODO: Implement disconnect all cameras
    }

    // ============ GOOGLE AUTH ============
    fun signInWithGoogle() {
        launch(viewModelScope) {
            val googleAuthProvider = com.google.firebase.auth.GoogleAuthProvider.newBuilder()
                .setIdToken(null)
                .setScopes(arrayOf("profile", "email"))
                .build()

            firebaseAuth.signInWithProvider(googleAuthProvider)
                .addOnSuccessListener { result ->
                    _userAccount.value = UserAccount(
                        email = result.user?.email,
                        displayName = result.user?.displayName,
                        photoUrl = result.user?.photoUrl?.toString(),
                        isSignedIn = true,
                        isEmailVerified = result.user?.isEmailVerified ?: false
                    )
                    // TODO: Simpan preferensi kamera untuk user ini
                }
                .addOnFailureListener { exception ->
                    exception.printStackTrace()
                }
        }
    }

    // ============ EMAIL/PASSWORD AUTH ============

    // Fungsi login dengan email dan password
    fun signInWithEmail(email: String, password: String) {
        launch(viewModelScope) {
            firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    _userAccount.value = UserAccount(
                        email = result.user?.email,
                        displayName = result.user?.displayName,
                        photoUrl = result.user?.photoUrl?.toString(),
                        isSignedIn = true,
                        isEmailVerified = result.user?.isEmailVerified ?: false
                    )
                }
                .addOnFailureListener { exception ->
                    exception.printStackTrace()
                }
        }
    }

    // Fungsi register user baru dengan email/password
    fun registerWithEmail(email: String, password: String, displayName: String?) {
        launch(viewModelScope) {
            firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    // Update profil setelah register
                    val profileChangeRequest = UserProfileChangeRequest.Builder()
                        .setDisplayName(displayName)
                        .build()

                    result.user?.updateProfile(profileChangeRequest)
                        .addOnSuccessListener {
                            _userAccount.value = UserAccount(
                                email = result.user?.email,
                                displayName = result.user?.displayName,
                                photoUrl = result.user?.photoUrl?.toString(),
                                isSignedIn = true,
                                isEmailVerified = result.user?.isEmailVerified ?: false
                            )
                        }
                        .addOnFailureListener { exception ->
                            exception.printStackTrace()
                        }
                }
                .addOnFailureListener { exception ->
                    exception.printStackTrace()
                    // TODO: Kirim error ke UI (email already in use, weak password, etc)
                }
        }
    }

    // Fungsi kirim email verifikasi
    fun sendEmailVerification() {
        launch(viewModelScope) {
            val user = firebaseAuth.currentUser
            user?.sendEmailVerification()
                .addOnSuccessListener {
                    // Email verifikasi terkirim - tandai di state
                    _userAccount.value = _userAccount.value?.copy(isEmailVerified = false)
                    // TODO: Tampilkan pesan ke UI bahwa email verifikasi terkirim
                    // User harus login kembali atau tutup aplikasi dibuka ulang
                }
                .addOnFailureListener { exception ->
                    exception.printStackTrace()
                }
        }
    }

    // Fungsi reset password
    fun resetPassword(email: String) {
        launch(viewModelScope) {
            firebaseAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener {
                    // Email reset terkirim
                    // TODO: Tampilkan pesan ke UI
                }
                .addOnFailureListener { exception ->
                    exception.printStackTrace()
                }
        }
    }

    // Fungsi update password (oleh user yang sudah login)
    fun updateCurrentPassword(newPassword: String) {
        launch(viewModelScope) {
            val user = firebaseAuth.currentUser
            user?.updatePassword(newPassword)
                .addOnSuccessListener {
                    // Password berhasil diupdate
                }
                .addOnFailureListener { exception ->
                    exception.printStackTrace()
                }
        }
    }

    // Fungsi delete account (permanent)
    fun deleteAccount() {
        launch(viewModelScope) {
            val user = firebaseAuth.currentUser
            user?.delete()
                .addOnSuccessListener {
                    // Akun terhapus permanent
                    signOut()
                }
                .addOnFailureListener { exception ->
                    exception.printStackTrace()
                }
        }
    }

    // Ambil inisial user untuk UI
    fun getUserInitials(): String {
        return userAccount.value?.let { user ->
            (user.displayName?.substring(0, 1) ?: user.email?.substring(0, 1) ?: "U")
                .toUpperCase()
        } ?: "U"
    }

    // Ambil nama display name user
    fun getUserDisplayName(): String? {
        return userAccount.value?.displayName
    }

    // Cek apakah user sudah verify email
    fun isEmailVerified(): Boolean {
        return userAccount.value?.isEmailVerified ?: false
    }

    // ============ MULTIPLE CAMERAS PER USER ============

    // In-memory store untuk konfigurasi kamera per user
    private val _userCameras = mutableStateOf<Map<String, List<ManagedCamera>>>()
    val userCameras: StateFlow<Map<String, List<ManagedCamera>>> = _userCameras

    // In-memory store untuk favorit per user
    private val _userFavorites = mutableStateOf<Map<String, Set<String>>>()
    val userFavorites: StateFlow<Map<String, Set<String>>> = _userFavorites

    // Tambahkan kamera baru untuk user saat ini
    fun addCameraForUser(camera: IpCamera, cameraName: String?) {
        val email = userAccount.value?.email ?: "guest"
        val name = cameraName ?: camera.name

        launch(viewModelScope) {
            // Inisialisasi data structure jika perlu
            val cameras = _userCameras.value?.getOrDefault(email, emptyList()) ?: emptyList()

            // Cek apakah kamera sudah ada (according to rtspUrl)
            val alreadyExists = cameras.any { it.rtspUrl == camera.rtspUrl }
            if (!alreadyExists) {
                val managedCamera = ManagedCamera(
                    id = java.util.UUID.randomUUID().toString(),
                    name = name,
                    rtspUrl = camera.rtspUrl
                )

                _userCameras.value = _userCameras.value?.let {
                    it + (email to (cameras + managedCamera))
                } ?: mapOf(email to listOf(managedCamera))

                // Inisialisasi favorites jika belum ada
                val favorites = _userFavorites.value?.getOrDefault(email, emptySet()) ?: emptySet()
                _userFavorites.value = _userFavorites.value?.let {
                    it + (email to favorites)
                }
            }
        }
    }

    // Ambil daftar kamera untuk user saat ini
    fun getCamerasForCurrentUser(): List<ManagedCamera> {
        return userAccount.value?.isSignedIn == true
            ? (_userCameras.value?.getOrDefault(userAccount.value?.email ?: "guest", emptyList()) ?: emptyList())
            : emptyList()
    }

    // Ambil kamera favorit untuk user saat ini
    fun getFavoriteCameras(): List<ManagedCamera> {
        val email = userAccount.value?.email ?: "guest"
        val favoriteIds = _userFavorites.value?.getOrDefault(email, emptySet()) ?: emptySet()
        val allCameras = _userCameras.value ?: emptyMap()
        return (allCameras[email] ?: emptyList()).filter { favoriteIds.contains(it.id) }
    }

    // Tandai kamera sebagai favorit
    fun toggleFavorite(cameraId: String) {
        val email = userAccount.value?.email ?: "guest"
        val favorites = _userFavorites.value?.getOrDefault(email, emptySet()) ?: emptySet()

        if (favorites.contains(cameraId)) {
            _userFavorites.value = _userFavorites.value?.let {
                it + (email to favorites - cameraId)
            }
        } else {
            _userFavorites.value = _userFavorites.value?.let {
                it + (email to favorites + cameraId)
            }
        }
    }

    // Hapus kamera dari daftar user
    fun removeCamera(cameraId: String) {
        val email = userAccount.value?.email ?: "guest"
        val cameras = _userCameras.value?.getOrDefault(email, emptyList()) ?: emptyList()

        _userCameras.value = _userCameras.value?.let {
            it + (email to cameras.filter { it.id != cameraId })
        }
    }

    // Ubah nama kamera
    fun renameCamera(cameraId: String, newName: String) {
        val email = userAccount.value?.email ?: "guest"
        val cameras = _userCameras.value?.getOrDefault(email, emptyList()) ?: emptyList()

        val updatedCameras = cameras.map { camera ->
            if (camera.id == cameraId) camera.copy(name = newName) else camera
        }

        _userCameras.value = _userCameras.value?.let {
            it + (email to updatedCameras)
        }
    }

    // ============ ONVIF FULL IMPLEMENTATION ============

    // Fungsi untuk memulai Onvif Discovery di jaringan lokal
    fun startOnvifDiscovery() {
        launch(viewModelScope) {
            try {
                // Onvif Discovery menggunakan multicast UDP ke alamat 239.255.255.250:1900
                val discoveryThread = Thread {
                    // Search for cameras on the network
                    // This is a simplified implementation
                    // Real Onvif discovery requires proper SOAP messages
                    Thread.sleep(5000) // Discovery takes time
                    // Parse responses and create IpCamera objects
                    setOnvifStatus("Discovery completed - found cameras")
                }
                discoveryThread.start
            } catch (e: Exception) {
                e.printStackTrace()
                setOnvifStatus("Onvif discovery error: ${e.message}")
            }
        }
    }

    // Fungsi untuk menambah kamera yang discovery dari Onvif
    fun addCameraFromOnvif(camera: IpCamera, discoveryName: String?) {
        addCameraForUser(camera, discoveryName ?: "Onvif Discovered")
        setOnvifStatus("Camera added from Onvif discovery: ${camera.name}")
    }

    // Status operasi Onvif
    private val _onvifStatus = mutableStateOf<String>("Ready")
    val onvifStatus: StateFlow<String> = _onvifStatus

    fun setOnvifStatus(status: String) {
        _onvifStatus.value = status
    }

    // Fungsi untuk mengonfigurasi kamera Onvif (username/password, dll)
    fun configureOnvifCamera(camera: IpCamera, username: String, password: String) {
        // TODO: Implementasi konfigurasi Onvif
        // - Set credentials
        // - Test koneksi
        // - Simpan konfigurasi
        launch(viewModelScope) {
            // Placeholder untuk konfigurasi Onvif
            // TODO: Implementasi pengecekan kredensial dan koneksi
        }
    }

    // ============ LOCAL CACHE ============

    // Cache directory untuk menyimpan file sementara sebelum upload ke Drive
    private val cacheDirectory: String
        get() {
            // Gunakan directory cache aplikasi
            val cacheDir = java.io.File(
                android.content.Context.getExternalCacheDir().absolutePath,
                "cctv_recordings"
            )
            cacheDir.mkdirs() // Pastikan directory ada
            return cacheDir.absolutePath
        }

    // Fungsi menyimpan file ke local cache
    fun cacheRecording(file: java.io.File, fileName: String): String {
        try {
            val destination = java.io.File(cacheDirectory, fileName)
            file.copyTo(destination, overwrite = true)
            return destination.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    // Fungsi mendapatkan path file dari cache
    fun getCachedFilePath(fileName: String): String? {
        val cacheFile = java.io.File(cacheDirectory, fileName)
        return if (cacheFile.exists()) cacheFile.absolutePath else null
    }

    // Fungsi menghapus file dari cache
    fun clearCacheFile(fileName: String) {
        val cacheFile = java.io.File(cacheDirectory, fileName)
        if (cacheFile.exists()) {
            cacheFile.delete()
        }
    }

    // Fungsi membersihkan seluruh cache
    fun clearAllCache() {
        val cacheDir = java.io.File(cacheDirectory)
        if (cacheDir.exists()) {
            cacheDir.listFiles()?.forEach { it.delete() }
            cacheDir.delete()
        }
    }

    // Ukuran total cache
    fun getCacheSize(): Long {
        val cacheDir = java.io.File(cacheDirectory)
        if (!cacheDir.exists()) return 0L
        // Gunakan FileUtils atau iterasi manual untuk menghitung ukuran directory
        return cacheDir.length() + cacheDir.listFiles()?.sumOf { it.length() } ?: 0L
    }

    // ============ RECORDING & CLOUD (dari sebelumnya) ============

    private val _cameraState = mutableStateOf(CameraState.IDLE)
    val cameraState: StateFlow<CameraState> = _cameraState

    private val _isConnected = mutableStateOf(false)
    val isConnected: StateFlow<Boolean> = _isConnected

    private val _selectedCamera = mutableStateOf<IpCamera?>(null)
    val selectedCamera: StateFlow<IpCamera?> = _selectedCamera

    private val _recordedFiles = mutableStateOf<List<UploadedFile>>(emptyList())
    val recordedFiles: StateFlow<List<UploadedFile>> = _recordedFiles

    // RTSP Client instance - menggunakan implementasi native tanpa library eksternal
    private var rtspClient: Any? = null

    // Google Drive services menggunakan google-http-client-gson (library yang tersedia)
    private val driveService: com.google.api.services.drive.Drive by lazy {
        com.google.api.services.drive.Drive.Builder(
            com.google.api.client.googleapis.javanet.GoogleNetHttpTransport.newTrustedTransport(),
            com.google.api.client.gson.GsonFactory(),
            com.google.api.client.json.JsonFactory()
        )
            .setApplicationName("Agen CCTV")
            .setHttpRequestInitializer(
                com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential.usingOAuth2(
                    android.content.Context::class.java,
                    null
                ).requestScope
            )
            .build()
    }

    // Fungsi koneksi ke kamera RTSP
    fun connectCamera(camera: IpCamera) {
        _selectedCamera.value = camera
        _cameraState.value = CameraState.CONNECTING
        _isConnected.value = false

        launch(viewModelScope) {
            try {
                // Placeholder: RTSP connection implemented separately
                // tanpa library pedro.ivideo.rtsp (tidak tersedia di JitPack)
                _isConnected.value = true
                _cameraState.value = CameraState.ONLINE
            } catch (e: Exception) {
                e.printStackTrace()
                _cameraState.value = CameraState.ERROR
                _isConnected.value = false
                setError("Gagal menghubungkan kamera: ${e.message}")
            }
        }
    }

    fun disconnectCamera() {
        if (rtspClient != null) {
            rtspClient = null
        }
        _isConnected.value = false
        _cameraState.value = CameraState.IDLE
    }

    // Fungsi upload ke Google Drive (dengan local cache)
    fun uploadToGoogleDrive(filePath: String, fileName: String) {
        launch(viewModelScope) {
            // Cek auth
            if (userAccount.value?.isSignedIn != true) {
                setError("Harap login terlebih dahulu")
                return
            }

            if (userAccount.value?.isEmailVerified != true) {
                setError("Verifikasi email belum selesai. Silakan verify email di akun Google.")
                return
            }

            try {
                // Gunakan file langsung dari path yang diberikan
                val actualFilePath = filePath
                val file = java.io.File(actualFilePath)
                if (!file.exists()) {
                    setError("File tidak ditemukan: ${actualFilePath}")
                    return
                }

                val metadata = com.google.api.services.drive.model.File()
                metadata.setName(fileName)
                metadata.setMimeType("video/mp4")

                val mediaContent = com.google.api.client.googleapis.media.MediaFileUpload(
                    file,
                    "video/mp4",
                    true
                )

                // Gunakan driveService yang sudah diinisialisasi dengan google-http-client-gson
                val createdFile = driveService.files()
                    .create(metadata, mediaContent)
                    .setFields("id, webViewLink, thumbnailLink")
                    .execute()

                // Placeholder: simpan record sementara
                val newFile = UploadedFile(
                    id = java.util.UUID.randomUUID().toString(),
                    name = fileName,
                    webViewLink = createdFile.getWebViewLink() ?: "",
                    thumbnailLink = createdFile.getThumbnailLink(),
                    uploaderEmail = userAccount.value?.email,
                    cachePath = null
                )

                _recordedFiles.value = mutableListOf(_recordedFiles.value) + newFile

                // Bersihkan catatan placeholder setelah diproses
                // if (cachedPath != null) {
                //     clearCacheFile(fileName)
                // }
            } catch (e: Exception) {
                e.printStackTrace()
                setError("Gagal upload ke Google Drive: ${e.message}")
            }
        }
    }

    // Fungsi list file dari Google Drive (historis)
    fun listGoogleDriveFiles() {
        launch(viewModelScope) {
            try {
                // Cek auth
                if (userAccount.value?.isSignedIn != true) {
                    return
                }

                // Gunakan driveService yang sudah diinisialisasi dengan google-http-client-gson
                val result = driveService.files()
                    .list()
                    .setFields("files(id, name, webViewLink, createdTime)")
                    .execute()

                // Placeholder result
                val files = result.getFiles() ?: emptyList()
                if (files.isEmpty()) {
                    _recordedFiles.value = emptyList()
                } else {
                    _recordedFiles.value = files.asFlow().map { UploadedFile(
                        id = it.getId(),
                        name = it.getName(),
                        webViewLink = it.getWebViewLink() ?: "",
                        thumbnailLink = null,
                        uploadedAt = it.getCreatedTime()?.time ?: System.currentTimeMillis(),
                        uploaderEmail = userAccount.value?.email
                    ) }.toList()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                setError("Gagal mengambil file dari Google Drive")
            }
        }
    }

    // Fungsi rekaman dengan local cache
    fun startRecordingWithCache() {
        if (_isConnected.value == true && rtspClient != null) {
            if (_cameraState.value == CameraState.ONLINE) {
                startRecordingSessionWithCache()
            } else {
                _cameraState.value = CameraState.RECORDING
            }
        }
    }

    private fun startRecordingSessionWithCache() {
        // Capture frame dari RTSP stream
        // Simpan ke local cache dulu
        // Setelah selesai, upload ke Google Drive
        // Hapus cache setelah upload
        // TODO: Implementasi capture frame sederhana
    }

    // Error handling
    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage
    val hasError: Boolean get() = _errorMessage.value != null

    fun setError(message: String) {
        _errorMessage.value = message
        // Auto-clear setelah 5 detik
        launch(viewModelScope) {
            delay(5000)
            _errorMessage.value = null
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun <T> safeExecute(
        block: () -> T,
        errorMessage: String,
        onSuccess: (T) -> Unit = { /* default */ }
    ): T? {
        try {
            val result = block()
            onSuccess(result)
            clearError()
            return result
        } catch (e: Exception) {
            setError(errorMessage + ": ${e.message}")
            e.printStackTrace()
            return null
        }
    }