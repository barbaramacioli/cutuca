package br.edu.proo.cutuca.bo;

import java.time.DayOfWeek;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import br.edu.proo.cutuca.dao.UsuarioDAO;
import br.edu.proo.cutuca.exception.CredenciaisInvalidasException;
import br.edu.proo.cutuca.exception.EmailUtilizadoException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.util.SenhaUtil;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class UsuarioBO {

    private static final int TAMANHO_MAXIMO_NOME = 100;
    private static final int TAMANHO_MAXIMO_EMAIL = 150;
    private static final int TAMANHO_MINIMO_SENHA = 6;
    private static final Pattern FORMATO_EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final UsuarioDAO usuarioDAO;

    public UsuarioBO() {
        this(new UsuarioDAO());
    }

    public UsuarioBO(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public UsuarioVO cadastrar(String nome, String email, String senha)
            throws ValidacaoException, EmailUtilizadoException, PersistenciaException {
        validarNome(nome);
        validarEmail(email);
        validarSenha(senha);

        if (usuarioDAO.buscarPorEmail(email).isPresent()) {
            throw new EmailUtilizadoException(email.trim().toLowerCase());
        }

        UsuarioVO novo = new UsuarioVO(nome, email, SenhaUtil.gerarHash(senha));
        return usuarioDAO.inserir(novo);
    }

    public UsuarioVO autenticar(String email, String senha)
            throws CredenciaisInvalidasException, PersistenciaException {
        if (estaVazio(email) || estaVazio(senha)) {
            throw new CredenciaisInvalidasException();
        }

        UsuarioVO usuario = usuarioDAO.buscarPorEmail(email)
                .orElseThrow(CredenciaisInvalidasException::new);

        if (!SenhaUtil.confere(senha, usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException();
        }
        return usuario;
    }

    public void definirDiasDescanso(UsuarioVO usuario, Set<DayOfWeek> dias) throws ValidacaoException, PersistenciaException {
        if (usuario == null || usuario.getId() == null) {
            throw new ValidacaoException("Usuário não encontrado");
        }

        if (dias == null) {
            throw new ValidacaoException("Informe os dias de descanso");
        }

        if (dias.size() == DayOfWeek.values().length) {
            throw new ValidacaoException("Escolha pelo menos um dia de treino na semana");
        }

        Set<DayOfWeek> anteriores = EnumSet.noneOf(DayOfWeek.class);

        anteriores.addAll(usuario.getDiasDescanso());

        usuario.setDiasDescanso(dias);

        try {
            usuarioDAO.atualizar(usuario);
        } catch (PersistenciaException e) {
            usuario.setDiasDescanso(anteriores);
            throw e;
        }
    }

    public List<UsuarioVO> buscarUsuarios(String termo, UsuarioVO quemBusca)
            throws ValidacaoException, PersistenciaException {

        if (termo == null || termo.trim().length() < 2) {
            throw new ValidacaoException("Digite pelo menos 2 letras para buscar.");
        }
        return usuarioDAO.buscarPorNomeOuEmail(termo).stream()
                .filter(u -> !u.equals(quemBusca))
                .toList();
    }

    private void validarNome(String nome) throws ValidacaoException {
        if (estaVazio(nome)) {
            throw new ValidacaoException("Informe o nome.");
        }
        if (nome.trim().length() > TAMANHO_MAXIMO_NOME) {
            throw new ValidacaoException("O nome pode ter no máximo " + TAMANHO_MAXIMO_NOME + " caracteres.");
        }
    }

    private void validarEmail(String email) throws ValidacaoException {
        if (estaVazio(email)) {
            throw new ValidacaoException("Informe o e-mail.");
        }
        String limpo = email.trim();
        if (limpo.length() > TAMANHO_MAXIMO_EMAIL || !FORMATO_EMAIL.matcher(limpo).matches()) {
            throw new ValidacaoException("E-mail inválido.");
        }
    }

    private void validarSenha(String senha) throws ValidacaoException {
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new ValidacaoException("A senha deve ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
    }

    private boolean estaVazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
