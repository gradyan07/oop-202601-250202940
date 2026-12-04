package id.ac.upb.asetpinjam.exception;

import java.time.LocalDateTime;

/** Minggu 9: jadwal peminjaman bentrok. Pesan menyebut aset yang bentrok. */
public class PeminjamanBentrokException extends AsetPinjamException {

    private final String kodeAset;

    public PeminjamanBentrokException(String kodeAset, LocalDateTime mulai, LocalDateTime selesai) {
        super("Jadwal bentrok: aset " + kodeAset + " sudah dipinjam pada rentang yang tumpang tindih dengan "
                + mulai + " sampai " + selesai);
        this.kodeAset = kodeAset;
    }

    public String getKodeAset() {
        return kodeAset;
    }
}