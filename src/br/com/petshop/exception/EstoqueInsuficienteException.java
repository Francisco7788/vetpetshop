package br.com.petshop.exception;

import br.com.petshop.model.Produto;

/**
 * EstoqueInsuficienteException — UML (camadas): EstoqueInsuficienteException(produto, solicitado).
 *
 * REGRA: não se vende mais do que o estoque tem.
 */
public class EstoqueInsuficienteException extends RuntimeException {

    private final Produto produto;
    private final int solicitado;

    public EstoqueInsuficienteException(Produto produto, int solicitado) {
        super("Estoque insuficiente de " + produto.getNome() + ": pedidos " + solicitado
                + ", disponíveis " + produto.getEstoque());
        this.produto = produto;
        this.solicitado = solicitado;
    }

    public Produto getProduto() {
        return produto;
    }

    public int getSolicitado() {
        return solicitado;
    }
}
