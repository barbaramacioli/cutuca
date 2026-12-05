package br.edu.proo.cutuca.util;

import java.util.Objects;
import java.util.Optional;

import br.edu.proo.cutuca.vo.UsuarioVO;

public final class Sessao {

    private static UsuarioVO usuarioLogado;

    private Sessao() {
    }

    public static void iniciar(UsuarioVO usuario) {
        usuarioLogado = Objects.requireNonNull(usuario, "usuário obrigatório");
    }

    public static Optional<UsuarioVO> getUsuarioLogado() {
        return Optional.ofNullable(usuarioLogado);
    }

    public static void encerrar() {
        usuarioLogado = null;
    }
}
