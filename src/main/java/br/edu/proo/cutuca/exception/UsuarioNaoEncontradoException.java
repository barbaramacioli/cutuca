package br.edu.proo.cutuca.exception;

public class UsuarioNaoEncontradoException extends CutucaException {

    private static final long serialVersionUID = 1L;

    public UsuarioNaoEncontradoException() {
        super("Usuário não encontrado.");
    }
}