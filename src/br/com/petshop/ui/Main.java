package br.com.petshop.ui;

import br.com.petshop.model.Agendamento;
import br.com.petshop.model.Animal;
import br.com.petshop.model.Atendimento;
import br.com.petshop.model.BanhoETosa;
import br.com.petshop.model.Cachorro;
import br.com.petshop.model.Cartao;
import br.com.petshop.model.Cliente;
import br.com.petshop.model.ConsultaVeterinaria;
import br.com.petshop.model.Dinheiro;
import br.com.petshop.model.Funcionario;
import br.com.petshop.model.Gato;
import br.com.petshop.model.HorarioDisponivel;
import br.com.petshop.model.Hospedagem;
import br.com.petshop.model.ItemVenda;
import br.com.petshop.model.Pagamento;
import br.com.petshop.model.Perfil;
import br.com.petshop.model.Pessoa;
import br.com.petshop.model.Pix;
import br.com.petshop.model.Porte;
import br.com.petshop.model.Produto;
import br.com.petshop.model.Servico;
import br.com.petshop.model.StatusAgendamento;
import br.com.petshop.model.StatusVenda;
import br.com.petshop.model.Usuario;
import br.com.petshop.model.Venda;
import br.com.petshop.model.Veterinario;
import br.com.petshop.repository.Repositorio;
import br.com.petshop.service.AgendamentoService;
import br.com.petshop.service.VendaService;
import br.com.petshop.util.Relogio;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Main — camada de APRESENTAÇÃO (etapa 5): menu de console.
 *
 * Esta classe NÃO tem regra de negócio: ela só pergunta os dados, chama os
 * services/entidades (que aplicam as regras e lançam exceção quando algo é
 * recusado) e mostra o resultado. Toda exceção de negócio é capturada em
 * acao() e mostrada como mensagem, sem derrubar o programa.
 *
 * Os dados são salvos em petshop.dat depois de cada ação e ao sair.
 * CRUD completo: cadastro, listagem, EDIÇÃO (cliente e produto) e REMOÇÃO
 * (animal e produto).
 */
public class Main {

    private static Repositorio repo;
    private static AgendamentoService agendamentoService;
    private static VendaService vendaService;
    private static Funcionario logado;

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    public static void main(String[] args) {
        iniciar();
        try {
            if (login()) {
                menuPrincipal();
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada encerrada.");
        }
        encerrar();
    }

    // =====================================================================
    // Ciclo de vida
    // =====================================================================

    private static void iniciar() {
        System.out.println("=====================================");
        System.out.println("   PETSHOP / CLÍNICA VETERINÁRIA");
        System.out.println("=====================================");
        try {
            repo = Repositorio.carregarDeArquivo();
        } catch (IOException e) {
            erroFatalArquivo(e);
        } catch (ClassNotFoundException e) {
            erroFatalArquivo(e);
        }
        agendamentoService = new AgendamentoService(repo);
        vendaService = new VendaService(repo);

        if (repo.getFuncionarios().isEmpty()) {
            Funcionario admin = new Funcionario("Administrador", "00000000000", "ADM001",
                    new BigDecimal("3000.00"));
            admin.setUsuario(new Usuario("admin", "admin123", Perfil.ADMIN));
            repo.salvar(admin);
            salvarArquivo();
            System.out.println("Primeira execução! Entre com  login: admin  senha: admin123");
        }
    }

    /** Arquivo ilegível: para o programa em vez de sobrescrever os dados antigos. */
    private static void erroFatalArquivo(Exception e) {
        System.out.println("Não foi possível ler o arquivo " + Repositorio.ARQUIVO_PADRAO
                + " (" + e.getMessage() + ").");
        System.out.println("Apague ou renomeie esse arquivo para começar do zero.");
        System.exit(1);
    }

    private static void encerrar() {
        salvarArquivo();
        System.out.println("Dados salvos. Até logo!");
    }

    private static void salvarArquivo() {
        try {
            repo.salvarEmArquivo();
        } catch (IOException e) {
            System.out.println("  ! Aviso: não consegui salvar os dados: " + e.getMessage());
        }
    }

    // =====================================================================
    // Login
    // =====================================================================

    private static boolean login() {
        for (int tentativa = 1; tentativa <= 3; tentativa++) {
            System.out.print("Login (vazio para sair): ");
            String login = Entrada.lerTextoOpcional();
            if (login.isEmpty()) {
                return false; // saída voluntária
            }
            String senha = Entrada.lerTexto("Senha");
            Funcionario f = autenticar(login, senha);
            if (f != null) {
                logado = f;
                System.out.println("\nBem-vindo(a), " + f.getNome() + "!");
                return true;
            }
            System.out.println("  Login ou senha inválidos (ou usuário inativo).");
        }
        System.out.println("Tentativas esgotadas.");
        return false;
    }

    private static Funcionario autenticar(String login, String senha) {
        for (Funcionario f : repo.getFuncionarios()) {
            Usuario u = f.getUsuario();
            if (u != null && u.autenticar(login, senha)) {
                return f;
            }
        }
        return null;
    }

    private static Perfil perfil() {
        return logado.getUsuario().getPerfil();
    }

    private static boolean isAdmin() {
        return perfil() == Perfil.ADMIN;
    }

    // =====================================================================
    // Menus
    // =====================================================================

    private static void menuPrincipal() {
        int op;
        do {
            System.out.println("\n--- MENU PRINCIPAL --- (" + logado.getNome() + " | " + perfil() + ")");
            boolean cadastra = isAdmin() || perfil() == Perfil.RECEPCIONISTA;
            boolean atende = isAdmin() || perfil() == Perfil.VETERINARIO;
            if (cadastra) {
                System.out.println("1. Cadastros");
            }
            System.out.println("2. Agendamentos");
            if (atende) {
                System.out.println("3. Atendimento (consulta)");
            }
            System.out.println("4. Vendas e trocas");
            System.out.println("5. Consultas e relatórios");
            if (isAdmin()) {
                System.out.println("6. Administração");
            }
            System.out.println("0. Sair");
            op = Entrada.lerInt("Opção");
            if (op == 1 && cadastra) {
                menuCadastros();
            } else if (op == 2) {
                menuAgendamentos();
            } else if (op == 3 && atende) {
                acao(Main::registrarAtendimento);
            } else if (op == 4) {
                menuVendas();
            } else if (op == 5) {
                menuRelatorios();
            } else if (op == 6 && isAdmin()) {
                menuAdmin();
            } else if (op != 0) {
                System.out.println("Opção inválida.");
            }
        } while (op != 0);
    }

    private static void menuCadastros() {
        int op;
        do {
            System.out.println("\n--- CADASTROS ---");
            System.out.println("1. Cliente");
            System.out.println("2. Animal (de um cliente)");
            System.out.println("3. Produto");
            System.out.println("4. Serviço");
            if (isAdmin()) {
                System.out.println("5. Funcionário (com login)");
                System.out.println("6. Veterinário (com login)");
            }
            System.out.println("7. Editar cliente");
            System.out.println("8. Editar preço de produto");
            System.out.println("9. Repor estoque de produto");
            System.out.println("10. Remover animal");
            System.out.println("11. Remover produto");
            System.out.println("0. Voltar");
            op = Entrada.lerInt("Opção");
            if (op == 1) {
                acao(Main::cadastrarCliente);
            } else if (op == 2) {
                acao(Main::cadastrarAnimal);
            } else if (op == 3) {
                acao(Main::cadastrarProduto);
            } else if (op == 4) {
                acao(Main::cadastrarServico);
            } else if (op == 5 && isAdmin()) {
                acao(Main::cadastrarFuncionario);
            } else if (op == 6 && isAdmin()) {
                acao(Main::cadastrarVeterinario);
            } else if (op == 7) {
                acao(Main::editarCliente);
            } else if (op == 8) {
                acao(Main::editarProduto);
            } else if (op == 9) {
                acao(Main::reporEstoque);
            } else if (op == 10) {
                acao(Main::removerAnimal);
            } else if (op == 11) {
                acao(Main::removerProduto);
            } else if (op != 0) {
                System.out.println("Opção inválida.");
            }
        } while (op != 0);
    }

    private static void menuAgendamentos() {
        int op;
        do {
            System.out.println("\n--- AGENDAMENTOS ---");
            System.out.println("1. Agendar");
            System.out.println("2. Confirmar (até 24h antes)");
            System.out.println("3. Check-in (só no dia)");
            System.out.println("4. Cancelar (exige motivo)");
            System.out.println("5. Marcar falta (cliente confirmado que não veio)");
            System.out.println("6. Ofertar horário de veterinário");
            System.out.println("7. Listar agendamentos");
            System.out.println("0. Voltar");
            op = Entrada.lerInt("Opção");
            if (op == 1) {
                acao(Main::agendar);
            } else if (op == 2) {
                acao(Main::confirmarAgendamento);
            } else if (op == 3) {
                acao(Main::checkIn);
            } else if (op == 4) {
                acao(Main::cancelarAgendamento);
            } else if (op == 5) {
                acao(Main::marcarFalta);
            } else if (op == 6) {
                acao(Main::ofertarHorario);
            } else if (op == 7) {
                acao(Main::listarAgendamentos);
            } else if (op != 0) {
                System.out.println("Opção inválida.");
            }
        } while (op != 0);
    }

    private static void menuVendas() {
        int op;
        do {
            System.out.println("\n--- VENDAS ---");
            System.out.println("1. Abrir venda");
            System.out.println("2. Adicionar item (produto ou serviço)");
            System.out.println("3. Pagar (dinheiro / cartão / Pix)");
            System.out.println("4. Cancelar venda aberta");
            System.out.println("5. Trocar (até 7 dias após o pagamento)");
            System.out.println("0. Voltar");
            op = Entrada.lerInt("Opção");
            if (op == 1) {
                acao(Main::abrirVenda);
            } else if (op == 2) {
                acao(Main::adicionarItem);
            } else if (op == 3) {
                acao(Main::pagarVenda);
            } else if (op == 4) {
                acao(Main::cancelarVenda);
            } else if (op == 5) {
                acao(Main::trocarVenda);
            } else if (op != 0) {
                System.out.println("Opção inválida.");
            }
        } while (op != 0);
    }

    private static void menuRelatorios() {
        int op;
        do {
            System.out.println("\n--- CONSULTAS E RELATÓRIOS ---");
            System.out.println("1. Clientes e animais");
            System.out.println("2. Estoque de produtos");
            System.out.println("3. Serviços");
            System.out.println("4. Vendas");
            System.out.println("5. Atendimentos realizados");
            System.out.println("6. Salários e comissões");
            System.out.println("0. Voltar");
            op = Entrada.lerInt("Opção");
            if (op == 1) {
                acao(Main::relatorioClientes);
            } else if (op == 2) {
                acao(Main::relatorioEstoque);
            } else if (op == 3) {
                acao(Main::relatorioServicos);
            } else if (op == 4) {
                acao(Main::relatorioVendas);
            } else if (op == 5) {
                acao(Main::relatorioAtendimentos);
            } else if (op == 6) {
                acao(Main::relatorioSalarios);
            } else if (op != 0) {
                System.out.println("Opção inválida.");
            }
        } while (op != 0);
    }

    private static void menuAdmin() {
        int op;
        do {
            System.out.println("\n--- ADMINISTRAÇÃO ---");
            System.out.println("1. Criar dados de exemplo (para demonstração)");
            System.out.println("2. Simular data/hora do sistema (demonstração)");
            System.out.println("3. Voltar ao relógio real");
            System.out.println("4. Mostrar data/hora atual do sistema");
            System.out.println("0. Voltar");
            op = Entrada.lerInt("Opção");
            if (op == 1) {
                acao(Main::criarDadosExemplo);
            } else if (op == 2) {
                acao(Main::simularRelogio);
            } else if (op == 3) {
                acao(() -> {
                    Relogio.restaurar();
                    System.out.println("Relógio real restaurado: " + fmt(Relogio.agora()));
                });
            } else if (op == 4) {
                acao(() -> System.out.println("Agora (sistema): " + fmt(Relogio.agora())));
            } else if (op != 0) {
                System.out.println("Opção inválida.");
            }
        } while (op != 0);
    }

    // =====================================================================
    // Executor com tratamento de erro
    // =====================================================================

    /**
     * Roda uma ação do menu. Exceções de negócio (HorarioConflitante,
     * EstoqueInsuficiente, PagamentoInsuficiente, IllegalStateException...)
     * viram mensagem na tela; o programa continua. Salva após cada ação.
     */
    private static void acao(Runnable r) {
        try {
            r.run();
        } catch (NoSuchElementException e) {
            throw e; // teclado fechado: deixa o main encerrar
        } catch (RuntimeException e) {
            String m = (e.getMessage() != null) ? e.getMessage() : e.getClass().getSimpleName();
            System.out.println("\n  ✗ Não foi possível: " + m);
        }
        salvarArquivo();
        Entrada.pausar();
    }

    // =====================================================================
    // Cadastros
    // =====================================================================

    private static void cadastrarCliente() {
        String nome = Entrada.lerTexto("Nome");
        String cpf = Entrada.lerTexto("CPF (11 dígitos, só números)");
        String endereco = Entrada.lerTexto("Endereço");
        exigirCpfNovo(repo.getClientes(), cpf, "cliente");
        Cliente c = repo.salvar(new Cliente(nome, cpf, endereco));
        System.out.println("✓ Cliente cadastrado: " + c.getNome());
    }

    private static void cadastrarAnimal() {
        Cliente dono = Entrada.escolher("Dono do animal:", repo.getClientes(), Main::descCliente);
        if (dono == null) {
            return;
        }
        String tipo = Entrada.escolher("Espécie:", Arrays.asList("Cachorro", "Gato"));
        if (tipo == null) {
            return;
        }
        String nome = Entrada.lerTexto("Nome do animal");
        int idade = Entrada.lerInt("Idade (anos)");
        double peso = Entrada.lerDouble("Peso (kg)");
        Animal animal;
        if (tipo.equals("Cachorro")) {
            animal = new Cachorro(nome, idade, peso, Entrada.lerTexto("Raça"));
        } else {
            animal = new Gato(nome, idade, peso, Entrada.lerTexto("Pelagem"));
        }
        repo.salvar(dono, animal);
        System.out.println("✓ Animal cadastrado: " + animal.getNome() + " (dono: " + dono.getNome() + ")");
    }

    private static void cadastrarProduto() {
        String nome = Entrada.lerTexto("Nome do produto");
        BigDecimal preco = Entrada.lerDinheiro("Preço (R$)");
        int estoque = Entrada.lerInt("Quantidade em estoque");
        int minimo = Entrada.lerInt("Estoque mínimo (alerta)");
        LocalDate validade = Entrada.lerData("Validade");
        Produto p = repo.salvar(new Produto(nome, preco, estoque, minimo, validade));
        System.out.println("✓ Produto cadastrado: " + p.getNome());
    }

    private static void cadastrarServico() {
        String tipo = Entrada.escolher("Tipo de serviço:",
                Arrays.asList("Banho e tosa", "Consulta veterinária", "Hospedagem"));
        if (tipo == null) {
            return;
        }
        String descricao = Entrada.lerTexto("Descrição");
        Servico s;
        if (tipo.equals("Banho e tosa")) {
            BigDecimal base = Entrada.lerDinheiro("Preço base (R$)");
            Porte porte = Entrada.escolher("Porte do animal:", Arrays.asList(Porte.values()));
            if (porte == null) {
                return;
            }
            s = new BanhoETosa(descricao, base, porte);
        } else if (tipo.equals("Consulta veterinária")) {
            s = new ConsultaVeterinaria(descricao, Entrada.lerDinheiro("Preço (R$)"));
        } else {
            BigDecimal diaria = Entrada.lerDinheiro("Diária (R$)");
            int dias = Entrada.lerInt("Quantidade de dias");
            boolean vip = Entrada.confirmar("Área VIP (50% a mais por dia)?");
            s = new Hospedagem(descricao, diaria, dias, vip);
        }
        repo.salvar(s);
        System.out.println("✓ Serviço cadastrado: " + s.getDescricao()
                + " — preço calculado: " + rs(s.calcularPreco()));
    }

    private static void cadastrarFuncionario() {
        Perfil p = Entrada.escolher("Perfil de acesso:", Arrays.asList(Perfil.ADMIN, Perfil.RECEPCIONISTA));
        if (p == null) {
            return;
        }
        String nome = Entrada.lerTexto("Nome");
        String cpf = Entrada.lerTexto("CPF (11 dígitos, só números)");
        String matricula = Entrada.lerTexto("Matrícula");
        BigDecimal salario = Entrada.lerDinheiro("Salário base (R$)");
        String login = Entrada.lerTexto("Login");
        String senha = Entrada.lerTexto("Senha (mín. 6 caracteres)");
        exigirCpfNovo(repo.getFuncionarios(), cpf, "funcionário");
        exigirLoginNovo(login);
        // Cria tudo antes de salvar: se algo for inválido, nada é gravado.
        Funcionario f = new Funcionario(nome, cpf, matricula, salario);
        f.setUsuario(new Usuario(login, senha, p));
        repo.salvar(f);
        System.out.println("✓ Funcionário cadastrado: " + f.getNome() + " (" + p + ")");
    }

    private static void cadastrarVeterinario() {
        String nome = Entrada.lerTexto("Nome");
        String cpf = Entrada.lerTexto("CPF (11 dígitos, só números)");
        String matricula = Entrada.lerTexto("Matrícula");
        BigDecimal salario = Entrada.lerDinheiro("Salário base (R$)");
        String crmv = Entrada.lerTexto("CRMV");
        String especialidade = Entrada.lerTexto("Especialidade");
        String login = Entrada.lerTexto("Login");
        String senha = Entrada.lerTexto("Senha (mín. 6 caracteres)");
        exigirCpfNovo(repo.getFuncionarios(), cpf, "funcionário");
        exigirLoginNovo(login);
        Veterinario v = new Veterinario(nome, cpf, matricula, salario, crmv, especialidade);
        v.setUsuario(new Usuario(login, senha, Perfil.VETERINARIO));
        repo.salvar(v);
        System.out.println("✓ Veterinário cadastrado: " + v.getNome());
    }

    // =====================================================================
    // Edição e remoção (o "U" e o "D" do CRUD)
    // =====================================================================

    /** Edita nome e/ou endereço de um cliente (os setters validam). */
    private static void editarCliente() {
        Cliente c = Entrada.escolher("Cliente a editar:", repo.getClientes(), Main::descCliente);
        if (c == null) {
            return;
        }
        String campo = Entrada.escolher("Editar:", Arrays.asList("Nome", "Endereço"));
        if (campo == null) {
            return;
        }
        if (campo.equals("Nome")) {
            c.setNome(Entrada.lerTexto("Novo nome"));
        } else {
            c.setEndereco(Entrada.lerTexto("Novo endereço"));
        }
        System.out.println("✓ Cliente atualizado: " + descCliente(c));
    }

    /** Edita o preço de um produto. Itens de vendas antigas guardam o preço congelado. */
    private static void editarProduto() {
        Produto p = Entrada.escolher("Produto a editar:", repo.getProdutos(), Main::descProduto);
        if (p == null) {
            return;
        }
        System.out.println("(itens de vendas já registradas mantêm o preço da hora da venda)");
        p.setPreco(Entrada.lerDinheiro("Novo preço (R$)"));
        System.out.println("✓ Preço atualizado: " + descProduto(p));
    }

    /** Acrescenta unidades ao estoque (compra de reposição). */
    private static void reporEstoque() {
        Produto p = Entrada.escolher("Produto para repor:", repo.getProdutos(), Main::descProduto);
        if (p == null) {
            return;
        }
        int qtd = Entrada.lerInt("Quantidade a acrescentar");
        p.reporEstoque(qtd);
        System.out.println("✓ Estoque atualizado: " + descProduto(p));
    }

    /** Remove um animal de um cliente (o histórico de agendamentos fica intacto). */
    private static void removerAnimal() {
        Cliente dono = Entrada.escolher("Dono do animal:", repo.getClientes(), Main::descCliente);
        if (dono == null) {
            return;
        }
        Animal a = Entrada.escolher("Animal a remover:", dono.getAnimais());
        if (a == null) {
            return;
        }
        repo.remover(dono, a);
        System.out.println("✓ Animal removido: " + a.getNome());
    }

    /** Remove um produto do catálogo — bloqueado se ele aparece em alguma venda. */
    private static void removerProduto() {
        Produto p = Entrada.escolher("Produto a remover:", repo.getProdutos(), Main::descProduto);
        if (p == null) {
            return;
        }
        repo.remover(p);
        System.out.println("✓ Produto removido: " + p.getNome());
    }

    // =====================================================================
    // Agendamentos
    // =====================================================================

    private static void agendar() {
        Cliente cliente = Entrada.escolher("Cliente:", repo.getClientes(), Main::descCliente);
        if (cliente == null) {
            return;
        }
        Animal animal = Entrada.escolher("Animal:", cliente.getAnimais());
        if (animal == null) {
            return;
        }
        Veterinario vet = Entrada.escolher("Veterinário:", veterinarios(), Main::descVeterinario);
        if (vet == null) {
            return;
        }
        List<HorarioDisponivel> livres = new ArrayList<HorarioDisponivel>();
        for (HorarioDisponivel h : vet.getHorarios()) {
            if (!h.isOcupado()) {
                livres.add(h);
            }
        }
        HorarioDisponivel horario = Entrada.escolher("Horário livre:", livres, Main::descHorario);
        if (horario == null) {
            return;
        }
        Agendamento ag = agendamentoService.agendar(cliente, animal, vet, horario);
        System.out.println("✓ Agendado: " + descAgendamento(ag));
    }

    private static void confirmarAgendamento() {
        Agendamento ag = Entrada.escolher("Agendamento a confirmar:",
                agendamentosCom(StatusAgendamento.AGENDADO), Main::descAgendamento);
        if (ag == null) {
            return;
        }
        agendamentoService.confirmar(ag);
        System.out.println("✓ Confirmado: " + descAgendamento(ag));
    }

    private static void checkIn() {
        Agendamento ag = Entrada.escolher("Agendamento para check-in:",
                agendamentosCom(StatusAgendamento.CONFIRMADO), Main::descAgendamento);
        if (ag == null) {
            return;
        }
        agendamentoService.checkIn(ag);
        System.out.println("✓ Check-in feito: " + descAgendamento(ag));
    }

    private static void cancelarAgendamento() {
        Agendamento ag = Entrada.escolher("Agendamento a cancelar:",
                agendamentosCom(StatusAgendamento.AGENDADO, StatusAgendamento.CONFIRMADO),
                Main::descAgendamento);
        if (ag == null) {
            return;
        }
        String motivo = Entrada.lerTexto("Motivo do cancelamento");
        agendamentoService.cancelar(ag, motivo);
        System.out.println("✓ Cancelado. O horário voltou a ficar disponível.");
    }

    private static void marcarFalta() {
        Agendamento ag = Entrada.escolher("Cliente que faltou:",
                agendamentosCom(StatusAgendamento.CONFIRMADO), Main::descAgendamento);
        if (ag == null) {
            return;
        }
        agendamentoService.marcarFalta(ag);
        System.out.println("✓ Falta registrada.");
    }

    private static void ofertarHorario() {
        Veterinario vet;
        if (logado instanceof Veterinario) {
            vet = (Veterinario) logado; // veterinário só oferta os próprios horários
        } else {
            vet = Entrada.escolher("Veterinário:", veterinarios(), Main::descVeterinario);
        }
        if (vet == null) {
            return;
        }
        LocalDateTime inicio = Entrada.lerDataHora("Início");
        LocalDateTime fim = Entrada.lerDataHora("Fim");
        HorarioDisponivel h = vet.ofertarHorario(inicio, fim);
        System.out.println("✓ Horário ofertado por " + vet.getNome() + ": " + descHorario(h));
    }

    private static void listarAgendamentos() {
        List<Agendamento> todos = agendamentoService.getAgendamentos();
        if (todos.isEmpty()) {
            System.out.println("  (nenhum agendamento)");
        }
        for (Agendamento a : todos) {
            System.out.println("  " + descAgendamento(a));
        }
    }

    // =====================================================================
    // Atendimento
    // =====================================================================

    private static void registrarAtendimento() {
        List<Agendamento> emAtendimento = new ArrayList<Agendamento>();
        for (Agendamento a : agendamentosCom(StatusAgendamento.EM_ATENDIMENTO)) {
            // veterinário só vê os próprios atendimentos (igualdade por id/identidade)
            if (!(logado instanceof Veterinario) || a.getVeterinario().equals(logado)) {
                emAtendimento.add(a);
            }
        }
        Agendamento ag = Entrada.escolher("Atendimento em andamento (precisa de check-in):",
                emAtendimento, Main::descAgendamento);
        if (ag == null) {
            return;
        }
        String diagnostico = Entrada.lerTexto("Diagnóstico (obrigatório)");
        Atendimento at = ag.getVeterinario().realizarConsulta(ag, diagnostico);
        System.out.println("✓ Consulta registrada: " + at);
    }

    // =====================================================================
    // Vendas
    // =====================================================================

    private static void abrirVenda() {
        Cliente cliente = Entrada.escolher("Cliente:", repo.getClientes(), Main::descCliente);
        if (cliente == null) {
            return;
        }
        Venda v = vendaService.abrirVenda(cliente, logado);
        System.out.println("✓ Venda aberta para " + cliente.getNome() + ".");
        System.out.println("  Lembrete: com venda aberta o cliente fica inadimplente e não pode");
        System.out.println("  agendar até a venda ser paga ou cancelada.");
        System.out.println("  " + descVenda(v));
    }

    private static void adicionarItem() {
        Venda venda = Entrada.escolher("Venda aberta:", vendasCom(StatusVenda.ABERTA), Main::descVenda);
        if (venda == null) {
            return;
        }
        String tipo = Entrada.escolher("Adicionar:", Arrays.asList("Produto", "Serviço"));
        if (tipo == null) {
            return;
        }
        ItemVenda item;
        if (tipo.equals("Produto")) {
            Produto p = Entrada.escolher("Produto:", repo.getProdutos(), Main::descProduto);
            if (p == null) {
                return;
            }
            int qtd = Entrada.lerInt("Quantidade");
            item = vendaService.addItem(venda, p, qtd);
        } else {
            Servico s = Entrada.escolher("Serviço:", repo.getServicos(), Main::descServico);
            if (s == null) {
                return;
            }
            int qtd = Entrada.lerInt("Quantidade");
            item = vendaService.addItem(venda, s, qtd);
        }
        System.out.println("✓ Item adicionado: " + item);
        System.out.println("  Total da venda agora: " + rs(venda.calcularTotal()));
    }

    private static void pagarVenda() {
        Venda venda = Entrada.escolher("Venda a pagar:", vendasCom(StatusVenda.ABERTA), Main::descVenda);
        if (venda == null) {
            return;
        }
        BigDecimal total = venda.calcularTotal();
        System.out.println("Total a pagar: " + rs(total));
        String forma = Entrada.escolher("Forma de pagamento:", Arrays.asList("Dinheiro", "Cartão", "Pix"));
        if (forma == null) {
            return;
        }
        Pagamento pagamento;
        BigDecimal valorPago;
        if (forma.equals("Dinheiro")) {
            pagamento = new Dinheiro(total);
            valorPago = Entrada.lerDinheiro("Valor entregue pelo cliente (R$)");
        } else {
            pagamento = forma.equals("Cartão") ? new Cartao(total) : new Pix(total);
            valorPago = total; // cartão e Pix cobram exatamente o valor
        }
        BigDecimal troco = vendaService.pagar(venda, pagamento, valorPago);
        System.out.println("✓ Pagamento em " + forma + " registrado. Troco: " + rs(troco));
    }

    private static void cancelarVenda() {
        Venda venda = Entrada.escolher("Venda a cancelar:", vendasCom(StatusVenda.ABERTA), Main::descVenda);
        if (venda == null) {
            return;
        }
        vendaService.cancelar(venda);
        System.out.println("✓ Venda cancelada. Estoque devolvido.");
    }

    private static void trocarVenda() {
        Venda venda = Entrada.escolher("Venda paga a trocar:", vendasCom(StatusVenda.PAGA), Main::descVenda);
        if (venda == null) {
            return;
        }
        String motivo = Entrada.lerTexto("Motivo da troca");
        vendaService.trocar(venda, motivo);
        System.out.println("✓ Troca registrada. Estoque devolvido.");
    }

    // =====================================================================
    // Relatórios
    // =====================================================================

    private static void relatorioClientes() {
        if (repo.getClientes().isEmpty()) {
            System.out.println("  (nenhum cliente)");
        }
        for (Cliente c : repo.getClientes()) {
            System.out.println("  " + descCliente(c)
                    + (c.isInadimplente() ? "  [INADIMPLENTE: venda aberta]" : ""));
            for (Animal a : c.getAnimais()) {
                System.out.println("      - " + a);
            }
        }
    }

    private static void relatorioEstoque() {
        if (repo.getProdutos().isEmpty()) {
            System.out.println("  (nenhum produto)");
        }
        for (Produto p : repo.getProdutos()) {
            String alerta = "";
            if (p.isVencido()) {
                alerta += "  [VENCIDO]";
            }
            if (p.isEstoqueBaixo()) {
                alerta += "  [ESTOQUE BAIXO]";
            }
            System.out.println("  " + descProduto(p) + " | mín. " + p.getEstoqueMinimo()
                    + " | validade " + p.getDataValidade().format(Entrada.DATA) + alerta);
        }
    }

    private static void relatorioServicos() {
        if (repo.getServicos().isEmpty()) {
            System.out.println("  (nenhum serviço)");
        }
        for (Servico s : repo.getServicos()) {
            System.out.println("  " + descServico(s));
        }
    }

    private static void relatorioVendas() {
        if (repo.getVendas().isEmpty()) {
            System.out.println("  (nenhuma venda)");
        }
        for (Venda v : repo.getVendas()) {
            System.out.println("  " + descVenda(v));
            for (ItemVenda i : v.getItens()) {
                System.out.println("      - " + i);
            }
            if (v.getPagamento() != null) {
                System.out.println("      pago em " + v.getPagamento().getDescricao());
            }
            if (v.getMotivoTroca() != null) {
                System.out.println("      motivo da troca: " + v.getMotivoTroca());
            }
        }
    }

    private static void relatorioAtendimentos() {
        boolean algum = false;
        for (Veterinario v : veterinarios()) {
            for (Atendimento a : v.getAtendimentos()) {
                System.out.println("  " + a);
                algum = true;
            }
        }
        if (!algum) {
            System.out.println("  (nenhum atendimento realizado)");
        }
    }

    /** Polimorfismo: calcularSalario() de Veterinario inclui a comissão de 10%. */
    private static void relatorioSalarios() {
        for (Funcionario f : repo.getFuncionarios()) {
            String tipo = (f instanceof Veterinario) ? "Veterinário" : "Funcionário";
            System.out.println("  " + f.getNome() + " (" + tipo + ") | base " + rs(f.getSalario())
                    + " | a receber " + rs(f.calcularSalario()));
        }
    }

    // =====================================================================
    // Administração (demonstração)
    // =====================================================================

    private static void simularRelogio() {
        LocalDateTime dt = Entrada.lerDataHora("Nova data/hora do sistema");
        Relogio.fixar(dt);
        System.out.println("✓ Relógio fixado em " + fmt(dt)
                + " (serve para demonstrar as regras de 24h, check-in e 7 dias).");
    }

    private static void criarDadosExemplo() {
        if (!repo.getClientes().isEmpty() || !repo.getProdutos().isEmpty()) {
            System.out.println("Já existem clientes/produtos cadastrados; exemplo não criado.");
            return;
        }
        Veterinario vet = new Veterinario("Dra. Ana Souza", "11111111111", "VET001",
                new BigDecimal("5000.00"), "CRMV-CE 1234", "Clínica geral");
        vet.setUsuario(new Usuario("ana", "ana12345", Perfil.VETERINARIO));
        Funcionario rec = new Funcionario("Carlos Lima", "22222222222", "REC001",
                new BigDecimal("2200.00"));
        rec.setUsuario(new Usuario("carlos", "carlos123", Perfil.RECEPCIONISTA));
        repo.salvar(vet);
        repo.salvar(rec);

        Cliente maria = repo.salvar(new Cliente("Maria Silva", "33333333333", "Rua das Flores, 100"));
        repo.salvar(maria, new Cachorro("Thor", 3, 12.5, "Vira-lata"));
        repo.salvar(maria, new Gato("Mimi", 2, 4.0, "Tigrada"));

        LocalDate hoje = Relogio.agora().toLocalDate();
        repo.salvar(new Produto("Ração Premium 10kg", new BigDecimal("150.00"), 20, 5, hoje.plusMonths(8)));
        repo.salvar(new Produto("Shampoo Neutro", new BigDecimal("32.50"), 30, 5, hoje.plusMonths(12)));
        repo.salvar(new BanhoETosa("Banho e tosa (porte pequeno)", new BigDecimal("60.00"), Porte.PEQUENO));
        repo.salvar(new BanhoETosa("Banho e tosa (porte grande)", new BigDecimal("60.00"), Porte.GRANDE));
        repo.salvar(new ConsultaVeterinaria("Consulta veterinária", new BigDecimal("120.00")));
        repo.salvar(new Hospedagem("Hospedagem 2 dias", new BigDecimal("80.00"), 2, false));

        LocalDateTime base = hoje.plusDays(2).atTime(9, 0);
        vet.ofertarHorario(base, base.plusHours(1));
        vet.ofertarHorario(base.plusHours(1), base.plusHours(2));
        vet.ofertarHorario(base.plusHours(5), base.plusHours(6));
        vet.ofertarHorario(base.plusDays(1), base.plusDays(1).plusHours(1));

        System.out.println("✓ Dados de exemplo criados.");
        System.out.println("  Logins:  ana / ana12345 (VETERINARIO)   carlos / carlos123 (RECEPCIONISTA)");
    }

    // =====================================================================
    // Auxiliares (listas e textos)
    // =====================================================================

    private static List<Veterinario> veterinarios() {
        List<Veterinario> r = new ArrayList<Veterinario>();
        for (Funcionario f : repo.getFuncionarios()) {
            if (f instanceof Veterinario) {
                r.add((Veterinario) f);
            }
        }
        return r;
    }

    private static List<Agendamento> agendamentosCom(StatusAgendamento... status) {
        List<Agendamento> r = new ArrayList<Agendamento>();
        for (Agendamento a : agendamentoService.getAgendamentos()) {
            for (StatusAgendamento s : status) {
                if (a.getStatus() == s) {
                    r.add(a);
                    break;
                }
            }
        }
        return r;
    }

    private static List<Venda> vendasCom(StatusVenda status) {
        List<Venda> r = new ArrayList<Venda>();
        for (Venda v : vendaService.getVendas()) {
            if (v.getStatus() == status) {
                r.add(v);
            }
        }
        return r;
    }

    /** Validação de duplicidade (a UI evita CPF repetido na mesma lista). */
    private static void exigirCpfNovo(List<? extends Pessoa> lista, String cpf, String tipo) {
        for (Pessoa p : lista) {
            if (p.getCpf().equals(cpf.trim())) {
                throw new IllegalArgumentException("Já existe " + tipo + " com o CPF " + cpf.trim());
            }
        }
    }

    private static void exigirLoginNovo(String login) {
        for (Funcionario f : repo.getFuncionarios()) {
            if (f.getUsuario() != null && f.getUsuario().getLogin().equals(login.trim())) {
                throw new IllegalArgumentException("Já existe um usuário com o login " + login.trim());
            }
        }
    }

    private static String fmt(LocalDateTime dt) {
        return dt.format(Entrada.DATA_HORA);
    }

    private static String rs(BigDecimal v) {
        return "R$ " + v.setScale(2, RoundingMode.HALF_EVEN).toPlainString();
    }

    private static String descCliente(Cliente c) {
        return c.getNome() + " (CPF " + c.getCpf() + ", " + c.getAnimais().size() + " animal(is))";
    }

    private static String descVeterinario(Veterinario v) {
        return v.getNome() + " — " + v.getEspecialidade();
    }

    private static String descHorario(HorarioDisponivel h) {
        return fmt(h.getInicio()) + " até " + h.getFim().format(HORA);
    }

    private static String descAgendamento(Agendamento a) {
        return "#" + a.getId() + " " + fmt(a.getDataHora()) + " - " + a.getAnimal().getNome()
                + " (" + a.getCliente().getNome() + ") com " + a.getVeterinario().getNome()
                + " [" + a.getStatus() + "]";
    }

    private static String descProduto(Produto p) {
        return p.getNome() + " — " + rs(p.getPreco()) + " (estoque " + p.getEstoque() + ")";
    }

    private static String descServico(Servico s) {
        return s.getDescricao() + " — " + rs(s.calcularPreco());
    }

    private static String descVenda(Venda v) {
        return "#" + v.getId() + " " + fmt(v.getDataHora()) + " - " + v.getCliente().getNome()
                + " - total " + rs(v.calcularTotal()) + " [" + v.getStatus() + "]";
    }
}
