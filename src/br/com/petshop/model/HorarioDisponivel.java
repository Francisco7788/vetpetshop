package br.com.petshop.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * HorarioDisponivel — UML: -inicio, -fim, -ocupado, +conflitaCom(outro), +ocupar().
 *
 * Base da regra de conflito de agenda (o exemplo aceito pelo professor:
 * dois agendamentos disputando o mesmo horário do veterinário).
 */
public class HorarioDisponivel implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDateTime inicio;
    private LocalDateTime fim;
    private boolean ocupado;

    public HorarioDisponivel(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null) {
            throw new IllegalArgumentException("Início e fim são obrigatórios");
        }
        if (!fim.isAfter(inicio)) {
            throw new IllegalArgumentException(
                    "Fim (" + fim + ") deve ser depois do início (" + inicio + ")");
        }
        this.inicio = inicio;
        this.fim = fim;
        this.ocupado = false;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public boolean isOcupado() {
        return ocupado;
    }

    /** UML: conflitaCom(outro) — true se os dois horários se sobrepõem. */
    public boolean conflitaCom(HorarioDisponivel outro) {
        if (outro == null) {
            throw new IllegalArgumentException("Horário a comparar não pode ser nulo");
        }
        return this.inicio.isBefore(outro.fim) && outro.inicio.isBefore(this.fim);
    }

    /** UML: ocupar() — reserva o horário; não pode ocupar duas vezes. */
    public void ocupar() {
        if (ocupado) {
            throw new IllegalStateException("Horário já está ocupado: " + this);
        }
        this.ocupado = true;
    }

    /** Complemento do UML: libera o horário (ex.: agendamento cancelado) para nova reserva. */
    public void liberar() {
        if (!ocupado) {
            throw new IllegalStateException("Horário já está livre: " + this);
        }
        this.ocupado = false;
    }

    @Override
    public String toString() {
        return "[" + inicio + " até " + fim + ", " + (ocupado ? "ocupado" : "livre") + "]";
    }
}
