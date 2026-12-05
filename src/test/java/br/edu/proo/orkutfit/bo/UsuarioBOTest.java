package br.edu.proo.orkutfit.bo;

import java.io.IOException;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.proo.orkutfit.exception.CredenciaisInvalidasException;
import br.edu.proo.orkutfit.exception.EmailUtilizadoException;
import br.edu.proo.orkutfit.exception.OrkutfitException;
import br.edu.proo.orkutfit.exception.ValidacaoException;
import br.edu.proo.orkutfit.util.BancoTeste;
import br.edu.proo.orkutfit.vo.OrkuteiroVO;

class UsuarioBOTest {

    private UsuarioBO bo;

    @BeforeEach
    void prepararBanco() throws SQLException, IOException {
        BancoTeste.recriarTabelas();
        bo = new UsuarioBO();
    }

    @Test
    void cadastroValidoDeveGerarIdESalvarSoOHashDaSenha() throws OrkutfitException {
        OrkuteiroVO ana = bo.cadastrar("Ana", "ana@email.com", "123456");

        assertNotNull(ana.getId());
        assertNotEquals("123456", ana.getSenhaHash());
    }

    @Test
    void emailRepetidoDeveSerRecusadoMesmoComMaiusculas() throws OrkutfitException {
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
    void loginComDadosCorretosDeveDevolverOUsuario() throws OrkutfitException {
        bo.cadastrar("Ana", "ana@email.com", "123456");

        OrkuteiroVO logada = bo.autenticar("ana@email.com", "123456");

        assertEquals("Ana", logada.getNome());
    }

    @Test
    void loginComSenhaErradaDeveFalhar() throws OrkutfitException {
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
}