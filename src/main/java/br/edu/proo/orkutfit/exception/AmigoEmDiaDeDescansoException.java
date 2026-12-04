package br.edu.proo.orkutfit.exception;

public class AmigoEmDiaDeDescansoException extends OrkutfitException {

    private static final long serialVersionUID = 1L;

    public AmigoEmDiaDeDescansoException(String nomeAmigo) {
        super("Hoje é dia de descanso de " + nomeAmigo + ". Deixe a pessoa descansar!");
    }
}