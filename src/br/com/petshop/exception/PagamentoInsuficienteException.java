package br.com.petshop.exception;

import java.math.BigDecimal;

/**
 * PagamentoInsuficienteException — UML (camadas): PagamentoInsuficienteException(pago, valor).
 *
 * REGRA: pagamento menor que o valor da venda é recusado.
 */
public class PagamentoInsuficienteException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final BigDecimal pago;
    private final BigDecimal valor;

    public PagamentoInsuficienteException(BigDecimal pago, BigDecimal valor) {
        super("Pagamento insuficiente: pago R$ " + pago.toPlainString()
                + ", valor da venda R$ " + valor.toPlainString());
        this.pago = pago;
        this.valor = valor;
    }

    public BigDecimal getPago() {
        return pago;
    }

    public BigDecimal getValor() {
        return valor;
    }
}
