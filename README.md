# Agen CCTV

Agen CCTV adalah aplikasi pemantauan kamera IP berbasis Android yang modern, elegan, dan minimalis. Aplikasi ini dirancang untuk memantau kamera IP secara *real-time* melalui stream RTSP dan mendukung pencadangan rekaman langsung ke Google Drive.

## Fitur Utama

- **Google Authentication:** Login aman menggunakan akun Google (Firebase).
- **RTSP/IP Camera Support:** Monitoring *live stream* dari kamera CCTV IP yang mendukung protokol RTSP.
- **Google Drive Cloud Upload:** Rekaman dapat diunggah langsung ke Google Drive pengguna.
- **Multiple Camera Management:** Dukungan untuk menambah dan mengelola banyak kamera per akun.
- **Onvif Discovery:** Pencarian otomatis kamera CCTV yang terhubung dalam jaringan lokal.
- **Modern UI:** Tampilan minimalis, elegan, dan menenangkan dengan tema "Calm Kit" (neomorphisme).
- **Security:** Autentikasi berbasis Firebase dengan verifikasi email.

## Cara Kerja

1. **Login:** Pengguna masuk ke aplikasi menggunakan akun Google atau Email/Password melalui Firebase Auth.
2. **Koneksi Kamera:** Tambahkan kamera IP melalui menu "Tambah Kamera" atau gunakan fitur "Scan Jaringan" (Onvif Discovery) untuk mendeteksi kamera dalam jaringan yang sama.
3. **Monitoring:** Pilih kamera dari daftar kamera Anda dan tekan tombol "Connect" untuk melihat stream *live*.
4. **Pencadangan:** Tekan "Start Recording" saat memantau stream. Video akan direkam dan secara otomatis diunggah ke Google Drive Anda.
5. **Manajemen:** Kelola daftar kamera Anda, favoritkan kamera favorit, atau hapus kamera jika sudah tidak diperlukan.

## Teknologi

- **Kotlin** & **Jetpack Compose** (Modern UI)
- **Firebase Auth** (Google Login, Email/Password)
- **iROcks RTSP Library** (Streaming)
- **Google Drive API** (Cloud Storage)
- **Material 3** (Design System)

---
*Developed as an alpha version (v1.1-alpha).*
🤖 Generated with [Claude Code](https://claude.com/claude-code)
Co-Authored-By: Claude Code <noreply@anthropic.com>
