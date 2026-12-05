package br.edu.proo.cutuca.exception;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.Test;

class ExcecoesTest {

    @Test
    void mensagemDeveSerMontadaPeloConstrutor() {
        EmailUtilizadoException excecao = new EmailUtilizadoException("ana@email.com");

        assertEquals("O e-mail ana@email.com já está cadastrado.", excecao.getMessage());
    }

    @Test
    void todasDevemSerCapturadasComoCutucaException() {
        CutucaException excecao = new CheckInDuplicadoException();

        CutucaException excecaoCapturada = assertInstanceOf(CutucaException.class, excecao);
        assertEquals("Você já fez check-in hoje.", excecaoCapturada.getMessage());
    }

    @Test
    void persistenciaDeveGuardarACausaOriginal() {
        SQLException erroBanco = new SQLException("tabela não existe");
        PersistenciaException excecao = new PersistenciaException("Erro ao salvar usuário", erroBanco);

        assertSame(erroBanco, excecao.getCause());
    }
}