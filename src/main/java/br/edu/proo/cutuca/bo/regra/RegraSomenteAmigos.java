package br.edu.proo.cutuca.bo.regra;

import java.time.LocalDate;

import br.edu.proo.cutuca.dao.AmizadeDAO;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.SemConexaoException;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class RegraSomenteAmigos implements RegraDeRecado {

    private final AmizadeDAO amizadeDAO;

    public RegraSomenteAmigos() {
        this(new AmizadeDAO());
    }

    public RegraSomenteAmigos(AmizadeDAO amizadeDAO) {
        this.amizadeDAO = amizadeDAO;
    }

    @Override
    public void validar(UsuarioVO autor, UsuarioVO destinatario, LocalDate data)
            throws SemConexaoException, PersistenciaException {

        if (!amizadeDAO.saoAmigos(autor.getId(), destinatario.getId())) {
            throw new SemConexaoException(destinatario.getNome());
        }
    }
}