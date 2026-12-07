package br.edu.proo.cutuca.vo;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class GrupoVO {

    private Long id;
    private String nome;
    private String descricao;
    private final Set<UsuarioVO> membros = new LinkedHashSet<>();

    public GrupoVO(String nome, String descricao) {
        this(null, nome, descricao);
    }

    public GrupoVO(Long id, String nome, String descricao) {
        this.id = id;
        setNome(nome);
        setDescricao(descricao);
    }

    public boolean adicionarMembro(UsuarioVO usuario) {
        return membros.add(Objects.requireNonNull(usuario, "usuário obrigatório"));
    }

    public boolean removerMembro(UsuarioVO usuario) {
        return membros.remove(usuario);
    }

    public boolean ehMembro(UsuarioVO usuario) {
        return membros.contains(usuario);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        this.nome = Objects.requireNonNull(nome, "nome obrigatório").trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public final void setDescricao(String descricao) {
        this.descricao = descricao == null ? "" : descricao.trim();
    }

    public Set<UsuarioVO> getMembros() {
        return Collections.unmodifiableSet(membros);
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof GrupoVO grupo)) {
            return false;
        }
        return id != null && id.equals(grupo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "GrupoVO{id=" + id + ", nome='" + nome + "', membros=" + membros.size() + "}";
    }
}