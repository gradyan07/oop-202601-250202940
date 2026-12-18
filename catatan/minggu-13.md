# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan
Minggu ini saya melengkapi validasi input, penyeragaman format respons kesalahan, serta endpoint laporan berbasis Java Stream pada modul `api`. Pada `AsetRequest.java`, saya menambahkan anotasi validasi Jakarta (`@NotNull` pada `jenis`, `@NotBlank` pada `kode` dan `nama`) dan memasang `@Valid` di `AsetController.buat(...)`. Pada `GlobalExceptionHandler.java`, saya memetakan semua exception ke format record `KesalahanApi` (`status`, `pesan`, dan `kesalahan` per field untuk `MethodArgumentNotValidException`). Terakhir, saya mengimplementasikan `GET /api/laporan/aset-per-jenis` di `LaporanController.java` menggunakan Stream dengan `Collectors.groupingBy` dan `Collectors.counting()`. Seluruh 7/7 tes pada `Minggu13LanjutanApiTest` lulus (`BUILD SUCCESS`), termasuk pengecekan dokumentasi OpenAPI di `/v3/api-docs`.

## Keputusan desain
Anotasi validasi `@NotNull` dan `@NotBlank` hanya dipasang pada tiga field yang selalu wajib untuk semua jenis aset (`jenis`, `kode`, dan `nama`). Atribut spesifik per jenis (`kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, `tingkatRisiko`) dibiarkan opsional di level `AsetRequest` agar tidak menolak request jenis aset lain yang tidak memerlukan atribut tersebut; validasi aturan domainnya tetap ditangani terpusat di `AsetFactory.buat(...)` dan menghasilkan `400 Bad Request` dengan `pesan` yang jelas.

## Kendala
Saat pertama kali menjalankan `mvn test -pl api -am -Dgroups=week13`, 6 dari 7 tes langsung lulus, namun tes `laporanAsetPerJenisMemakaiStream` gagal dengan `UnsupportedOperationException: TODO minggu 13: LaporanController.asetPerJenis` karena file `LaporanController.java` belum ter-save dengan implementasi yang baru. Setelah file tersebut disimpan ulang dan tes dijalankan kembali, seluruh 7/7 tes lulus.

## Penggunaan AI
- Alat yang dipakai: Gemini
- Bagian yang dibantu AI: Penambahan anotasi validasi di `AsetRequest.java` & `@Valid` di `AsetController.java`, pemetaan `KesalahanApi` di `GlobalExceptionHandler.java`, dan implementasi stream di `LaporanController.java`.
- Prompt utama:
  1. "lanjut week 13" (dilanjutkan mengirimkan isi `docs/minggu-13.md`, `KesalahanApi.java`, `LaporanController.java`, dan `Minggu13LanjutanApiTest.java`)
  2. Mengirimkan log error `Minggu13LanjutanApiTest` pada `laporanAsetPerJenisMemakaiStream`
- Yang saya ubah atau tolak dari saran AI: Saya memastikan tidak membuat file `LaporanController.java` baru melainkan menimpa file yang sudah tersedia di repositori, lalu menyimpan ulang perubahan sebelum menjalankan tes ulang.
- Satu hal yang saya pahami lebih baik sekarang: Validasi di Spring Boot perlu dipisahkan antara validasi bentuk input umum (`@Valid` + anotasi Jakarta yang menghasilkan `MethodArgumentNotValidException` per field) dan validasi aturan domain (di `AsetFactory`/`Service` yang menghasilkan `IllegalArgumentException`), lalu keduanya disatukan format keluarannya lewat `@RestControllerAdvice`.