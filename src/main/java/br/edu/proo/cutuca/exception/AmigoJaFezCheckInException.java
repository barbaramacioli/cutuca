package br.edu.proo.cutuca.exception;

public class AmigoJaFezCheckInException extends CutucaException {

    private static final long serialVersionUID = 1L;

    public AmigoJaFezCheckInException(String nomeAmigo) {
        super(nomeAmigo + " já fez check-in hoje. Nada de cobrança!");
    }
}