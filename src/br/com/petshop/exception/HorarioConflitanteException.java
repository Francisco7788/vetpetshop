package br.com.petshop.exception;

import br.com.petshop.model.Agendamento;
import br.com.petshop.model.HorarioDisponivel;

/**
 * HorarioConflitanteException — UML (camadas): HorarioConflitanteException(horario).
 *
 * REGRA: lançada quando a agenda do veterinário não permite a reserva:
 * o horário já está ocupado, ou conflita (conflitaCom) com um agendamento
 * ativo do mesmo veterinário.
 */
public class HorarioConflitanteException extends RuntimeException {

    private final HorarioDisponivel horario;

    public HorarioConflitanteException(HorarioDisponivel horario) {
        super("Horário já ocupado: " + horario);
        this.horario = horario;
    }

    public HorarioConflitanteException(HorarioDisponivel horario, Agendamento conflitante) {
        super("O horário " + horario + " conflita com o agendamento de "
                + conflitante.getCliente().getNome() + " (" + conflitante.getDataHora() + ")");
        this.horario = horario;
    }

    public HorarioDisponivel getHorario() {
        return horario;
    }
}
