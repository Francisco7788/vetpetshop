package br.com.petshop.teste;

import br.com.petshop.exception.HorarioConflitanteException;
import br.com.petshop.exception.TransicaoInvalidaException;
import br.com.petshop.model.Agendamento;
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
 * Demonstração da etapa 2: máquina de estados + AgendamentoService com as
 * regras de agenda. O relógio é FIXADO para o teste ser determinístico:
 * as regras de 24h/dia sempre testam igual, em qualquer dia que rodar.
 */
public class TesteAgendamento {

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
        // "Hoje" fixo: segunda-feira 30/11/2026, 08:00
        Relogio.fixar(LocalDateTime.of(2026, 11, 30, 8, 0));

        Cliente maria = new Cliente("Maria Silva", "12345678901", "Rua das Flores, 10");
        Cliente joao = new Cliente("João Lima", "11122233344", "Av. Central, 200");
        Cachorro rex = new Cachorro("Rex", 3, 12.5, "Labrador");
        Cachorro thor = new Cachorro("Thor", 2, 8.0, "Beagle");
        maria.cadastrarAnimal(rex);
        maria.cadastrarAnimal(thor);

        Veterinario ana = new Veterinario("Dra. Ana Souza", "98765432100", "F001",
                new BigDecimal("5000.00"), "CRMV-SP-12345", "Clínica geral");
        Veterinario bruno = new Veterinario("Dr. Bruno Costa", "22233344455", "F002",
                new BigDecimal("5000.00"), "CRMV-SP-67890", "Cirurgia");

        // Agenda da Dra. Ana (quinta 03/12, terça 01/12 e sexta 04/12)
        HorarioDisponivel qui0900 = ana.ofertarHorario(
                LocalDateTime.of(2026, 12, 3, 9, 0), LocalDateTime.of(2026, 12, 3, 10, 0));
        HorarioDisponivel qui1000 = ana.ofertarHorario(
                LocalDateTime.of(2026, 12, 3, 10, 0), LocalDateTime.of(2026, 12, 3, 11, 0));
        HorarioDisponivel qui0930 = ana.ofertarHorario( // 9:30–10:30 sobrepõe 9:00–10:00
                LocalDateTime.of(2026, 12, 3, 9, 30), LocalDateTime.of(2026, 12, 3, 10, 30));
        HorarioDisponivel ter0700 = ana.ofertarHorario( // terça 01/12 07:00: faltam 23h
                LocalDateTime.of(2026, 12, 1, 7, 0), LocalDateTime.of(2026, 12, 1, 8, 0));
        HorarioDisponivel sex0900 = ana.ofertarHorario(
                LocalDateTime.of(2026, 12, 4, 9, 0), LocalDateTime.of(2026, 12, 4, 10, 0));
        HorarioDisponivel brunoQui = bruno.ofertarHorario(
                LocalDateTime.of(2026, 12, 3, 14, 0), LocalDateTime.of(2026, 12, 3, 15, 0));

        AgendamentoService service = new AgendamentoService(new Repositorio());

        System.out.println("--- Fluxo do dia a dia ---");
        Agendamento consulta = service.agendar(maria, rex, ana, qui0900);
        verificar("novo agendamento nasce AGENDADO",
                consulta.getStatus() == StatusAgendamento.AGENDADO);
        verificar("horário reservado ficou OCUPADO", qui0900.isOcupado());
        verificar("agendamento aparece na lista da cliente",
                maria.getAgendamentos().size() == 1);

        System.out.println();
        System.out.println("--- Regra: conflito de agenda ---");
        esperarErro(HorarioConflitanteException.class,
                "reservar o MESMO horário duas vezes",
                () -> service.agendar(maria, rex, ana, qui0900));
        esperarErro(HorarioConflitanteException.class,
                "horário SOBREPOSTO (9:30) no mesmo veterinário",
                () -> service.agendar(maria, thor, ana, qui0930));

        Agendamento banho = service.agendar(maria, thor, ana, qui1000);
        verificar("horário ENCOSTADO (10:00) foi aceito (sem sobreposição)",
                banho.getStatus() == StatusAgendamento.AGENDADO);

        esperarErro(IllegalArgumentException.class,
                "animal que NÃO é da cliente",
                () -> service.agendar(joao, rex, ana, ter0700));
        esperarErro(IllegalArgumentException.class,
                "horário de OUTRO veterinário",
                () -> service.agendar(maria, rex, ana, brunoQui));

        System.out.println();
        System.out.println("--- Regra: cancelamento devolve o horário ---");
        service.cancelar(banho, "cliente desistiu");
        verificar("cancelamento com motivo levou a CANCELADO",
                banho.getStatus() == StatusAgendamento.CANCELADO);
        verificar("motivo do cancelamento registrado",
                "cliente desistiu".equals(banho.getMotivoCancelamento()));
        verificar("cancelar DEVOLVEU o horário do veterinário", !qui1000.isOcupado());
        Agendamento banho2 = service.agendar(maria, thor, ana, qui1000);
        verificar("horário liberado pode ser reutilizado",
                banho2.getStatus() == StatusAgendamento.AGENDADO);

        System.out.println();
        System.out.println("--- Regra: confirmação até 24h antes ---");
        service.confirmar(consulta); // 30/11 08:00 -> 03/12 09:00: 3 dias, ok
        verificar("confirmação com mais de 24h levou a CONFIRMADO",
                consulta.getStatus() == StatusAgendamento.CONFIRMADO);
        esperarErro(TransicaoInvalidaException.class,
                "confirmar duas vezes (máquina de estados bloqueia)",
                () -> service.confirmar(consulta));

        Agendamento tardia = service.agendar(maria, rex, ana, ter0700);
        esperarErro(IllegalStateException.class,
                "confirmação a menos de 24h do horário (faltam 23h)",
                () -> service.confirmar(tardia));

        System.out.println();
        System.out.println("--- Regra: check-in e atendimento ---");
        Relogio.fixar(LocalDateTime.of(2026, 12, 3, 8, 30)); // dia da consulta
        esperarErro(IllegalStateException.class,
                "check-in fora do dia do agendamento",
                () -> service.checkIn(tardia));
        esperarErro(TransicaoInvalidaException.class,
                "check-in sem confirmação prévia (AGENDADO)",
                () -> service.checkIn(banho2));

        service.checkIn(consulta);
        verificar("check-in no dia levou a EM_ATENDIMENTO",
                consulta.getStatus() == StatusAgendamento.EM_ATENDIMENTO);
        service.concluir(consulta);
        verificar("conclusão do veterinário levou a CONCLUIDO",
                consulta.getStatus() == StatusAgendamento.CONCLUIDO);
        esperarErro(TransicaoInvalidaException.class,
                "cancelar agendamento já CONCLUIDO",
                () -> service.cancelar(consulta, "tarde demais"));
        esperarErro(IllegalArgumentException.class,
                "cancelar sem motivo",
                () -> service.cancelar(banho2, "  "));

        Agendamento falta = service.agendar(maria, rex, ana, sex0900);
        service.confirmar(falta); // 03/12 08:30 -> 04/12 09:00: mais de 24h
        service.marcarFalta(falta);
        verificar("cliente que não compareceu ficou FALTOU",
                falta.getStatus() == StatusAgendamento.FALTOU);

        System.out.println();
        System.out.println("--- Estados finais da máquina de estados ---");
        verificar("CONCLUIDO é estado final", StatusAgendamento.CONCLUIDO.isEstadoFinal());
        verificar("CANCELADO é estado final", StatusAgendamento.CANCELADO.isEstadoFinal());
        verificar("FALTOU é estado final", StatusAgendamento.FALTOU.isEstadoFinal());
        verificar("AGENDADO NÃO é estado final", !StatusAgendamento.AGENDADO.isEstadoFinal());

        System.out.println();
        System.out.println("Agendamentos registrados: " + service.getAgendamentos().size());
        for (Agendamento a : service.getAgendamentos()) {
            System.out.println("  " + a);
        }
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
