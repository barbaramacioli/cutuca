package br.edu.proo.cutuca.vo;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class UsuarioVOTest {

    @Test
    void usuarioNovoDeveNascerSemIdECadastradoHoje() {
        UsuarioVO ana = new UsuarioVO("Ana", "ana@email.com", "hash");

        assertNull(ana.getId());
        assertEquals(LocalDate.now(), ana.getDataCadastro());
    }

    @Test
    void emailDeveSerNormalizado() {
        UsuarioVO ana = new UsuarioVO("Ana", "  Ana@Email.COM ", "hash");

        assertEquals("ana@email.com", ana.getEmail());
    }

    @Test
    void naoDevePermitirNomeNulo() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> new UsuarioVO(null, "ana@email.com", "hash"));

        assertNotNull(exception);
    }

    @Test
    void deveIdentificarDiaDeDescanso() {
        UsuarioVO ana = new UsuarioVO("Ana", "ana@email.com", "hash");
        ana.setDiasDescanso(Set.of(DayOfWeek.SUNDAY));

        LocalDate domingo = LocalDate.of(2026, 12, 6);
        LocalDate segunda = LocalDate.of(2026, 12, 7);

        assertTrue(ana.estaDeDescanso(domingo));
        assertFalse(ana.estaDeDescanso(segunda));
    }

    @Test
    void diasDescansoNaoPodemSerAlteradosPorFora() {
        UsuarioVO ana = new UsuarioVO("Ana", "ana@email.com", "hash");

        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class,
            () -> ana.getDiasDescanso().add(DayOfWeek.MONDAY));

        assertNotNull(exception);
    }

    @Test
    void usuariosComMesmoIdDevemSerIguais() {
        LocalDate hoje = LocalDate.now();
        UsuarioVO a = new UsuarioVO(1L, "Ana", "ana@email.com", "hash", hoje);
        UsuarioVO b = new UsuarioVO(1L, "Ana Maria", "outro@email.com", "hash", hoje);
        UsuarioVO c = new UsuarioVO(2L, "Ana", "ana@email.com", "hash", hoje);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

    @Test
    void setNaoDeveGuardarUsuarioRepetido() {
        LocalDate hoje = LocalDate.now();
        Set<UsuarioVO> amigos = new HashSet<>();
        amigos.add(new UsuarioVO(1L, "Ana", "ana@email.com", "hash", hoje));
        amigos.add(new UsuarioVO(1L, "Ana", "ana@email.com", "hash", hoje));

        assertEquals(1, amigos.size());
    }

    @Test
    void toStringNaoDeveExporASenha() {
        UsuarioVO ana = new UsuarioVO("Ana", "ana@email.com", "segredo123");

        assertFalse(ana.toString().contains("segredo123"));
    }
}