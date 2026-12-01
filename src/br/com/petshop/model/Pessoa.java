package br.com.petshop.model;

import java.io.Serializable;

/**
 * Pessoa (abstrata) — base de Cliente e Funcionario.
 *
 * UML: #nome, #cpf, +getNome(), +setNome(nome).
 * O atributo "id" não está no diagrama: é detalhe de persistência
 * (quem atribui é o repositório, na etapa de armazenamento em arquivo).
 */
public abstract class Pessoa implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String nome;
    private String cpf;

    protected Pessoa(String nome, String cpf) {
        setNome(nome);
        setCpf(cpf);
    }

    public Long getId() {
        return id;
    }

    /** Usado pelo repositório ao salvar/carregar. */
    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }
        this.nome = nome.trim();
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        String valor = (cpf == null) ? "" : cpf.trim();
        if (!valor.matches("\\d{11}")) {
            throw new IllegalArgumentException(
                    "CPF deve ter exatamente 11 dígitos: " + cpf);
        }
        this.cpf = valor;
    }

    /**
     * Igualdade por ID (atribuído pelo Repositorio) ou por IDENTIDADE
     * (mesmo objeto). Duas instâncias diferentes sem id NÃO são iguais.
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Pessoa)) {
            return false;
        }
        Pessoa p = (Pessoa) outro;
        return id != null && id.equals(p.id);
    }

    @Override
    public int hashCode() {
        return (id == null) ? System.identityHashCode(this) : id.hashCode();
    }

    @Override
    public String toString() {
        return getNome() + " (CPF " + getCpf() + ")";
    }
}
