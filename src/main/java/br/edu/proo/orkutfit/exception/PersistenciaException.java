package br.edu.proo.orkutfit.exception;

public class PersistenciaException extends OrkutfitException {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}