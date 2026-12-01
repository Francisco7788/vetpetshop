package br.com.petshop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Funcionario — UML: -matricula, -salario, +calcularSalario().
 *
 * Também guarda a associação do UML
 * "Funcionario 1 --> 0..1 Usuario : possui login".
 */
public class Funcionario extends Pessoa {

    private String matricula;
    private BigDecimal salario;
    private Usuario usuario;
    private final List<Venda> vendas = new ArrayList<Venda>();

    public Funcionario(String nome, String cpf, String matricula, BigDecimal salario) {
        super(nome, cpf);
        setMatricula(matricula);
        setSalario(salario);
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new IllegalArgumentException("Matrícula é obrigatória");
        }
        this.matricula = matricula.trim();
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public void setSalario(BigDecimal salario) {
        if (salario == null || salario.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Salário não pode ser negativo: " + salario);
        }
        this.salario = salario.setScale(2, RoundingMode.HALF_EVEN);
    }

    /** UML: calcularSalario() — salário base (Veterinario sobrescreve com comissão). */
    public BigDecimal calcularSalario() {
        return getSalario();
    }

    /** UML: Funcionario "1" --> "0..*" Venda : realiza. Usado pelo VendaService. */
    public void addVenda(Venda venda) {
        if (venda == null) {
            throw new IllegalArgumentException("Venda não pode ser nula");
        }
        vendas.add(venda);
    }

    /** Vendas realizadas pelo funcionário (somente leitura). */
    public List<Venda> getVendas() {
        return Collections.unmodifiableList(vendas);
    }

    /** Total das vendas PAGAS realizadas (base da comissão do veterinário). */
    public BigDecimal totalVendasPagas() {
        BigDecimal total = BigDecimal.ZERO;
        for (Venda venda : vendas) {
            if (venda.getStatus() == StatusVenda.PAGA) {
                total = total.add(venda.calcularTotal());
            }
        }
        return total;
    }

    /** UML: Funcionario "1" --> "0..1" Usuario : possui login. */
    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override
    public String toString() {
        return "Funcionário " + getNome() + ", matrícula " + matricula;
    }
}
