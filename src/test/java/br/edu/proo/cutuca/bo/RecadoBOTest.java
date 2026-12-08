package br.edu.proo.cutuca.bo;

import java.io.IOException;
import java.sql.SQLException;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.proo.cutuca.bo.regra.RegraAmigoSemCheckIn;
import br.edu.proo.cutuca.bo.regra.RegraDiaDeDescanso;
import br.edu.proo.cutuca.bo.regra.RegraSomenteAmigos;
import br.edu.proo.cutuca.dao.AmizadeDAO;
import br.edu.proo.cutuca.dao.CheckInDAO;
import br.edu.proo.cutuca.dao.RecadoDAO;
import br.edu.proo.cutuca.dao.UsuarioDAO;
import br.edu.proo.cutuca.exception.AmigoEmDiaDeDescansoException;
import br.edu.proo.cutuca.exception.AmigoJaFezCheckInException;
import br.edu.proo.cutuca.exception.CutucaException;
import br.edu.proo.cutuca.exception.SemConexaoException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.util.BancoTeste;
import br.edu.proo.cutuca.vo.AmizadeVO;
import br.edu.proo.cutuca.vo.CheckInVO;
import br.edu.proo.cutuca.vo.RecadoVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

class RecadoBOTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 11, 15);
    private static final LocalDateTime AGORA = LocalDateTime.of(HOJE, LocalTime.of(8, 0));
    private static final ZoneId FUSO = ZoneId.of("America/Maceio");

    private RecadoBO bo;
    private CheckInDAO checkInDAO;
    private UsuarioVO ana;
    private UsuarioVO bruno;
    private UsuarioVO carla;

    @BeforeEach
    @SuppressWarnings("unused")
    void prepararBanco() throws SQLException, IOException, CutucaException {
        BancoTeste.recriarTabelas();

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        ana = usuarioDAO.inserir(new UsuarioVO("Ana", "ana@email.com", "hash"));
        bruno = usuarioDAO.inserir(new UsuarioVO("Bruno", "bruno@email.com", "hash"));
        carla = usuarioDAO.inserir(new UsuarioVO("Carla", "carla@email.com", "hash"));

        AmizadeDAO amizadeDAO = new AmizadeDAO();
        amizadeDAO.inserir(new AmizadeVO(ana, bruno));
        checkInDAO = new CheckInDAO();

        Clock relogioParado = Clock.fixed(AGORA.atZone(FUSO).toInstant(), FUSO);
        bo = new RecadoBO(new RecadoDAO(),
                List.of(new RegraSomenteAmigos(amizadeDAO), new RegraAmigoSemCheckIn(checkInDAO)),
                relogioParado);
    }

    @Test
    void recadoParaAmigoSemCheckInDeveSerGravado() throws CutucaException {
        RecadoVO recado = bo.escreverRecado(ana, bruno, "  Cadê você?  ");

        assertNotNull(recado.getId());
        assertEquals("Cadê você?", recado.getTexto());
        assertEquals(AGORA, recado.getDataHora());
    }

    @Test
    void amigoQueJaFezCheckInHojeNaoPodeSerCobrado() throws CutucaException {
        checkInDAO.inserir(new CheckInVO(null, bruno, HOJE, LocalTime.of(6, 30)));

        AmigoJaFezCheckInException erro = assertThrows(AmigoJaFezCheckInException.class,
                () -> bo.escreverRecado(ana, bruno, "Cadê você?"));
        assertNotNull(erro);
    }

    @Test
    void quemNaoEAmigoNaoPodeDeixarRecado() {
        SemConexaoException erro = assertThrows(SemConexaoException.class,
                () -> bo.escreverRecado(ana, carla, "Oi!"));

        assertNotNull(erro);
    }

    @Test
    void textoVazioDeveSerRecusado() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.escreverRecado(ana, bruno, "   "));

        assertEquals("Escreva o recado.", erro.getMessage());
    }

    @Test
    void textoDe280CaracteresPassaMasDe281NaoPassa() throws CutucaException {
        assertNotNull(bo.escreverRecado(ana, bruno, "a".repeat(280)).getId());

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.escreverRecado(ana, bruno, "a".repeat(281)));
        assertNotNull(erro);
    }

    @Test
    void recadoNoProprioMuralDeveSerRecusado() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.escreverRecado(ana, ana, "Oi, eu!"));

        assertNotNull(erro);
    }

    @Test
    void podeCutucarDeveRefletirAsRegras() throws CutucaException {
        assertTrue(bo.podeCutucar(ana, bruno));
        assertFalse(bo.podeCutucar(ana, carla));

        checkInDAO.inserir(new CheckInVO(null, bruno, HOJE, LocalTime.of(6, 30)));

        assertFalse(bo.podeCutucar(ana, bruno));
    }

    @Test
    void listarMuralDeveTrazerSoOsRecadosDoUsuario() throws CutucaException {
        bo.escreverRecado(ana, bruno, "Primeiro");
        bo.escreverRecado(ana, bruno, "Segundo");
        bo.escreverRecado(bruno, ana, "Esse é da Ana");

        assertEquals(2, bo.listarMural(bruno).size());
        assertEquals(1, bo.listarMural(ana).size());
    }

    @Test
    void novaRegraNaListaMudaOResultadoSemMudarOBO() throws CutucaException {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        bruno.setDiasDescanso(Set.of(DayOfWeek.SUNDAY));
        usuarioDAO.atualizar(bruno);

        Clock relogio = Clock.fixed(AGORA.atZone(FUSO).toInstant(), FUSO);
        RecadoBO comDescanso = new RecadoBO(new RecadoDAO(),
                List.of(new RegraSomenteAmigos(new AmizadeDAO()),
                        new RegraAmigoSemCheckIn(checkInDAO),
                        new RegraDiaDeDescanso(usuarioDAO)),
                relogio);

        assertNotNull(bo.escreverRecado(ana, bruno, "Bora!").getId());
        AmigoEmDiaDeDescansoException erro = assertThrows(AmigoEmDiaDeDescansoException.class,
                () -> comDescanso.escreverRecado(ana, bruno, "Bora!"));
        assertNotNull(erro);
    }
}
