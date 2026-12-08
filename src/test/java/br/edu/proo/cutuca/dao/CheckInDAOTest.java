package br.edu.proo.cutuca.dao;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.BancoTeste;
import br.edu.proo.cutuca.vo.CheckInVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

class CheckInDAOTest {

    private static final YearMonth NOVEMBRO = YearMonth.of(2026, 11);

    private CheckInDAO dao;
    private UsuarioVO ana;
    private UsuarioVO bruno;

    @BeforeEach
    @SuppressWarnings("unused")
    void prepararBanco() throws SQLException, IOException, PersistenciaException {
        BancoTeste.recriarTabelas();
        dao = new CheckInDAO();

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        ana = usuarioDAO.inserir(new UsuarioVO("Ana", "ana@email.com", "hash"));
        bruno = usuarioDAO.inserir(new UsuarioVO("Bruno", "bruno@email.com", "hash"));
    }

    private CheckInVO checkIn(UsuarioVO usuario, int dia) throws PersistenciaException {
        return dao.inserir(new CheckInVO(null, usuario, NOVEMBRO.atDay(dia), LocalTime.of(7, 30)));
    }

    @Test
    void inserirDeveGerarId() throws PersistenciaException {
        CheckInVO salvo = checkIn(ana, 3);

        assertNotNull(salvo.getId());
    }

    @Test
    void buscarPorIdDeveTrazerDataHoraEUsuario() throws PersistenciaException {
        CheckInVO salvo = checkIn(ana, 3);

        CheckInVO encontrado = dao.buscarPorId(salvo.getId()).orElseThrow();

        assertEquals(NOVEMBRO.atDay(3), encontrado.getData());
        assertEquals(LocalTime.of(7, 30), encontrado.getHora());
        assertEquals("Ana", encontrado.getUsuario().getNome());
    }

    @Test
    void inserirDuasVezesNoMesmoDiaDeveFalhar() throws PersistenciaException {
        checkIn(ana, 3);

        PersistenciaException excecao = assertThrows(PersistenciaException.class, () -> checkIn(ana, 3));
        assertNotNull(excecao);
    }

    @Test
    void existeCheckInDeveOlharUsuarioEData() throws PersistenciaException {
        checkIn(ana, 3);

        assertTrue(dao.existeCheckIn(ana.getId(), NOVEMBRO.atDay(3)));
        assertFalse(dao.existeCheckIn(ana.getId(), NOVEMBRO.atDay(4)));
        assertFalse(dao.existeCheckIn(bruno.getId(), NOVEMBRO.atDay(3)));
    }

    @Test
    void contarNoMesDeveIgnorarOutrosMeses() throws PersistenciaException {
        checkIn(ana, 1);
        checkIn(ana, 30);
        dao.inserir(new CheckInVO(null, ana, LocalDate.of(2026, 12, 1), LocalTime.NOON));

        assertEquals(2, dao.contarNoMes(ana.getId(), NOVEMBRO));
    }

    @Test
    void contarNoMesPorUsuarioDeveSepararOsTotais() throws PersistenciaException {
        checkIn(ana, 1);
        checkIn(ana, 2);
        checkIn(bruno, 1);

        Map<Long, Integer> totais = dao.contarNoMesPorUsuario(NOVEMBRO);

        assertEquals(2, totais.get(ana.getId()));
        assertEquals(1, totais.get(bruno.getId()));
    }

    @Test
    void listarTodosDeveTrazerOsCheckInsDeTodoMundo() throws PersistenciaException {
        checkIn(ana, 3);
        checkIn(ana, 4);
        checkIn(bruno, 3);

        assertEquals(3, dao.listarTodos().size());
    }

    @Test
    void listarPorUsuarioDeveVirDoMaisRecente() throws PersistenciaException {
        checkIn(ana, 5);
        checkIn(ana, 20);
        checkIn(bruno, 10);

        List<CheckInVO> daAna = dao.listarPorUsuario(ana.getId());

        assertEquals(2, daAna.size());
        assertEquals(NOVEMBRO.atDay(20), daAna.get(0).getData());
    }

    @Test
    void atualizarDeveMudarDataEHora() throws PersistenciaException {
        CheckInVO salvo = checkIn(ana, 3);

        dao.atualizar(new CheckInVO(salvo.getId(), ana, NOVEMBRO.atDay(4), LocalTime.of(18, 0)));

        CheckInVO encontrado = dao.buscarPorId(salvo.getId()).orElseThrow();
        assertEquals(NOVEMBRO.atDay(4), encontrado.getData());
        assertEquals(LocalTime.of(18, 0), encontrado.getHora());
    }

    @Test
    void atualizarCheckInInexistenteDeveLancarExcecao() {
        CheckInVO fantasma = new CheckInVO(999L, ana, NOVEMBRO.atDay(4), LocalTime.of(18, 0));

        assertThrows(PersistenciaException.class, () -> dao.atualizar(fantasma));
    }

    @Test
    void excluirDeveRemoverOCheckIn() throws PersistenciaException {
        CheckInVO salvo = checkIn(ana, 3);

        dao.excluir(salvo.getId());

        assertTrue(dao.buscarPorId(salvo.getId()).isEmpty());
    }
}