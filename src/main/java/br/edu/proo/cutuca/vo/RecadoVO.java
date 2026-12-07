package br.edu.proo.cutuca.vo;

import java.time.LocalDateTime;
import java.util.Objects;

public class RecadoVO extends PublicacaoVO {

    private final UsuarioVO destinatario;

    public RecadoVO(UsuarioVO autor, UsuarioVO destinatario, String texto, LocalDateTime dataHora) {
        this(null, autor, destinatario, texto, dataHora);
    }

    public RecadoVO(Long id, UsuarioVO autor, UsuarioVO destinatario, String texto, LocalDateTime dataHora) {
        super(id, autor, texto, dataHora);
        this.destinatario = Objects.requireNonNull(destinatario, "destinatário obrigatório");
    }

    public UsuarioVO getDestinatario() {
        return destinatario;
    }

    @Override
    public String formatar() {
        return dataHoraFormatada() + " | " + getAutor().getNome()
                + " deixou um recado para " + destinatario.getNome() + ": " + getTexto();
    }
}