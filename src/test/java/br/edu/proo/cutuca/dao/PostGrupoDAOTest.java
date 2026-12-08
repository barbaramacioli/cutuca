package br.edu.proo.cutuca.dao;

import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.BancoTeste;
import br.edu.proo.cutuca.vo.GrupoVO;
import br.edu.proo.cutuca.vo.PostGrupoVO;
import br.edu.proo.cutuca.vo.UsuarioVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostGrupoDAOTest {

    private static final LocalDateTime MANHA = LocalDateTime.of(2026, 11, 15, 8, 0);
    private static final LocalDateTime NOITE = LocalDateTime.of(2026, 11, 15, 21, 0);

    private PostGrupoDAO dao;
    private UsuarioVO ana;
    private GrupoVO corrida;
    private GrupoVO yoga;

    @BeforeEach
    @SuppressWarnings("unused")
    void prepararBanco() throws SQLException, IOException, PersistenciaException {
        BancoTeste.recriarTabelas();
        dao = new PostGrupoDAO();

        ana = new UsuarioDAO().inserir(new UsuarioVO("Ana", "ana@email.com", "hash"));
        GrupoDAO grupoDAO = new GrupoDAO();
        corrida = grupoDAO.inserir(new GrupoVO("Corrida", null));
        yoga = grupoDAO.inserir(new GrupoVO("Yoga", null));
    }

    private PostGrupoVO post(GrupoVO grupo, String texto, LocalDateTime quando) throws PersistenciaException {
        return dao.inserir(new PostGrupoVO(ana, grupo, texto, quando));
    }

    @Test
    void inserirDeveGerarId() throws PersistenciaException {
        assertNotNull(post(corrida, "Bora correr!", MANHA).getId());
    }

    @Test
    void buscarPorIdDeveTrazerGrupoAutorTextoEData() throws PersistenciaException {
        PostGrupoVO salvo = post(corrida, "Bora correr!", MANHA);

        PostGrupoVO encontrado = dao.buscarPorId(salvo.getId()).orElseThrow();

        assertEquals("Corrida", encontrado.getGrupo().getNome());
        assertEquals("Ana", encontrado.getAutor().getNome());
        assertEquals("Bora correr!", encontrado.getTexto());
        assertEquals(MANHA, encontrado.getDataHora());
    }

    @Test
    void listarTodosDeveTrazerPostsDeTodosOsGrupos() throws PersistenciaException {
        post(corrida, "Bora correr!", MANHA);
        post(yoga, "Namastê", NOITE);

        assertEquals(List.of("Namastê", "Bora correr!"),
                dao.listarTodos().stream().map(PostGrupoVO::getTexto).toList());
    }

    @Test
    void listarPorGrupoDeveTrazerSoDoGrupoDoMaisNovoParaOMaisAntigo() throws PersistenciaException {
        post(corrida, "Bom dia!", MANHA);
        post(corrida, "Boa noite!", NOITE);
        post(yoga, "Namastê", NOITE);

        List<PostGrupoVO> mural = dao.listarPorGrupo(corrida.getId());

        assertEquals(List.of("Boa noite!", "Bom dia!"), mural.stream().map(PostGrupoVO::getTexto).toList());
    }

    @Test
    void atualizarDeveMudarSoOTexto() throws PersistenciaException {
        PostGrupoVO salvo = post(corrida, "Bora corer!", MANHA);

        dao.atualizar(new PostGrupoVO(salvo.getId(), ana, corrida, "Bora correr!", MANHA));

        assertEquals("Bora correr!", dao.buscarPorId(salvo.getId()).orElseThrow().getTexto());
    }

    @Test
    void excluirDeveApagarOPost() throws PersistenciaException {
        PostGrupoVO salvo = post(corrida, "Bora correr!", MANHA);

        dao.excluir(salvo.getId());

        assertTrue(dao.buscarPorId(salvo.getId()).isEmpty());
    }
}