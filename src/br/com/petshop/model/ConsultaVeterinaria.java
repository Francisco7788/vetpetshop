package br.com.petshop.model;

import java.math.BigDecimal;

/**
 * ConsultaVeterinaria — UML: serviço de preço fixo.
 */
public class ConsultaVeterinaria extends Servico {

    public ConsultaVeterinaria(String descricao, BigDecimal preco) {
        super(descricao, preco);
    }

    /** Consulta tem preço fixo. */
    @Override
    public BigDecimal calcularPreco() {
        return getPrecoBase();
    }
}
