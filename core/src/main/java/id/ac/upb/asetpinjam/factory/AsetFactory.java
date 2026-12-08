package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

public final class AsetFactory {

    private AsetFactory() {
    }

    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        String[] a = atribut == null ? new String[0] : atribut;
        return switch (jenis) {
            case RUANG -> {
                pastikanJumlah(jenis, a, 1);
                yield new Ruang(kode, nama, keInt(a[0]));
            }
            case LAPTOP -> {
                pastikanJumlah(jenis, a, 2);
                yield new Laptop(kode, nama, a[0], a[1]);
            }
            case ALAT_LAB -> {
                pastikanJumlah(jenis, a, 2);
                yield new AlatLab(kode, nama, a[0], keRisiko(a[1]));
            }
        };
    }

    private static void pastikanJumlah(JenisAset jenis, String[] atribut, int diharapkan) {
        if (atribut.length != diharapkan) {
            throw new IllegalArgumentException("Jenis " + jenis + " butuh " + diharapkan
                    + " atribut, diberikan " + atribut.length);
        }
    }

    private static int keInt(String teks) {
        if (teks == null) {
            throw new IllegalArgumentException("Kapasitas tidak boleh null");
        }
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapasitas harus berupa angka: " + teks, e);
        }
    }

    private static TingkatRisiko keRisiko(String teks) {
        if (teks == null) {
            throw new IllegalArgumentException("Tingkat risiko tidak boleh null");
        }
        try {
            return TingkatRisiko.valueOf(teks.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tingkat risiko tidak dikenal: " + teks, e);
        }
    }
}