# Petunjuk UAS - Fitur Profil Saya

1. Buka database `db_sikursus` di phpMyAdmin.
2. Jika database sudah ada, jalankan file `database/migration_uas_profil.sql` satu kali.
   Jika membuat database baru dari dump project, kolom profil sudah disertakan pada `database/db_sikursus.sql`.
3. Buka project melalui NetBeans sebagai project Maven, lalu Clean and Build.
4. Jalankan `view.LoginFrame`.

## Akun demo yang sudah diverifikasi hash-nya
- Username: `admin` | Password: `Admin@123`
- Username: `operator` | Password: `Operator@123`

## Fitur UAS
Menu `Profil Saya` tersedia di bagian bawah sidebar Dashboard. Data diambil berdasarkan
`UserSession.getCurrentUser().getIdUser()`. Profil dapat diubah, foto dipilih dari file lokal,
dan password diganti setelah verifikasi password lama. Password baru disimpan dalam hash PBKDF2.

Catatan: `foto_profil` menyimpan path file lokal pada komputer pengguna. Untuk demo pada komputer
yang berbeda, pilih kembali foto yang tersedia di komputer tersebut.
