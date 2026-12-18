# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok. Peminjaman baru yang waktu mulainya tepat sama dengan waktu selesai peminjaman sebelumnya (atau sebaliknya) dianggap sah.
- Alasan: Karena pada jam 11:00 asetnya sudah selesai dipinjam, maka di jam 11:00 itu juga langsung bisa dipakai oleh peminjam berikutnya.
- Dampak ke kode: JadwalPeminjaman.java pada method bentrok()
- Tes yang membuktikan: mahasiswa/BatasBentrokTest.java

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

## A-02: normalisasi kode dan nama aset
- Pertanyaan: Apakah kode dan nama aset dinormalisasi (trim, huruf besar)?
- Keputusan: Tidak. Kode dan nama disimpan apa adanya.
- Alasan: Soal hanya mewajibkan tidak null atau kosong, dan saya tidak ingin mengubah input pengguna diam-diam.
- Dampak ke kode: Aset (konstruktor dan setNama), hanya memakai isBlank().
- Tes yang membuktikan: Minggu02AsetTest
  
## A-03: peminjaman DITOLAK/DIBATALKAN dan jadwal
- Pertanyaan: Kalau peminjaman sudah DITOLAK atau DIBATALKAN, slot jamnya masih dianggap kepakai nggak?
- Keputusan: Nggak. Yang dianggap menempati jadwal cuma peminjaman selain DITOLAK dan DIBATALKAN, jadi orang lain boleh ngajuin di jam yang sama.
- Alasan: Kalau sudah ditolak atau dibatalkan, asetnya kan nggak jadi dipakai. Sayang kalau slotnya tetap ketahan padahal kosong.
- Dampak ke kode: JadwalPeminjaman.java pada method ajukan (lewat method bantu menempatiJadwal). Method bentrok() dari minggu 7 sengaja nggak saya ubah.
- Tes yang membuktikan: mahasiswa/KeputusanAjukanTest (peminjamanDitolakTidakMenempatiJadwal dan peminjamanDibatalkanTidakMenempatiJadwal)

## A-04: DIAJUKAN ikut kuota laptop atau tidak
- Pertanyaan: Pengajuan yang masih DIAJUKAN, ikut ngabisin kuota laptop nggak?
- Keputusan: Nggak ikut. Kuota cuma dihitung dari yang statusnya DISETUJUI atau DIPINJAM.
- Alasan: Di aturan pasti nomor 5 memang begitu. Lagian pengajuan belum tentu disetujui, jadi kurang adil kalau sudah makan kuota duluan.
- Dampak ke kode: JadwalPeminjaman.java pada method ajukan, di bagian filter status waktu ngitung laptop aktif milik peminjam.
- Tes yang membuktikan: mahasiswa/KeputusanAjukanTest (pengajuanBelumDisetujuiTidakMemakaiKuota)

## A-05: AsetFactory dan masukan yang ada spasinya
- Pertanyaan: Kalau atribut yang dikirim ke factory ada spasinya atau huruf kecil, diterima atau ditolak?
- Keputusan: Angka kapasitas di-trim dulu, jadi " 40 " tetap diterima. Nama tingkat risiko harus persis sama dengan enum (huruf besar), cuma spasinya yang dibuang.
- Alasan: Biar sejalan sama A-02 yang nggak ngubah input diam-diam. Tapi spasi di sekitar angka itu salah ketik yang wajar, jadi untuk angka saya longgarin.
- Dampak ke kode: AsetFactory.java pada method keInt dan keRisiko.
- Tes yang membuktikan: mahasiswa/AsetFactoryBuatanSendiriTest (kapasitasDenganSpasiTetapDiterima dan alatLabDenganRisikoNullAtauTidakDikenalDitolak)

## A-06: terlambat 1 menit atau 25 jam
- Pertanyaan: Kalau telatnya bukan hari bulat, misalnya 1 menit atau 25 jam, dendanya gimana?
- Keputusan: Dibulatkan ke atas ke hari penuh. Telat 1 menit dihitung 1 hari, telat 25 jam dihitung 2 hari.
- Alasan: hitungDenda cuma ngerti hari bulat. Kalau dibulatkan ke bawah, orang bisa telat beberapa jam tanpa kena denda sama sekali.
- Dampak ke kode: Belum ada kode konversinya. hitungDenda nerima hari yang sudah bulat, jadi pembulatan nanti dilakukan sama yang manggilnya.
- Tes yang membuktikan: Belum ada, ini baru kebijakan.

## A-07: pinjam aset yang sama dua kali di hari yang sama
- Pertanyaan: Satu peminjam boleh nggak minjam aset yang sama dua kali dalam sehari?
- Keputusan: Boleh, asal jamnya nggak bentrok. Kalau jamnya tumpang tindih tetap ditolak, sama seperti peminjam lain.
- Alasan: Aturan pasti cuma ngelarang tumpang tindih waktu di aset yang sama, nggak ada larangan soal siapa peminjamnya. Misalnya pagi pinjam ruang buat rapat, sorenya pinjam lagi buat acara lain.
- Dampak ke kode: JadwalPeminjaman.java pada method ajukan. Nggak ada pengecekan khusus peminjam, yang dicek cuma waktu bentrok.
- Tes yang membuktikan: mahasiswa/KeputusanLainTest (asetSamaDuaKaliSehariBedaJamDiterima dan jamSamaPersisTetapBentrok)

## A-08: kondisi aset lebih buruk dan nggak ada saksi
- Pertanyaan: Kalau aset dikembalikan dalam kondisi lebih buruk dan nggak ada saksi, siapa yang nanggung biayanya?
- Keputusan: Peminjam yang terakhir megang aset yang nanggung, kecuali petugas sudah nyatat kondisi buruknya waktu serah terima.
- Alasan: Petugas memang nyatat kondisi waktu serah terima dan pengembalian. Kalau catatan awalnya baik lalu baliknya rusak, wajar kalau yang terakhir megang yang bertanggung jawab.
- Dampak ke kode: Belum ada. Ini kebijakan, dan sistem baru bisa nyimpan kondisi aset lewat setKondisi.
- Tes yang membuktikan: Belum ada, ini baru kebijakan.

## A-09: sudah disetujui tapi aset rusak sebelum serah terima
- Pertanyaan: Pengajuan yang sudah disetujui, nasibnya gimana kalau asetnya ternyata rusak sebelum diserahkan?
- Keputusan: Pengajuannya dibatalkan (DISETUJUI jadi DIBATALKAN) dan peminjam nggak kena sanksi.
- Alasan: Rusaknya bukan salah peminjam. Perpindahan DISETUJUI ke DIBATALKAN juga sudah sah di tabel status, jadi nggak perlu aturan baru.
- Dampak ke kode: Peminjaman.java pada method ubahStatus. Nggak ada kode tambahan.
- Tes yang membuktikan: mahasiswa/KeputusanLainTest (disetujuiBisaDibatalkanKarenaAsetRusak)

## A-10: pembatalan mendadak dan DIAJUKAN langsung DIBATALKAN
- Pertanyaan: Batal kurang dari 1 jam sebelum mulai kena sanksi nggak? Terus DIAJUKAN boleh langsung DIBATALKAN nggak?
- Keputusan: Batal mendadak nggak kena sanksi di sistem, karena memang belum ada fitur sanksi. DIAJUKAN nggak boleh langsung DIBATALKAN, harus lewat DISETUJUI atau DITOLAK dulu.
- Alasan: Tabel status di aturan pasti nomor 6 cuma ngebolehin DIAJUKAN ke DISETUJUI atau DITOLAK. Soal sanksi, saya nggak mau nambah aturan yang nggak diminta.
- Dampak ke kode: Peminjaman.java pada method ubahStatus, yang melempar StatusTidakSahException untuk DIAJUKAN ke DIBATALKAN.
- Tes yang membuktikan: mahasiswa/KeputusanLainTest (diajukanLangsungDibatalkanDitolak)

## A-11: rumus denda progresif
- Pertanyaan: Rumus denda progresifnya gimana?
- Keputusan: Sampai 7 hari telat, dendanya sama dengan flat. Mulai hari ke-8, tiap hari tambahan nambah 10% dari denda dasar. Rumusnya: dasar + (dasar x (hari - 7)) / 10.
- Alasan: Rumus ini memenuhi syarat tes: hari ke-0 hasilnya 0, nggak pernah lebih murah dari flat, dan nggak turun kalau harinya nambah.
- Dampak ke kode: DendaProgresif.java pada method hitung.
- Tes yang membuktikan: mahasiswa/LayananDendaBuatanSendiriTest (progresifSamaDenganFlatSampaiTujuhHari dan progresifHariKeSepuluhSesuaiRumusAsumsi)

## A-12: pemetaan hierarki aset ke satu tabel (minggu 11)
- Pertanyaan: Bagaimana Ruang, Laptop, dan AlatLab disimpan dalam satu tabel `aset`?
- Keputusan: Memakai skema bawaan apa adanya (single table). Kolom `jenis` menjadi pembeda, kolom khusus jenis lain diisi NULL. Skema tidak diubah.
- Alasan: Hierarki hanya tiga jenis dengan atribut sedikit, jadi satu tabel sudah cukup dan query tidak butuh JOIN. Saat dibaca, `jenis` dikirim ke `AsetFactory.buat` agar objek yang kembali bertipe benar.
- Dampak ke kode: JdbcAsetDAO (simpan dan petakan), AsetFactory.
- Tes yang membuktikan: Minggu11DaoTest (simpanLaluCariRuang, simpanLaluCariLaptop).

## A-13: perbarui aset yang tidak ada (minggu 11)
- Pertanyaan: Apa yang terjadi jika `perbarui` dipanggil untuk kode yang tidak ada di database?
- Keputusan: Melempar DataAksesException.
- Alasan: Method bertipe `void`, jadi kalau diam saja, pemanggil mengira pembaruan berhasil padahal tidak ada baris yang berubah.
- Dampak ke kode: JdbcAsetDAO.perbarui memeriksa jumlah baris dari executeUpdate.
- Tes yang membuktikan: belum ada tes khusus (tes bawaan hanya mencakup aset yang ada).

## A-14: memuat peminjaman (minggu 11)
- Pertanyaan: Peminjam dan aset dimuat dengan JOIN atau query terpisah?
- Keputusan: Peminjam lewat JOIN di query yang sama, aset lewat AsetDAO setelah koneksi pertama ditutup.
- Alasan: Aset sudah punya logika pemetaan sendiri di AsetDAO, jadi tidak diulang. Koneksi ditutup dulu agar satu operasi tidak memegang dua koneksi.
- Dampak ke kode: JdbcPeminjamanDAO.cariById.
- Tes yang membuktikan: Minggu11DaoTest (peminjamanDisimpanDanDibacaKembali).

## A-15: pemetaan atribut null dari AsetRequest (minggu 12)
- Pertanyaan: Bagaimana menangani atribut `kapasitas` yang bernilai `null` pada jenis `RUANG` saat dikirim ke `AsetFactory`?
- Keputusan: Diteruskan sebagai string kosong `""`.
- Alasan: Agar validasi angka dan pesan error tetap terpusat di dalam `AsetFactory.buat(...)` tanpa duplikasi pengecekan di `AsetService`.
- Dampak ke kode: `AsetService.buat` menggunakan operator ternary untuk mengubah `null` menjadi `""`.
- Tes yang membuktikan: `Minggu12AsetApiTest` (pembuatan aset ruang valid).

## A-16: pemetaan exception ke status HTTP (minggu 12)
- Pertanyaan: Bagaimana exception dari lapisan service diubah menjadi kode status HTTP?
- Keputusan: Ditangani terpusat di `GlobalExceptionHandler` (`AsetTidakDitemukanException` -> `404`, `AsetSudahAdaException` -> `409`, `IllegalArgumentException` -> `400`).
- Alasan: Controller tetap bersih tanpa blok `try-catch` dan respons error konsisten untuk semua endpoint.
- Dampak ke kode: `GlobalExceptionHandler` dengan anotasi `@RestControllerAdvice`.
- Tes yang membuktikan: `Minggu12AsetApiTest` (`asetTidakAdaMengembalikan404`, `menghapusAsetYangTidakAdaMengembalikan404`).

## A-17: validasi atribut bergantung jenis di AsetRequest (minggu 13)
- Pertanyaan: Anotasi validasi Jakarta mana yang dipasang pada field yang bergantung pada jenis aset (`kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, `tingkatRisiko`)?
- Keputusan: Hanya `jenis` (`@NotNull`), `kode` (`@NotBlank`), dan `nama` (`@NotBlank`) yang diberi anotasi wajib di `AsetRequest`.
- Alasan: Jika atribut spesifik diberi `@NotNull`/`@NotBlank`, request untuk jenis aset lain (misalnya `LAPTOP` yang tidak punya `kapasitas`) akan ikut ditolak. Aturan per jenis tetap divalidasi di `AsetFactory.buat(...)`.
- Dampak ke kode: `AsetRequest.java` dan `AsetController.buat(@Valid ...)`.
- Tes yang membuktikan: `Minggu13LanjutanApiTest` (`kodeKosongDitolakDenganPesanPerField`, `jenisKosongDitolakDenganPesanPerField`, `aturanDomainYangDilanggarMenjadi400`).