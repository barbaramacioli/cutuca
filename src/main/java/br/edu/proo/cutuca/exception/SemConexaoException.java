package br.edu.proo.cutuca.exception;

public class SemConexaoException extends CutucaException {

    private static final long serialVersionUID = 1L;

    public SemConexaoException(String nomeAmigo) {
        super("Você e " + nomeAmigo + " não são amigos.");
    }
}