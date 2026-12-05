package br.edu.proo.orkutfit.bo;

import java.util.regex.Pattern;

import br.edu.proo.orkutfit.dao.UsuarioDAO;
import br.edu.proo.orkutfit.exception.CredenciaisInvalidasException;
import br.edu.proo.orkutfit.exception.EmailUtilizadoException;
import br.edu.proo.orkutfit.exception.PersistenciaException;
import br.edu.proo.orkutfit.exception.ValidacaoException;
import br.edu.proo.orkutfit.util.SenhaUtil;
import br.edu.proo.orkutfit.vo.OrkuteiroVO;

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

    public OrkuteiroVO cadastrar(String nome, String email, String senha)
            throws ValidacaoException, EmailUtilizadoException, PersistenciaException {
        validarNome(nome);
        validarEmail(email);
        validarSenha(senha);

        if (usuarioDAO.buscarPorEmail(email).isPresent()) {
            throw new EmailUtilizadoException(email.trim().toLowerCase());
        }

        OrkuteiroVO novo = new OrkuteiroVO(nome, email, SenhaUtil.gerarHash(senha));
        return usuarioDAO.inserir(novo);
    }

    public OrkuteiroVO autenticar(String email, String senha)
            throws CredenciaisInvalidasException, PersistenciaException {
        if (estaVazio(email) || estaVazio(senha)) {
            throw new CredenciaisInvalidasException();
        }

        OrkuteiroVO usuario = usuarioDAO.buscarPorEmail(email)
                .orElseThrow(CredenciaisInvalidasException::new);

        if (!SenhaUtil.confere(senha, usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException();
        }
        return usuario;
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
