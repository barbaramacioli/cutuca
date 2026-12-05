package br.edu.proo.orkutfit.vo;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public class OrkuteiroVO {

    private Long id;
    private String nome;
    private String email;
    private String senhaHash;
    private final LocalDate dataCadastro;
    private final Set<DayOfWeek> diasDescanso = EnumSet.noneOf(DayOfWeek.class);

    public OrkuteiroVO(String nome, String email, String senhaHash) {
        this(null, nome, email, senhaHash, LocalDate.now());
    }

    public OrkuteiroVO(Long id, String nome, String email, String senhaHash, LocalDate dataCadastro) {
        this.id = id;
        setNome(nome);
        setEmail(email);
        setSenhaHash(senhaHash);
        this.dataCadastro = Objects.requireNonNull(dataCadastro, "dataCadastro é obrigatória");
    }

    public boolean estaDeDescanso(LocalDate dia) {
        return diasDescanso.contains(dia.getDayOfWeek());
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

    public void setNome(String nome) {
        this.nome = Objects.requireNonNull(nome, "nome é obrigatório").trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = Objects.requireNonNull(email, "email é obrigatório").trim().toLowerCase();
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = Objects.requireNonNull(senhaHash, "senhaHash é obrigatória");
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public Set<DayOfWeek> getDiasDescanso() {
        return Collections.unmodifiableSet(diasDescanso);
    }

    public void setDiasDescanso(Set<DayOfWeek> dias) {
        diasDescanso.clear();
        diasDescanso.addAll(Objects.requireNonNull(dias, "dias não pode ser nulo"));
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof OrkuteiroVO usuario)) {
            return false;
        }
        return id != null && id.equals(usuario.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "OrkuteiroVO{id=" + id + ", nome='" + nome + "', email='" + email + "'}";
    }
}