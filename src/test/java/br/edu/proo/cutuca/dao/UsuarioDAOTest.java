package br.edu.proo.cutuca.dao;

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

import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.BancoTeste;
import br.edu.proo.cutuca.vo.UsuarioVO;

class UsuarioDAOTest {

    private UsuarioDAO dao;

    @BeforeEach
    @SuppressWarnings("unused")
    void prepararBanco() throws SQLException, IOException {
        BancoTeste.recriarTabelas();
        dao = new UsuarioDAO();
    }

    private UsuarioVO novoUsuario(String nome, String email) {
        return new UsuarioVO(nome, email, "hash123");
    }

    @Test
    void inserirDeveGerarId() throws PersistenciaException {
        UsuarioVO ana = dao.inserir(novoUsuario("Ana", "ana@email.com"));

        assertNotNull(ana.getId());
    }

    @Test
    void buscarPorIdDeveTrazerOUsuarioComDiasDeDescanso() throws PersistenciaException {
        UsuarioVO ana = novoUsuario("Ana", "ana@email.com");
        ana.setDiasDescanso(Set.of(DayOfWeek.SUNDAY, DayOfWeek.WEDNESDAY));
        dao.inserir(ana);

        UsuarioVO encontrada = dao.buscarPorId(ana.getId()).orElseThrow();

        assertEquals("Ana", encontrada.getNome());
        assertEquals(Set.of(DayOfWeek.SUNDAY, DayOfWeek.WEDNESDAY), encontrada.getDiasDescanso());
    }

    @Test
    void buscarPorIdInexistenteDeveVoltarVazio() throws PersistenciaException {
        Optional<UsuarioVO> resultado = dao.buscarPorId(999L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void buscarPorEmailDeveIgnorarMaiusculas() throws PersistenciaException {
        dao.inserir(novoUsuario("Ana", "ana@email.com"));

        assertTrue(dao.buscarPorEmail("ANA@Email.com").isPresent());
    }

    @Test
    void buscarPorNomeOuEmailDeveAcharPedacoDoNomeOuDoEmail() throws PersistenciaException {
        dao.inserir(novoUsuario("Ana", "ana@email.com"));
        dao.inserir(novoUsuario("Mariana", "mari@email.com"));
        dao.inserir(novoUsuario("Bruno", "bruno@email.com"));

        assertEquals(List.of("Ana", "Mariana"),
                dao.buscarPorNomeOuEmail("ANA").stream().map(UsuarioVO::getNome).toList());
        assertEquals(1, dao.buscarPorNomeOuEmail("bruno@").size());
        assertTrue(dao.buscarPorNomeOuEmail("zzz").isEmpty());
    }

    @Test
    void listarTodosDeveOrdenarPorNome() throws PersistenciaException {
        dao.inserir(novoUsuario("Carla", "carla@email.com"));
        dao.inserir(novoUsuario("Ana", "ana@email.com"));
        dao.inserir(novoUsuario("Bruno", "bruno@email.com"));

        List<UsuarioVO> usuarios = dao.listarTodos();

        assertEquals(3, usuarios.size());
        assertEquals("Ana", usuarios.get(0).getNome());
        assertEquals("Carla", usuarios.get(2).getNome());
    }

    @Test
    void atualizarDeveGravarAsAlteracoes() throws PersistenciaException {
        UsuarioVO ana = dao.inserir(novoUsuario("Ana", "ana@email.com"));
        ana.setNome("Ana Maria");
        ana.setDiasDescanso(Set.of(DayOfWeek.SATURDAY));

        dao.atualizar(ana);
        UsuarioVO atualizada = dao.buscarPorId(ana.getId()).orElseThrow();

        assertEquals("Ana Maria", atualizada.getNome());
        assertEquals(Set.of(DayOfWeek.SATURDAY), atualizada.getDiasDescanso());
    }

    @Test
    void atualizarUsuarioInexistenteDeveLancarExcecao() {
        UsuarioVO fantasma = new UsuarioVO(999L, "X", "x@email.com", "hash", java.time.LocalDate.now());

        PersistenciaException excecao = assertThrows(PersistenciaException.class, () -> dao.atualizar(fantasma));
        assertNotNull(excecao);
    }

    @Test
    void excluirDeveRemoverOUsuario() throws PersistenciaException {
        UsuarioVO ana = dao.inserir(novoUsuario("Ana", "ana@email.com"));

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