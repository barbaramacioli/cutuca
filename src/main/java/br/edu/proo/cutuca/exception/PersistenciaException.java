package br.edu.proo.cutuca.exception;

public class PersistenciaException extends CutucaException {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}