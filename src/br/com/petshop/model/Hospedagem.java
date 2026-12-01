package br.com.petshop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Hospedagem — UML: diária × dias, com fator para a área VIP.
 *
 * REGRA: hospedagem em área VIP custa 50% a mais por dia.
 */
public class Hospedagem extends Servico {

    /** Fator da área VIP (50% a mais por dia). */
    private static final BigDecimal FATOR_VIP = new BigDecimal("1.50");

    private int dias;
    private boolean areaVip;

    public Hospedagem(String descricao, BigDecimal diaria, int dias, boolean areaVip) {
        super(descricao, diaria);
        setDias(dias);
        this.areaVip = areaVip;
    }

    public int getDias() {
        return dias;
    }

    public void setDias(int dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException("Hospedagem precisa de ao menos 1 dia: " + dias);
        }
        this.dias = dias;
    }

    public boolean isAreaVip() {
        return areaVip;
    }

    /** REGRA: diária × dias, com fator VIP quando a área é VIP. */
    @Override
    public BigDecimal calcularPreco() {
        BigDecimal preco = getPrecoBase().multiply(BigDecimal.valueOf(dias));
        if (areaVip) {
            preco = preco.multiply(FATOR_VIP);
        }
        return preco.setScale(2, RoundingMode.HALF_EVEN);
    }
}
