package view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GrafikBatangTest {

    @Test
    void langkahSumbuMemakaiAngkaBulat() {
        assertEquals(10_000, GrafikBatang.langkahSumbu(50_000));
        assertEquals(500_000, GrafikBatang.langkahSumbu(2_300_000));
        assertEquals(1, GrafikBatang.langkahSumbu(3));
    }

    @Test
    void angkaRingkasMemakaiSatuanRibuDanJuta() {
        assertEquals("500", Format.singkat(500));
        assertEquals("50 rb", Format.singkat(50_000));
        assertEquals("1,5 jt", Format.singkat(1_500_000));
        assertEquals("2 jt", Format.singkat(2_000_000));
    }
}
