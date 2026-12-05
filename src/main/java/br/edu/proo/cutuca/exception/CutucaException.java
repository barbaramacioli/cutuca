package br.edu.proo.cutuca.exception;

/**
 * exceção base do projeto. o código quem lança a subclasse que vai dizer qual regra foi quebrada
 */
public abstract class CutucaException extends Exception {

    private static final long serialVersionUID = 1L;

    protected CutucaException(String mensagem) {
        super(mensagem);
    }

    protected CutucaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}