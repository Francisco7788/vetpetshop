package br.com.petshop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Veterinario — UML: -crmv, -especialidade, +realizarConsulta().
 *
 * Também guarda a associação do UML
 * "Veterinario 1 --> 0..* HorarioDisponivel : oferta" (ofertarHorario).
 */
public class Veterinario extends Funcionario {

    private String crmv;
    private String especialidade;
    private final List<HorarioDisponivel> horarios = new ArrayList<HorarioDisponivel>();
    private final List<Atendimento> atendimentos = new ArrayList<Atendimento>();

    /** Comissão sobre as vendas pagas que realizou (10%). */
    private static final BigDecimal COMISSAO = new BigDecimal("0.10");

    public Veterinario(String nome, String cpf, String matricula, BigDecimal salario,
                       String crmv, String especialidade) {
        super(nome, cpf, matricula, salario);
        setCrmv(crmv);
        setEspecialidade(especialidade);
    }

    public String getCrmv() {
        return crmv;
    }

    public void setCrmv(String crmv) {
        if (crmv == null || crmv.trim().isEmpty()) {
            throw new IllegalArgumentException("CRMV é obrigatório");
        }
        this.crmv = crmv.trim();
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        if (especialidade == null || especialidade.trim().isEmpty()) {
            throw new IllegalArgumentException("Especialidade é obrigatória");
        }
        this.especialidade = especialidade.trim();
    }

    /** UML: Veterinario "1" --> "0..*" HorarioDisponivel : oferta. */
    public HorarioDisponivel ofertarHorario(LocalDateTime inicio, LocalDateTime fim) {
        HorarioDisponivel horario = new HorarioDisponivel(inicio, fim);
        horarios.add(horario);
        return horario;
    }

    /** Horários ofertados pelo veterinário (somente leitura). */
    public List<HorarioDisponivel> getHorarios() {
        return Collections.unmodifiableList(horarios);
    }

    /** UML: Veterinario "1" --> "0..*" Atendimento : realiza. */
    public List<Atendimento> getAtendimentos() {
        return Collections.unmodifiableList(atendimentos);
    }

    /**
     * UML: realizarConsulta() — REGRA: só o próprio veterinário do
     * agendamento realiza a consulta, e só de agendamento EM_ATENDIMENTO
     * (com check-in feito). Gera o Atendimento com o diagnóstico e CONCLUI
     * o agendamento — pela máquina de estados, cada agendamento gera no
     * máximo um atendimento (de CONCLUIDO não se sai).
     */
    public Atendimento realizarConsulta(Agendamento agendamento, String diagnostico) {
        if (agendamento == null) {
            throw new IllegalArgumentException("Agendamento é obrigatório");
        }
        if (agendamento.getVeterinario() != this) {
            throw new IllegalArgumentException("Agendamento é de outro veterinário: "
                    + agendamento.getVeterinario().getNome());
        }
        if (agendamento.getStatus() != StatusAgendamento.EM_ATENDIMENTO) {
            throw new IllegalStateException("Consulta só em agendamento EM_ATENDIMENTO "
                    + "(com check-in feito); status atual: " + agendamento.getStatus());
        }
        // Ordem importa (tudo-ou-nada): o Atendimento valida o diagnóstico
        // ANTES de concluir o agendamento.
        Atendimento atendimento = new Atendimento(this, agendamento, diagnostico);
        agendamento.concluir();
        atendimentos.add(atendimento);
        return atendimento;
    }

    /**
     * REGRA: salário do veterinário = base + 10% de comissão sobre as vendas
     * pagas que realizou (venda trocada perde a comissão — só conta PAGA).
     * Com BigDecimal a comissão sai exata: 10% de 150.00 é 15.00, sem o
     * resto de arredondamento que o double deixaria.
     */
    @Override
    public BigDecimal calcularSalario() {
        return super.calcularSalario().add(
                COMISSAO.multiply(totalVendasPagas()).setScale(2, RoundingMode.HALF_EVEN));
    }

    @Override
    public String toString() {
        return "Veterinário(a) " + getNome() + ", CRMV " + crmv
                + " (" + especialidade + ")";
    }
}
