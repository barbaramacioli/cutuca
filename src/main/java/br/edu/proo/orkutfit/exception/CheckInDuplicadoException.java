package br.edu.proo.orkutfit.exception;

public class CheckInDuplicadoException extends OrkutfitException {

    private static final long serialVersionUID = 1L;

    public CheckInDuplicadoException() {
        super("Você já fez check-in hoje.");
    }
}