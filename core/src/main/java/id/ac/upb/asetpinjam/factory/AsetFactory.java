package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * Buat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        String[] a = atribut == null ? new String[0] : atribut;
        return switch (jenis) {
            case RUANG -> {
                periksaJumlah(jenis, a, 1);
                yield new Ruang(kode, nama, parseKapasitas(a[0]));
            }
            case LAPTOP -> {
                periksaJumlah(jenis, a, 2);
                yield new Laptop(kode, nama, a[0], a[1]);
            }
            case ALAT_LAB -> {
                periksaJumlah(jenis, a, 2);
                yield new AlatLab(kode, nama, a[0], parseRisiko(a[1]));
            }
        };
    }

    private static void periksaJumlah(JenisAset jenis, String[] atribut, int diharapkan) {
        if (atribut.length != diharapkan) {
            throw new IllegalArgumentException(
                    "Jenis " + jenis + " membutuhkan " + diharapkan + " atribut, diterima " + atribut.length);
        }
    }

    private static int parseKapasitas(String teks) {
        try {
            return Integer.parseInt(teks == null ? "" : teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapasitas bukan angka: " + teks, e);
        }
    }

    private static TingkatRisiko parseRisiko(String teks) {
        try {
            return TingkatRisiko.valueOf(teks == null ? "" : teks.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tingkat risiko tidak dikenal: " + teks, e);
        }
    }
}