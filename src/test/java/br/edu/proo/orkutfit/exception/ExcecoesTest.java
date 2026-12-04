package br.edu.proo.orkutfit.exception;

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
    void todasDevemSerCapturadasComoOrkutfitException() {
        OrkutfitException excecao = new CheckInDuplicadoException();

        OrkutfitException excecaoCapturada = assertInstanceOf(OrkutfitException.class, excecao);
        assertEquals("Você já fez check-in hoje.", excecaoCapturada.getMessage());
    }

    @Test
    void persistenciaDeveGuardarACausaOriginal() {
        SQLException erroBanco = new SQLException("tabela não existe");
        PersistenciaException excecao = new PersistenciaException("Erro ao salvar usuário", erroBanco);

        assertSame(erroBanco, excecao.getCause());
    }
}