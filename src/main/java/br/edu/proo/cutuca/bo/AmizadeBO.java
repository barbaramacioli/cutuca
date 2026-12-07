package br.edu.proo.cutuca.bo;

import java.util.LinkedHashSet;
import java.util.Set;

import br.edu.proo.cutuca.dao.AmizadeDAO;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.SemConexaoException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.vo.AmizadeVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class AmizadeBO {

    private final AmizadeDAO amizadeDAO;

    public AmizadeBO() {
        this(new AmizadeDAO());
    }

    public AmizadeBO(AmizadeDAO amizadeDAO) {
        this.amizadeDAO = amizadeDAO;
    }

    public AmizadeVO adicionar(UsuarioVO usuario, UsuarioVO amigo)
            throws ValidacaoException, PersistenciaException {

        validarUsuario(usuario);
        validarUsuario(amigo);

        if (usuario.equals(amigo)) {
            throw new ValidacaoException("Você não pode adicionar a si mesmo.");
        }
        if (amizadeDAO.saoAmigos(usuario.getId(), amigo.getId())) {
            throw new ValidacaoException(amigo.getNome() + " já é seu amigo.");
        }

        return amizadeDAO.inserir(new AmizadeVO(usuario, amigo));
    }

    public void remover(UsuarioVO usuario, UsuarioVO amigo)
            throws ValidacaoException, SemConexaoException, PersistenciaException {

        validarUsuario(usuario);
        validarUsuario(amigo);

        if (!amizadeDAO.saoAmigos(usuario.getId(), amigo.getId())) {
            throw new SemConexaoException(amigo.getNome());
        }

        amizadeDAO.excluirAmizade(usuario.getId(), amigo.getId());
    }

    public Set<UsuarioVO> listarAmigos(UsuarioVO usuario) throws ValidacaoException, PersistenciaException {
        validarUsuario(usuario);
        return new LinkedHashSet<>(amizadeDAO.listarAmigos(usuario.getId()));
    }

    public boolean saoAmigos(UsuarioVO usuario, UsuarioVO outro) throws ValidacaoException, PersistenciaException {
        validarUsuario(usuario);
        validarUsuario(outro);
        return amizadeDAO.saoAmigos(usuario.getId(), outro.getId());
    }

    private void validarUsuario(UsuarioVO usuario) throws ValidacaoException {
        if (usuario == null || usuario.getId() == null) {
            throw new ValidacaoException("Usuário não identificado.");
        }
    }
}