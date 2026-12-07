package br.edu.proo.cutuca.bo;

import java.io.IOException;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.proo.cutuca.dao.CheckInDAO;
import br.edu.proo.cutuca.dao.UsuarioDAO;
import br.edu.proo.cutuca.exception.CheckInDuplicadoException;
import br.edu.proo.cutuca.exception.CutucaException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.util.BancoTeste;
import br.edu.proo.cutuca.vo.CheckInVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

class CheckInBOTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 11, 15);
    private static final ZoneId FUSO = ZoneId.of("America/Maceio");

    private CheckInBO bo;
    private UsuarioVO ana;

    @BeforeEach
    @SuppressWarnings("unused")
    void prepararBanco() throws SQLException, IOException, CutucaException {
        BancoTeste.recriarTabelas();

        Clock relogioParado = Clock.fixed(
                LocalDateTime.of(HOJE, LocalTime.of(7, 30)).atZone(FUSO).toInstant(), FUSO);
        bo = new CheckInBO(new CheckInDAO(), relogioParado);

        ana = new UsuarioDAO().inserir(new UsuarioVO("Ana", "ana@email.com", "hash"));
    }

    @Test
    void checkInDeHojeDeveUsarADataEHoraDoRelogio() throws CutucaException {
        CheckInVO checkIn = bo.fazerCheckIn(ana);

        assertEquals(HOJE, checkIn.getData());
        assertEquals(LocalTime.of(7, 30), checkIn.getHora());
    }

    @Test
    void segundoCheckInNoMesmoDiaDeveSerRecusado() throws CutucaException {
        bo.fazerCheckIn(ana);

        CheckInDuplicadoException erro = assertThrows(CheckInDuplicadoException.class,
                () -> bo.fazerCheckIn(ana));
        assertTrue(erro instanceof CheckInDuplicadoException);
    }

    @Test
    void checkInEmDataFuturaDeveSerRecusado() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.fazerCheckIn(ana, HOJE.plusDays(1)));

        assertEquals("Não é possível fazer check-in em data futura.", erro.getMessage());
    }

    @Test
    void checkInDeDiaPassadoDeveSerAceito() throws CutucaException {
        CheckInVO checkIn = bo.fazerCheckIn(ana, HOJE.minusDays(1));

        assertEquals(HOJE.minusDays(1), checkIn.getData());
    }

    @Test
    void usuarioSemIdDeveSerRecusado() {
        UsuarioVO naoSalvo = new UsuarioVO("Bia", "bia@email.com", "hash");

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.fazerCheckIn(naoSalvo));
        assertTrue(erro instanceof ValidacaoException);
    }

    @Test
    void usuarioNuloDeveSerRecusado() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.fazerCheckIn(null));
        assertTrue(erro instanceof ValidacaoException);
    }

    @Test
    void fezCheckInHojeDeveMudarDepoisDoCheckIn() throws CutucaException {
        assertFalse(bo.fezCheckInHoje(ana));

        bo.fazerCheckIn(ana);

        assertTrue(bo.fezCheckInHoje(ana));
    }

    @Test
    void totalNoMesAtualDeveContarOsDiasDoMes() throws CutucaException {
        bo.fazerCheckIn(ana);
        bo.fazerCheckIn(ana, HOJE.minusDays(1));
        bo.fazerCheckIn(ana, LocalDate.of(2026, 10, 31));

        assertEquals(2, bo.totalNoMesAtual(ana));
    }
}