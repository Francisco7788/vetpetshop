package br.com.petshop.repository;

import br.com.petshop.model.Agendamento;
import br.com.petshop.model.Animal;
import br.com.petshop.model.Atendimento;
import br.com.petshop.model.Cliente;
import br.com.petshop.model.Funcionario;
import br.com.petshop.model.ItemVenda;
import br.com.petshop.model.Produto;
import br.com.petshop.model.Servico;
import br.com.petshop.model.Venda;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Repositorio — camada de PERSISTÊNCIA (requisito 1.h): guarda todo o
 * estado do petshop em ARQUIVO BINÁRIO (serialização de objetos) e atribui
 * os ids das entidades (pessoas, animais, produtos, agendamentos, vendas
 * e atendimentos).
 *
 * REGRA dos ids: a igualdade das entidades é por id OU por identidade
 * (mesmo objeto). O repositório é quem atribui o id — é isso que faz o
 * cliente.getAnimais().contains(animal) e o teste de conflito de agenda
 * (existente.getVeterinario().equals(veterinario)) reconhecerem, depois
 * de carregar do arquivo ou ao recriar, uma instância diferente da mesma
 * entidade. Pessoas (Cliente e Funcionario) dividem a MESMA sequência de
 * id: um id nunca nasce duas vezes, nem entre as duas classes.
 *
 * REGRA de duplicado: nenhum salvar() aceita cadastrar duas vezes o
 * mesmo objeto (ou outra instância com o mesmo id). A checagem é por
 * equals — o id é o que dá a garantia; para quem não tem id e não
 * sobrescreve equals (Servico), só a MESMA instância é pega.
 */
public class Repositorio implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Arquivo de dados padrão (na pasta onde o programa roda). */
    public static final String ARQUIVO_PADRAO = "petshop.dat";

    // Estado persistido (um grafo só: vendas apontam para clientes,
    // produtos e pagamentos; agendamentos para clientes e veterinários)
    private final List<Cliente> clientes = new ArrayList<Cliente>();
    private final List<Funcionario> funcionarios = new ArrayList<Funcionario>();
    private final List<Produto> produtos = new ArrayList<Produto>();
    private final List<Servico> servicos = new ArrayList<Servico>();
    private final List<Agendamento> agendamentos = new ArrayList<Agendamento>();
    private final List<Venda> vendas = new ArrayList<Venda>();
    private final List<Atendimento> atendimentos = new ArrayList<Atendimento>();

    // Sequências de id (o repositório é quem atribui)
    private long seqPessoa = 1;
    private long seqAnimal = 1;
    private long seqProduto = 1;
    private long seqAgendamento = 1;
    private long seqVenda = 1;
    private long seqAtendimento = 1;

    /**
     * Cadastra o animal na cliente e atribui o id dele. NÃO cadastra a
     * pessoa: para a cliente ganhar id, cadastre-a com salvar(Cliente).
     */
    public Animal salvar(Cliente cliente, Animal animal) {
        if (cliente == null || animal == null) {
            throw new IllegalArgumentException("Cliente e animal são obrigatórios");
        }
        // REGRA de duplicado: o animal não é cadastrado duas vezes, nem
        // para a mesma cliente (delegado ao cadastrarAnimal) nem para outra
        for (Cliente c : clientes) {
            if (c.getAnimais().contains(animal)) {
                throw new IllegalStateException(
                        "Animal já cadastrado para " + c.getNome());
            }
        }
        cliente.cadastrarAnimal(animal);
        if (animal.getId() == null) {
            animal.setId(seqAnimal++);
        }
        return animal;
    }

    /** Cadastra a cliente e atribui o id dela (igualdade deixa de ser só identidade). */
    public Cliente salvar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo");
        }
        if (clientes.contains(cliente)) {
            throw new IllegalStateException(
                    "Cliente já cadastrada no repositório: " + cliente.getNome());
        }
        if (cliente.getId() == null) {
            cliente.setId(seqPessoa++);
        }
        clientes.add(cliente);
        return cliente;
    }

    /** Cadastra o funcionário e atribui o id dele. */
    public Funcionario salvar(Funcionario funcionario) {
        if (funcionario == null) {
            throw new IllegalArgumentException("Funcionário não pode ser nulo");
        }
        if (funcionarios.contains(funcionario)) {
            throw new IllegalStateException(
                    "Funcionário já cadastrado no repositório: " + funcionario.getNome());
        }
        if (funcionario.getId() == null) {
            funcionario.setId(seqPessoa++);
        }
        funcionarios.add(funcionario);
        return funcionario;
    }

    public Produto salvar(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo");
        }
        if (produtos.contains(produto)) {
            throw new IllegalStateException(
                    "Produto já cadastrado no repositório: " + produto.getNome());
        }
        if (produto.getId() == null) {
            produto.setId(seqProduto++);
        }
        produtos.add(produto);
        return produto;
    }

    /** Sem id e sem equals: só a MESMA instância é pega como duplicado (ver javadoc da classe). */
    public Servico salvar(Servico servico) {
        if (servico == null) {
            throw new IllegalArgumentException("Serviço não pode ser nulo");
        }
        if (servicos.contains(servico)) {
            throw new IllegalStateException(
                    "Serviço já cadastrado no repositório: " + servico.getDescricao());
        }
        servicos.add(servico);
        return servico;
    }

    /** Registra o agendamento e atribui o id dele (usado pelo AgendamentoService). */
    public Agendamento salvar(Agendamento agendamento) {
        if (agendamento == null) {
            throw new IllegalArgumentException("Agendamento não pode ser nulo");
        }
        if (agendamentos.contains(agendamento)) {
            throw new IllegalStateException("Agendamento já registrado no repositório");
        }
        if (agendamento.getId() == null) {
            agendamento.setId(seqAgendamento++);
        }
        agendamentos.add(agendamento);
        return agendamento;
    }

    /** Registra a venda e atribui o id dela (usado pelo VendaService). */
    public Venda salvar(Venda venda) {
        if (venda == null) {
            throw new IllegalArgumentException("Venda não pode ser nula");
        }
        if (vendas.contains(venda)) {
            throw new IllegalStateException("Venda já registrada no repositório");
        }
        if (venda.getId() == null) {
            venda.setId(seqVenda++);
        }
        vendas.add(venda);
        return venda;
    }

    /** Registra o atendimento e atribui o id dele. */
    public Atendimento salvar(Atendimento atendimento) {
        if (atendimento == null) {
            throw new IllegalArgumentException("Atendimento não pode ser nulo");
        }
        if (atendimentos.contains(atendimento)) {
            throw new IllegalStateException("Atendimento já registrado no repositório");
        }
        if (atendimento.getId() == null) {
            atendimento.setId(seqAtendimento++);
        }
        atendimentos.add(atendimento);
        return atendimento;
    }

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

    public List<Cliente> getClientes() {
        return Collections.unmodifiableList(clientes);
    }

    public List<Funcionario> getFuncionarios() {
        return Collections.unmodifiableList(funcionarios);
    }

    public List<Produto> getProdutos() {
        return Collections.unmodifiableList(produtos);
    }

    public List<Servico> getServicos() {
        return Collections.unmodifiableList(servicos);
    }

    public List<Agendamento> getAgendamentos() {
        return Collections.unmodifiableList(agendamentos);
    }

    public List<Venda> getVendas() {
        return Collections.unmodifiableList(vendas);
    }

    public List<Atendimento> getAtendimentos() {
        return Collections.unmodifiableList(atendimentos);
    }

    /** Salva todo o estado no arquivo binário (requisito 1.h). */
    public void salvarEmArquivo(String caminho) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(caminho))) {
            out.writeObject(this);
        }
    }

    public void salvarEmArquivo() throws IOException {
        salvarEmArquivo(ARQUIVO_PADRAO);
    }

    /**
     * Carrega o estado do arquivo binário. Arquivo inexistente devolve um
     * repositório NOVO (primeira execução); arquivo de outra coisa é erro.
     */
    public static Repositorio carregarDeArquivo(String caminho)
            throws IOException, ClassNotFoundException {
        File arquivo = new File(caminho);
        if (!arquivo.exists()) {
            return new Repositorio();
        }
        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(arquivo))) {
            return (Repositorio) in.readObject();
        }
    }

    public static Repositorio carregarDeArquivo()
            throws IOException, ClassNotFoundException {
        return carregarDeArquivo(ARQUIVO_PADRAO);
    }
}
