package br.com.petshop.teste;

import br.com.petshop.model.Cachorro;
import br.com.petshop.model.Cliente;
import br.com.petshop.model.Gato;
import br.com.petshop.model.HorarioDisponivel;
import br.com.petshop.model.Perfil;
import br.com.petshop.model.Usuario;
import br.com.petshop.model.Veterinario;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Demonstração das entidades básicas: casos válidos e inválidos.
 *
 * Executar: java -cp out br.com.petshop.teste.TesteEntidades
 */
public class TesteEntidades {

    private static int ok = 0;
    private static int falhou = 0;

    public static void main(String[] args) {
        System.out.println("=== Casos válidos ===");
        casosValidos();

        System.out.println();
        System.out.println("=== Casos inválidos (devem lançar exceção) ===");
        casosInvalidos();

        System.out.println();
        System.out.println("Resultado: " + ok + " OK, " + falhou + " falha(s)");
        if (falhou > 0) {
            System.exit(1);
        }
    }

    private static void casosValidos() {
        Cliente cliente = new Cliente("Maria Silva", "12345678901", "Rua das Flores, 10");
        Cachorro cachorro = new Cachorro("Rex", 3, 12.5, "Labrador");
        Gato gato = new Gato("Mimi", 2, 4.2, "Persa");
        cliente.cadastrarAnimal(cachorro);
        cliente.cadastrarAnimal(gato);
        verificar("cliente com 2 animais", cliente.getAnimais().size() == 2);
        System.out.println("  " + cliente);
        System.out.println("  " + cachorro);
        System.out.println("  " + gato);

        Veterinario veterinaria = new Veterinario("Dra. Ana Souza", "98765432100",
                "F001", new BigDecimal("5000.00"), "CRMV-SP-12345", "Clínica geral");
        Usuario usuario = new Usuario("ana", "senhaSegura123", Perfil.VETERINARIO);
        veterinaria.setUsuario(usuario);
        verificar("salário base do funcionário",
                veterinaria.calcularSalario().compareTo(new BigDecimal("5000.00")) == 0);
        verificar("login e senha corretos autenticam",
                usuario.autenticar("ana", "senhaSegura123"));
        verificar("senha errada não autentica", !usuario.autenticar("ana", "errada"));
        usuario.desativar();
        verificar("usuário INATIVO não autentica (regra de acesso)",
                !usuario.autenticar("ana", "senhaSegura123"));
        usuario.ativar();
        verificar("usuário reativado volta a autenticar",
                usuario.autenticar("ana", "senhaSegura123"));
        System.out.println("  " + veterinaria + " / " + usuario);

        HorarioDisponivel manha = new HorarioDisponivel(
                LocalDateTime.of(2026, 12, 1, 9, 0), LocalDateTime.of(2026, 12, 1, 10, 0));
        HorarioDisponivel sobreposto = new HorarioDisponivel(
                LocalDateTime.of(2026, 12, 1, 9, 30), LocalDateTime.of(2026, 12, 1, 10, 30));
        HorarioDisponivel encostado = new HorarioDisponivel(
                LocalDateTime.of(2026, 12, 1, 10, 0), LocalDateTime.of(2026, 12, 1, 11, 0));
        verificar("horários sobrepostos conflitam", manha.conflitaCom(sobreposto));
        verificar("horários encostados NÃO conflitam", !manha.conflitaCom(encostado));
        manha.ocupar();
        verificar("horário ficou ocupado", manha.isOcupado());
        System.out.println("  " + manha + " vs " + sobreposto + " -> conflito");
    }

    private static void casosInvalidos() {
        esperarErro("cliente sem nome", () -> new Cliente("", "12345678901", "Rua 1"));
        esperarErro("CPF com letras", () -> new Cliente("Maria", "1234567890a", "Rua 1"));
        esperarErro("CPF com 10 dígitos", () -> new Cliente("Maria", "1234567890", "Rua 1"));
        esperarErro("endereço vazio", () -> new Cliente("Maria", "12345678901", "  "));
        esperarErro("veterinária com salário negativo",
                () -> new Veterinario("Dra. Ana", "98765432100", "F001",
                        new BigDecimal("-1.00"), "CRMV-SP-12345", "Clínica geral"));
        esperarErro("veterinária sem CRMV",
                () -> new Veterinario("Dra. Ana", "98765432100", "F001",
                        new BigDecimal("5000.00"), "", "Clínica geral"));
        esperarErro("cão com idade negativa", () -> new Cachorro("Rex", -1, 12.5, "Labrador"));
        esperarErro("gato com peso zero", () -> new Gato("Mimi", 2, 0.0, "Persa"));
        esperarErro("cão sem raça", () -> new Cachorro("Rex", 3, 12.5, " "));
        esperarErro("animal nulo no cadastro",
                () -> new Cliente("Maria", "12345678901", "Rua 1").cadastrarAnimal(null));
        esperarErro("animal duplicado no mesmo cliente", () -> {
            Cliente cliente = new Cliente("Maria", "12345678901", "Rua 1");
            Cachorro rex = new Cachorro("Rex", 3, 12.5, "Labrador");
            cliente.cadastrarAnimal(rex);
            cliente.cadastrarAnimal(rex);
        });
        esperarErro("usuário com senha curta",
                () -> new Usuario("ana", "123", Perfil.VETERINARIO));
        esperarErro("horário com fim antes do início", () -> new HorarioDisponivel(
                LocalDateTime.of(2026, 12, 1, 10, 0), LocalDateTime.of(2026, 12, 1, 9, 0)));
        esperarErro("ocupar o mesmo horário duas vezes", () -> {
            HorarioDisponivel horario = new HorarioDisponivel(
                    LocalDateTime.of(2026, 12, 1, 9, 0), LocalDateTime.of(2026, 12, 1, 10, 0));
            horario.ocupar();
            horario.ocupar();
        });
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

    private static void esperarErro(String descricao, Runnable acao) {
        try {
            acao.run();
            falhou++;
            System.out.println("FALHOU " + descricao + " (nenhuma exceção foi lançada)");
        } catch (IllegalArgumentException e) {
            ok++;
            System.out.println("OK   " + descricao + " -> " + e.getMessage());
        } catch (IllegalStateException e) {
            ok++;
            System.out.println("OK   " + descricao + " -> " + e.getMessage());
        }
    }
}
