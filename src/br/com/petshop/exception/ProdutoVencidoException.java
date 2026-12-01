package br.com.petshop.exception;

import br.com.petshop.model.Produto;

/**
 * ProdutoVencidoException — UML (camadas): ProdutoVencidoException(produto).
 *
 * REGRA: produto com validade vencida não pode ser vendido.
 */
public class ProdutoVencidoException extends RuntimeException {

    private final Produto produto;

    public ProdutoVencidoException(Produto produto) {
        super("Produto vencido não pode ser vendido: " + produto);
        this.produto = produto;
    }

    public Produto getProduto() {
        return produto;
    }
}
