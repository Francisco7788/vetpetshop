package br.com.petshop.model;

import br.com.petshop.exception.PagamentoInsuficienteException;

import java.math.BigDecimal;

/**
 * Pix — UML: cobra EXATAMENTE o valor (sem troco e sem pagamento parcial).
 */
public class Pix extends Pagamento {

    public Pix(BigDecimal valor) {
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
                    "Pix cobra exatamente o valor (R$ " + getValor().toPlainString()
                            + "), sem troco");
        }
        return BigDecimal.ZERO;
    }

    @Override
    public String getDescricao() {
        return "Pix";
    }
}
