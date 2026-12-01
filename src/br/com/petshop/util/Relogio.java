package br.com.petshop.util;

import java.time.LocalDateTime;

/**
 * Relogio — fonte única de "agora".
 *
 * Na aplicação real devolve o relógio do sistema. Nos testes pode ser FIXADO
 * em um instante, para que as regras com prazo (confirmação 24h antes,
 * check-in no dia) sejam testadas de forma determinística — sempre igual,
 * independente do dia em que o teste roda.
 */
public final class Relogio {

    private static LocalDateTime fixado = null;

    private Relogio() {
    }

    public static LocalDateTime agora() {
        return (fixado == null) ? LocalDateTime.now() : fixado;
    }

    /** Testes/demonstração: fixa o relógio em um instante. */
    public static void fixar(LocalDateTime instante) {
        Relogio.fixado = instante;
    }

    /** Testes/demonstração: volta a usar o relógio real. */
    public static void restaurar() {
        Relogio.fixado = null;
    }
}
