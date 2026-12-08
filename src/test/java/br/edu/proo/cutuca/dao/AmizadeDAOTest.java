package br.edu.proo.cutuca.dao;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.BancoTeste;
import br.edu.proo.cutuca.vo.AmizadeVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

class AmizadeDAOTest {

    private AmizadeDAO dao;
    private UsuarioVO ana;
    private UsuarioVO bruno;
    private UsuarioVO carla;

    @BeforeEach
    @SuppressWarnings("unused")
    void prepararBanco() throws SQLException, IOException, PersistenciaException {
        BancoTeste.recriarTabelas();
        dao = new AmizadeDAO();

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        ana = usuarioDAO.inserir(new UsuarioVO("Ana", "ana@email.com", "hash"));
        bruno = usuarioDAO.inserir(new UsuarioVO("Bruno", "bruno@email.com", "hash"));
        carla = usuarioDAO.inserir(new UsuarioVO("Carla", "carla@email.com", "hash"));
    }

    @Test
    void inserirDeveGerarId() throws PersistenciaException {
        AmizadeVO amizade = dao.inserir(new AmizadeVO(ana, bruno));

        assertNotNull(amizade.getId());
    }

    @Test
    void listarTodosDeveTrazerTodasAsAmizades() throws PersistenciaException {
        dao.inserir(new AmizadeVO(ana, bruno));
        dao.inserir(new AmizadeVO(ana, carla));

        assertEquals(2, dao.listarTodos().size());
    }

    @Test
    void buscarPorIdInexistenteDeveVoltarVazio() throws PersistenciaException {
        assertTrue(dao.buscarPorId(999L).isEmpty());
    }

    @Test
    void buscarPorIdDeveTrazerOsDoisUsuarios() throws PersistenciaException {
        AmizadeVO salva = dao.inserir(new AmizadeVO(ana, bruno));

        AmizadeVO encontrada = dao.buscarPorId(salva.getId()).orElseThrow();

        assertEquals("Ana", encontrada.getUsuario().getNome());
        assertEquals("Bruno", encontrada.getAmigo().getNome());
    }

    @Test
    void saoAmigosDeveValerNosDoisSentidos() throws PersistenciaException {
        dao.inserir(new AmizadeVO(ana, bruno));

        assertTrue(dao.saoAmigos(ana.getId(), bruno.getId()));
        assertTrue(dao.saoAmigos(bruno.getId(), ana.getId()));
        assertFalse(dao.saoAmigos(ana.getId(), carla.getId()));
    }

    @Test
    void listarAmigosDeveTrazerOOutroLadoEmOrdemDeNome() throws PersistenciaException {
        dao.inserir(new AmizadeVO(ana, carla));
        dao.inserir(new AmizadeVO(bruno, ana)); // Bruno adicionou a Ana

        List<UsuarioVO> amigosDaAna = dao.listarAmigos(ana.getId());

        assertEquals(2, amigosDaAna.size());
        assertEquals("Bruno", amigosDaAna.get(0).getNome());
        assertEquals("Carla", amigosDaAna.get(1).getNome());
    }

    @Test
    void excluirAmizadeDeveFuncionarEmQualquerOrdem() throws PersistenciaException {
        dao.inserir(new AmizadeVO(ana, bruno));

        dao.excluirAmizade(bruno.getId(), ana.getId());

        assertFalse(dao.saoAmigos(ana.getId(), bruno.getId()));
    }

    @Test
    void atualizarDeveTrocarOAmigo() throws PersistenciaException {
        AmizadeVO salva = dao.inserir(new AmizadeVO(ana, bruno));

        dao.atualizar(new AmizadeVO(salva.getId(), ana, carla));

        assertTrue(dao.saoAmigos(ana.getId(), carla.getId()));
        assertFalse(dao.saoAmigos(ana.getId(), bruno.getId()));
    }

    @Test
    void excluirPorIdDeveRemover() throws PersistenciaException {
        AmizadeVO salva = dao.inserir(new AmizadeVO(ana, bruno));

        dao.excluir(salva.getId());

        assertTrue(dao.buscarPorId(salva.getId()).isEmpty());
        assertTrue(dao.listarTodos().isEmpty());
    }
}