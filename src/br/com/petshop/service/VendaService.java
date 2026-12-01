package br.com.petshop.service;

import br.com.petshop.exception.ProdutoVencidoException;
import br.com.petshop.model.Cliente;
import br.com.petshop.model.Funcionario;
import br.com.petshop.model.ItemVenda;
import br.com.petshop.model.Pagamento;
import br.com.petshop.model.Produto;
import br.com.petshop.model.Servico;
import br.com.petshop.model.StatusVenda;
import br.com.petshop.model.Venda;
import br.com.petshop.repository.Repositorio;
import br.com.petshop.util.Relogio;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

/**
 * VendaService — regras de negócio da venda.
 *
 * A entidade Venda protege a máquina de estados; aqui ficam as regras que
 * envolvem o mundo: validade e estoque do produto, troco por forma de
 * pagamento, prazo da troca e devolução de estoque. Dinheiro é BigDecimal;
 * as vendas ficam guardadas no Repositorio (camada de persistência), que
 * também atribui o id de cada venda.
 */
public class VendaService {

    /** Prazo máximo para troca, em dias após o pagamento. */
    private static final long PRAZO_TROCA_DIAS = 7;

    private final Repositorio repositorio;

    public VendaService(Repositorio repositorio) {
        if (repositorio == null) {
            throw new IllegalArgumentException("Repositório é obrigatório");
        }
        this.repositorio = repositorio;
    }

    /** Abre uma venda ABERTA para o cliente, vendida pelo funcionário. */
    public Venda abrirVenda(Cliente cliente, Funcionario vendedor) {
        Venda venda = new Venda(cliente, vendedor);
        repositorio.salvar(venda);
        cliente.addVenda(venda);
        vendedor.addVenda(venda);
        return venda;
    }

    /**
     * REGRA: produto vencido não é vendido (ProdutoVencidoException) e a
     * baixa respeita o estoque (EstoqueInsuficienteException). O estoque
     * baixa na hora e é devolvido se a venda for cancelada ou trocada.
     */
    public ItemVenda addItem(Venda venda, Produto produto, int quantidade) {
        exigirAberta(venda);
        if (produto.isVencido()) {
            throw new ProdutoVencidoException(produto);
        }
        produto.baixarEstoque(quantidade);
        ItemVenda item = new ItemVenda(produto, quantidade);
        venda.addItem(item);
        return item;
    }

    /** Item de serviço (sem estoque nem validade). */
    public ItemVenda addItem(Venda venda, Servico servico, int quantidade) {
        exigirAberta(venda);
        ItemVenda item = new ItemVenda(servico, quantidade);
        venda.addItem(item);
        return item;
    }

    /**
     * REGRA: o pagamento deve corresponder ao total da venda (com
     * BigDecimal a comparação é exata, sem tolerância). Troco conforme
     * a forma (Dinheiro devolve troco; Cartão/Pix cobram o valor exato);
     * pagamento a menos é recusado (PagamentoInsuficienteException). Se o
     * pagamento for recusado, a venda continua ABERTA (tudo-ou-nada).
     */
    public BigDecimal pagar(Venda venda, Pagamento pagamento, BigDecimal valorPago) {
        if (venda.getStatus() != StatusVenda.ABERTA) {
            throw new IllegalStateException(
                    "Só vendas ABERTAS podem ser pagas (venda " + venda.getStatus() + ")");
        }
        BigDecimal total = venda.calcularTotal();
        if (pagamento.getValor().compareTo(total) != 0) {
            throw new IllegalStateException("Pagamento de R$ "
                    + pagamento.getValor().toPlainString()
                    + " não corresponde ao total da venda: R$ " + total.toPlainString());
        }
        BigDecimal troco = pagamento.calcularTroco(valorPago);
        venda.pagar(pagamento);
        return troco;
    }

    /** REGRA: cancelamento devolve ao estoque os produtos vendidos. */
    public void cancelar(Venda venda) {
        venda.cancelar();
        devolverEstoque(venda);
    }

    /**
     * REGRA: troca só até 7 dias após o pagamento e exige motivo; devolve
     * ao estoque os produtos da venda trocada.
     */
    public void trocar(Venda venda, String motivo) {
        if (venda.getDataPagamento() == null) {
            throw new IllegalStateException("Troca só de venda PAGA");
        }
        long dias = Duration.between(venda.getDataPagamento(), Relogio.agora()).toDays();
        if (dias > PRAZO_TROCA_DIAS) {
            throw new IllegalStateException("Troca só até " + PRAZO_TROCA_DIAS
                    + " dias após o pagamento (faz " + dias + " dias)");
        }
        venda.trocar(motivo);
        devolverEstoque(venda);
    }

    private void exigirAberta(Venda venda) {
        if (venda.getStatus() != StatusVenda.ABERTA) {
            throw new IllegalStateException("Venda não está ABERTA: " + venda.getStatus());
        }
    }

    private void devolverEstoque(Venda venda) {
        for (ItemVenda item : venda.getItens()) {
            if (item.isDeProduto()) {
                item.getProduto().reporEstoque(item.getQuantidade());
            }
        }
    }

    /** Todas as vendas registradas (somente leitura). */
    public List<Venda> getVendas() {
        return repositorio.getVendas();
    }
}
