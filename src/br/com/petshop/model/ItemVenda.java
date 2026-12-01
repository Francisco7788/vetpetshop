package br.com.petshop.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * ItemVenda — UML: a linha da venda, ligando Venda a Produto OU Servico.
 *
 * REGRA (XOR do UML): um item referencia OU um produto OU um serviço —
 * nunca os dois, nunca nenhum. Os dois construtores públicos garantem isso
 * (cada um preenche um lado e deixa o outro nulo); o construtor privado
 * revalida. O preço unitário é congelado na hora da venda: mudanças
 * posteriores no preço não alteram itens já vendidos.
 */
public class ItemVenda implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Produto produto;
    private final Servico servico;
    private final int quantidade;
    private final BigDecimal precoUnitario;

    /** Item de PRODUTO (o serviço fica nulo). */
    public ItemVenda(Produto produto, int quantidade) {
        this(produto, null, quantidade);
    }

    /** Item de SERVIÇO (o produto fica nulo). */
    public ItemVenda(Servico servico, int quantidade) {
        this(null, servico, quantidade);
    }

    private ItemVenda(Produto produto, Servico servico, int quantidade) {
        // REGRA XOR: exatamente um dos lados preenchido
        if ((produto == null) == (servico == null)) {
            throw new IllegalArgumentException(
                    "Item de venda deve referenciar OU produto OU serviço (regra XOR do UML)");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser ao menos 1: " + quantidade);
        }
        this.produto = produto;
        this.servico = servico;
        this.quantidade = quantidade;
        this.precoUnitario = (produto != null) ? produto.getPreco() : servico.calcularPreco();
    }

    /** true se este item é de produto (false = item de serviço). */
    public boolean isDeProduto() {
        return produto != null;
    }

    public Produto getProduto() {
        return produto;
    }

    public Servico getServico() {
        return servico;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    /** Subtotal: preço unitário × quantidade. */
    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade))
                .setScale(2, RoundingMode.HALF_EVEN);
    }

    @Override
    public String toString() {
        String oQue = (produto != null) ? produto.getNome() : servico.getDescricao();
        return quantidade + " x " + oQue + " (R$ " + precoUnitario.toPlainString()
                + " cada) = R$ " + getSubtotal().toPlainString();
    }
}
