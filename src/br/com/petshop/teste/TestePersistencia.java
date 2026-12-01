package br.com.petshop.teste;

import br.com.petshop.model.Agendamento;
import br.com.petshop.model.Atendimento;
import br.com.petshop.model.Cachorro;
import br.com.petshop.model.Cliente;
import br.com.petshop.model.ConsultaVeterinaria;
import br.com.petshop.model.Dinheiro;
import br.com.petshop.model.Funcionario;
import br.com.petshop.model.Pix;
import br.com.petshop.model.HorarioDisponivel;
import br.com.petshop.model.Produto;
import br.com.petshop.model.StatusAgendamento;
import br.com.petshop.model.StatusVenda;
import br.com.petshop.model.Venda;
import br.com.petshop.model.Veterinario;
import br.com.petshop.repository.Repositorio;
import br.com.petshop.service.AgendamentoService;
import br.com.petshop.service.VendaService;
import br.com.petshop.util.Relogio;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Demonstração da etapa 4: persistência (requisito 1.h) — o estado inteiro
 * do petshop (clientes, animais, funcionários, produtos, serviços,
 * agendamentos, vendas e atendimentos) vai para ARQUIVO BINÁRIO e volta
 * com tudo no lugar: status das máquinas de estados, polimorfismo dos
 * pagamentos e os IDS que fazem a igualdade por id funcionar (a regressão
 * do bug do equals/contains do Animal).
 */
public class TestePersistencia {

    private static final String ARQUIVO = "petshop-teste.dat";

    private static int ok = 0;
    private static int falhou = 0;

    public static void main(String[] args) throws Exception {
        try {
            executar();
        } finally {
            Relogio.restaurar();
            new File(ARQUIVO).delete(); // não deixa lixo do teste
        }
        System.out.println();
        System.out.println("Resultado: " + ok + " OK, " + falhou + " falha(s)");
        if (falhou > 0) {
            System.exit(1);
        }
    }

    private static void executar() throws Exception {
        // "Hoje" fixo: 30/11/2026, 09:00
        Relogio.fixar(LocalDateTime.of(2026, 11, 30, 9, 0));

        Repositorio repositorio = new Repositorio();
        AgendamentoService agendamentoService = new AgendamentoService(repositorio);
        VendaService vendaService = new VendaService(repositorio);

        Cliente maria = new Cliente("Maria Silva", "12345678901", "Rua das Flores, 10");
        repositorio.salvar(maria);
        verificar("cliente ganhou id do repositório (pessoa também)", maria.getId() != null);
        Funcionario paulo = new Funcionario("Paulo Souza", "33322211100", "F100",
                new BigDecimal("2500.00"));
        Veterinario ana = new Veterinario("Dra. Ana Souza", "98765432100", "F001",
                new BigDecimal("5000.00"), "CRMV-SP-12345", "Clínica geral");
        repositorio.salvar(paulo);
        repositorio.salvar(ana);
        verificar("funcionários ganharam id do repositório (pessoas dividem a sequência)",
                paulo.getId() != null && ana.getId() != null
                        && !paulo.getId().equals(ana.getId()));

        Cachorro rex = new Cachorro("Rex", 5, 12.5, "Labrador");
        repositorio.salvar(maria, rex);
        verificar("animal ganhou id do repositório", rex.getId() != null);

        Produto racao = new Produto("Ração premium 15kg", new BigDecimal("80.00"),
                10, 5, LocalDate.of(2027, 6, 30));
        repositorio.salvar(racao);
        ConsultaVeterinaria consulta = new ConsultaVeterinaria(
                "Consulta clínica", new BigDecimal("150.00"));
        repositorio.salvar(consulta);

        // Agendamento levado até o atendimento (agenda -> confirmar -> check-in)
        HorarioDisponivel slot = ana.ofertarHorario(
                LocalDateTime.of(2026, 12, 2, 9, 0), LocalDateTime.of(2026, 12, 2, 10, 0));
        Agendamento agendamento = agendamentoService.agendar(maria, rex, ana, slot);
        verificar("agendamento ganhou id do repositório", agendamento.getId() != null);
        agendamentoService.confirmar(agendamento); // 30/11 -> 02/12: 48h, ok
        Relogio.fixar(LocalDateTime.of(2026, 12, 2, 8, 30)); // dia do check-in
        agendamentoService.checkIn(agendamento);
        Atendimento atendimento = ana.realizarConsulta(agendamento,
                "Otite leve; limpeza e medicação por 7 dias");
        repositorio.salvar(atendimento);

        // Venda paga com troco (dinheiro)
        Venda venda = vendaService.abrirVenda(maria, paulo);
        vendaService.addItem(venda, racao, 2);
        vendaService.addItem(venda, consulta, 1);
        BigDecimal troco = vendaService.pagar(venda,
                new Dinheiro(new BigDecimal("310.00")), new BigDecimal("400.00"));
        verificarValor("troco da venda (400 - 310)", new BigDecimal("90.00"), troco);
        verificar("venda ganhou id do repositório", venda.getId() != null);

        // Venda feita PELA veterinária (para a comissão voltar do arquivo)
        Venda vendaAna = vendaService.abrirVenda(maria, ana);
        vendaService.addItem(vendaAna, consulta, 1);
        vendaService.pagar(vendaAna, new Pix(new BigDecimal("150.00")),
                new BigDecimal("150.00"));

        System.out.println();
        System.out.println("--- Salvando em arquivo binário ---");
        repositorio.salvarEmArquivo(ARQUIVO);
        verificar("arquivo de dados criado", new File(ARQUIVO).exists()
                && new File(ARQUIVO).length() > 0);
        System.out.println("  " + new File(ARQUIVO).getName() + ": "
                + new File(ARQUIVO).length() + " bytes");

        System.out.println();
        System.out.println("--- Carregando de volta ---");
        Repositorio carregado = Repositorio.carregarDeArquivo(ARQUIVO);
        verificar("clientes carregados", carregado.getClientes().size() == 1);
        verificar("funcionários carregados (vendedor + veterinária)",
                carregado.getFuncionarios().size() == 2);
        verificar("produtos carregados", carregado.getProdutos().size() == 1);
        verificar("serviços carregados", carregado.getServicos().size() == 1);
        verificar("agendamentos carregados", carregado.getAgendamentos().size() == 1);
        verificar("vendas carregadas", carregado.getVendas().size() == 2);
        verificar("atendimentos carregados", carregado.getAtendimentos().size() == 1);

        Cliente mariaCarregada = carregado.getClientes().get(0);
        verificar("nome da cliente sobreviveu",
                "Maria Silva".equals(mariaCarregada.getNome()));
        verificar("animal carregado com o MESMO id",
                mariaCarregada.getAnimais().get(0).getId().equals(rex.getId()));

        System.out.println();
        System.out.println("--- Regressão do bug do equals/contains ---");
        // Instância NOVA, com o id que veio do arquivo: tem que ser
        // reconhecida como animal da cliente (igualdade por id).
        Cachorro outraInstanciaDoRex = new Cachorro("Rex", 5, 12.5, "Labrador");
        outraInstanciaDoRex.setId(rex.getId());
        verificar("contains reconhece OUTRA instância com o mesmo id (igualdade por id)",
                mariaCarregada.getAnimais().contains(outraInstanciaDoRex));
        // Sem id, instância diferente NÃO é igual (igualdade por identidade).
        Cachorro rexSemId = new Cachorro("Rex", 5, 12.5, "Labrador");
        verificar("instância SEM id não é reconhecida (igualdade por id ou identidade)",
                !mariaCarregada.getAnimais().contains(rexSemId));

        System.out.println();
        System.out.println("--- Regressão do equals de PESSOA (conflito de agenda) ---");
        // O teste de conflito compara veterinários por equals: com id, uma
        // instância RECREADA da mesma veterinária é reconhecida (antes, com
        // id sempre nulo, a regra falhava em silêncio).
        Veterinario outraInstanciaDaAna = new Veterinario("Dra. Ana Souza", "98765432100",
                "F001", new BigDecimal("5000.00"), "CRMV-SP-12345", "Clínica geral");
        outraInstanciaDaAna.setId(ana.getId());
        verificar("instância recriada da veterinária é igual (equals por id)",
                outraInstanciaDaAna.equals(ana));
        verificar("funcionários reconhecem OUTRA instância com o mesmo id",
                carregado.getFuncionarios().contains(outraInstanciaDaAna));
        esperarErro(IllegalStateException.class,
                "salvar a mesma cliente duas vezes", () -> repositorio.salvar(maria));
        esperarErro(IllegalStateException.class,
                "salvar o mesmo produto duas vezes", () -> repositorio.salvar(racao));

        System.out.println();
        System.out.println("--- Dados de volta com o estado certo ---");
        Produto racaoCarregada = carregado.getProdutos().get(0);
        verificar("estoque sobreviveu (10 - 2 vendidos = 8)",
                racaoCarregada.getEstoque() == 8);
        verificarValor("preço sobreviveu", new BigDecimal("80.00"),
                racaoCarregada.getPreco());

        Venda vendaCarregada = carregado.getVendas().get(0);
        verificar("status da venda sobreviveu (PAGA)",
                vendaCarregada.getStatus() == StatusVenda.PAGA);
        verificarValor("total da venda sobreviveu", new BigDecimal("310.00"),
                vendaCarregada.calcularTotal());
        verificar("pagamento carregado é Dinheiro (polimorfismo no arquivo)",
                vendaCarregada.getPagamento() instanceof Dinheiro);

        // A veterinária carregada mantém as vendas dela: comissão recalculada
        Veterinario anaCarregada = null;
        for (Funcionario f : carregado.getFuncionarios()) {
            if (f instanceof Veterinario) {
                anaCarregada = (Veterinario) f;
            }
        }
        verificar("veterinária carregada como Veterinario (polimorfismo no arquivo)",
                anaCarregada != null);
        verificarValor("salário da veterinária carregada (base + comissão exata)",
                new BigDecimal("5015.00"), anaCarregada.calcularSalario());

        Agendamento agendamentoCarregado = carregado.getAgendamentos().get(0);
        verificar("agendamento carregado CONCLUIDO",
                agendamentoCarregado.getStatus() == StatusAgendamento.CONCLUIDO);

        Atendimento atendimentoCarregado = carregado.getAtendimentos().get(0);
        verificar("diagnóstico sobreviveu",
                atendimentoCarregado.getDiagnostico().contains("Otite"));
        verificar("atendimento liga de volta ao animal",
                "Rex".equals(atendimentoCarregado.getAnimal().getNome()));
        verificar("atendimento liga de volta à veterinária",
                "Dra. Ana Souza".equals(atendimentoCarregado.getVeterinario().getNome()));

        System.out.println();
        System.out.println("--- Primeira execução (sem arquivo) ---");
        Repositorio novo = Repositorio.carregarDeArquivo("petshop-inexistente.dat");
        verificar("arquivo inexistente devolve repositório NOVO",
                novo.getClientes().isEmpty() && novo.getVendas().isEmpty());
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

    private static void verificarValor(String descricao, BigDecimal esperado,
                                       BigDecimal obtido) {
        if (esperado.compareTo(obtido) == 0) {
            ok++;
            System.out.println("OK   " + descricao + " -> R$ " + obtido.toPlainString());
        } else {
            falhou++;
            System.out.println("FALHOU " + descricao + " -> esperado R$ "
                    + esperado.toPlainString() + ", obtido R$ " + obtido.toPlainString());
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
