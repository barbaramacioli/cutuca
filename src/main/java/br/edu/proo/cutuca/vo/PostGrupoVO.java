package br.edu.proo.cutuca.vo;

import java.time.LocalDateTime;
import java.util.Objects;

public class PostGrupoVO extends PublicacaoVO {

    private final GrupoVO grupo;

    public PostGrupoVO(UsuarioVO autor, GrupoVO grupo, String texto, LocalDateTime dataHora) {
        this(null, autor, grupo, texto, dataHora);
    }

    public PostGrupoVO(Long id, UsuarioVO autor, GrupoVO grupo, String texto, LocalDateTime dataHora) {
        super(id, autor, texto, dataHora);
        this.grupo = Objects.requireNonNull(grupo, "grupo obrigatório");
    }

    public GrupoVO getGrupo() {
        return grupo;
    }

    @Override
    public String formatar() {
        return dataHoraFormatada() + " | [" + grupo.getNome() + "] "
                + getAutor().getNome() + ": " + getTexto();
    }
}