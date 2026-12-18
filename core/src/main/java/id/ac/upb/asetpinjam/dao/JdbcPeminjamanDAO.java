package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11. Aturan sama dengan JdbcAsetDAO. Aset dimuat lewat AsetDAO yang diberikan,
 * peminjam dari tabel peminjam (join atau query terpisah, keputusan Anda).
 *
 * <p>Keputusan: peminjam diambil dengan JOIN pada query yang sama, aset dimuat lewat AsetDAO
 * setelah koneksi pertama ditutup (agar satu operasi tidak memegang dua koneksi sekaligus).
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private static final String INSERT = "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT_BY_ID = "SELECT p.id, p.peminjam_id, pm.nama AS nama_peminjam, "
            + "p.aset_kode, p.mulai, p.selesai, p.status "
            + "FROM peminjaman p JOIN peminjam pm ON pm.id = p.peminjam_id WHERE p.id = ?";
    private static final String UPDATE_STATUS = "UPDATE peminjaman SET status = ? WHERE id = ?";

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(INSERT)) {
            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setObject(4, peminjaman.getMulai());
            ps.setObject(5, peminjaman.getSelesai());
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        String peminjamId;
        String namaPeminjam;
        String asetKode;
        LocalDateTime mulai;
        LocalDateTime selesai;
        StatusPeminjaman status;
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SELECT_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                peminjamId = rs.getString("peminjam_id");
                namaPeminjam = rs.getString("nama_peminjam");
                asetKode = rs.getString("aset_kode");
                mulai = rs.getObject("mulai", LocalDateTime.class);
                selesai = rs.getObject("selesai", LocalDateTime.class);
                status = StatusPeminjaman.valueOf(rs.getString("status"));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman " + id, e);
        }
        Aset aset = asetDao.cariByKode(asetKode).orElseThrow(
                () -> new DataAksesException("Aset " + asetKode + " untuk peminjaman " + id + " tidak ada", null));
        Peminjaman hasil = new Peminjaman(id, new Peminjam(peminjamId, namaPeminjam), aset, mulai, selesai);
        hasil.setStatusDariPenyimpanan(status);
        return Optional.of(hasil);
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(UPDATE_STATUS)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman " + id, e);
        }
    }
}