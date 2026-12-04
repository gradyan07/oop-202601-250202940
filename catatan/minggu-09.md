# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Minggu ini saya ngubah tiga class exception (`PeminjamanBentrokException`, `KuotaHabisException`, `StatusTidakSahException`) biar konstruktornya nerima data, jadi pesan errornya jelas. Misalnya kalau bentrok, pesannya nyebut kode asetnya. Terus saya isi method `ubahStatus` di `Peminjaman` dan method `ajukan` di `JadwalPeminjaman`. Saya juga bikin tes sendiri di `mahasiswa/KeputusanMinggu09Test.java`, nulis keputusan saya di `docs/asumsi.md` (A-03 sampai A-05), dan ngubah `minggu-aktif.txt` jadi 9.

## Keputusan desain
- Peminjaman yang masih DIAJUKAN tidak saya hitung ke kuota laptop. Yang dihitung cuma yang statusnya DISETUJUI atau DIPINJAM, soalnya aturan bisnis nomor 5 bilangnya begitu, dan pengajuan kan belum tentu disetujui.
- Peminjaman yang DITOLAK atau DIBATALKAN saya anggap tidak menempati jadwal. Alasannya aset itu kan tidak jadi dipakai, jadi waktunya harus bisa diambil orang lain. Makanya di `bentrok()` status itu saya lewati.
- Di `ajukan`, saya cek bentrok dulu, baru kuota, dan `daftar.add(baru)` saya taruh paling akhir. Jadi kalau ada exception, jadwalnya tidak berubah. Di `ubahStatus` juga sama, status baru diisi setelah dicek sah atau tidak.
- Buat ngecek perpindahan status saya pakai `switch` berdasarkan status asal. Jadi status akhir (DITOLAK, DIBATALKAN, DIKEMBALIKAN) otomatis tidak bisa pindah ke mana-mana.

## Kendala
Habis kode disalin, malah banyak error merah di VS Code dan tesnya gagal. Ternyata ada tiga penyebab. Pertama, di `Peminjaman.java` ada method yang kepasang di luar class, jadi muncul pesan "unnamed classes are a preview feature". Kedua, `JadwalPeminjaman.java` kepaste kepotong, jadi muncul "reached end of file while parsing" karena kurung kurawal penutupnya tidak ikut. Ketiga, 13 tes error "Unresolved compilation problems" karena Maven masih pakai file `.class` lama di folder `target`. Akhirnya saya ganti seluruh isi file yang bermasalah dengan versi lengkap, hapus folder `core\target`, lalu jalanin lagi `uji.ps1`. Dari sini saya jadi tahu cara baca nomor baris di pesan error buat nyari letak masalahnya.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: draf `ubahStatus`, `ajukan`, dan tiga class exception, serta bantu baca error waktu build gagal.
- Prompt utama: minta dibantu ngerjain tugas minggu 9, lalu kirim screenshot error buat dibenerin.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: kode yang kepotong waktu dipaste saya ganti dengan versi lengkap, dan hasilnya saya cek lewat `uji.ps1`.
- Satu hal yang saya pahami lebih baik sekarang: validasi harus dilakukan sebelum ngubah data, supaya objek tetap konsisten kalau exception terlempar. Makanya `daftar.add(baru)` ada di paling akhir `ajukan`, dan status baru diisi paling akhir di `ubahStatus`.