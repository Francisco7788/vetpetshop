package br.com.petshop.model;

import br.com.petshop.exception.EstoqueInsuficienteException;
import br.com.petshop.util.Relogio;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Produto — UML: -nome, -preco, -estoque, -validade.
 *
 * Produto perecível: não se vende vencido nem mais do que existe; estoque
 * abaixo do mínimo sinaliza reposição. Preço é BigDecimal (dinheiro nunca
 * é double).
 */
public class Produto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String nome;
    private BigDecimal preco;
    private int estoque;
    private int estoqueMinimo;
    private LocalDate dataValidade;

    public Produto(String nome, BigDecimal preco, int estoque, int estoqueMinimo,
                   LocalDate dataValidade) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Preço deve ser maior que zero: " + preco);
        }
        if (estoque < 0 || estoqueMinimo < 0) {
            throw new IllegalArgumentException("Estoque não pode ser negativo");
        }
        if (dataValidade == null) {
            throw new IllegalArgumentException("Data de validade é obrigatória");
        }
        this.nome = nome.trim();
        this.preco = preco.setScale(2, RoundingMode.HALF_EVEN);
        this.estoque = estoque;
        this.estoqueMinimo = estoqueMinimo;
        this.dataValidade = dataValidade;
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

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Preço deve ser maior que zero: " + preco);
        }
        this.preco = preco.setScale(2, RoundingMode.HALF_EVEN);
    }

    public int getEstoque() {
        return estoque;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    /** REGRA: venceu = validade antes de hoje (vence hoje, ainda vende hoje). */
    public boolean isVencido() {
        return Relogio.agora().toLocalDate().isAfter(dataValidade);
    }

    /** REGRA: estoque abaixo do mínimo sinaliza reposição. */
    public boolean isEstoqueBaixo() {
        return estoque < estoqueMinimo;
    }

    /**
     * REGRA: baixa o estoque na venda; não pode pedir mais do que existe
     * (EstoqueInsuficienteException).
     */
    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser ao menos 1: " + quantidade);
        }
        if (quantidade > estoque) {
            throw new EstoqueInsuficienteException(this, quantidade);
        }
        estoque -= quantidade;
    }

    /** Devolve ao estoque (cancelamento/troca da venda) ou reposição de compra. */
    public void reporEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser ao menos 1: " + quantidade);
        }
        estoque += quantidade;
    }

    @Override
    public String toString() {
        return "Produto " + nome + " (R$ " + preco.toPlainString() + ", estoque " + estoque
                + ", válido até " + dataValidade + ")";
    }
}
