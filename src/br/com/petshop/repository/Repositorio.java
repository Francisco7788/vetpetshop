/**
 * Remove o animal da lista do dono. O histórico (agendamentos e
 * atendimentos antigos) continua intacto, porque cada um guarda a própria
 * referência ao animal.
 */
public void remover(Cliente dono, Animal animal) {
    if (dono == null || animal == null) {
        throw new IllegalArgumentException("Cliente e animal são obrigatórios");
    }
    if (!dono.getAnimais().contains(animal)) {
        throw new IllegalArgumentException(
                "O animal " + animal.getNome() + " não pertence à cliente " + dono.getNome());
    }
    dono.removerAnimal(animal);
}

/**
 * Remove o produto do catálogo. REGRA: produto que já aparece em alguma
 * venda não pode ser removido (o ItemVenda aponta para ele; remover
 * quebraria o relatório de vendas).
 */
public void remover(Produto produto) {
    if (produto == null) {
        throw new IllegalArgumentException("Produto é obrigatório");
    }
    for (Venda venda : vendas) {
        for (ItemVenda item : venda.getItens()) {
            if (item.isDeProduto() && item.getProduto().equals(produto)) {
                throw new IllegalStateException(
                        "Produto já vendido não pode ser removido: " + produto.getNome());
            }
        }
    }
    if (!produtos.remove(produto)) {
        throw new IllegalArgumentException("Produto não está no repositório: " + produto.getNome());
    }
}
