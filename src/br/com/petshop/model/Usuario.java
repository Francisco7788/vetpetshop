package br.com.petshop.model;

import br.com.petshop.util.SegurancaUtil;

import java.io.Serializable;

/**
 * Usuario — UML: -login, -senhaHash, -ativo, -perfil, +autenticar(login, senha).
 *
 * Regra de acesso: só usuário ATIVO autentica (funcionário sem usuário
 * ativo não acessa o sistema). A senha nunca fica em texto puro: guarda-se
 * apenas o hash SHA-256 (SegurancaUtil).
 */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private String login;
    private String senhaHash;
    private boolean ativo;
    private Perfil perfil;

    public Usuario(String login, String senha, Perfil perfil) {
        setLogin(login);
        setSenha(senha);
        setPerfil(perfil);
        this.ativo = true;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("Login é obrigatório");
        }
        this.login = login.trim();
    }

    /** Define a senha (em texto puro); o que fica guardado é o hash SHA-256. */
    public void setSenha(String senha) {
        if (senha == null || senha.length() < 6) {
            throw new IllegalArgumentException("Senha deve ter ao menos 6 caracteres");
        }
        this.senhaHash = SegurancaUtil.sha256(senha);
    }

    /** Hash da senha — usado pela persistência (nunca existe getSenha()). */
    public String getSenhaHash() {
        return senhaHash;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public void setPerfil(Perfil perfil) {
        if (perfil == null) {
            throw new IllegalArgumentException(
                    "Perfil é obrigatório (ADMIN, VETERINARIO ou RECEPCIONISTA)");
        }
        this.perfil = perfil;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void desativar() {
        this.ativo = false;
    }

    public void ativar() {
        this.ativo = true;
    }

    /** UML: autenticar(login, senha) — só autentica usuário ativo. */
    public boolean autenticar(String login, String senha) {
        if (login == null || senha == null) {
            return false;
        }
        return ativo
                && this.login.equals(login.trim())
                && senhaHash.equals(SegurancaUtil.sha256(senha));
    }

    @Override
    public String toString() {
        return "Usuário " + login + " (" + perfil + ", "
                + (ativo ? "ativo" : "inativo") + ")";
    }
}
