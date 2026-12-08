package br.edu.proo.cutuca.bo.regra;

import java.io.IOException;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.proo.cutuca.dao.AmizadeDAO;
import br.edu.proo.cutuca.dao.CheckInDAO;
import br.edu.proo.cutuca.dao.UsuarioDAO;
import br.edu.proo.cutuca.exception.AmigoEmDiaDeDescansoException;
import br.edu.proo.cutuca.exception.AmigoJaFezCheckInException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.SemConexaoException;
import br.edu.proo.cutuca.util.BancoTeste;
import br.edu.proo.cutuca.vo.AmizadeVO;
import br.edu.proo.cutuca.vo.CheckInVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

class RegrasDeRecadoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 11, 15);

    private UsuarioVO ana;
    private UsuarioVO bruno;
    private UsuarioVO carla;
    private CheckInDAO checkInDAO;

    private RegraDeRecado somenteAmigos;
    private RegraDeRecado amigoSemCheckIn;

    @BeforeEach
    @SuppressWarnings("unused") // chamado pelo JUnit antes de cada teste
    void prepararBanco() throws SQLException, IOException, PersistenciaException {
        BancoTeste.recriarTabelas();

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        ana = usuarioDAO.inserir(new UsuarioVO("Ana", "ana@email.com", "hash"));
        bruno = usuarioDAO.inserir(new UsuarioVO("Bruno", "bruno@email.com", "hash"));
        carla = usuarioDAO.inserir(new UsuarioVO("Carla", "carla@email.com", "hash"));

        AmizadeDAO amizadeDAO = new AmizadeDAO();
        amizadeDAO.inserir(new AmizadeVO(ana, bruno));
        checkInDAO = new CheckInDAO();

        somenteAmigos = new RegraSomenteAmigos(amizadeDAO);
        amigoSemCheckIn = new RegraAmigoSemCheckIn(checkInDAO);
    }

    private void checkInDoBruno(LocalDate dia) throws PersistenciaException {
        checkInDAO.inserir(new CheckInVO(null, bruno, dia, LocalTime.of(7, 0)));
    }

    @Test
    void somenteAmigosDevePassarParaAmigos() {
        assertDoesNotThrow(() -> somenteAmigos.validar(ana, bruno, HOJE));
    }

    @Test
    void somenteAmigosDeveBarrarQuemNaoEAmigo() {
        SemConexaoException erro = assertThrows(SemConexaoException.class,
                () -> somenteAmigos.validar(ana, carla, HOJE));

        assertEquals("Você e Carla não são amigos.", erro.getMessage());
    }

    @Test
    void semCheckInDevePassarSeOAmigoNaoTreinouNoDia() {
        assertDoesNotThrow(() -> amigoSemCheckIn.validar(ana, bruno, HOJE));
    }

    @Test
    void semCheckInDeveBarrarSeOAmigoJaTreinouNoDia() throws PersistenciaException {
        checkInDoBruno(HOJE);

        AmigoJaFezCheckInException erro = assertThrows(AmigoJaFezCheckInException.class,
                () -> amigoSemCheckIn.validar(ana, bruno, HOJE));
        assertEquals(AmigoJaFezCheckInException.class, erro.getClass());
    }

    @Test
    void semCheckInDeveOlharSoODiaInformado() throws PersistenciaException {
        checkInDoBruno(HOJE.minusDays(1));

        assertDoesNotThrow(() -> amigoSemCheckIn.validar(ana, bruno, HOJE));
    }

    @Test
    void listaDeRegrasDeveBarrarNaPrimeiraRegraQueFalhar() throws PersistenciaException {
        checkInDoBruno(HOJE);
        List<RegraDeRecado> regras = List.of(somenteAmigos, amigoSemCheckIn);

        AmigoJaFezCheckInException erro = assertThrows(AmigoJaFezCheckInException.class, () -> {
            for (RegraDeRecado regra : regras) {
                regra.validar(ana, bruno, HOJE);
            }
        });
        assertEquals(AmigoJaFezCheckInException.class, erro.getClass());
    }

    @Test
    void diaDeDescansoDeveBarrarACobranca() throws PersistenciaException {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        bruno.setDiasDescanso(Set.of(DayOfWeek.SUNDAY));
        usuarioDAO.atualizar(bruno);
        RegraDeRecado descanso = new RegraDiaDeDescanso(usuarioDAO);

        AmigoEmDiaDeDescansoException erro = assertThrows(AmigoEmDiaDeDescansoException.class,
                () -> descanso.validar(ana, bruno, HOJE));

        assertEquals("Hoje é dia de descanso de Bruno. Deixe a pessoa descansar!", erro.getMessage());
    }

    @Test
    void foraDoDiaDeDescansoACobrancaPassa() throws PersistenciaException {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        bruno.setDiasDescanso(Set.of(DayOfWeek.SUNDAY));
        usuarioDAO.atualizar(bruno);
        RegraDeRecado descanso = new RegraDiaDeDescanso(usuarioDAO);

        assertDoesNotThrow(() -> descanso.validar(ana, bruno, HOJE.minusDays(1)));
    }
}