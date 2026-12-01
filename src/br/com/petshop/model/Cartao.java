package br.com.petshop.model;

import br.com.petshop.exception.PagamentoInsuficienteException;

import java.math.BigDecimal;

/**
 * Cartao — UML: cobra EXATAMENTE o valor (sem troco e sem pagamento parcial).
 */
public class Cartao extends Pagamento {

    public Cartao(BigDecimal valor) {
        super(valor);
    }

    @Override
    public BigDecimal calcularTroco(BigDecimal valorPago) {
        exigirValorPago(valorPago);
        if (valorPago.compareTo(getValor()) < 0) {
            throw new PagamentoInsuficienteException(valorPago, getValor());
        }
        if (valorPago.compareTo(getValor()) > 0) {
            throw new IllegalArgumentException(
                    "Cartão cobra exatamente o valor (R$ " + getValor().toPlainString()
                            + "), sem troco");
        }
        return BigDecimal.ZERO;
    }

    @Override
    public String getDescricao() {
        return "Cartão";
    }
}
