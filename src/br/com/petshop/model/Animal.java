package br.com.petshop.model;

import java.io.Serializable;

/**
 * Animal (abstrata) — UML: #nome, #idade, #peso.
 *
 * Cachorro e Gato guardam só os dados específicos (raça / pelagem).
 * A regra de preço de banho por porte NÃO está aqui: vive em
 * BanhoETosa (camada de serviços), como decidido no modelo.
 */
public abstract class Animal implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String nome;
    private int idade;
    private double peso;

    protected Animal(String nome, int idade, double peso) {
        setNome(nome);
        setIdade(idade);
        setPeso(peso);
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
            throw new IllegalArgumentException("Nome do animal é obrigatório");
        }
        this.nome = nome.trim();
    }

    public int getIdade() {
        return idade;
    }

    public void setIdade(int idade) {
        if (idade < 0) {
            throw new IllegalArgumentException("Idade não pode ser negativa: " + idade);
        }
        this.idade = idade;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso <= 0) {
            throw new IllegalArgumentException("Peso deve ser maior que zero: " + peso);
        }
        this.peso = peso;
    }

    /**
     * Igualdade por ID (atribuído pelo Repositorio) ou por IDENTIDADE
     * (mesmo objeto, atalho this == outro). Duas instâncias diferentes
     * sem id NÃO são iguais: por isso o teste "animal pertence à
     * cliente" usa a instância cadastrada; depois de carregar do
     * arquivo, o id reposto faz o contains() reconhecer outra
     * instância do mesmo animal (ver TestePersistencia).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Animal)) {
            return false;
        }
        Animal a = (Animal) outro;
        return id != null && id.equals(a.id);
    }

    @Override
    public int hashCode() {
        return (id == null) ? System.identityHashCode(this) : id.hashCode();
    }

    @Override
    public String toString() {
        return getNome() + ", " + idade + " ano(s), " + peso + " kg";
    }
}
