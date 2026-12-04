package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    public boolean bentrok(Peminjaman baru) {
        if (baru == null) {
            throw new IllegalArgumentException("Peminjaman baru tidak boleh null");
        }
        String kodeBaru = baru.getAset().getKode();
        for (Peminjaman ada : daftar) {
            if (!ada.getAset().getKode().equals(kodeBaru) || !menempatiJadwal(ada)) {
                continue;
            }
            if (baru.getMulai().isBefore(ada.getSelesai()) && baru.getSelesai().isAfter(ada.getMulai())) {
                return true;
            }
        }
        return false;
    }

    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> hasil = new ArrayList<>(daftar);
        hasil.sort(Comparator.comparing(Peminjaman::getMulai));
        return hasil;
    }

    public Map<String, List<Peminjaman>> perAset() {
        Map<String, List<Peminjaman>> hasil = new LinkedHashMap<>();
        for (Peminjaman p : daftar) {
            String kodeAset = p.getAset().getKode();
            hasil.computeIfAbsent(kodeAset, k -> new ArrayList<>()).add(p);
        }
        return hasil;
    }

    public boolean hapus(String id) {
        if (id == null) {
            return false;
        }
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /** DITOLAK dan DIBATALKAN tidak menempati jadwal (lihat docs/asumsi.md A-03). */
    private static boolean menempatiJadwal(Peminjaman p) {
        return p.getStatus() != StatusPeminjaman.DITOLAK && p.getStatus() != StatusPeminjaman.DIBATALKAN;
    }

    /** Peminjaman laptop yang dihitung kuota: DISETUJUI atau DIPINJAM (lihat docs/asumsi.md A-04). */
    private static boolean menghitungKuota(Peminjaman p) {
        return p.getAset() instanceof Laptop
                && (p.getStatus() == StatusPeminjaman.DISETUJUI || p.getStatus() == StatusPeminjaman.DIPINJAM);
    }

    /**
     * Mengajukan peminjaman: tolak jika bentrok atau kuota laptop habis. Jika gagal,
     * jadwal tidak berubah (validasi dulu, baru menambah).
     */
    public void ajukan(Peminjaman baru) {
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode(), baru.getMulai(), baru.getSelesai());
        }
        if (baru.getAset() instanceof Laptop) {
            String idPeminjam = baru.getPeminjam().id();
            long aktif = daftar.stream()
                    .filter(JadwalPeminjaman::menghitungKuota)
                    .filter(p -> p.getPeminjam().id().equals(idPeminjam))
                    .count();
            if (aktif >= kuotaLaptop) {
                throw new KuotaHabisException(idPeminjam, kuotaLaptop);
            }
        }
        daftar.add(baru);
    }
}