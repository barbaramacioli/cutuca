package br.edu.proo.orkutfit.exception;

public class AmigoJaFezCheckInException extends OrkutfitException {

    private static final long serialVersionUID = 1L;

    public AmigoJaFezCheckInException(String nomeAmigo) {
        super(nomeAmigo + " já fez check-in hoje. Nada de cobrança!");
    }
}