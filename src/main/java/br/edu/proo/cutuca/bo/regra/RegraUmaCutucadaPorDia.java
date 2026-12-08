package br.edu.proo.cutuca.bo.regra;

import java.time.LocalDate;

import br.edu.proo.cutuca.dao.RecadoDAO;
import br.edu.proo.cutuca.exception.JaCutucouHojeException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class RegraUmaCutucadaPorDia implements RegraDeRecado {

    private final RecadoDAO recadoDAO;

    public RegraUmaCutucadaPorDia() {
        this(new RecadoDAO());
    }

    public RegraUmaCutucadaPorDia(RecadoDAO recadoDAO) {
        this.recadoDAO = recadoDAO;
    }

    @Override
    public void validar(UsuarioVO autor, UsuarioVO destinatario, LocalDate data)
            throws JaCutucouHojeException, PersistenciaException {

        if (recadoDAO.existeRecadoNoDia(autor.getId(), destinatario.getId(), data)) {
            throw new JaCutucouHojeException(destinatario.getNome());
        }
    }
}