package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Minggu 10: tes keputusan A-07, A-09, dan A-10 di docs/asumsi.md. */
@Tag("week10")
class KeputusanLainTest {

    /** A-07: peminjam yang sama boleh pinjam aset yang sama dua kali sehari bila jamnya tidak bentrok. */
    @Test
    void asetSamaDuaKaliSehariBedaJamDiterima() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam budi = TestSupport.peminjam("P-BUDI");
        Ruang ruang = TestSupport.ruang("R-1");
        jadwal.ajukan(pinjam("1", budi, ruang, 8, 9));
        assertThatCode(() -> jadwal.ajukan(pinjam("2", budi, ruang, 13, 14))).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    /** A-07: kalau jamnya sama persis, tetap bentrok walaupun peminjamnya sama. */
    @Test
    void jamSamaPersisTetapBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam budi = TestSupport.peminjam("P-BUDI");
        Ruang ruang = TestSupport.ruang("R-1");
        jadwal.ajukan(pinjam("1", budi, ruang, 8, 9));
        assertThatThrownBy(() -> jadwal.ajukan(pinjam("2", budi, ruang, 8, 9)))
                .isInstanceOf(PeminjamanBentrokException.class);
    }

    /** A-09: pengajuan yang sudah disetujui bisa dibatalkan (misalnya karena aset rusak). */
    @Test
    void disetujuiBisaDibatalkanKarenaAsetRusak() {
        Peminjaman p = pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 8, 9);
        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        p.ubahStatus(StatusPeminjaman.DIBATALKAN);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);
    }

    /** A-10: DIAJUKAN tidak boleh langsung DIBATALKAN dan statusnya tidak berubah. */
    @Test
    void diajukanLangsungDibatalkanDitolak() {
        Peminjaman p = pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 8, 9);
        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }
}