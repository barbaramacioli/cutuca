package br.edu.proo.cutuca.bo;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.proo.cutuca.dao.UsuarioDAO;
import br.edu.proo.cutuca.exception.CutucaException;
import br.edu.proo.cutuca.exception.SemConexaoException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.util.BancoTeste;
import br.edu.proo.cutuca.vo.UsuarioVO;

class AmizadeBOTest {

    private AmizadeBO bo;
    private UsuarioVO ana;
    private UsuarioVO bruno;
    private UsuarioVO carla;

    @BeforeEach
    @SuppressWarnings("unused")
    void prepararBanco() throws SQLException, IOException, CutucaException {
        BancoTeste.recriarTabelas();
        bo = new AmizadeBO();

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        ana = usuarioDAO.inserir(new UsuarioVO("Ana", "ana@email.com", "hash"));
        bruno = usuarioDAO.inserir(new UsuarioVO("Bruno", "bruno@email.com", "hash"));
        carla = usuarioDAO.inserir(new UsuarioVO("Carla", "carla@email.com", "hash"));
    }

    @Test
    void adicionarDeveCriarAmizadeNosDoisSentidos() throws CutucaException {
        bo.adicionar(ana, bruno);

        assertTrue(bo.saoAmigos(ana, bruno));
        assertTrue(bo.saoAmigos(bruno, ana));
    }

    @Test
    void adicionarASiMesmoDeveSerRecusado() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.adicionar(ana, ana));

        assertEquals("Você não pode adicionar a si mesmo.", erro.getMessage());
    }

    @Test
    void amigoRepetidoDeveSerRecusadoMesmoInvertido() throws CutucaException {
        bo.adicionar(ana, bruno);

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.adicionar(ana, bruno));
        assertEquals("Bruno já é seu amigo.", erro.getMessage());

        ValidacaoException erroInvertido = assertThrows(ValidacaoException.class,
                () -> bo.adicionar(bruno, ana));
        assertEquals("Ana já é seu amigo.", erroInvertido.getMessage());
    }

    @Test
    void removerDeveDesfazerAAmizade() throws CutucaException {
        bo.adicionar(ana, bruno);

        bo.remover(bruno, ana);

        assertFalse(bo.saoAmigos(ana, bruno));
    }

    @Test
    void removerQuemNaoEAmigoDeveLancarExcecao() {
        SemConexaoException erro = assertThrows(SemConexaoException.class,
                () -> bo.remover(ana, carla));
        assertTrue(erro.getMessage() != null);
    }

    @Test
    void listarAmigosDeveDevolverSetEmOrdemDeNome() throws CutucaException {
        bo.adicionar(ana, carla);
        bo.adicionar(bruno, ana);

        Set<UsuarioVO> amigos = bo.listarAmigos(ana);

        assertEquals(2, amigos.size());
        List<String> nomes = amigos.stream().map(UsuarioVO::getNome).toList();
        assertEquals(List.of("Bruno", "Carla"), nomes);
    }

    @Test
    void usuarioNaoSalvoDeveSerRecusado() {
        UsuarioVO naoSalvo = new UsuarioVO("Duda", "duda@email.com", "hash");

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.adicionar(ana, naoSalvo));
        assertTrue(erro.getMessage() != null);
    }
}
