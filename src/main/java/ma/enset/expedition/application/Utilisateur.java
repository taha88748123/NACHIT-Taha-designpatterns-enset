package ma.enset.expedition.application;

import java.util.Objects;

/** Utilisateur connecte au systeme, identifie par son login et son role. */
public final class Utilisateur {

    private final String login;
    private final Role role;

    public Utilisateur(String login, Role role) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Le login est obligatoire.");
        }
        this.login = login.trim();
        this.role = Objects.requireNonNull(role, "Le role est obligatoire.");
    }

    public String getLogin() {
        return login;
    }

    public Role getRole() {
        return role;
    }

    public boolean estAgent() {
        return role == Role.AGENT;
    }

    @Override
    public String toString() {
        return login + " (" + role + ")";
    }
}
