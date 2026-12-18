# Catatan Minggu 11: Persistensi Data (DAO dan JDBC)

## Yang saya kerjakan
Minggu ini saya mengisi `JdbcAsetDAO` (simpan, cariByKode, semua, perbarui, hapus) dan `JdbcPeminjamanDAO` (simpan, cariById, perbaruiStatus). Semua query memakai `PreparedStatement` dengan parameter `?`, koneksi dan statement dibuka dengan try-with-resources, dan `SQLException` dibungkus `DataAksesException`. Karena DAO memakai `AsetFactory` untuk membuat objek dari baris database, `AsetFactory.buat` (tugas minggu 10) ikut diisi supaya DAO bisa jalan.

## Keputusan desain
Hierarki aset disimpan di satu tabel `aset` dengan kolom `jenis` sebagai pembeda (skema bawaan tidak diubah). Saat membaca, nilai `jenis` dan kolom khususnya dikirim ke `AsetFactory.buat`, lalu status dan kondisi dipulihkan dengan setter. `perbarui` pada kode yang tidak ada melempar `DataAksesException`, dan peminjam dimuat lewat JOIN. Semuanya dicatat di `docs/asumsi.md` (A-03 sampai A-05).

## Kendala
Kode DAO ditulis dengan bantuan AI, jadi kesulitan utama saya ada di memahaminya: bagaimana satu tabel menampung tiga jenis aset, dan bagaimana `AsetFactory` dipakai untuk membangun objek dari baris database. Saat menjalankan tes di komputer, awalnya muncul error `password authentication failed` karena kata sandi di `.env` belum tersimpan saat database pertama dibuat. Saya memperbaikinya dengan mengisi `.env`, lalu `docker compose down -v` dan `docker compose up -d`. Setelah itu tes week 11 lolos semua (10 tes, 0 gagal).

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: JdbcAsetDAO, JdbcPeminjamanDAO, AsetFactory.buat, entri A-03 sampai A-05 di docs/asumsi.md, dan draf catatan ini
- Prompt utama:
  1. "bantu saya kerjakan week 11 dan juga berikan penjelasannya" 
- Yang saya ubah atau tolak dari saran AI: Saya tidak mengubah kode dari AI. Saya membacanya, lalu menyetujui keputusan desainnya (satu tabel, JOIN untuk peminjam).
- Satu hal yang saya pahami lebih baik sekarang: `PreparedStatement` mengirim perintah SQL dan datanya secara terpisah, jadi input seperti `X'; DROP TABLE aset;--` hanya disimpan sebagai teks biasa dan tidak dijalankan sebagai perintah. Ini dibuktikan tes `masukanBerbahayaTersimpanApaAdanyaBukanDieksekusi`.