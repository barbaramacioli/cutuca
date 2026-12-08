package br.edu.proo.cutuca.bo;

import br.edu.proo.cutuca.dao.CheckInDAO;
import br.edu.proo.cutuca.dao.GrupoDAO;
import br.edu.proo.cutuca.exception.MembroDuplicadoException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.vo.GrupoVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

import java.time.Clock;
import java.time.YearMonth;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GrupoBO {

    private static final int MAX_NOME = 100;
    private static final int MAX_DESCRICAO = 255;

    private final GrupoDAO grupoDAO;
    private final CheckInDAO checkInDAO;
    private final Clock relogio;

    public GrupoBO() {
        this(new GrupoDAO(), new CheckInDAO(), Clock.systemDefaultZone());
    }

    public GrupoBO(GrupoDAO grupoDAO, CheckInDAO checkInDAO, Clock relogio) {
        this.grupoDAO = grupoDAO;
        this.checkInDAO = checkInDAO;
        this.relogio = relogio;
    }

    public GrupoVO criar(UsuarioVO criador, String nome, String descricao)
            throws ValidacaoException, PersistenciaException {

        validarUsuario(criador);
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("Dê um nome ao grupo.");
        }
        if (nome.trim().length() > MAX_NOME) {
            throw new ValidacaoException("O nome do grupo pode ter no máximo " + MAX_NOME + " caracteres.");
        }
        if (descricao != null && descricao.trim().length() > MAX_DESCRICAO) {
            throw new ValidacaoException("A descrição pode ter no máximo " + MAX_DESCRICAO + " caracteres.");
        }
        if (grupoDAO.buscarPorNome(nome).isPresent()) {
            throw new ValidacaoException("Já existe um grupo chamado " + nome.trim() + ".");
        }

        GrupoVO grupo = grupoDAO.inserir(new GrupoVO(nome, descricao));
        grupoDAO.adicionarMembro(grupo.getId(), criador.getId());
        grupo.adicionarMembro(criador);
        return grupo;
    }

    public void entrar(UsuarioVO usuario, GrupoVO grupo)
            throws ValidacaoException, MembroDuplicadoException, PersistenciaException {

        validarUsuario(usuario);
        validarGrupo(grupo);
        if (grupoDAO.ehMembro(grupo.getId(), usuario.getId())) {
            throw new MembroDuplicadoException(grupo.getNome());
        }
        grupoDAO.adicionarMembro(grupo.getId(), usuario.getId());
        grupo.adicionarMembro(usuario);
    }

    public void sair(UsuarioVO usuario, GrupoVO grupo) throws ValidacaoException, PersistenciaException {
        validarUsuario(usuario);
        validarGrupo(grupo);
        if (!grupoDAO.ehMembro(grupo.getId(), usuario.getId())) {
            throw new ValidacaoException("Você não participa do grupo " + grupo.getNome() + ".");
        }
        grupoDAO.removerMembro(grupo.getId(), usuario.getId());
        grupo.removerMembro(usuario);

        boolean ficouVazio = grupoDAO.buscarPorId(grupo.getId())
                .map(atualizado -> atualizado.getMembros().isEmpty())
                .orElse(false);
        if (ficouVazio) {
            grupoDAO.excluir(grupo.getId());
        }
    }

    public List<GrupoVO> listarTodos() throws PersistenciaException {
        return grupoDAO.listarTodos();
    }

    public List<GrupoVO> listarMeusGrupos(UsuarioVO usuario) throws ValidacaoException, PersistenciaException {
        validarUsuario(usuario);
        return grupoDAO.listarPorMembro(usuario.getId());
    }

    public boolean ehMembro(UsuarioVO usuario, GrupoVO grupo) throws ValidacaoException, PersistenciaException {
        validarUsuario(usuario);
        validarGrupo(grupo);
        return grupoDAO.ehMembro(grupo.getId(), usuario.getId());
    }

    public Map<UsuarioVO, Integer> rankingDoMes(GrupoVO grupo, YearMonth mes)
            throws ValidacaoException, PersistenciaException {

        validarGrupo(grupo);
        if (mes == null) {
            throw new ValidacaoException("Escolha o mês do ranking.");
        }
        GrupoVO atualizado = grupoDAO.buscarPorId(grupo.getId())
                .orElseThrow(() -> new ValidacaoException("Grupo não encontrado."));

        Map<Long, Integer> totalPorUsuario = checkInDAO.contarNoMesPorUsuario(mes);

        Comparator<UsuarioVO> maisCheckInsPrimeiro = Comparator
                .comparing((UsuarioVO membro) -> totalPorUsuario.getOrDefault(membro.getId(), 0))
                .reversed()
                .thenComparing(UsuarioVO::getNome);

        Map<UsuarioVO, Integer> ranking = new LinkedHashMap<>();
        atualizado.getMembros().stream()
                .sorted(maisCheckInsPrimeiro)
                .forEach(membro -> ranking.put(membro, totalPorUsuario.getOrDefault(membro.getId(), 0)));

        return Collections.unmodifiableMap(ranking);
    }

    public Map<UsuarioVO, Integer> rankingDoMesAtual(GrupoVO grupo)
            throws ValidacaoException, PersistenciaException {
        return rankingDoMes(grupo, YearMonth.now(relogio));
    }

    private void validarUsuario(UsuarioVO usuario) throws ValidacaoException {
        if (usuario == null || usuario.getId() == null) {
            throw new ValidacaoException("Usuário não identificado.");
        }
    }

    private void validarGrupo(GrupoVO grupo) throws ValidacaoException {
        if (grupo == null || grupo.getId() == null) {
            throw new ValidacaoException("Grupo não identificado.");
        }
    }
}