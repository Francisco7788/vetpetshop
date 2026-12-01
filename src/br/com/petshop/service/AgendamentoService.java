package br.com.petshop.service;

import br.com.petshop.exception.HorarioConflitanteException;
import br.com.petshop.model.Agendamento;
import br.com.petshop.model.Animal;
import br.com.petshop.model.Cliente;
import br.com.petshop.model.HorarioDisponivel;
import br.com.petshop.model.Veterinario;
import br.com.petshop.repository.Repositorio;
import br.com.petshop.util.Relogio;

import java.time.Duration;
import java.util.List;

/**
 * AgendamentoService — primeiro service com regra de negócio de verdade.
 *
 * A entidade Agendamento protege a máquina de estados; as regras que
 * envolvem o MUNDO (relógio, outros agendamentos, conflitos) vivem aqui.
 * Os agendamentos ficam guardados no Repositorio (camada de persistência),
 * que também atribui o id de cada agendamento.
 */
public class AgendamentoService {

    private final Repositorio repositorio;

    public AgendamentoService(Repositorio repositorio) {
        if (repositorio == null) {
            throw new IllegalArgumentException("Repositório é obrigatório");
        }
        this.repositorio = repositorio;
    }

    /**
     * REGRA DE NEGÓCIO (conflito de agenda): um veterinário não pode ter dois
     * agendamentos ativos em horários sobrepostos. O horário escolhido precisa
     * estar livre e não conflitar (conflitaCom) com nenhum agendamento ativo
     * do mesmo veterinário — senão, HorarioConflitanteException.
     */
    public Agendamento agendar(Cliente cliente, Animal animal,
                               Veterinario veterinario, HorarioDisponivel horario) {
        // REGRA: cliente inadimplente (com venda aberta) não pode agendar
        if (cliente.isInadimplente()) {
            throw new IllegalStateException(
                    "Cliente inadimplente não pode agendar: " + cliente.getNome());
        }
        if (horario.isOcupado()) {
            throw new HorarioConflitanteException(horario);
        }
        for (Agendamento existente : repositorio.getAgendamentos()) {
            if (existente.getVeterinario().equals(veterinario)
                    && existente.getStatus().isAtivo()
                    && horario.conflitaCom(existente.getHorario())) {
                throw new HorarioConflitanteException(horario, existente);
            }
        }
        // Ordem importa (tudo-ou-nada): o construtor valida animal/horário
        // ANTES de ocupar o horário. Se ele rejeitar, nenhum horário fica
        // ocupado sem agendamento.
        Agendamento novo = new Agendamento(cliente, animal, veterinario, horario);
        horario.ocupar();
        repositorio.salvar(novo);
        cliente.addAgendamento(novo);
        return novo;
    }

    /**
     * REGRA (24h): a confirmação do cliente só é aceita até 24h antes do
     * horário marcado. Depois disso, resta comparecer (check-in) ou faltar.
     */
    public void confirmar(Agendamento agendamento) {
        long horasRestantes = Duration.between(
                Relogio.agora(), agendamento.getDataHora()).toHours();
        if (horasRestantes < 24) {
            throw new IllegalStateException(
                    "Confirmação só até 24h antes do horário (faltam "
                            + horasRestantes + "h): " + agendamento.getDataHora());
        }
        agendamento.confirmar();
    }

    /**
     * REGRA (check-in): só no dia do agendamento, e só a partir de CONFIRMADO.
     */
    public void checkIn(Agendamento agendamento) {
        if (!agendamento.getDataHora().toLocalDate().equals(Relogio.agora().toLocalDate())) {
            throw new IllegalStateException(
                    "Check-in só no dia do agendamento: " + agendamento.getDataHora());
        }
        agendamento.iniciarAtendimento();
    }

    /** Cliente confirmado que não compareceu. */
    public void marcarFalta(Agendamento agendamento) {
        agendamento.registrarFalta();
    }

    /** Encerramento pelo veterinário (EM_ATENDIMENTO -> CONCLUIDO). */
    public void concluir(Agendamento agendamento) {
        agendamento.concluir();
    }

    /**
     * REGRA: cancelamento exige motivo e DEVOLVE o horário ao veterinário
     * (o horário volta a ficar disponível para outro agendamento).
     */
    public void cancelar(Agendamento agendamento, String motivo) {
        agendamento.cancelar(motivo);
        agendamento.getHorario().liberar();
    }

    /** Todos os agendamentos registrados (somente leitura). */
    public List<Agendamento> getAgendamentos() {
        return repositorio.getAgendamentos();
    }
}
