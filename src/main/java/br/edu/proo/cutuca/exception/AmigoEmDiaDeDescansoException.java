package br.edu.proo.cutuca.exception;

public class AmigoEmDiaDeDescansoException extends CutucaException {

    private static final long serialVersionUID = 1L;

    public AmigoEmDiaDeDescansoException(String nomeAmigo) {
        super("Hoje é dia de descanso de " + nomeAmigo + ". Deixe a pessoa descansar!");
    }
}