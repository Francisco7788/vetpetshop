package br.com.petshop.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pagamento — UML: classe abstrata.
 *
 * Cada forma calcula o troco a seu modo (POLIMORFISMO): Dinheiro aceita
 * valor maior e devolve troco; Cartão e Pix cobram o valor exato.
 * Dinheiro é BigDecimal, nunca double.
 */
public abstract class Pagamento implements Serializable {

    private static final long serialVersionUID = 1L;

    private final BigDecimal valor;

    protected Pagamento(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Valor do pagamento deve ser maior que zero: " + valor);
        }
        this.valor = valor.setScale(2, RoundingMode.HALF_EVEN);
    }

    public BigDecimal getValor() {
        return valor;
    }

    /** Valida o valor recebido (comum às filhas). */
    protected void exigirValorPago(BigDecimal valorPago) {
        if (valorPago == null) {
            throw new IllegalArgumentException("Valor pago é obrigatório");
        }
    }

    /** UML: calcularTroco(valorPago) — polimorfismo por forma de pagamento. */
    public abstract BigDecimal calcularTroco(BigDecimal valorPago);

    /** Nome da forma de pagamento (para o cupom). */
    public abstract String getDescricao();
}
