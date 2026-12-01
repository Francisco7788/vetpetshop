package br.com.petshop.model;

import java.math.BigDecimal;

/**
 * Porte — UML: enum PEQUENO, MEDIO, GRANDE.
 *
 * Cada porte tem um FATOR usado no preço do banho e tosa (REGRA: animal
 * maior custa mais — pequeno 1.00, médio 1.50, grande 2.00). O fator é
 * BigDecimal: dinheiro nunca é double.
 */
public enum Porte {

    PEQUENO(new BigDecimal("1.00")),
    MEDIO(new BigDecimal("1.50")),
    GRANDE(new BigDecimal("2.00"));

    private final BigDecimal fator;

    Porte(BigDecimal fator) {
        this.fator = fator;
    }

    /** Fator do porte no preço do banho e tosa. */
    public BigDecimal getFator() {
        return fator;
    }
}
