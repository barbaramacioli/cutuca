package br.edu.proo.cutuca.vo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class CheckInVO {

    private Long id;
    private final UsuarioVO usuario;
    private final LocalDate data;
    private final LocalTime hora;

    public CheckInVO(UsuarioVO usuario) {
        this(null, usuario, LocalDate.now(), LocalTime.now().truncatedTo(ChronoUnit.SECONDS));
    }

    public CheckInVO(Long id, UsuarioVO usuario, LocalDate data, LocalTime hora) {
        this.id = id;
        this.usuario = Objects.requireNonNull(usuario, "usuário obrigatório");
        this.data = Objects.requireNonNull(data, "data obrigatória");
        this.hora = Objects.requireNonNull(hora, "hora obrigatória");
    }

    public boolean ehDoDia(LocalDate dia) {
        return data.equals(dia);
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

    public LocalDate getData() {
        return data;
    }

    public LocalTime getHora() {
        return hora;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof CheckInVO checkIn)) {
            return false;
        }
        return id != null && id.equals(checkIn.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "CheckInVO{id=" + id + ", usuario=" + usuario.getNome()
                + ", data=" + data + ", hora=" + hora + "}";
    }
}
