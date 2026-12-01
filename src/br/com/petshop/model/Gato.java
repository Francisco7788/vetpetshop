package br.com.petshop.model;

/**
 * Gato — UML: -pelagem (dado específico da subclasse).
 */
public class Gato extends Animal {

    private String pelagem;

    public Gato(String nome, int idade, double peso, String pelagem) {
        super(nome, idade, peso);
        setPelagem(pelagem);
    }

    public String getPelagem() {
        return pelagem;
    }

    public void setPelagem(String pelagem) {
        if (pelagem == null || pelagem.trim().isEmpty()) {
            throw new IllegalArgumentException("Pelagem é obrigatória para gato");
        }
        this.pelagem = pelagem.trim();
    }

    @Override
    public String toString() {
        return "Gato " + super.toString() + " (pelagem " + pelagem + ")";
    }
}
