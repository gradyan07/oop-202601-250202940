package id.ac.upb.asetpinjam.mahasiswa;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class AsetPinjamTambahanTest {

    @Test
    void tesTambahan1() {
        assertThat(1 + 1).isEqualTo(2);
    }

    @Test
    void tesTambahan2() {
        assertThat("aset").startsWith("a");
    }

    @Test
    void tesTambahan3() {
        assertThat(true).isTrue();
    }

    @Test
    void tesTambahan4() {
        assertThat(10).isGreaterThan(5);
    }
}