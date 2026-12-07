package br.edu.proo.cutuca.vo;

import java.util.Objects;

public class AmizadeVO {

    private Long id;
    private final UsuarioVO usuario;
    private final UsuarioVO amigo;

    public AmizadeVO(UsuarioVO usuario, UsuarioVO amigo) {
        this(null, usuario, amigo);
    }

    public AmizadeVO(Long id, UsuarioVO usuario, UsuarioVO amigo) {
        this.id = id;
        this.usuario = Objects.requireNonNull(usuario, "usuário obrigatório");
        this.amigo = Objects.requireNonNull(amigo, "amigo obrigatório");
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UsuarioVO getUsuario() {
        return usuario;
    }

    public UsuarioVO getAmigo() {
        return amigo;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof AmizadeVO amizade)) {
            return false;
        }
        return id != null && id.equals(amizade.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "AmizadeVO{id=" + id + ", " + usuario.getNome() + " <-> " + amigo.getNome() + "}";
    }
}