package services;

import java.time.LocalDate;

import modeles.Utilisateur;
import structures.ArbreBinaire;
import structures.ListeSimple;

public class GestionUtilisateurs {
    private final ArbreBinaire<Utilisateur> utilisateurs = new ArbreBinaire<>();
    private int prochainId = 1;

    public Utilisateur inscrire(String nom, String prenom, String pseudo, String email,
            String motDePasse, LocalDate dateInscription, String biographie) {
        validerTexte(pseudo, "Le pseudo est obligatoire.");
        validerTexte(email, "L'email est obligatoire.");
        pseudo = pseudo.trim();
        email = email.trim();
        if (rechercherParPseudo(pseudo) != null) {
            throw new IllegalArgumentException("Ce pseudo est deja utilise.");
        }
        Utilisateur utilisateur = new Utilisateur(prochainId, nom, prenom, pseudo, email,
                motDePasse, dateInscription, biographie);
        utilisateurs.inserer(utilisateur);
        prochainId++;
        return utilisateur;
    }

    public Utilisateur rechercherParId(int id) {
        return utilisateurs.rechercherParCle(id, Utilisateur::getId);
    }

    public Utilisateur rechercherParPseudo(String pseudo) {
        if (pseudo == null) {
            return null;
        }
        for (Utilisateur utilisateur : utilisateurs.parcoursInfixe()) {
            if (utilisateur.getPseudo().equalsIgnoreCase(pseudo.trim())) {
                return utilisateur;
            }
        }
        return null;
    }

    public boolean modifierProfil(int id, String nom, String prenom, String pseudo,
            String email, String motDePasse, String biographie) {
        Utilisateur utilisateur = rechercherParId(id);
        if (utilisateur == null) {
            return false;
        }
        validerTexte(pseudo, "Le pseudo est obligatoire.");
        validerTexte(email, "L'email est obligatoire.");
        Utilisateur proprietairePseudo = rechercherParPseudo(pseudo);
        if (proprietairePseudo != null && proprietairePseudo.getId() != id) {
            throw new IllegalArgumentException("Ce pseudo est deja utilise.");
        }
        utilisateur.modifierProfil(nom, prenom, pseudo.trim(), email.trim(), motDePasse, biographie);
        return true;
    }

    public boolean supprimer(int id) {
        return utilisateurs.supprimerParCle(id, Utilisateur::getId);
    }

    public ListeSimple<Utilisateur> listerUtilisateurs() {
        return utilisateurs.parcoursInfixe();
    }

    public ArbreBinaire<Utilisateur> getArbre() {
        return utilisateurs;
    }

    private static void validerTexte(String valeur, String message) {
        if (valeur == null || valeur.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }
}
