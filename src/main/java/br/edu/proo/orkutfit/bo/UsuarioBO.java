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

        if (usuarioDAO.buscarPorEmail.isPresent()) {
            throw new EmailUtilizadoException(email.trim().toLowerCase());
        }

        OrkuteiroVO novo = new OrkuteiroVO(nome, email, SenhaUtil.gerarHash(senha));
        return usuarioDAO.inserir(novo);
    }
}
