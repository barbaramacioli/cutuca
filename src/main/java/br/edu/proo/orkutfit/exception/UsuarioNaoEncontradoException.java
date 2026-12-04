package br.edu.proo.orkutfit.exception;

public class UsuarioNaoEncontradoException extends OrkutfitException {

    private static final long serialVersionUID = 1L;

    public UsuarioNaoEncontradoException() {
        super("Usuário não encontrado.");
    }
}