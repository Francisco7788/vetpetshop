package br.com.petshop.model;

import br.com.petshop.exception.PagamentoInsuficienteException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Dinheiro — UML: aceita receber mais que o valor e devolve TROCO;
 * menos que o valor é recusado (PagamentoInsuficienteException).
 */
public class Dinheiro extends Pagamento {

    public Dinheiro(BigDecimal valor) {
        super(valor);
    }

    @Override
    public BigDecimal calcularTroco(BigDecimal valorPago) {
        exigirValorPago(valorPago);
        if (valorPago.compareTo(getValor()) < 0) {
            throw new PagamentoInsuficienteException(valorPago, getValor());
        }
        return valorPago.subtract(getValor()).setScale(2, RoundingMode.HALF_EVEN);
    }

    @Override
    public String getDescricao() {
        return "Dinheiro";
    }
}
