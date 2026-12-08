package br.edu.proo.cutuca.bo;

import java.io.IOException;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.proo.cutuca.dao.UsuarioDAO;
import br.edu.proo.cutuca.exception.CredenciaisInvalidasException;
import br.edu.proo.cutuca.exception.CutucaException;
import br.edu.proo.cutuca.exception.EmailUtilizadoException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.util.BancoTeste;
import br.edu.proo.cutuca.vo.UsuarioVO;

class UsuarioBOTest {

    private UsuarioBO bo;

    @BeforeEach
    @SuppressWarnings("unused")
    void prepararBanco() throws SQLException, IOException {
        BancoTeste.recriarTabelas();
        bo = new UsuarioBO();
    }

    @Test
    void cadastroValidoDeveGerarIdESalvarSoOHashDaSenha() throws CutucaException {
        UsuarioVO ana = bo.cadastrar("Ana", "ana@email.com", "123456");

        assertNotNull(ana.getId());
        assertNotEquals("123456", ana.getSenhaHash());
    }

    @Test
    void emailRepetidoDeveSerRecusadoMesmoComMaiusculas() throws CutucaException {
        bo.cadastrar("Ana", "ana@email.com", "123456");

        EmailUtilizadoException erro = assertThrows(EmailUtilizadoException.class,
                () -> bo.cadastrar("Outra Ana", "ANA@email.com", "654321"));

        assertNotNull(erro);
    }

    @Test
    void nomeVazioDeveSerRecusado() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.cadastrar("   ", "ana@email.com", "123456"));

        assertEquals("Informe o nome.", erro.getMessage());
    }

    @Test
    void emailInvalidoDeveSerRecusado() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.cadastrar("Ana", "ana.email.com", "123456"));

        assertNotNull(erro);
    }

    @Test
    void senhaCurtaDeveSerRecusada() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.cadastrar("Ana", "ana@email.com", "123"));

        assertNotNull(erro);
    }

    @Test
    void loginComDadosCorretosDeveDevolverOUsuario() throws CutucaException {
        bo.cadastrar("Ana", "ana@email.com", "123456");

        UsuarioVO logada = bo.autenticar("ana@email.com", "123456");

        assertEquals("Ana", logada.getNome());
    }

    @Test
    void loginComSenhaErradaDeveFalhar() throws CutucaException {
        bo.cadastrar("Ana", "ana@email.com", "123456");

        CredenciaisInvalidasException erro = assertThrows(CredenciaisInvalidasException.class,
                () -> bo.autenticar("ana@email.com", "errada"));

        assertEquals("E-mail ou senha inválidos.", erro.getMessage());
    }

    @Test
    void loginComEmailInexistenteDeveFalharComAMesmaMensagem() {
        CredenciaisInvalidasException erro = assertThrows(CredenciaisInvalidasException.class,
                () -> bo.autenticar("ninguem@email.com", "123456"));

        assertEquals("E-mail ou senha inválidos.", erro.getMessage());
    }

    @Test
    void definirDiasDescansoDeveGravarNoBanco() throws CutucaException {
        UsuarioVO ana = bo.cadastrar("Ana", "ana@email.com", "123456");

        bo.definirDiasDescanso(ana, Set.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY));

        UsuarioVO doBanco = new UsuarioDAO().buscarPorId(ana.getId()).orElseThrow();
        assertEquals(Set.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY), doBanco.getDiasDescanso());
    }

    @Test
    void semanaInteiraDeDescansoDeveSerRecusada() throws CutucaException {
        UsuarioVO ana = bo.cadastrar("Ana", "ana@email.com", "123456");

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.definirDiasDescanso(ana, EnumSet.allOf(DayOfWeek.class)));

        assertEquals("Escolha pelo menos um dia de treino na semana", erro.getMessage());
    }

    @Test
    void usuarioNaoSalvoNaoPodeDefinirDescanso() {
        UsuarioVO naoSalvo = new UsuarioVO("Bia", "bia@email.com", "1234");

        ValidacaoException erro = assertThrows(ValidacaoException.class,
            () -> bo.definirDiasDescanso(naoSalvo, Set.of(DayOfWeek.MONDAY)));

        assertNotNull(erro);
    }

    @Test
    void buscaDeveAcharPorParteDoNomeSemDiferenciarMaiusculas() throws CutucaException {
        UsuarioVO ana = bo.cadastrar("Ana", "ana@email.com", "123456");
        bo.cadastrar("Mariana", "mari@email.com", "123456");
        bo.cadastrar("Bruno", "bruno@email.com", "123456");
        UsuarioVO carla = bo.cadastrar("Carla", "carla@email.com", "123456");

        List<UsuarioVO> encontrados = bo.buscarUsuarios("ANA", carla);

        assertEquals(List.of("Ana", "Mariana"), encontrados.stream().map(UsuarioVO::getNome).toList());
        assertTrue(encontrados.contains(ana));
    }

    @Test
    void buscaDeveAcharPorEmail() throws CutucaException {
        bo.cadastrar("Bruno", "bruno@email.com", "123456");
        UsuarioVO carla = bo.cadastrar("Carla", "carla@email.com", "123456");

        assertEquals(1, bo.buscarUsuarios("bruno@", carla).size());
    }

    @Test
    void buscaNaoDeveTrazerQuemEstaBuscando() throws CutucaException {
        UsuarioVO ana = bo.cadastrar("Ana", "ana@email.com", "123456");

        assertTrue(bo.buscarUsuarios("ana", ana).isEmpty());
    }

    @Test
    void termoComMenosDe2LetrasDeveSerRecusado() throws CutucaException {
        UsuarioVO ana = bo.cadastrar("Ana", "ana@email.com", "123456");

        ValidacaoException erro = assertThrows(ValidacaoException.class,
            () -> bo.buscarUsuarios("a", ana));

        assertNotNull(erro);
    }
}
