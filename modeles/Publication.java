package modeles;

import java.time.LocalDateTime;
import java.util.Objects;

import structures.ListeSimple;

public class Publication {
    private final int id;
    private final int auteurId;
    private final LocalDateTime datePublication;
    private String contenu;
    private int nombreJaims;
    private final ListeSimple<Integer> utilisateursQuiAiment = new ListeSimple<>();

    public Publication(int id, String contenu, LocalDateTime datePublication, int auteurId) {
        if (id <= 0 || auteurId <= 0) {
            throw new IllegalArgumentException("Les identifiants doivent etre positifs.");
        }
        this.id = id;
        this.auteurId = auteurId;
        this.contenu = texteObligatoire(contenu);
        this.datePublication = Objects.requireNonNull(datePublication);
    }

    public int getId() {
        return id;
    }

    public int getAuteurId() {
        return auteurId;
    }

    public String getContenu() {
        return contenu;
    }

    public LocalDateTime getDatePublication() {
        return datePublication;
    }

    public int getNombreJaims() {
        return nombreJaims;
    }

    public void modifierContenu(String contenu) {
        this.contenu = texteObligatoire(contenu);
    }

    public void aimer() {
        nombreJaims++;
    }

    public void retirerJaime() {
        if (nombreJaims > 0) {
            nombreJaims--;
        }
    }

    public boolean aimerPar(int utilisateurId) {
        if (utilisateurId <= 0 || aimePar(utilisateurId)) {
            return false;
        }
        utilisateursQuiAiment.ajouter(utilisateurId);
        nombreJaims++;
        return true;
    }

    public boolean retirerJaimePar(int utilisateurId) {
        if (!utilisateursQuiAiment.supprimer(utilisateurId)) {
            return false;
        }
        nombreJaims--;
        return true;
    }

    private boolean aimePar(int utilisateurId) {
        for (Integer utilisateurAmi : utilisateursQuiAiment) {
            if (utilisateurAmi == utilisateurId) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return "Publication #" + id + " (auteur " + auteurId + ", " + datePublication + ")"
                + "\n" + contenu + "\nJ'aime : " + getNombreJaims();
    }

    private static String texteObligatoire(String valeur) {
        Objects.requireNonNull(valeur, "Le contenu est obligatoire.");
        if (valeur.trim().isEmpty()) {
            throw new IllegalArgumentException("Le contenu est obligatoire.");
        }
        return valeur.trim();
    }
}
