package br.edu.proo.cutuca.bo.regra;

import java.time.LocalDate;

import br.edu.proo.cutuca.exception.CutucaException;
import br.edu.proo.cutuca.vo.UsuarioVO;

public interface RegraDeRecado {
    void validar(UsuarioVO autor, UsuarioVO destinatario, LocalDate data) throws CutucaException;
}