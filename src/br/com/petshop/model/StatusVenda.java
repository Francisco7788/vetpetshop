package br.com.petshop.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

/**
 * StatusVenda — UML: enum ABERTA, PAGA, CANCELADA, TROCADA.
 *
 * Máquina de estados (mesma ideia do StatusAgendamento):
 *   ABERTA    -> PAGA (pagamento) ou CANCELADA
 *   PAGA      -> TROCADA (troca no prazo de 7 dias)
 *   CANCELADA, TROCADA -> estados finais
 */
public enum StatusVenda {

    ABERTA,
    PAGA,
    CANCELADA,
    TROCADA;

    private static final Map<StatusVenda, EnumSet<StatusVenda>> TRANSICOES;

    static {
        Map<StatusVenda, EnumSet<StatusVenda>> mapa =
                new HashMap<StatusVenda, EnumSet<StatusVenda>>();
        mapa.put(ABERTA, EnumSet.of(PAGA, CANCELADA));
        mapa.put(PAGA, EnumSet.of(TROCADA));
        mapa.put(CANCELADA, EnumSet.noneOf(StatusVenda.class));
        mapa.put(TROCADA, EnumSet.noneOf(StatusVenda.class));
        TRANSICOES = Collections.unmodifiableMap(mapa);
    }

    /** REGRA (máquina de estados): transições permitidas a partir deste estado. */
    public boolean podeTransicionarPara(StatusVenda destino) {
        return TRANSICOES.get(this).contains(destino);
    }

    /** Estado final da máquina de estados (não sai mais dele). */
    public boolean isEstadoFinal() {
        return TRANSICOES.get(this).isEmpty();
    }
}
