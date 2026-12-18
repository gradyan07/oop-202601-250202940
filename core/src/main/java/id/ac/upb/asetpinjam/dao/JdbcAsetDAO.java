package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11: implementasi JDBC. WAJIB PreparedStatement (tidak boleh menggabung string SQL dengan input),
 * try-with-resources, dan SQLException dibungkus DataAksesException.
 * Pembuatan objek dari baris database gunakan AsetFactory (minggu 10).
 *
 * <p>Pemetaan hierarki ke satu tabel (single table): kolom khusus tiap jenis diisi sesuai jenisnya,
 * sisanya NULL. Kolom {@code jenis} menjadi pembeda saat membaca kembali.
 */
public class JdbcAsetDAO implements AsetDAO {

    private static final String INSERT = "INSERT INTO aset (kode, nama, jenis, status, kondisi, "
            + "kapasitas, spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SELECT = "SELECT kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, "
            + "nomor_inventaris, laboratorium, tingkat_risiko FROM aset";
    private static final String SELECT_BY_KODE = SELECT + " WHERE kode = ?";
    private static final String UPDATE = "UPDATE aset SET nama = ?, status = ?, kondisi = ? WHERE kode = ?";
    private static final String DELETE = "DELETE FROM aset WHERE kode = ?";

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(INSERT)) {
            ps.setString(1, aset.getKode());
            ps.setString(2, aset.getNama());
            ps.setString(3, aset.getJenis().name());
            ps.setString(4, aset.getStatus().name());
            ps.setString(5, aset.getKondisi().name());
            // kolom khusus jenis: default NULL, lalu isi sesuai subclass
            ps.setNull(6, Types.INTEGER);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
            if (aset instanceof Ruang r) {
                ps.setInt(6, r.getKapasitas());
            } else if (aset instanceof Laptop l) {
                ps.setString(7, l.getSpesifikasi());
                ps.setString(8, l.getNomorInventaris());
            } else if (aset instanceof AlatLab a) {
                ps.setString(9, a.getLaboratorium());
                ps.setString(10, a.getTingkatRisiko().name());
            } else {
                throw new IllegalArgumentException("Jenis aset tidak didukung: " + aset.getClass().getName());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset " + aset.getKode(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SELECT_BY_KODE)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(petakan(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset " + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY kode");
                ResultSet rs = ps.executeQuery()) {
            List<Aset> hasil = new ArrayList<>();
            while (rs.next()) {
                hasil.add(petakan(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca semua aset", e);
        }
    }

    @Override
    public void perbarui(Aset aset) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(UPDATE)) {
            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getStatus().name());
            ps.setString(3, aset.getKondisi().name());
            ps.setString(4, aset.getKode());
            if (ps.executeUpdate() == 0) {
                throw new DataAksesException("Aset tidak ditemukan: " + aset.getKode(), null);
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset " + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset " + kode, e);
        }
    }

    /** Mengubah satu baris menjadi objek aset lewat AsetFactory, lalu memulihkan status dan kondisi. */
    private static Aset petakan(ResultSet rs) throws SQLException {
        JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        Aset aset = switch (jenis) {
            case RUANG -> AsetFactory.buat(jenis, kode, nama, String.valueOf(rs.getInt("kapasitas")));
            case LAPTOP -> AsetFactory.buat(jenis, kode, nama,
                    rs.getString("spesifikasi"), rs.getString("nomor_inventaris"));
            case ALAT_LAB -> AsetFactory.buat(jenis, kode, nama,
                    rs.getString("laboratorium"), rs.getString("tingkat_risiko"));
        };
        aset.setStatus(StatusAset.valueOf(rs.getString("status")));
        aset.setKondisi(Kondisi.valueOf(rs.getString("kondisi")));
        return aset;
    }
}