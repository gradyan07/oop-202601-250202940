# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Minggu ini saya ngisi `AsetFactory.buat` (Factory) sama `LayananDenda` (Strategy). Lalu saya bikin tes sendiri di folder `mahasiswa/`, ada tiga file: `AsetFactoryBuatanSendiriTest` (10 tes), `LayananDendaBuatanSendiriTest` (8 tes), dan `KeputusanAjukanTest` (3 tes). Jadi total 21 tes baru di luar `BatasBentrokTest`. Ternyata tes minggu 10 ikut jalanin tes minggu 9, jadi saya sekalian ngerjain `ubahStatus`, `ajukan`, dan tiga exception yang tadinya masih TODO. Terakhir `minggu-aktif.txt` saya ganti jadi 10 dan saya tambah A-03 sampai A-05 di `docs/asumsi.md`.

## Keputusan desain
Di `AsetFactory.buat` saya pakai `switch` berdasarkan `JenisAset`. Yang dicek duluan jumlah atributnya, baru angka atau nama enum-nya diubah, dan semua yang salah dilempar sebagai `IllegalArgumentException`. Soal validasi isi (kode kosong, kapasitas kurang dari 1), saya biarin konstruktor `Ruang`, `Laptop`, `AlatLab` yang ngurus supaya aturannya nggak ditulis dua kali.

`LayananDenda` isinya cuma satu field `AturanDenda` yang final dan nolak null. Aturan dendanya dimasukin lewat konstruktor, jadi mau pakai `DendaFlat`, `DendaProgresif`, atau lambda nggak perlu ngubah kelasnya. Ini nyambung sama OCP dan DIP yang saya tulis di minggu 6.

Tes yang menurut saya paling penting ada tiga. Pertama tes bentrok batas waktu di `BatasBentrokTest`, karena kalau ada yang ganti `<` jadi `<=` keputusan A-01 langsung rusak. Kedua tes factory nolak masukan yang salah, karena factory ini pintu masuk bikin semua aset. Ketiga tes strategi null dan lambda, buat buktiin `LayananDenda` bener-bener pakai strategi yang dimasukin dari luar.

## Kendala
Awalnya saya kira minggu 10 cuma soal factory dan strategy. Ternyata `uji.sh` jalanin tes minggu 1 sampai 10, sedangkan `ubahStatus`, `ajukan`, dan tiga exception minggu 9 masih TODO, jadi tes minggu 9 pasti gagal dan CI merah. Akhirnya minggu 9 saya kerjain dulu.

Kendala kedua soal syarat minimal 8 tes. Ternyata ada tes `minimalDelapanTesBuatanSendiri` yang ngitung jumlah `@Test` di folder `mahasiswa/` dan minta minimal 9, soalnya `BatasBentrokTest` bawaan ikut kehitung. Jadi saya bikin lebih dari itu biar aman.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: `AsetFactory.buat`, `LayananDenda`, `Peminjaman.ubahStatus`, `JadwalPeminjaman.ajukan`, tiga exception, tiga file tes di `mahasiswa/`, dan draf catatan
- Prompt utama:
  1. "bantu kerjakan week 10, alur pengerjaan yang sesuai, lokasi kodenya dan kode fullnya"
  2. "coba lanjutkan kurangnya apaan"
  3. "ya tolong bantu kerjakan catatannya"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI ikut ngerjain minggu 9 karena tes minggu 10 bergantung ke situ. Keputusan A-03 (DITOLAK/DIBATALKAN nggak menempati jadwal) dan A-04 (DIAJUKAN nggak dihitung kuota) datang dari saran AI, lalu saya cek ke aturan nomor 5 dan 6 di `docs/aturan-bisnis.md` dan saya terima karena nggak bertentangan. Method `bentrok()` dari minggu 7 sengaja nggak saya ubah biar tes minggu 7 tetap lolos.
- Satu hal yang saya pahami lebih baik sekarang: Dengan Strategy, aturan denda bisa diganti (flat atau progresif) tanpa nyentuh kelas yang makainya. Dan tes sendiri ternyata berguna buat buktiin keputusan di `asumsi.md` beneran jalan di kode.