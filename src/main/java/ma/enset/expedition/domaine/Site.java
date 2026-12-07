package ma.enset.expedition.domaine;

import java.util.Objects;

/** Site de l'entreprise : depot, centre de tri ou point relais. */
public final class Site {

    private final String code;
    private final String nom;
    private final TypeSite type;

    public Site(String code, String nom, TypeSite type) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Le code du site est obligatoire.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du site est obligatoire.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Le type du site est obligatoire.");
        }
        this.code = code.trim();
        this.nom = nom.trim();
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public String getNom() {
        return nom;
    }

    public TypeSite getType() {
        return type;
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof Site site)) {
            return false;
        }
        return code.equals(site.code) && nom.equals(site.nom) && type == site.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, nom, type);
    }

    @Override
    public String toString() {
        return code + " (" + nom + ")";
    }
}
