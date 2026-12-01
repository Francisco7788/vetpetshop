package br.com.petshop.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cliente — UML: -endereco, +cadastrarAnimal(animal), +isInadimplente().
 *
 * Associação do UML "Cliente 1 --> 0..* Animal : possui": lista interna
 * preenchida por cadastrarAnimal().
 */
public class Cliente extends Pessoa {

    private String endereco;
    private final List<Animal> animais = new ArrayList<Animal>();
    private final List<Agendamento> agendamentos = new ArrayList<Agendamento>();
    private final List<Venda> vendas = new ArrayList<Venda>();

    public Cliente(String nome, String cpf, String endereco) {
        super(nome, cpf);
        setEndereco(endereco);
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        if (endereco == null || endereco.trim().isEmpty()) {
            throw new IllegalArgumentException("Endereço é obrigatório");
        }
        this.endereco = endereco.trim();
    }

    /** UML: cadastrarAnimal(animal) — associa o animal a este cliente. */
    public void cadastrarAnimal(Animal animal) {
        if (animal == null) {
            throw new IllegalArgumentException("Animal não pode ser nulo");
        }
        if (animais.contains(animal)) {
            throw new IllegalArgumentException(
                    "Animal já cadastrado para este cliente: " + animal.getNome());
        }
        animais.add(animal);
    }

    /**
     * Remove o animal da lista deste cliente (usado pelo Repositorio.remover).
     * O histórico de agendamentos/atendimentos antigos continua intacto.
     */
    public void removerAnimal(Animal animal) {
        if (animal == null) {
            throw new IllegalArgumentException("Animal não pode ser nulo");
        }
        if (!animais.remove(animal)) {
            throw new IllegalArgumentException(
                    "Animal não cadastrado para este cliente: " + animal.getNome());
        }
    }

    /** Animais do cliente (somente leitura; use cadastrarAnimal para incluir). */
    public List<Animal> getAnimais() {
        return Collections.unmodifiableList(animais);
    }

    /** UML: Cliente "1" --> "0..*" Agendamento : solicita. Usado pelo AgendamentoService. */
    public void addAgendamento(Agendamento agendamento) {
        if (agendamento == null) {
            throw new IllegalArgumentException("Agendamento não pode ser nulo");
        }
        agendamentos.add(agendamento);
    }

    /** Agendamentos do cliente (somente leitura). */
    public List<Agendamento> getAgendamentos() {
        return Collections.unmodifiableList(agendamentos);
    }

    /** UML: Cliente "1" --> "0..*" Venda : realiza. Usado pelo VendaService. */
    public void addVenda(Venda venda) {
        if (venda == null) {
            throw new IllegalArgumentException("Venda não pode ser nula");
        }
        vendas.add(venda);
    }

    /** Vendas do cliente (somente leitura). */
    public List<Venda> getVendas() {
        return Collections.unmodifiableList(vendas);
    }

    /**
     * UML: isInadimplente() — REGRA: cliente com venda ABERTA (ainda não
     * paga) está inadimplente e não pode fazer novos agendamentos.
     */
    public boolean isInadimplente() {
        for (Venda venda : vendas) {
            if (venda.getStatus() == StatusVenda.ABERTA) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return "Cliente " + super.toString() + ", " + animais.size() + " animal(is)";
    }
}
