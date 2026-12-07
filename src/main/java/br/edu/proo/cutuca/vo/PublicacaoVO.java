package br.edu.proo.cutuca.vo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public abstract class PublicacaoVO {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Long id;
    private final UsuarioVO autor;
    private final String texto;
    private final LocalDateTime dataHora;

    protected PublicacaoVO(Long id, UsuarioVO autor, String texto, LocalDateTime dataHora) {
        this.id = id;
        this.autor = Objects.requireNonNull(autor, "autor obrigatório");
        this.texto = Objects.requireNonNull(texto, "texto obrigatório");
        this.dataHora = Objects.requireNonNull(dataHora, "data e hora obrigatórias").truncatedTo(ChronoUnit.SECONDS);
    }

    public abstract String formatar();

    protected String dataHoraFormatada() {
        return dataHora.format(FORMATO);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UsuarioVO getAutor() {
        return autor;
    }

    public String getTexto() {
        return texto;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (outro == null || getClass() != outro.getClass()) {
            return false;
        }
        PublicacaoVO publicacao = (PublicacaoVO) outro;
        return id != null && id.equals(publicacao.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id + ", autor=" + autor.getNome() + "}";
    }
}