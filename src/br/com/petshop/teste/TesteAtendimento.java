package br.com.petshop.teste;

import br.com.petshop.model.Agendamento;
import br.com.petshop.model.Atendimento;
import br.com.petshop.model.Cachorro;
import br.com.petshop.model.Cliente;
import br.com.petshop.model.HorarioDisponivel;
import br.com.petshop.model.StatusAgendamento;
import br.com.petshop.model.Veterinario;
import br.com.petshop.repository.Repositorio;
import br.com.petshop.service.AgendamentoService;
import br.com.petshop.util.Relogio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Demonstração da etapa 4: Atendimento — a consulta só é realizada pelo
 * próprio veterinário do agendamento, só com check-in feito
 * (EM_ATENDIMENTO), gera o Atendimento com diagnóstico obrigatório e
 * conclui o agendamento (um atendimento no máximo, por estado).
 */
public class TesteAtendimento {

    private static int ok = 0;
    private static int falhou = 0;

    public static void main(String[] args) {
        try {
            executar();
        } finally {
            Relogio.restaurar();
        }
        System.out.println();
        System.out.println("Resultado: " + ok + " OK, " + falhou + " falha(s)");
        if (falhou > 0) {
            System.exit(1);
        }
    }

    private static void executar() {
        // "Hoje" fixo: 30/11/2026, 09:00
        Relogio.fixar(LocalDateTime.of(2026, 11, 30, 9, 0));

        Repositorio repositorio = new Repositorio();
        AgendamentoService service = new AgendamentoService(repositorio);

        Cliente maria = new Cliente("Maria Silva", "12345678901", "Rua das Flores, 10");
        repositorio.salvar(maria);
        Cachorro rex = new Cachorro("Rex", 5, 12.5, "Labrador");
        repositorio.salvar(maria, rex);
        Veterinario ana = new Veterinario("Dra. Ana Souza", "98765432100", "F001",
                new BigDecimal("5000.00"), "CRMV-SP-12345", "Clínica geral");
        Veterinario bruno = new Veterinario("Dr. Bruno Costa", "22233344455", "F002",
                new BigDecimal("5000.00"), "CRMV-SP-67890", "Cirurgia");
        repositorio.salvar(ana);
        repositorio.salvar(bruno);

        HorarioDisponivel slot = ana.ofertarHorario(
                LocalDateTime.of(2026, 12, 2, 9, 0), LocalDateTime.of(2026, 12, 2, 10, 0));
        Agendamento agendamento = service.agendar(maria, rex, ana, slot);
        verificar("agendamento nasce AGENDADO",
                agendamento.getStatus() == StatusAgendamento.AGENDADO);

        System.out.println();
        System.out.println("--- Regras: quem e quando pode realizar a consulta ---");
        esperarErro(IllegalStateException.class,
                "realizar consulta SEM check-in (AGENDADO)",
                () -> ana.realizarConsulta(agendamento, "diagnóstico"));
        esperarErro(IllegalArgumentException.class,
                "outro veterinário não realiza a consulta do colega",
                () -> bruno.realizarConsulta(agendamento, "diagnóstico"));

        service.confirmar(agendamento); // 30/11 09:00 -> 02/12 09:00: 48h, ok
        esperarErro(IllegalStateException.class,
                "CONFIRMADO ainda não pode (falta o check-in)",
                () -> ana.realizarConsulta(agendamento, "diagnóstico"));

        Relogio.fixar(LocalDateTime.of(2026, 12, 2, 8, 30)); // dia do agendamento
        service.checkIn(agendamento);
        verificar("check-in levou a EM_ATENDIMENTO",
                agendamento.getStatus() == StatusAgendamento.EM_ATENDIMENTO);
        esperarErro(IllegalArgumentException.class,
                "diagnóstico vazio não gera atendimento",
                () -> ana.realizarConsulta(agendamento, "   "));

        System.out.println();
        System.out.println("--- Consulta realizada ---");
        Atendimento atendimento = ana.realizarConsulta(agendamento,
                "Otite leve; limpeza e medicação por 7 dias");
        verificar("agendamento foi CONCLUIDO pela consulta",
                agendamento.getStatus() == StatusAgendamento.CONCLUIDO);
        verificar("atendimento registrou o animal", atendimento.getAnimal() == rex);
        verificar("atendimento registrou a cliente", atendimento.getCliente() == maria);
        verificar("atendimento é da veterinária certa", atendimento.getVeterinario() == ana);
        verificar("diagnóstico guardado",
                "Otite leve; limpeza e medicação por 7 dias".equals(atendimento.getDiagnostico()));
        verificar("atendimento foi para a lista da veterinária",
                ana.getAtendimentos().size() == 1);
        verificar("data do atendimento é o agora do relógio",
                atendimento.getDataHora().equals(Relogio.agora()));
        esperarErro(IllegalStateException.class,
                "agendamento CONCLUIDO não gera segundo atendimento",
                () -> ana.realizarConsulta(agendamento, "de novo"));
        System.out.println("  " + atendimento);
    }

    private static void verificar(String descricao, boolean condicao) {
        if (condicao) {
            ok++;
            System.out.println("OK   " + descricao);
        } else {
            falhou++;
            System.out.println("FALHOU " + descricao);
        }
    }

    private static void esperarErro(Class<? extends RuntimeException> tipo,
                                    String descricao, Runnable acao) {
        try {
            acao.run();
            falhou++;
            System.out.println("FALHOU " + descricao + " (nenhuma exceção foi lançada)");
        } catch (RuntimeException e) {
            if (tipo.isInstance(e)) {
                ok++;
                System.out.println("OK   " + descricao + " -> " + e.getMessage());
            } else {
                falhou++;
                System.out.println("FALHOU " + descricao + " -> exceção errada: "
                        + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
    }
}
