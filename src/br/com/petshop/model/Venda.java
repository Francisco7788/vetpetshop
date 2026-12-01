package br.com.petshop.model;

import br.com.petshop.exception.TransicaoInvalidaException;
import br.com.petshop.util.Relogio;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Venda — UML: -status, -dataHora, +addItem, +calcularTotal, +pagar, +cancelar.
 *
 * A máquina de estados vive no enum StatusVenda (mesma ideia do Agendamento).
 * Regras que envolvem o mundo (estoque, troco, prazo de troca) ficam no
 * VendaService. Dinheiro é BigDecimal, nunca double.
 */
public class Venda implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private StatusVenda status;
    private LocalDateTime dataHora;
    private String motivoTroca;

    // Associações do UML: Cliente "realiza" / Funcionario "vende" /
    // ItemVenda 1..* / Pagamento 0..1
    private Cliente cliente;
    private Funcionario vendedor;
    private final List<ItemVenda> itens = new ArrayList<ItemVenda>();
    private Pagamento pagamento;
    private LocalDateTime dataPagamento;

    public Venda(Cliente cliente, Funcionario vendedor) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente é obrigatório");
        }
        if (vendedor == null) {
            throw new IllegalArgumentException("Vendedor é obrigatório");
        }
        this.cliente = cliente;
        this.vendedor = vendedor;
        this.dataHora = Relogio.agora();
        this.status = StatusVenda.ABERTA;
    }

    public Long getId() {
        return id;
    }

    /** Usado pelo repositório ao salvar/carregar. */
    public void setId(Long id) {
        this.id = id;
    }

    public StatusVenda getStatus() {
        return status;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Funcionario getVendedor() {
        return vendedor;
    }

    public List<ItemVenda> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public Pagamento getPagamento() {
        return pagamento;
    }

    public LocalDateTime getDataPagamento() {
        return dataPagamento;
    }

    public String getMotivoTroca() {
        return motivoTroca;
    }

    /** REGRA: itens só entram em venda ABERTA. */
    public void addItem(ItemVenda item) {
        if (item == null) {
            throw new IllegalArgumentException("Item não pode ser nulo");
        }
        if (status != StatusVenda.ABERTA) {
            throw new IllegalStateException(
                    "Só é possível adicionar itens a uma venda ABERTA (venda " + status + ")");
        }
        itens.add(item);
    }

    /** UML: calcularTotal() — soma dos subtotais dos itens. */
    public BigDecimal calcularTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemVenda item : itens) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    /**
     * REGRA: venda sem itens não pode ser paga; só venda ABERTA vira PAGA
     * (fora disso, TransicaoInvalidaException).
     */
    public void pagar(Pagamento pagamento) {
        if (pagamento == null) {
            throw new IllegalArgumentException("Pagamento é obrigatório");
        }
        if (itens.isEmpty()) {
            throw new IllegalStateException("Venda sem itens não pode ser paga");
        }
        transicionar(StatusVenda.PAGA);
        this.pagamento = pagamento;
        this.dataPagamento = Relogio.agora();
    }

    /** UML: cancelar() — ABERTA -> CANCELADA. */
    public void cancelar() {
        transicionar(StatusVenda.CANCELADA);
    }

    /** Complemento da máquina de estados do UML: PAGA -> TROCADA (exige motivo). */
    public void trocar(String motivo) {
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("Motivo da troca é obrigatório");
        }
        transicionar(StatusVenda.TROCADA);
        this.motivoTroca = motivo.trim();
    }

    private void transicionar(StatusVenda destino) {
        if (!status.podeTransicionarPara(destino)) {
            throw new TransicaoInvalidaException(status, destino);
        }
        this.status = destino;
    }

    @Override
    public String toString() {
        return "Venda " + dataHora + " de " + cliente.getNome()
                + " (vendedor " + vendedor.getNome() + ") [" + status
                + ", itens: " + itens.size() + ", total R$ "
                + calcularTotal().toPlainString() + "]";
    }
}
