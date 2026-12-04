package br.edu.proo.orkutfit.exception;

public class SemConexaoException extends OrkutfitException {

    private static final long serialVersionUID = 1L;

    public SemConexaoException(String nomeAmigo) {
        super("Você e " + nomeAmigo + " não são amigos.");
    }
}