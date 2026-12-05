package br.edu.proo.orkutfit.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class SenhaUtilTest {

    @Test
    void hashDeveTer64CaracteresENaoSerASenha() {
        String hash = SenhaUtil.gerarHash("123456");

        assertEquals(64, hash.length());
        assertNotEquals("123456", hash);
    }

    @Test
    void confereDeveAceitarSoASenhaCerta() {
        String hash = SenhaUtil.gerarHash("minhaSenha");

        assertTrue(SenhaUtil.confere("minhaSenha", hash));
        assertFalse(SenhaUtil.confere("outraSenha", hash));
    }
}