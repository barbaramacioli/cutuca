package br.edu.proo.cutuca.vo;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class PublicacaoVOTest {

    private static final LocalDateTime MOMENTO = LocalDateTime.of(2026, 11, 15, 7, 30, 45, 123_000_000);

    private final UsuarioVO ana = new UsuarioVO("Ana", "ana@email.com", "hash");
    private final UsuarioVO bruno = new UsuarioVO("Bruno", "bruno@email.com", "hash");
    private final GrupoVO maromba = new GrupoVO("Maromba IFAL", "Treino depois da aula");

    @Test
    void recadoDeveFormatarComDestinatario() {
        RecadoVO recado = new RecadoVO(ana, bruno, "Cadê você?", MOMENTO);

        assertEquals("15/11/2026 07:30 | Ana deixou um recado para Bruno: Cadê você?", recado.formatar());
    }

    @Test
    void postDeveFormatarComNomeDoGrupo() {
        PostGrupoVO post = new PostGrupoVO(ana, maromba, "Bora treinar!", MOMENTO);

        assertEquals("15/11/2026 07:30 | [Maromba IFAL] Ana: Bora treinar!", post.formatar());
    }

    @Test
    void listaDePublicacoesDeveChamarOFormatarDeCadaTipo() {
        List<PublicacaoVO> mural = List.of(
                new RecadoVO(ana, bruno, "Cadê você?", MOMENTO),
                new PostGrupoVO(bruno, maromba, "Fui!", MOMENTO));

        List<String> linhas = mural.stream().map(PublicacaoVO::formatar).toList();

        assertTrue(linhas.get(0).contains("deixou um recado para Bruno"));
        assertTrue(linhas.get(1).contains("[Maromba IFAL]"));
    }

    @Test
    void recadoEPostComMesmoIdNaoSaoIguais() {
        RecadoVO recado = new RecadoVO(1L, ana, bruno, "Oi", MOMENTO);
        PostGrupoVO post = new PostGrupoVO(1L, ana, maromba, "Oi", MOMENTO);
        RecadoVO mesmoRecado = new RecadoVO(1L, ana, bruno, "Outro texto", MOMENTO);

        assertNotEquals(recado, post);
        assertEquals(recado, mesmoRecado);
    }

    @Test
    void dataHoraDeveSerGuardadaSemFracaoDeSegundo() {
        RecadoVO recado = new RecadoVO(ana, bruno, "Oi", MOMENTO);

        assertEquals(0, recado.getDataHora().getNano());
    }

    @Test
    void autorNuloDeveSerRecusadoPelaClasseMae() {
        NullPointerException excecao = assertThrows(
                NullPointerException.class, () -> new RecadoVO(null, bruno, "Oi", MOMENTO));
        assertEquals(NullPointerException.class, excecao.getClass());
    }

    @Test
    void grupoNaoDeveAceitarMembroRepetido() {
        UsuarioVO anaSalva = new UsuarioVO(1L, "Ana", "ana@email.com", "hash", MOMENTO.toLocalDate());
        UsuarioVO mesmaAna = new UsuarioVO(1L, "Ana", "ana@email.com", "hash", MOMENTO.toLocalDate());

        assertTrue(maromba.adicionarMembro(anaSalva));
        assertFalse(maromba.adicionarMembro(mesmaAna));
        assertEquals(1, maromba.getMembros().size());
    }
}