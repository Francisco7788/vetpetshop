package br.com.petshop.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Entrada — leitura segura do teclado para a camada de apresentação.
 *
 * Nenhum método daqui estoura exceção por digitação errada: se o usuário
 * digitar letra onde era número, data fora do formato etc., a pergunta é
 * repetida. (Se o teclado fechar, ex.: Ctrl+D, o Scanner lança
 * NoSuchElementException, que o Main trata encerrando e salvando.)
 */
public final class Entrada {

    private static final Scanner SC = new Scanner(System.in);

    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Entrada() {
    }

    /** Lê um texto obrigatório (repete se vier vazio). */
    public static String lerTexto(String rotulo) {
        while (true) {
            System.out.print(rotulo + ": ");
            String s = SC.nextLine().trim();
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("  Campo obrigatório.");
        }
    }

    /** Lê um texto que pode vir vazio (usado no login: vazio = sair). */
    public static String lerTextoOpcional() {
        return SC.nextLine().trim();
    }

    public static int lerInt(String rotulo) {
        while (true) {
            System.out.print(rotulo + ": ");
            try {
                return Integer.parseInt(SC.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  Digite um número inteiro.");
            }
        }
    }

    /** Aceita 12,5 ou 12.5. */
    public static double lerDouble(String rotulo) {
        while (true) {
            System.out.print(rotulo + ": ");
            try {
                return Double.parseDouble(SC.nextLine().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("  Número inválido. Ex.: 12,5");
            }
        }
    }

    /** Dinheiro: aceita 80,50 ou 80.50. Sempre construído de String (nunca de double). */
    public static BigDecimal lerDinheiro(String rotulo) {
        while (true) {
            System.out.print(rotulo + ": ");
            try {
                BigDecimal v = new BigDecimal(SC.nextLine().trim().replace(',', '.'));
                if (v.signum() < 0) {
                    System.out.println("  O valor não pode ser negativo.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("  Valor inválido. Ex.: 80,50");
            }
        }
    }

    public static LocalDate lerData(String rotulo) {
        while (true) {
            System.out.print(rotulo + " (dd/mm/aaaa): ");
            try {
                return LocalDate.parse(SC.nextLine().trim(), DATA);
            } catch (DateTimeParseException e) {
                System.out.println("  Data inválida. Ex.: 25/12/2026");
            }
        }
    }

    public static LocalDateTime lerDataHora(String rotulo) {
        while (true) {
            System.out.print(rotulo + " (dd/mm/aaaa hh:mm): ");
            try {
                return LocalDateTime.parse(SC.nextLine().trim(), DATA_HORA);
            } catch (DateTimeParseException e) {
                System.out.println("  Formato inválido. Ex.: 25/12/2026 14:30");
            }
        }
    }

    public static boolean confirmar(String pergunta) {
        while (true) {
            System.out.print(pergunta + " (s/n): ");
            String s = SC.nextLine().trim().toLowerCase();
            if (s.equals("s")) {
                return true;
            }
            if (s.equals("n")) {
                return false;
            }
        }
    }

    public static void pausar() {
        System.out.print("\nENTER para continuar...");
        SC.nextLine();
    }

    /**
     * Mostra uma lista numerada e devolve o item escolhido (ou null se a
     * lista estiver vazia ou o usuário digitar 0 para cancelar).
     */
    public static <T> T escolher(String titulo, List<T> itens, Function<T, String> formato) {
        if (itens.isEmpty()) {
            System.out.println("  (nada disponível para: " + titulo.replace(":", "") + ")");
            return null;
        }
        System.out.println(titulo);
        for (int i = 0; i < itens.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + formato.apply(itens.get(i)));
        }
        while (true) {
            int n = lerInt("Número (0 para cancelar)");
            if (n == 0) {
                return null;
            }
            if (n >= 1 && n <= itens.size()) {
                return itens.get(n - 1);
            }
            System.out.println("  Número fora da lista.");
        }
    }

    /** Versão simples: usa o toString() de cada item. */
    public static <T> T escolher(String titulo, List<T> itens) {
        return escolher(titulo, itens, new Function<T, String>() {
            @Override
            public String apply(T t) {
                return String.valueOf(t);
            }
        });
    }
}
