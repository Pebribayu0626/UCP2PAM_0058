# TernakKU - UCP 2 PAM 2026

Aplikasi Android (Kotlin, Jetpack Compose, MVVM, Navigation Compose) untuk manajemen katalog ternak.
Terhubung ke RESTful API Node.js/Express + MySQL dengan autentikasi JWT.

## Fitur
- Login (token JWT disimpan di DataStore, otomatis dikirim lewat interceptor)
- Daftar katalog + pencarian
- Detail, tambah, edit, hapus (CRUDS)
- Penanganan error (jaringan, 401/403, validasi form)

## Arsitektur
- `data/model` DTO, `data/remote` Retrofit + interceptor JWT, `data/local` TokenStore
- `data/repository` repository + `safeCall`
- `ui/viewmodel` ViewModel + UI state, `ui/screen` layar Compose, `ui/navigation` NavHost

## Menjalankan
1. Jalankan backend (branch `backend`), pastikan di port 3000.
2. Ubah `BASE_URL` di `RetrofitClient.kt` (emulator: `http://10.0.2.2:3000/api/`).
3. Buka di Android Studio, Sync Gradle, Run.
