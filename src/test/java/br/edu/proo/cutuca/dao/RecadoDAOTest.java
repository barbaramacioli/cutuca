package br.edu.proo.cutuca.dao;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.BancoTeste;
import br.edu.proo.cutuca.vo.RecadoVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

class RecadoDAOTest {

    private static final LocalDateTime MANHA = LocalDateTime.of(2026, 11, 15, 8, 0);
    private static final LocalDateTime NOITE = LocalDateTime.of(2026, 11, 15, 21, 0);

    private RecadoDAO dao;
    private UsuarioVO ana;
    private UsuarioVO bruno;
    private UsuarioVO carla;

    @BeforeEach
    @SuppressWarnings("unused")
    void prepararBanco() throws SQLException, IOException, PersistenciaException {
        BancoTeste.recriarTabelas();
        dao = new RecadoDAO();

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        ana = usuarioDAO.inserir(new UsuarioVO("Ana", "ana@email.com", "hash"));
        bruno = usuarioDAO.inserir(new UsuarioVO("Bruno", "bruno@email.com", "hash"));
        carla = usuarioDAO.inserir(new UsuarioVO("Carla", "carla@email.com", "hash"));
    }

    private RecadoVO recado(UsuarioVO autor, UsuarioVO destinatario, String texto, LocalDateTime quando)
            throws PersistenciaException {
        return dao.inserir(new RecadoVO(autor, destinatario, texto, quando));
    }

    @Test
    void inserirDeveGerarId() throws PersistenciaException {
        RecadoVO salvo = recado(ana, bruno, "Cadê você?", MANHA);

        assertNotNull(salvo.getId());
    }

    @Test
    void buscarPorIdDeveTrazerAutorDestinatarioTextoEData() throws PersistenciaException {
        RecadoVO salvo = recado(ana, bruno, "Cadê você?", MANHA);

        RecadoVO encontrado = dao.buscarPorId(salvo.getId()).orElseThrow();

        assertEquals("Ana", encontrado.getAutor().getNome());
        assertEquals("Bruno", encontrado.getDestinatario().getNome());
        assertEquals("Cadê você?", encontrado.getTexto());
        assertEquals(MANHA, encontrado.getDataHora());
    }

    @Test
    void buscarPorIdInexistenteDeveVoltarVazio() throws PersistenciaException {
        assertTrue(dao.buscarPorId(999L).isEmpty());
    }

    @Test
    void listarTodosDeveTrazerTodosDoMaisNovoParaOMaisAntigo() throws PersistenciaException {
        recado(ana, bruno, "Bom dia!", MANHA);
        recado(carla, ana, "Boa noite!", NOITE);

        assertEquals(List.of("Boa noite!", "Bom dia!"),
                dao.listarTodos().stream().map(RecadoVO::getTexto).toList());
    }

    @Test
    void listarPorMuralDeveTrazerSoOsRecadosDoDestinatarioDoMaisNovoParaOMaisAntigo()
            throws PersistenciaException {
        recado(ana, bruno, "Bom dia!", MANHA);
        recado(carla, bruno, "Boa noite!", NOITE);
        recado(bruno, ana, "Esse é da Ana", MANHA);

        List<RecadoVO> muralDoBruno = dao.listarPorMural(bruno.getId());

        assertEquals(2, muralDoBruno.size());
        assertEquals("Boa noite!", muralDoBruno.get(0).getTexto());
        assertEquals("Bom dia!", muralDoBruno.get(1).getTexto());
    }

    @Test
    void atualizarDeveTrocarSoOTexto() throws PersistenciaException {
        RecadoVO salvo = recado(ana, bruno, "Texto antigo", MANHA);

        dao.atualizar(new RecadoVO(salvo.getId(), ana, bruno, "Texto novo", MANHA));
        RecadoVO atualizado = dao.buscarPorId(salvo.getId()).orElseThrow();

        assertEquals("Texto novo", atualizado.getTexto());
        assertEquals(MANHA, atualizado.getDataHora());
    }

    @Test
    void atualizarRecadoInexistenteDeveFalhar() {
        RecadoVO fantasma = new RecadoVO(999L, ana, bruno, "Oi", MANHA);

        assertNotNull(assertThrows(PersistenciaException.class, () -> dao.atualizar(fantasma)));
    }

    @Test
    void excluirDeveRemoverORecado() throws PersistenciaException {
        RecadoVO salvo = recado(ana, bruno, "Oi", MANHA);

        dao.excluir(salvo.getId());

        assertTrue(dao.buscarPorId(salvo.getId()).isEmpty());
        assertTrue(dao.listarTodos().isEmpty());
    }

    @Test
    void existeRecadoNoDiaDeveOlharAutorDestinatarioEDia() throws PersistenciaException {
        recado(ana, bruno, "Bom dia!", MANHA);
        LocalDate dia = MANHA.toLocalDate();

        assertTrue(dao.existeRecadoNoDia(ana.getId(), bruno.getId(), dia));
        assertFalse(dao.existeRecadoNoDia(bruno.getId(), ana.getId(), dia));
        assertFalse(dao.existeRecadoNoDia(ana.getId(), bruno.getId(), dia.plusDays(1)));
    }
}
