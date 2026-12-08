package br.edu.proo.cutuca.bo;

import br.edu.proo.cutuca.dao.CheckInDAO;
import br.edu.proo.cutuca.dao.GrupoDAO;
import br.edu.proo.cutuca.dao.PostGrupoDAO;
import br.edu.proo.cutuca.dao.UsuarioDAO;
import br.edu.proo.cutuca.exception.CutucaException;
import br.edu.proo.cutuca.exception.MembroDuplicadoException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.util.BancoTeste;
import br.edu.proo.cutuca.vo.CheckInVO;
import br.edu.proo.cutuca.vo.GrupoVO;
import br.edu.proo.cutuca.vo.PostGrupoVO;
import br.edu.proo.cutuca.vo.UsuarioVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrupoBOTest {

    private GrupoDAO grupoDAO;
    private GrupoBO bo;
    private UsuarioVO ana;
    private UsuarioVO bruno;
    private static final Clock NOV_2026 = Clock.fixed(Instant.parse("2026-11-15T12:00:00Z"), ZoneId.of("America/Maceio"));
    private CheckInDAO checkInDAO;
    private UsuarioVO carla;

    @BeforeEach
    @SuppressWarnings("unused")
    void prepararBanco() throws SQLException, IOException, PersistenciaException {
        BancoTeste.recriarTabelas();
        grupoDAO = new GrupoDAO();
        checkInDAO = new CheckInDAO();
        bo = new GrupoBO(grupoDAO, new PostGrupoDAO(), checkInDAO, NOV_2026);

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        ana = usuarioDAO.inserir(new UsuarioVO("Ana", "ana@email.com", "hash"));
        bruno = usuarioDAO.inserir(new UsuarioVO("Bruno", "bruno@email.com", "hash"));
        carla = usuarioDAO.inserir(new UsuarioVO("Carla", "carla@email.com", "hash"));
    }

    @Test
    void criarDeveColocarOCriadorComoMembro() throws CutucaException {
        GrupoVO grupo = bo.criar(ana, "Corrida", "Corridas de domingo");

        assertTrue(grupo.ehMembro(ana));
        assertTrue(grupoDAO.ehMembro(grupo.getId(), ana.getId()));
    }

    @Test
    void nomeEmBrancoDeveSerRecusado() {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.criar(ana, "   ", null));

        assertEquals("Dê um nome ao grupo.", erro.getMessage());
    }

    @Test
    void nomeRepetidoDeveSerRecusadoComMensagemClara() throws CutucaException {
        bo.criar(ana, "Corrida", null);

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.criar(bruno, "Corrida", null));

        assertEquals("Já existe um grupo chamado Corrida.", erro.getMessage());
    }

    @Test
    void entrarDeveTornarMembro() throws CutucaException {
        GrupoVO grupo = bo.criar(ana, "Corrida", null);

        bo.entrar(bruno, grupo);

        assertTrue(bo.ehMembro(bruno, grupo));
        assertEquals(2, grupo.getMembros().size());
    }

    @Test
    void entrarDuasVezesDeveLancarMembroDuplicado() throws CutucaException {
        GrupoVO grupo = bo.criar(ana, "Corrida", null);

        MembroDuplicadoException erro = assertThrows(MembroDuplicadoException.class,
                () -> bo.entrar(ana, grupo));

        assertEquals("Você já é membro do grupo Corrida.", erro.getMessage());
    }

    @Test
    void sairDeGrupoQueNaoParticipaDeveSerRecusado() throws CutucaException {
        GrupoVO grupo = bo.criar(ana, "Corrida", null);

        assertThrows(ValidacaoException.class, () -> bo.sair(bruno, grupo));
    }

    @Test
    void sairDeveTirarSoQuemSaiEManterOGrupo() throws CutucaException {
        GrupoVO grupo = bo.criar(ana, "Corrida", null);
        bo.entrar(bruno, grupo);

        bo.sair(ana, grupo);

        assertFalse(bo.ehMembro(ana, grupo));
        assertTrue(grupoDAO.buscarPorId(grupo.getId()).isPresent());
    }

    @Test
    void ultimoMembroASairDeveApagarOGrupo() throws CutucaException {
        GrupoVO grupo = bo.criar(ana, "Corrida", null);

        bo.sair(ana, grupo);

        assertTrue(grupoDAO.buscarPorId(grupo.getId()).isEmpty());
    }

    @Test
    void listarMeusGruposDeveTrazerSoOsDaPessoa() throws CutucaException {
        bo.criar(ana, "Corrida", null);
        bo.criar(bruno, "Yoga", null);

        List<GrupoVO> gruposDaAna = bo.listarMeusGrupos(ana);

        assertEquals(List.of("Corrida"), gruposDaAna.stream().map(GrupoVO::getNome).toList());
        assertEquals(2, bo.listarTodos().size());
    }

    private void treinou(UsuarioVO usuario, YearMonth mes, int... dias) throws PersistenciaException {
        for (int dia : dias) {
            checkInDAO.inserir(new CheckInVO(null, usuario, mes.atDay(dia), LocalTime.of(7, 0)));
        }
    }

    @Test
    void rankingDeveOrdenarDeQuemTreinouMaisParaQuemTreinouMenos() throws CutucaException {
        YearMonth novembro = YearMonth.of(2026, 11);
        GrupoVO grupo = bo.criar(ana, "Corrida", null);
        bo.entrar(bruno, grupo);
        bo.entrar(carla, grupo);
        treinou(ana, novembro, 1, 2);
        treinou(bruno, novembro, 1, 2, 3);

        Map<UsuarioVO, Integer> ranking = bo.rankingDoMes(grupo, novembro);

        assertEquals(List.of("Bruno", "Ana", "Carla"), ranking.keySet().stream().map(UsuarioVO::getNome).toList());
        assertEquals(3, ranking.get(bruno));
        assertEquals(2, ranking.get(ana));
        assertEquals(0, ranking.get(carla));
    }

    @Test
    void empateDeveSerDesfeitoPeloNome() throws CutucaException {
        YearMonth novembro = YearMonth.of(2026, 11);
        GrupoVO grupo = bo.criar(bruno, "Corrida", null);
        bo.entrar(ana, grupo);
        treinou(ana, novembro, 5);
        treinou(bruno, novembro, 5);

        Map<UsuarioVO, Integer> ranking = bo.rankingDoMes(grupo, novembro);

        assertEquals(List.of("Ana", "Bruno"), ranking.keySet().stream().map(UsuarioVO::getNome).toList());
    }

    @Test
    void rankingDeveContarSoOMesPedidoESoMembrosDoGrupo() throws CutucaException {
        YearMonth novembro = YearMonth.of(2026, 11);
        GrupoVO grupo = bo.criar(ana, "Corrida", null);
        treinou(ana, novembro, 1);
        treinou(ana, YearMonth.of(2026, 10), 1, 2, 3);
        treinou(carla, novembro, 1, 2);

        Map<UsuarioVO, Integer> ranking = bo.rankingDoMes(grupo, novembro);

        assertEquals(1, ranking.size());
        assertEquals(1, ranking.get(ana));
        assertFalse(ranking.containsKey(carla));
    }

    @Test
    void rankingDoMesAtualDeveUsarOMesDoRelogio() throws CutucaException {
        GrupoVO grupo = bo.criar(ana, "Corrida", null);
        treinou(ana, YearMonth.of(2026, 11), 10, 11);

        assertEquals(2, bo.rankingDoMesAtual(grupo).get(ana));
    }

    @Test
    void membroDevePublicarComTextoSemEspacosEHoraDoRelogio() throws CutucaException {
        GrupoVO grupo = bo.criar(ana, "Corrida", null);

        PostGrupoVO post = bo.publicar(ana, grupo, "  Bora correr!  ");

        assertEquals("Bora correr!", post.getTexto());
        assertEquals(LocalDateTime.now(NOV_2026).withNano(0), post.getDataHora());
        assertEquals(1, bo.listarMural(grupo).size());
    }

    @Test
    void quemNaoEMembroNaoPodePublicar() throws CutucaException {
        GrupoVO grupo = bo.criar(ana, "Corrida", null);

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> bo.publicar(bruno, grupo, "Oi!"));

        assertEquals("Só membros podem publicar no grupo Corrida.", erro.getMessage());
    }

    @Test
    void postVazioOuGrandeDemaisDeveSerRecusado() throws CutucaException {
        GrupoVO grupo = bo.criar(ana, "Corrida", null);

        assertThrows(ValidacaoException.class, () -> bo.publicar(ana, grupo, "   "));
        assertThrows(ValidacaoException.class, () -> bo.publicar(ana, grupo, "a".repeat(281)));
    }

    @Test
    void ultimoMembroASairDeveApagarTambemOsPosts() throws CutucaException {
        GrupoVO grupo = bo.criar(ana, "Corrida", null);
        PostGrupoVO post = bo.publicar(ana, grupo, "Tchau!");

        bo.sair(ana, grupo);

        assertTrue(new PostGrupoDAO().buscarPorId(post.getId()).isEmpty());
    }
}