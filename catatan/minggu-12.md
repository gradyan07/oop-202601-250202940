# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
Minggu ini saya mengimplementasikan lapisan REST API dasar pada modul `api`, yaitu `AsetController.java` dan `AsetService.java`, serta melengkapi `GlobalExceptionHandler.java` untuk mengubah exception menjadi respons HTTP yang sesuai. Endpoint yang dibuat mengikuti kontrak: `POST /api/aset` mengembalikan `201 Created`, `GET /api/aset` mengembalikan daftar aset (`200 OK`), `GET /api/aset/{kode}` mengembalikan detail aset (`200 OK`) atau `404 Not Found`, dan `DELETE /api/aset/{kode}` mengembalikan `204 No Content` atau `404 Not Found`. Penyimpanan sementara menggunakan `InMemoryAsetRepository` yang sudah disediakan, dan seluruh logika pembuatan objek aset tetap memakai `AsetFactory.buat(...)` dari modul `core`.

## Keputusan desain
Pemetaan dari record `AsetRequest` ke parameter `String... atribut` milik `AsetFactory.buat(...)` dilakukan menggunakan `switch` berdasarkan `JenisAset` di dalam `AsetService.buat(...)`. Untuk `RUANG`, jika `kapasitas` bernilai `null`, nilainya diubah menjadi string kosong `""` agar divalidasi oleh `AsetFactory` dan menghasilkan `IllegalArgumentException`. Jika `jenis` bernilai `null`, `AsetService` langsung melempar `IllegalArgumentException`. Exception dari service ditangani secara terpusat di `GlobalExceptionHandler` (`AsetTidakDitemukanException` -> `404`, `AsetSudahAdaException` -> `409`, `IllegalArgumentException` -> `400`).

## Kendala
Saat awal mengimplementasikan `AsetService.java`, muncul 3 error kompilasi karena nama method yang dipakai bukan `AsetFactory.buat(...)`. Setelah memeriksa isi `AsetFactory.java`, ternyata method-nya satu pintu (`AsetFactory.buat(jenis, kode, nama, String...)`). Kendala berikutnya muncul saat menjalankan `mvn test -pl api -Dgroups=week12` karena Maven gagal menemukan artifact `asetpinjam-core:0.1.0` di Maven Central; solusinya adalah menambahkan flag `-am` (`mvn test -pl api -am -Dgroups=week12`). Terakhir, 3 tes di `Minggu12AsetApiTest` sempat error karena `AsetTidakDitemukanException` belum dipetakan ke status `404` di `GlobalExceptionHandler.java`. Setelah semua diperbaiki, seluruh 6/6 tes `Minggu12AsetApiTest` lulus (`BUILD SUCCESS`).

## Penggunaan AI
- Alat yang dipakai: Gemini
- Bagian yang dibantu AI: `AsetController.java`, `AsetService.java`, `GlobalExceptionHandler.java`, serta perintah Maven `-pl api -am -Dgroups=week12`.
- Prompt utama:
  1. "saya mau lanjut week 12"
  2. Mengirimkan isi `AsetController.java`, `AsetService.java`, `AsetRequest.java`, `AsetResponse.java`, `AsetRepository.java`, `InMemoryAsetRepository.java`, dan `Minggu12AsetApiTest.java`
  3. Mengirimkan isi `AsetFactory.java` untuk memperbaiki 3 error kompilasi di `AsetService.java`
- Yang saya ubah atau tolak dari saran AI: Kode awal `AsetService.java` dari AI memanggil `AsetFactory.ruang()`, `laptop()`, dan `alatLab()` yang tidak ada di repositori ini. Saya mengirimkan isi `AsetFactory.java` yang asli sehingga kodenya disesuaikan memanggil `AsetFactory.buat(...)`.
- Satu hal yang saya pahami lebih baik sekarang: Pada proyek Maven multi-modul (`core` dan `api`), menjalankan tes satu modul saja membutuhkan flag `-am` (*also-make*) agar dependensi lokal ikut dibangun, dan exception domain/service perlu dipetakan di `@RestControllerAdvice` (`GlobalExceptionHandler`) supaya menghasilkan kode status HTTP yang benar alih-alih error 500.