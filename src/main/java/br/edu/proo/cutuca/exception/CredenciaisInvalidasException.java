package br.edu.proo.cutuca.exception;

public class CredenciaisInvalidasException extends CutucaException {

    private static final long serialVersionUID = 1L;

    public CredenciaisInvalidasException() {
        super("E-mail ou senha inválidos.");
    }
}