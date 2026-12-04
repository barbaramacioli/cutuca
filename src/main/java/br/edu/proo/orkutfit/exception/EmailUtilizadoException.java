package br.edu.proo.orkutfit.exception;

public class EmailUtilizadoException extends OrkutfitException {

    private static final long serialVersionUID = 1L;

    public EmailUtilizadoException(String email) {
        super("O e-mail " + email + " já está cadastrado.");
    }
}