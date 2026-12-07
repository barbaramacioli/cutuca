package br.edu.proo.cutuca.bo.regra;

import java.time.LocalDate;

import br.edu.proo.cutuca.dao.CheckInDAO;
import br.edu.proo.cutuca.exception.AmigoJaFezCheckInException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class RegraAmigoSemCheckIn implements RegraDeRecado {

    private final CheckInDAO checkInDAO;

    public RegraAmigoSemCheckIn() {
        this(new CheckInDAO());
    }

    public RegraAmigoSemCheckIn(CheckInDAO checkInDAO) {
        this.checkInDAO = checkInDAO;
    }

    @Override
    public void validar(UsuarioVO autor, UsuarioVO destinatario, LocalDate data)
            throws AmigoJaFezCheckInException, PersistenciaException {

        if (checkInDAO.existeCheckIn(destinatario.getId(), data)) {
            throw new AmigoJaFezCheckInException(destinatario.getNome());
        }
    }
}