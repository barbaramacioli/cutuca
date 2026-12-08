package br.edu.proo.cutuca.bo.regra;

import java.time.LocalDate;

import br.edu.proo.cutuca.dao.UsuarioDAO;
import br.edu.proo.cutuca.exception.AmigoEmDiaDeDescansoException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.UsuarioNaoEncontradoException;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class RegraDiaDeDescanso implements RegraDeRecado {

    private final UsuarioDAO usuarioDAO;

    public RegraDiaDeDescanso() {
        this(new UsuarioDAO());
    }

    public RegraDiaDeDescanso(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    public void validar(UsuarioVO autor, UsuarioVO destinatario, LocalDate data)
            throws AmigoEmDiaDeDescansoException, UsuarioNaoEncontradoException, PersistenciaException {

        UsuarioVO amigo = usuarioDAO.buscarPorId(destinatario.getId())
                .orElseThrow(UsuarioNaoEncontradoException::new);

        if (amigo.estaDeDescanso(data)) {
            throw new AmigoEmDiaDeDescansoException(amigo.getNome());
        }
    }
}