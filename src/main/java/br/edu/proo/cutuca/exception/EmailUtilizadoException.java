package br.edu.proo.cutuca.exception;

public class EmailUtilizadoException extends CutucaException {

    private static final long serialVersionUID = 1L;

    public EmailUtilizadoException(String email) {
        super("O e-mail " + email + " já está cadastrado.");
    }
}