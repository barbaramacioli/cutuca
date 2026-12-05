package br.edu.proo.orkutfit.dao;

import java.io.IOException;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.proo.orkutfit.exception.PersistenciaException;
import br.edu.proo.orkutfit.util.BancoTeste;
import br.edu.proo.orkutfit.vo.OrkuteiroVO;

class UsuarioDAOTest {

    private UsuarioDAO dao;

    @BeforeEach
    void prepararBanco() throws SQLException, IOException {
        BancoTeste.recriarTabelas();
        dao = new UsuarioDAO();
    }

    private OrkuteiroVO novoUsuario(String nome, String email) {
        return new OrkuteiroVO(nome, email, "hash123");
    }

    @Test
    void inserirDeveGerarId() throws PersistenciaException {
        OrkuteiroVO ana = dao.inserir(novoUsuario("Ana", "ana@email.com"));

        assertNotNull(ana.getId());
    }

    @Test
    void buscarPorIdDeveTrazerOUsuarioComDiasDeDescanso() throws PersistenciaException {
        OrkuteiroVO ana = novoUsuario("Ana", "ana@email.com");
        ana.setDiasDescanso(Set.of(DayOfWeek.SUNDAY, DayOfWeek.WEDNESDAY));
        dao.inserir(ana);

        OrkuteiroVO encontrada = dao.buscarPorId(ana.getId()).orElseThrow();

        assertEquals("Ana", encontrada.getNome());
        assertEquals(Set.of(DayOfWeek.SUNDAY, DayOfWeek.WEDNESDAY), encontrada.getDiasDescanso());
    }

    @Test
    void buscarPorIdInexistenteDeveVoltarVazio() throws PersistenciaException {
        Optional<OrkuteiroVO> resultado = dao.buscarPorId(999L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void buscarPorEmailDeveIgnorarMaiusculas() throws PersistenciaException {
        dao.inserir(novoUsuario("Ana", "ana@email.com"));

        assertTrue(dao.buscarPorEmail("ANA@Email.com").isPresent());
    }

    @Test
    void listarTodosDeveOrdenarPorNome() throws PersistenciaException {
        dao.inserir(novoUsuario("Carla", "carla@email.com"));
        dao.inserir(novoUsuario("Ana", "ana@email.com"));
        dao.inserir(novoUsuario("Bruno", "bruno@email.com"));

        List<OrkuteiroVO> usuarios = dao.listarTodos();

        assertEquals(3, usuarios.size());
        assertEquals("Ana", usuarios.get(0).getNome());
        assertEquals("Carla", usuarios.get(2).getNome());
    }

    @Test
    void atualizarDeveGravarAsAlteracoes() throws PersistenciaException {
        OrkuteiroVO ana = dao.inserir(novoUsuario("Ana", "ana@email.com"));
        ana.setNome("Ana Maria");
        ana.setDiasDescanso(Set.of(DayOfWeek.SATURDAY));

        dao.atualizar(ana);
        OrkuteiroVO atualizada = dao.buscarPorId(ana.getId()).orElseThrow();

        assertEquals("Ana Maria", atualizada.getNome());
        assertEquals(Set.of(DayOfWeek.SATURDAY), atualizada.getDiasDescanso());
    }

    @Test
    void atualizarUsuarioInexistenteDeveLancarExcecao() {
        OrkuteiroVO fantasma = new OrkuteiroVO(999L, "X", "x@email.com", "hash", java.time.LocalDate.now());

        PersistenciaException excecao = assertThrows(PersistenciaException.class, () -> dao.atualizar(fantasma));
        assertNotNull(excecao);
    }

    @Test
    void excluirDeveRemoverOUsuario() throws PersistenciaException {
        OrkuteiroVO ana = dao.inserir(novoUsuario("Ana", "ana@email.com"));

        dao.excluir(ana.getId());

        assertTrue(dao.buscarPorId(ana.getId()).isEmpty());
    }

    @Test
    void emailRepetidoDeveSerBarradoPeloBanco() throws PersistenciaException {
        dao.inserir(novoUsuario("Ana", "ana@email.com"));

        PersistenciaException excecao = assertThrows(PersistenciaException.class,
                () -> dao.inserir(novoUsuario("Outra Ana", "ana@email.com")));
        assertNotNull(excecao);
    }
}