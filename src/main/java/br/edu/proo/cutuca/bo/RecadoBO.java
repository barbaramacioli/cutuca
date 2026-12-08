package br.edu.proo.cutuca.bo;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import br.edu.proo.cutuca.bo.regra.RegraAmigoSemCheckIn;
import br.edu.proo.cutuca.bo.regra.RegraDeRecado;
import br.edu.proo.cutuca.bo.regra.RegraDiaDeDescanso;
import br.edu.proo.cutuca.bo.regra.RegraSomenteAmigos;
import br.edu.proo.cutuca.bo.regra.RegraUmaCutucadaPorDia;
import br.edu.proo.cutuca.dao.RecadoDAO;
import br.edu.proo.cutuca.exception.CutucaException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.vo.RecadoVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class RecadoBO {

    private static final int TAMANHO_MAXIMO_TEXTO = 280;

    private final RecadoDAO recadoDAO;
    private final List<RegraDeRecado> regras;
    private final Clock relogio;

    public RecadoBO() {
        this(new RecadoDAO(),
                List.of(new RegraSomenteAmigos(), new RegraAmigoSemCheckIn(), new RegraDiaDeDescanso(), new RegraUmaCutucadaPorDia()),
                Clock.systemDefaultZone());
    }

    public RecadoBO(RecadoDAO recadoDAO, List<RegraDeRecado> regras, Clock relogio) {
        this.recadoDAO = recadoDAO;
        this.regras = List.copyOf(regras);
        this.relogio = relogio;
    }

    public RecadoVO escreverRecado(UsuarioVO autor, UsuarioVO destinatario, String texto)
            throws CutucaException {

        validarUsuarios(autor, destinatario);
        String textoLimpo = validarTexto(texto);
        aplicarRegras(autor, destinatario);

        RecadoVO recado = new RecadoVO(autor, destinatario, textoLimpo, LocalDateTime.now(relogio));
        return recadoDAO.inserir(recado);
    }

    public Optional<String> motivoParaNaoCutucar(UsuarioVO autor, UsuarioVO destinatario)
            throws PersistenciaException {
        try {
            validarUsuarios(autor, destinatario);
            aplicarRegras(autor, destinatario);
            return Optional.empty();
        } catch (PersistenciaException e) {
            throw e;
        } catch (CutucaException e) {
            return Optional.of(e.getMessage());
        }
    }

    public boolean podeCutucar(UsuarioVO autor, UsuarioVO destinatario) throws PersistenciaException {
        return motivoParaNaoCutucar(autor, destinatario).isEmpty();
    }

    public List<RecadoVO> listarMural(UsuarioVO usuario) throws ValidacaoException, PersistenciaException {
        validarUsuario(usuario);
        return recadoDAO.listarPorMural(usuario.getId());
    }

    private void aplicarRegras(UsuarioVO autor, UsuarioVO destinatario) throws CutucaException {
        LocalDate hoje = LocalDate.now(relogio);
        for (RegraDeRecado regra : regras) {
            regra.validar(autor, destinatario, hoje);
        }
    }

    private void validarUsuarios(UsuarioVO autor, UsuarioVO destinatario) throws ValidacaoException {
        validarUsuario(autor);
        validarUsuario(destinatario);
        if (autor.equals(destinatario)) {
            throw new ValidacaoException("Você não pode deixar recado no seu próprio mural.");
        }
    }

    private void validarUsuario(UsuarioVO usuario) throws ValidacaoException {
        if (usuario == null || usuario.getId() == null) {
            throw new ValidacaoException("Usuário não identificado.");
        }
    }

    private String validarTexto(String texto) throws ValidacaoException {
        if (texto == null || texto.isBlank()) {
            throw new ValidacaoException("Escreva o recado.");
        }
        String limpo = texto.trim();
        if (limpo.length() > TAMANHO_MAXIMO_TEXTO) {
            throw new ValidacaoException("O recado pode ter no máximo " + TAMANHO_MAXIMO_TEXTO + " caracteres.");
        }
        return limpo;
    }
}
