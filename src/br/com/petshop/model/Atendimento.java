package br.com.petshop.model;

import br.com.petshop.util.Relogio;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Atendimento — UML: gerado pelo Veterinario.realizarConsulta() a partir de
 * um agendamento EM_ATENDIMENTO (com check-in feito); guarda o diagnóstico
 * e conclui o agendamento. É a 22ª e última classe do modelo UML v2.
 */
public class Atendimento implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private LocalDateTime dataHora;
    private String diagnostico;
    private final Agendamento agendamento;   // associação UML 1..1
    private final Veterinario veterinario;    // UML: realiza
    private final Animal animal;              // do agendamento (prontuário)
    private final Cliente cliente;            // do agendamento (prontuário)

    public Atendimento(Veterinario veterinario, Agendamento agendamento,
                       String diagnostico) {
        if (veterinario == null) {
            throw new IllegalArgumentException("Veterinário é obrigatório");
        }
        if (agendamento == null) {
            throw new IllegalArgumentException("Agendamento é obrigatório");
        }
        // REGRA: só agendamento EM_ATENDIMENTO (check-in feito) gera atendimento
        if (agendamento.getStatus() != StatusAgendamento.EM_ATENDIMENTO) {
            throw new IllegalStateException("Atendimento só de agendamento "
                    + "EM_ATENDIMENTO; status atual: " + agendamento.getStatus());
        }
        // REGRA: diagnóstico é obrigatório (é o que fica no prontuário)
        if (diagnostico == null || diagnostico.trim().isEmpty()) {
            throw new IllegalArgumentException("Diagnóstico é obrigatório");
        }
        this.veterinario = veterinario;
        this.agendamento = agendamento;
        this.animal = agendamento.getAnimal();
        this.cliente = agendamento.getCliente();
        this.diagnostico = diagnostico.trim();
        this.dataHora = Relogio.agora();
    }

    public Long getId() {
        return id;
    }

    /** Usado pelo repositório ao salvar/carregar. */
    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public Agendamento getAgendamento() {
        return agendamento;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public Animal getAnimal() {
        return animal;
    }

    public Cliente getCliente() {
        return cliente;
    }

    @Override
    public String toString() {
        return "Atendimento em " + dataHora + ": " + animal.getNome() + " (cliente "
                + cliente.getNome() + ") por " + veterinario.getNome()
                + " — diagnóstico: " + diagnostico;
    }
}
