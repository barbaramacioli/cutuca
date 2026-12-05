package br.edu.proo.cutuca.exception;

public class CheckInDuplicadoException extends CutucaException {

    private static final long serialVersionUID = 1L;

    public CheckInDuplicadoException() {
        super("Você já fez check-in hoje.");
    }
}