package br.com.petshop.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Servico — UML: classe abstrata.
 *
 * Cada tipo de serviço calcula o preço a seu modo (POLIMORFISMO):
 * ConsultaVeterinaria (preço fixo), BanhoETosa (porte do animal),
 * Hospedagem (dias e área VIP). Dinheiro é BigDecimal, nunca double:
 * double nem representa 0.1 exato (0.1 + 0.2 sai 0.30000000000000004).
 */
public abstract class Servico implements Serializable {

    private static final long serialVersionUID = 1L;

    private String descricao;
    private BigDecimal precoBase;

    protected Servico(String descricao, BigDecimal precoBase) {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new IllegalArgumentException("Descrição é obrigatória");
        }
        if (precoBase == null || precoBase.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Preço base deve ser maior que zero: " + precoBase);
        }
        this.descricao = descricao.trim();
        this.precoBase = precoBase.setScale(2, RoundingMode.HALF_EVEN);
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPrecoBase() {
        return precoBase;
    }

    /** UML: calcularPreco() — cada serviço calcula a seu modo (polimorfismo). */
    public abstract BigDecimal calcularPreco();

    @Override
    public String toString() {
        return descricao + " (base R$ " + precoBase.toPlainString() + ")";
    }
}
