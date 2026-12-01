package br.com.petshop.repository;

import br.com.petshop.model.Agendamento;
import br.com.petshop.model.Animal;
import br.com.petshop.model.Atendimento;
import br.com.petshop.model.Cliente;
import br.com.petshop.model.Funcionario;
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
 * os ids das entidades.
 *
 * REGRA dos ids: a igualdade de Animal (e das demais entidades) é por id
 * OU por identidade (mesmo objeto). O repositório é quem atribui o id —
 * é isso que faz o cliente.getAnimais().contains(animal) reconhecer,
 * depois de carregar do arquivo, uma instância diferente do mesmo animal.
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
    private long seqAnimal = 1;
    private long seqProduto = 1;
    private long seqAgendamento = 1;
    private long seqVenda = 1;
    private long seqAtendimento = 1;

    /** Cadastra o animal no cliente e atribui o id dele. */
    public Animal salvar(Cliente cliente, Animal animal) {
        cliente.cadastrarAnimal(animal);
        animal.setId(seqAnimal++);
        return animal;
    }

    public Cliente salvar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo");
        }
        clientes.add(cliente);
        return cliente;
    }

    public Funcionario salvar(Funcionario funcionario) {
        if (funcionario == null) {
            throw new IllegalArgumentException("Funcionário não pode ser nulo");
        }
        funcionarios.add(funcionario);
        return funcionario;
    }

    public Produto salvar(Produto produto) {
        produto.setId(seqProduto++);
        produtos.add(produto);
        return produto;
    }

    public Servico salvar(Servico servico) {
        if (servico == null) {
            throw new IllegalArgumentException("Serviço não pode ser nulo");
        }
        servicos.add(servico);
        return servico;
    }

    /** Registra o agendamento e atribui o id dele (usado pelo AgendamentoService). */
    public Agendamento salvar(Agendamento agendamento) {
        agendamento.setId(seqAgendamento++);
        agendamentos.add(agendamento);
        return agendamento;
    }

    /** Registra a venda e atribui o id dela (usado pelo VendaService). */
    public Venda salvar(Venda venda) {
        venda.setId(seqVenda++);
        vendas.add(venda);
        return venda;
    }

    /** Registra o atendimento e atribui o id dele. */
    public Atendimento salvar(Atendimento atendimento) {
        atendimento.setId(seqAtendimento++);
        atendimentos.add(atendimento);
        return atendimento;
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
        ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(caminho));
        try {
            out.writeObject(this);
        } finally {
            out.close();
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
        ObjectInputStream in = new ObjectInputStream(new FileInputStream(arquivo));
        try {
            return (Repositorio) in.readObject();
        } finally {
            in.close();
        }
    }

    public static Repositorio carregarDeArquivo()
            throws IOException, ClassNotFoundException {
        return carregarDeArquivo(ARQUIVO_PADRAO);
    }
}
