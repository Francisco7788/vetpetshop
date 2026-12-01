package br.com.petshop.model;

/**
 * Cachorro — UML: -raca (dado específico da subclasse).
 *
 * A regra de preço de banho por porte fica em BanhoETosa (service),
 * não aqui — "quem manda no preço do banho é o serviço".
 */
public class Cachorro extends Animal {

    private String raca;

    public Cachorro(String nome, int idade, double peso, String raca) {
        super(nome, idade, peso);
        setRaca(raca);
    }

    public String getRaca() {
        return raca;
    }

    public void setRaca(String raca) {
        if (raca == null || raca.trim().isEmpty()) {
            throw new IllegalArgumentException("Raça é obrigatória para cachorro");
        }
        this.raca = raca.trim();
    }

    @Override
    public String toString() {
        return "Cachorro " + super.toString() + " (raça " + raca + ")";
    }
}
