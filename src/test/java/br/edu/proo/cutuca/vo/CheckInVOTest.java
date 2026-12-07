package br.edu.proo.cutuca.vo;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class CheckInVOTest {

    private final UsuarioVO ana = new UsuarioVO("Ana", "ana@email.com", "hash");

    @Test
    void construtorDoMomentoUsaDataDeHojeEHoraSemNanos() {
        CheckInVO checkIn = new CheckInVO(ana);

        assertEquals(LocalDate.now(), checkIn.getData());
        assertEquals(0, checkIn.getHora().getNano());
        assertEquals(ana, checkIn.getUsuario());
    }

    @Test
    void usuarioNuloLancaExcecao() {
        NullPointerException excecao = assertThrows(
                NullPointerException.class, () -> new CheckInVO(null));
        assertEquals(NullPointerException.class, excecao.getClass());
    }

    @Test
    void ehDoDiaComparaSoAData() {
        LocalDate ontem = LocalDate.now().minusDays(1);
        CheckInVO checkIn = new CheckInVO(1L, ana, ontem, LocalTime.of(7, 30));

        assertTrue(checkIn.ehDoDia(ontem));
        assertFalse(checkIn.ehDoDia(LocalDate.now()));
    }

    @Test
    void equalsComparaPeloId() {
        LocalDate hoje = LocalDate.now();
        CheckInVO a = new CheckInVO(1L, ana, hoje, LocalTime.of(7, 0));
        CheckInVO b = new CheckInVO(1L, ana, hoje, LocalTime.of(18, 0));
        CheckInVO c = new CheckInVO(2L, ana, hoje, LocalTime.of(7, 0));

        assertEquals(a, b);
        assertNotEquals(a, c);
    }
}
