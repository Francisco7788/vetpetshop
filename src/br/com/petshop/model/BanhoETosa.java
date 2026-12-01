package br.com.petshop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * BanhoETosa — UML: preço pelo porte do animal.
 *
 * REGRA: preço base × fator do porte (pequeno 1.00, médio 1.50, grande 2.00).
 */
public class BanhoETosa extends Servico {

    private Porte porte;

    public BanhoETosa(String descricao, BigDecimal precoBase, Porte porte) {
        super(descricao, precoBase);
        setPorte(porte);
    }

    public Porte getPorte() {
        return porte;
    }

    public void setPorte(Porte porte) {
        if (porte == null) {
            throw new IllegalArgumentException("Porte é obrigatório");
        }
        this.porte = porte;
    }

    /** REGRA: preço base multiplicado pelo fator do porte. */
    @Override
    public BigDecimal calcularPreco() {
        return getPrecoBase().multiply(porte.getFator()).setScale(2, RoundingMode.HALF_EVEN);
    }
}
