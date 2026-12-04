package br.edu.proo.orkutfit.exception;

public class MembroDuplicadoException extends OrkutfitException {

    private static final long serialVersionUID = 1L;

    public MembroDuplicadoException(String nomeGrupo) {
        super("Você já é membro do grupo " + nomeGrupo + ".");
    }
}