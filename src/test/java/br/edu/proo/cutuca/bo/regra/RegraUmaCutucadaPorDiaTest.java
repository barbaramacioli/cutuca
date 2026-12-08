package br.edu.proo.cutuca.bo.regra;

import java.io.IOException;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.proo.cutuca.bo.RecadoBO;
import br.edu.proo.cutuca.dao.RecadoDAO;
import br.edu.proo.cutuca.dao.UsuarioDAO;
import br.edu.proo.cutuca.exception.CutucaException;
import br.edu.proo.cutuca.exception.JaCutucouHojeException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.BancoTeste;
import br.edu.proo.cutuca.vo.RecadoVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

class RegraUmaCutucadaPorDiaTest {

    private static final Clock DIA_15 =
            Clock.fixed(Instant.parse("2026-11-15T12:00:00Z"), ZoneId.of("America/Maceio"));
    private static final LocalDate HOJE = LocalDate.now(DIA_15);

    private RecadoDAO recadoDAO;
    private RegraUmaCutucadaPorDia regra;
    private UsuarioVO ana;
    private UsuarioVO bruno;
    private UsuarioVO carla;

    @BeforeEach
    @SuppressWarnings("unused")
    void prepararBanco() throws SQLException, IOException, PersistenciaException {
        BancoTeste.recriarTabelas();
        recadoDAO = new RecadoDAO();
        regra = new RegraUmaCutucadaPorDia(recadoDAO);

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        ana = usuarioDAO.inserir(new UsuarioVO("Ana", "ana@email.com", "hash"));
        bruno = usuarioDAO.inserir(new UsuarioVO("Bruno", "bruno@email.com", "hash"));
        carla = usuarioDAO.inserir(new UsuarioVO("Carla", "carla@email.com", "hash"));
    }

    @Test
    void primeiraCutucadaDoDiaDevePassar() {
        assertDoesNotThrow(() -> regra.validar(ana, bruno, HOJE));
    }

    @Test
    void segundaCutucadaNoMesmoDiaDeveSerBarrada() throws PersistenciaException {
        recadoDAO.inserir(new RecadoVO(ana, bruno, "Cadê você?", HOJE.atTime(8, 0)));

        JaCutucouHojeException erro = assertThrows(JaCutucouHojeException.class,
                () -> regra.validar(ana, bruno, HOJE));

        assertEquals("Você já cutucou Bruno hoje. Amanhã tem mais!", erro.getMessage());
    }

    @Test
    void cutucadaDeOntemNaoImpedeADeHoje() throws PersistenciaException {
        recadoDAO.inserir(new RecadoVO(ana, bruno, "Cadê você?", HOJE.minusDays(1).atTime(20, 0)));

        assertDoesNotThrow(() -> regra.validar(ana, bruno, HOJE));
    }

    @Test
    void cutucadaDeOutraPessoaNaoConta() throws PersistenciaException {
        recadoDAO.inserir(new RecadoVO(carla, bruno, "Bora!", HOJE.atTime(8, 0)));

        assertDoesNotThrow(() -> regra.validar(ana, bruno, HOJE));
    }

    @Test
    void boNaoDeveDeixarCutucarDuasVezesSemFecharATela() throws CutucaException {
        RecadoBO bo = new RecadoBO(recadoDAO, List.of(new RegraUmaCutucadaPorDia(recadoDAO)), DIA_15);

        bo.escreverRecado(ana, bruno, "Bora treinar!");

        assertEquals(Optional.of("Você já cutucou Bruno hoje. Amanhã tem mais!"),
                bo.motivoParaNaoCutucar(ana, bruno));
        JaCutucouHojeException erro = assertThrows(JaCutucouHojeException.class,
                () -> bo.escreverRecado(ana, bruno, "De novo!"));
        assertEquals("Você já cutucou Bruno hoje. Amanhã tem mais!", erro.getMessage());
    }
}