package br.com.petshop.model;

import br.com.petshop.exception.TransicaoInvalidaException;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Agendamento — UML: -status, -dataHora, +confirmar(), +concluir(), +cancelar(motivo).
 *
 * A máquina de estados vive no enum StatusAgendamento; este objeto só
 * transita por onde o enum permite (fora disso, TransicaoInvalidaException).
 * Regras que dependem de tempo (24h, dia do check-in) ficam no
 * AgendamentoService, que é quem conhece o relógio.
 */
public class Agendamento implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private StatusAgendamento status;
    private LocalDateTime dataHora;
    private String motivoCancelamento;

    // Associações do UML (vista pessoas/animais):
    // Cliente "solicita" / Veterinario "com" / Animal "para" / horário reservado
    private Cliente cliente;
    private Veterinario veterinario;
    private Animal animal;
    private HorarioDisponivel horario;

    public Agendamento(Cliente cliente, Animal animal, Veterinario veterinario,
                       HorarioDisponivel horario) {
        if (cliente == null || animal == null || veterinario == null || horario == null) {
            throw new IllegalArgumentException(
                    "Cliente, animal, veterinário e horário são obrigatórios");
        }
        // REGRA: o animal tem que pertencer ao cliente que solicita o
        // agendamento. A igualdade de Animal é por id OU por identidade:
        // aqui funciona com a MESMA instância cadastrada; depois de
        // carregar do arquivo, o id atribuído pelo Repositorio faz o
        // contains() reconhecer outra instância do mesmo animal.
        if (!cliente.getAnimais().contains(animal)) {
            throw new IllegalArgumentException(
                    "O animal " + animal.getNome() + " não pertence à cliente "
                            + cliente.getNome());
        }
        // REGRA: o horário tem que ser ofertado pelo veterinário escolhido
        if (!veterinario.getHorarios().contains(horario)) {
            throw new IllegalArgumentException(
                    "O horário não é ofertado pelo veterinário " + veterinario.getNome());
        }
        this.cliente = cliente;
        this.animal = animal;
        this.veterinario = veterinario;
        this.horario = horario;
        this.dataHora = horario.getInicio();
        this.status = StatusAgendamento.AGENDADO;
    }

    public Long getId() {
        return id;
    }

    /** Usado pelo repositório ao salvar/carregar. */
    public void setId(Long id) {
        this.id = id;
    }

    public StatusAgendamento getStatus() {
        return status;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public Animal getAnimal() {
        return animal;
    }

    public HorarioDisponivel getHorario() {
        return horario;
    }

    public String getMotivoCancelamento() {
        return motivoCancelamento;
    }

    /** UML: confirmar() — AGENDADO -> CONFIRMADO. */
    public void confirmar() {
        transicionar(StatusAgendamento.CONFIRMADO);
    }

    /** UML: concluir() — EM_ATENDIMENTO -> CONCLUIDO. */
    public void concluir() {
        transicionar(StatusAgendamento.CONCLUIDO);
    }

    /** UML: cancelar(motivo) — AGENDADO ou CONFIRMADO -> CANCELADO. */
    public void cancelar(String motivo) {
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("Motivo do cancelamento é obrigatório");
        }
        transicionar(StatusAgendamento.CANCELADO);
        this.motivoCancelamento = motivo.trim();
    }

    /** Complemento da máquina de estados do UML: CONFIRMADO -> EM_ATENDIMENTO (check-in). */
    public void iniciarAtendimento() {
        transicionar(StatusAgendamento.EM_ATENDIMENTO);
    }

    /** Complemento da máquina de estados do UML: CONFIRMADO -> FALTOU (não compareceu). */
    public void registrarFalta() {
        transicionar(StatusAgendamento.FALTOU);
    }

    private void transicionar(StatusAgendamento destino) {
        if (!status.podeTransicionarPara(destino)) {
            throw new TransicaoInvalidaException(status, destino);
        }
        this.status = destino;
    }

    @Override
    public String toString() {
        return "Agendamento de " + animal.getNome() + " com " + veterinario.getNome()
                + " em " + dataHora + " [" + status + "]";
    }
}
