package br.com.petshop.exception;

/**
 * TransicaoInvalidaException — UML (camadas): TransicaoInvalidaException(de, para).
 *
 * REGRA: lançada quando a máquina de estados não permite a mudança de status
 * (ex.: cancelar um agendamento já CONCLUIDO). Aceita Object para servir
 * também para a máquina de estados da Venda (StatusVenda), na etapa de vendas.
 */
public class TransicaoInvalidaException extends RuntimeException {

    private final Object de;
    private final Object para;

    public TransicaoInvalidaException(Object de, Object para) {
        super("Transição inválida de status: " + de + " -> " + para);
        this.de = de;
        this.para = para;
    }

    public Object getDe() {
        return de;
    }

    public Object getPara() {
        return para;
    }
}
