package br.edu.proo.orkutfit.exception;

/**
 * exceção base do projeto. o código quem lança a subclasse que vai dizer qual regra foi quebrada
 */
public abstract class OrkutfitException extends Exception {

    private static final long serialVersionUID = 1L;

    protected OrkutfitException(String mensagem) {
        super(mensagem);
    }

    protected OrkutfitException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}