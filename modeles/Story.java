package modeles;

import java.time.LocalDateTime;
import java.util.Objects;

public class Story {
    private final int id;
    private final int auteurId;
    private final String texte;
    private final LocalDateTime datePublication;

    public Story(int id, int auteurId, String texte, LocalDateTime datePublication) {
        if (id <= 0 || auteurId <= 0) {
            throw new IllegalArgumentException("Les identifiants doivent etre positifs.");
        }
        Objects.requireNonNull(texte, "Le texte est obligatoire.");
        if (texte.trim().isEmpty()) {
            throw new IllegalArgumentException("Le texte est obligatoire.");
        }
        this.id = id;
        this.auteurId = auteurId;
        this.texte = texte.trim();
        this.datePublication = Objects.requireNonNull(datePublication);
    }

    public int getId() {
        return id;
    }

    public int getAuteurId() {
        return auteurId;
    }

    public String getTexte() {
        return texte;
    }

    public LocalDateTime getDatePublication() {
        return datePublication;
    }

    public LocalDateTime getDateExpiration() {
        return datePublication.plusHours(24);
    }

    public boolean estExpiree(LocalDateTime maintenant) {
        return !Objects.requireNonNull(maintenant).isBefore(getDateExpiration());
    }

    @Override
    public String toString() {
        return "Story #" + id + " de l'utilisateur " + auteurId + " (" + datePublication + ") : "
                + texte;
    }
}
