package br.com.petshop.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

/**
 * StatusAgendamento — UML: enum AGENDADO, CONFIRMADO, EM_ATENDIMENTO,
 * CONCLUIDO, CANCELADO, FALTOU.
 *
 * Além dos valores, carrega a MÁQUINA DE ESTADOS do diagrama de estados:
 * cada estado sabe para onde pode transitar. Essa tabela é usada por
 * Agendamento.transicionar() (fora dela, TransicaoInvalidaException) e pela
 * regra de conflito de agenda (isAtivo: quem ainda "segura" o horário).
 *
 * Transições do diagrama:
 *   AGENDADO        -> CONFIRMADO, CANCELADO
 *   CONFIRMADO      -> EM_ATENDIMENTO, FALTOU, CANCELADO
 *   EM_ATENDIMENTO  -> CONCLUIDO
 *   CONCLUIDO, CANCELADO, FALTOU -> estados finais
 */
public enum StatusAgendamento {

    AGENDADO,
    CONFIRMADO,
    EM_ATENDIMENTO,
    CONCLUIDO,
    CANCELADO,
    FALTOU;

    private static final Map<StatusAgendamento, EnumSet<StatusAgendamento>> TRANSICOES;

    static {
        Map<StatusAgendamento, EnumSet<StatusAgendamento>> mapa =
                new HashMap<StatusAgendamento, EnumSet<StatusAgendamento>>();
        mapa.put(AGENDADO, EnumSet.of(CONFIRMADO, CANCELADO));
        mapa.put(CONFIRMADO, EnumSet.of(EM_ATENDIMENTO, FALTOU, CANCELADO));
        mapa.put(EM_ATENDIMENTO, EnumSet.of(CONCLUIDO));
        mapa.put(CONCLUIDO, EnumSet.noneOf(StatusAgendamento.class));
        mapa.put(CANCELADO, EnumSet.noneOf(StatusAgendamento.class));
        mapa.put(FALTOU, EnumSet.noneOf(StatusAgendamento.class));
        TRANSICOES = Collections.unmodifiableMap(mapa);
    }

    /** REGRA (máquina de estados): transições permitidas a partir deste estado. */
    public boolean podeTransicionarPara(StatusAgendamento destino) {
        return TRANSICOES.get(this).contains(destino);
    }

    /** Estado final da máquina de estados (não sai mais dele). */
    public boolean isEstadoFinal() {
        return TRANSICOES.get(this).isEmpty();
    }

    /** Agendamento ativo: ainda ocupa a agenda do veterinário (conflito de horário). */
    public boolean isAtivo() {
        return this == AGENDADO || this == CONFIRMADO || this == EM_ATENDIMENTO;
    }
}
