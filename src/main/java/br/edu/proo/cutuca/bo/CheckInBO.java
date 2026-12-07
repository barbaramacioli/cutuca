package br.edu.proo.cutuca.bo;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;

import br.edu.proo.cutuca.dao.CheckInDAO;
import br.edu.proo.cutuca.exception.CheckInDuplicadoException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.vo.CheckInVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class CheckInBO {

    private final CheckInDAO checkInDAO;
    private final Clock relogio;

    public CheckInBO() {
        this(new CheckInDAO(), Clock.systemDefaultZone());
    }

    public CheckInBO(CheckInDAO checkInDAO, Clock relogio) {
        this.checkInDAO = checkInDAO;
        this.relogio = relogio;
    }

    public CheckInVO fazerCheckIn(UsuarioVO usuario)
            throws ValidacaoException, CheckInDuplicadoException, PersistenciaException {

        return fazerCheckIn(usuario, hoje());
    }

    public CheckInVO fazerCheckIn(UsuarioVO usuario, LocalDate data)
            throws ValidacaoException, CheckInDuplicadoException, PersistenciaException {

        validarUsuario(usuario);
        validarData(data);

        if (checkInDAO.existeCheckIn(usuario.getId(), data)) {
            throw new CheckInDuplicadoException();
        }

        LocalTime hora = LocalTime.now(relogio).truncatedTo(ChronoUnit.SECONDS);
        return checkInDAO.inserir(new CheckInVO(null, usuario, data, hora));
    }

    public boolean fezCheckInHoje(UsuarioVO usuario) throws ValidacaoException, PersistenciaException {
        validarUsuario(usuario);
        return checkInDAO.existeCheckIn(usuario.getId(), hoje());
    }

    public int totalNoMes(UsuarioVO usuario, YearMonth mes) throws ValidacaoException, PersistenciaException {
        validarUsuario(usuario);
        return checkInDAO.contarNoMes(usuario.getId(), mes);
    }

    public int totalNoMesAtual(UsuarioVO usuario) throws ValidacaoException, PersistenciaException {
        return totalNoMes(usuario, YearMonth.now(relogio));
    }

    public List<CheckInVO> historico(UsuarioVO usuario) throws ValidacaoException, PersistenciaException {
        validarUsuario(usuario);
        return checkInDAO.listarPorUsuario(usuario.getId());
    }

    private void validarUsuario(UsuarioVO usuario) throws ValidacaoException {
        if (usuario == null || usuario.getId() == null) {
            throw new ValidacaoException("Usuário não identificado. Faça login novamente.");
        }
    }

    private void validarData(LocalDate data) throws ValidacaoException {
        if (data == null) {
            throw new ValidacaoException("Informe a data do check-in.");
        }
        if (data.isAfter(hoje())) {
            throw new ValidacaoException("Não é possível fazer check-in em data futura.");
        }
    }

    private LocalDate hoje() {
        return LocalDate.now(relogio);
    }
}