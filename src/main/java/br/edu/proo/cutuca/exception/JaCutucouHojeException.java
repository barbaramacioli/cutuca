package br.edu.proo.cutuca.exception;

public class JaCutucouHojeException extends CutucaException {

    private static final long serialVersionUID = 1L;

    public JaCutucouHojeException(String nomeAmigo) {
        super("Você já cutucou " + nomeAmigo + " hoje. Amanhã tem mais!");
    }
}