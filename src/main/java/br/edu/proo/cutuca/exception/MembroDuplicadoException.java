package br.edu.proo.cutuca.exception;

public class MembroDuplicadoException extends CutucaException {

    private static final long serialVersionUID = 1L;

    public MembroDuplicadoException(String nomeGrupo) {
        super("Você já é membro do grupo " + nomeGrupo + ".");
    }
}