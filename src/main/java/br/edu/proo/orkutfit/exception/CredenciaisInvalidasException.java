package br.edu.proo.orkutfit.exception;

public class CredenciaisInvalidasException extends OrkutfitException {

    private static final long serialVersionUID = 1L;

    public CredenciaisInvalidasException() {
        super("E-mail ou senha inválidos.");
    }
}