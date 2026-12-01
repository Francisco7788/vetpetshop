package br.com.petshop.teste;

import br.com.petshop.exception.EstoqueInsuficienteException;
import br.com.petshop.exception.PagamentoInsuficienteException;
import br.com.petshop.exception.ProdutoVencidoException;
import br.com.petshop.exception.TransicaoInvalidaException;
import br.com.petshop.model.*;
import br.com.petshop.repository.Repositorio;
import br.com.petshop.service.AgendamentoService;
import br.com.petshop.service.VendaService;
import br.com.petshop.util.Relogio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Demonstração da etapa 3: vendas — polimorfismo de preço de serviço e de
 * forma de pagamento, XOR do ItemVenda, validade/estoque, troco, troca e
 * comissão. Dinheiro é BigDecimal em tudo (construído de String, para não
 * nascer de um double). O relógio é FIXADO para o prazo de troca testar
 * sempre igual.
 */
public class TesteVenda {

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

        Cliente maria = new Cliente("Maria Silva", "12345678901", "Rua das Flores, 10");
        Cliente joao = new Cliente("João Lima", "11122233344", "Av. Central, 200");
        Gato mia = new Gato("Mia", 4, 4.2, "Curta");
        joao.cadastrarAnimal(mia);
        Funcionario paulo = new Funcionario("Paulo Souza", "33322211100", "F100",
                new BigDecimal("2500.00"));
        Veterinario ana = new Veterinario("Dra. Ana Souza", "98765432100", "F001",
                new BigDecimal("5000.00"), "CRMV-SP-12345", "Clínica geral");

        Produto racao = new Produto("Ração premium 15kg", new BigDecimal("80.00"), 10, 5,
                LocalDate.of(2027, 6, 30));
        Produto shampoo = new Produto("Shampoo pet", new BigDecimal("25.00"), 4, 5,
                LocalDate.of(2027, 1, 31));
        Produto vacina = new Produto("Vacina V10", new BigDecimal("50.00"), 3, 1,
                LocalDate.of(2026, 11, 29)); // venceu ontem

        ConsultaVeterinaria consulta = new ConsultaVeterinaria(
                "Consulta clínica", new BigDecimal("150.00"));
        BanhoETosa banhoPequeno = new BanhoETosa(
                "Banho e tosa", new BigDecimal("40.00"), Porte.PEQUENO);
        BanhoETosa banhoGrande = new BanhoETosa(
                "Banho e tosa", new BigDecimal("40.00"), Porte.GRANDE);
        Hospedagem hospVip = new Hospedagem(
                "Hospedagem com área VIP", new BigDecimal("50.00"), 5, true);
        Hospedagem hospComum = new Hospedagem(
                "Hospedagem comum", new BigDecimal("50.00"), 3, false);

        System.out.println("--- Polimorfismo: cada serviço calcula o preço a seu modo ---");
        List<Servico> servicos = new ArrayList<Servico>();
        servicos.add(consulta);
        servicos.add(banhoPequeno);
        servicos.add(banhoGrande);
        servicos.add(hospVip);
        servicos.add(hospComum);
        for (Servico s : servicos) {
            System.out.println("  " + s.getDescricao() + " -> R$ "
                    + s.calcularPreco().toPlainString());
        }
        verificarValor("consulta: preço fixo", new BigDecimal("150.00"),
                consulta.calcularPreco());
        verificarValor("banho porte PEQUENO (x1.00)", new BigDecimal("40.00"),
                banhoPequeno.calcularPreco());
        verificarValor("banho porte GRANDE (x2.00)", new BigDecimal("80.00"),
                banhoGrande.calcularPreco());
        verificarValor("hospedagem VIP: 50 x 5 dias x 1.5", new BigDecimal("375.00"),
                hospVip.calcularPreco());
        verificarValor("hospedagem comum: 50 x 3 dias", new BigDecimal("150.00"),
                hospComum.calcularPreco());

        System.out.println();
        System.out.println("--- Venda: itens de produto e de serviço ---");
        Repositorio repositorio = new Repositorio();
        VendaService service = new VendaService(repositorio);
        Venda venda = service.abrirVenda(maria, paulo);
        verificar("venda nova está ABERTA", venda.getStatus() == StatusVenda.ABERTA);
        verificar("venda ganhou id do repositório", venda.getId() != null);
        verificar("venda aparece na lista da cliente", maria.getVendas().size() == 1);
        verificar("venda aparece na lista do vendedor", paulo.getVendas().size() == 1);

        service.addItem(venda, racao, 2);
        service.addItem(venda, consulta, 1);
        service.addItem(venda, banhoGrande, 1);
        service.addItem(venda, shampoo, 1);
        verificar("estoque da ração baixou de 10 para 8", racao.getEstoque() == 8);
        verificar("estoque do shampoo (4) já é baixo (mínimo 5)", shampoo.isEstoqueBaixo());
        verificarValor("total: 160 + 150 + 80 + 25", new BigDecimal("415.00"),
                venda.calcularTotal());
        verificar("item 1 é de PRODUTO e item 2 é de SERVIÇO (XOR)",
                venda.getItens().get(0).isDeProduto() && !venda.getItens().get(1).isDeProduto());

        esperarErro(IllegalArgumentException.class,
                "item sem produto nem serviço (XOR)",
                () -> new ItemVenda((Produto) null, 1));
        esperarErro(IllegalArgumentException.class,
                "item sem serviço nem produto (XOR)",
                () -> new ItemVenda((Servico) null, 1));
        esperarErro(IllegalArgumentException.class,
                "item com quantidade zero",
                () -> new ItemVenda(consulta, 0));

        System.out.println();
        System.out.println("--- Regras: validade e estoque ---");
        esperarErro(ProdutoVencidoException.class,
                "vender produto VENCIDO", () -> service.addItem(venda, vacina, 1));
        esperarErro(EstoqueInsuficienteException.class,
                "vender mais do que o estoque", () -> service.addItem(venda, racao, 100));
        esperarErro(IllegalArgumentException.class,
                "baixar estoque com quantidade zero", () -> racao.baixarEstoque(0));
        verificar("tentativas rejeitadas não mudaram o estoque",
                racao.getEstoque() == 8 && shampoo.getEstoque() == 3);

        System.out.println();
        System.out.println("--- Pagamento (polimorfismo da forma) ---");
        esperarErro(PagamentoInsuficienteException.class,
                "pagar a MENOS em dinheiro",
                () -> service.pagar(venda, new Dinheiro(new BigDecimal("415.00")),
                        new BigDecimal("400.00")));
        verificar("pagamento recusado deixa a venda ABERTA",
                venda.getStatus() == StatusVenda.ABERTA);
        BigDecimal troco = service.pagar(venda, new Dinheiro(new BigDecimal("415.00")),
                new BigDecimal("500.00"));
        verificarValor("dinheiro paga a mais e devolve troco",
                new BigDecimal("85.00"), troco);
        verificar("venda ficou PAGA", venda.getStatus() == StatusVenda.PAGA);
        esperarErro(IllegalStateException.class,
                "adicionar item em venda PAGA", () -> service.addItem(venda, racao, 1));
        esperarErro(IllegalStateException.class,
                "pagar duas vezes",
                () -> service.pagar(venda, new Dinheiro(new BigDecimal("415.00")),
                        new BigDecimal("415.00")));

        Venda vazia = service.abrirVenda(maria, paulo);
        esperarErro(IllegalStateException.class,
                "venda sem itens não pode ser paga",
                () -> vazia.pagar(new Dinheiro(new BigDecimal("10.00"))));

        Venda valorErrado = service.abrirVenda(maria, paulo);
        service.addItem(valorErrado, racao, 1);
        esperarErro(IllegalStateException.class,
                "pagamento que não corresponde ao total",
                () -> service.pagar(valorErrado, new Dinheiro(new BigDecimal("999.00")),
                        new BigDecimal("999.00")));
        service.cancelar(valorErrado);
        verificar("venda cancelada devolveu o estoque", racao.getEstoque() == 8);

        System.out.println();
        System.out.println("--- Cartão e Pix cobram o valor exato ---");
        Venda vendaCartao = service.abrirVenda(maria, paulo);
        service.addItem(vendaCartao, racao, 1);
        esperarErro(PagamentoInsuficienteException.class,
                "cartão pagando a MENOS",
                () -> service.pagar(vendaCartao, new Cartao(new BigDecimal("80.00")),
                        new BigDecimal("70.00")));
        esperarErro(IllegalArgumentException.class,
                "cartão não aceita valor MAIOR (sem troco)",
                () -> service.pagar(vendaCartao, new Cartao(new BigDecimal("80.00")),
                        new BigDecimal("100.00")));
        verificarValor("cartão cobra exato: troco zero",
                new BigDecimal("0.00"),
                service.pagar(vendaCartao, new Cartao(new BigDecimal("80.00")),
                        new BigDecimal("80.00")));
        verificar("venda no cartão ficou PAGA",
                vendaCartao.getStatus() == StatusVenda.PAGA);

        Venda vendaPix = service.abrirVenda(joao, paulo);
        service.addItem(vendaPix, shampoo, 2);
        verificarValor("pix cobra exato: troco zero",
                new BigDecimal("0.00"),
                service.pagar(vendaPix, new Pix(new BigDecimal("50.00")),
                        new BigDecimal("50.00")));

        System.out.println();
        System.out.println("--- Salário e comissão (polimorfismo de Funcionario) ---");
        verificarValor("funcionário comum: salário base",
                new BigDecimal("2500.00"), paulo.calcularSalario());
        Venda vendaAna = service.abrirVenda(maria, ana);
        service.addItem(vendaAna, consulta, 1);
        service.pagar(vendaAna, new Dinheiro(new BigDecimal("150.00")),
                new BigDecimal("200.00"));
        verificarValor("veterinária: base + 10% exatos de 150 (BigDecimal, sem resto de double)",
                new BigDecimal("5015.00"), ana.calcularSalario());

        System.out.println();
        System.out.println("--- Cancelamento devolve o estoque ---");
        Venda vendaCancelada = service.abrirVenda(maria, paulo);
        service.addItem(vendaCancelada, racao, 3);
        verificar("estoque baixou de 7 para 4", racao.getEstoque() == 4);
        service.cancelar(vendaCancelada);
        verificar("venda cancelada", vendaCancelada.getStatus() == StatusVenda.CANCELADA);
        verificar("cancelamento DEVOLVEU o estoque (voltou a 7)", racao.getEstoque() == 7);
        esperarErro(TransicaoInvalidaException.class,
                "cancelar venda já CANCELADA", () -> service.cancelar(vendaCancelada));

        System.out.println();
        System.out.println("--- Troca: prazo de 7 dias ---");
        Venda vendaTroca = service.abrirVenda(maria, paulo);
        service.addItem(vendaTroca, racao, 1);
        service.pagar(vendaTroca, new Pix(new BigDecimal("80.00")), new BigDecimal("80.00"));
        Relogio.fixar(LocalDateTime.of(2026, 12, 3, 10, 0)); // 3 dias depois
        service.trocar(vendaTroca, "cliente pediu outra marca");
        verificar("troca no prazo: venda TROCADA",
                vendaTroca.getStatus() == StatusVenda.TROCADA);
        verificar("troca devolveu o estoque (voltou a 7)", racao.getEstoque() == 7);
        esperarErro(TransicaoInvalidaException.class,
                "trocar duas vezes", () -> service.trocar(vendaTroca, "de novo"));

        Venda vendaTardia = service.abrirVenda(maria, paulo);
        service.addItem(vendaTardia, racao, 1);
        service.pagar(vendaTardia, new Cartao(new BigDecimal("80.00")),
                new BigDecimal("80.00"));
        Relogio.fixar(LocalDateTime.of(2026, 12, 11, 10, 0)); // 8 dias depois
        esperarErro(IllegalStateException.class,
                "troca DEPOIS de 7 dias", () -> service.trocar(vendaTardia, "tarde"));
        verificar("troca recusada mantém a venda PAGA",
                vendaTardia.getStatus() == StatusVenda.PAGA);
        verificar("troca recusada NÃO devolveu o estoque (fica 6)", racao.getEstoque() == 6);

        System.out.println();
        System.out.println("--- Inadimplente não agenda ---");
        AgendamentoService agendamentoService = new AgendamentoService(repositorio);
        HorarioDisponivel slot = ana.ofertarHorario(
                LocalDateTime.of(2026, 12, 15, 9, 0), LocalDateTime.of(2026, 12, 15, 10, 0));
        Venda vendaAberta = service.abrirVenda(joao, paulo);
        service.addItem(vendaAberta, shampoo, 1);
        verificar("venda aberta (não paga) torna o cliente inadimplente",
                joao.isInadimplente());
        esperarErro(IllegalStateException.class,
                "cliente inadimplente tenta agendar",
                () -> agendamentoService.agendar(joao, mia, ana, slot));
        service.pagar(vendaAberta, new Dinheiro(new BigDecimal("25.00")),
                new BigDecimal("25.00"));
        verificar("venda paga tira a inadimplência", !joao.isInadimplente());
        agendamentoService.agendar(joao, mia, ana, slot);
        verificar("cliente quite volta a agendar",
                agendamentoService.getAgendamentos().size() == 1);

        System.out.println();
        System.out.println("--- Estados finais da máquina de vendas ---");
        verificar("CANCELADA é estado final", StatusVenda.CANCELADA.isEstadoFinal());
        verificar("TROCADA é estado final", StatusVenda.TROCADA.isEstadoFinal());
        verificar("PAGA NÃO é estado final", !StatusVenda.PAGA.isEstadoFinal());

        System.out.println();
        System.out.println("Vendas registradas: " + service.getVendas().size());
        for (Venda v : service.getVendas()) {
            System.out.println("  [#" + v.getId() + "] " + v);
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

    /** BigDecimal: comparação de igualdade é por compareTo — equals também
     *  exige a mesma escala (80.0 não "equals" 80.00), armadilha clássica. */
    private static void verificarValor(String descricao, BigDecimal esperado, BigDecimal obtido) {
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
