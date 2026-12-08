package br.edu.proo.cutuca.dao;

import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.BancoTeste;
import br.edu.proo.cutuca.vo.GrupoVO;
import br.edu.proo.cutuca.vo.UsuarioVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrupoDAOTest {

    private GrupoDAO dao;
    private UsuarioVO ana;
    private UsuarioVO bruno;

    @BeforeEach
    @SuppressWarnings("unused")
    void prepararBanco() throws SQLException, IOException, PersistenciaException {
        BancoTeste.recriarTabelas();
        dao = new GrupoDAO();

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        ana = usuarioDAO.inserir(new UsuarioVO("Ana", "ana@email.com", "hash"));
        bruno = usuarioDAO.inserir(new UsuarioVO("Bruno", "bruno@email.com", "hash"));
    }

    @Test
    void inserirDeveGerarId() throws PersistenciaException {
        GrupoVO salvo = dao.inserir(new GrupoVO("Turma das 6h", "Treino cedinho"));

        assertNotNull(salvo.getId());
    }

    @Test
    void buscarPorIdDeveTrazerOsMembros() throws PersistenciaException {
        GrupoVO grupo = dao.inserir(new GrupoVO("Turma das 6h", "Treino cedinho"));
        dao.adicionarMembro(grupo.getId(), ana.getId());
        dao.adicionarMembro(grupo.getId(), bruno.getId());

        GrupoVO encontrado = dao.buscarPorId(grupo.getId()).orElseThrow();

        assertEquals("Turma das 6h", encontrado.getNome());
        assertEquals(2, encontrado.getMembros().size());
        assertTrue(encontrado.ehMembro(ana));
        assertTrue(encontrado.ehMembro(bruno));
    }

    @Test
    void listarTodosDeveOrdenarPorNomeETrazerMembros() throws PersistenciaException {
        GrupoVO yoga = dao.inserir(new GrupoVO("Yoga", null));
        dao.inserir(new GrupoVO("Corrida", null));
        dao.adicionarMembro(yoga.getId(), ana.getId());

        List<GrupoVO> grupos = dao.listarTodos();

        assertEquals(List.of("Corrida", "Yoga"), grupos.stream().map(GrupoVO::getNome).toList());
        assertTrue(grupos.get(1).ehMembro(ana));
    }

    @Test
    void atualizarGrupoInexistenteDeveLancarExcecao() {
        GrupoVO fantasma = new GrupoVO(999L, "Fantasma", null);

        assertThrows(PersistenciaException.class, () -> dao.atualizar(fantasma));
    }

    @Test
    void removerMembroDeveTirarSoAquelaPessoa() throws PersistenciaException {
        GrupoVO grupo = dao.inserir(new GrupoVO("Turma das 6h", null));
        dao.adicionarMembro(grupo.getId(), ana.getId());
        dao.adicionarMembro(grupo.getId(), bruno.getId());

        dao.removerMembro(grupo.getId(), ana.getId());

        assertFalse(dao.ehMembro(grupo.getId(), ana.getId()));
        assertTrue(dao.ehMembro(grupo.getId(), bruno.getId()));
    }

    @Test
    void listarPorMembroDeveTrazerSoOsGruposDaPessoaEmOrdemDeNome() throws PersistenciaException {
        GrupoVO musculacao = dao.inserir(new GrupoVO("Musculação", null));
        GrupoVO corrida = dao.inserir(new GrupoVO("Corrida", null));
        dao.inserir(new GrupoVO("Yoga", null));
        dao.adicionarMembro(musculacao.getId(), ana.getId());
        dao.adicionarMembro(corrida.getId(), ana.getId());

        List<GrupoVO> grupos = dao.listarPorMembro(ana.getId());

        assertEquals(List.of("Corrida", "Musculação"), grupos.stream().map(GrupoVO::getNome).toList());
    }

    @Test
    void atualizarDeveMudarNomeEDescricao() throws PersistenciaException {
        GrupoVO grupo = dao.inserir(new GrupoVO("Turma das 6h", null));
        grupo.setNome("Turma das 7h");
        grupo.setDescricao("Mudamos o horário");

        dao.atualizar(grupo);

        GrupoVO encontrado = dao.buscarPorNome("Turma das 7h").orElseThrow();
        assertEquals("Mudamos o horário", encontrado.getDescricao());
        assertTrue(dao.buscarPorNome("Turma das 6h").isEmpty());
    }

    @Test
    void excluirDeveApagarOGrupoEOsMembros() throws PersistenciaException {
        GrupoVO grupo = dao.inserir(new GrupoVO("Turma das 6h", null));
        dao.adicionarMembro(grupo.getId(), ana.getId());

        dao.excluir(grupo.getId());

        assertTrue(dao.buscarPorId(grupo.getId()).isEmpty());
        assertFalse(dao.ehMembro(grupo.getId(), ana.getId()));
    }

    @Test
    void nomeRepetidoDeveSerRecusadoPeloBanco() throws PersistenciaException {
        dao.inserir(new GrupoVO("Turma das 6h", null));

        assertThrows(PersistenciaException.class,
                () -> dao.inserir(new GrupoVO("Turma das 6h", "outro")));
    }
}