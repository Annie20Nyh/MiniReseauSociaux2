package modeles;

import java.time.LocalDate;
import java.util.Objects;

import structures.File;
import structures.ListeCirculaire;
import structures.ListeSimple;
import structures.Pile;

public class Utilisateur implements Comparable<Utilisateur> {
    private final int id;
    private String nom;
    private String prenom;
    private String pseudo;
    private String email;
    private String motDePasse;
    private final LocalDate dateInscription;
    private String biographie;
    private final ListeSimple<Publication> publications = new ListeSimple<>();
    private final ListeCirculaire<Story> stories = new ListeCirculaire<>();
    private final File<Message> messagesRecus = new File<>();
    private final Pile<Integer> historique = new Pile<>();

    public Utilisateur(int id, String nom, String prenom, String pseudo, String email,
            String motDePasse, LocalDate dateInscription, String biographie) {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identifiant doit etre positif.");
        }
        this.id = id;
        this.nom = texteObligatoire(nom, "Le nom");
        this.prenom = texteObligatoire(prenom, "Le prenom");
        this.pseudo = texteObligatoire(pseudo, "Le pseudo");
        this.email = texteObligatoire(email, "L'email");
        this.motDePasse = texteObligatoire(motDePasse, "Le mot de passe");
        this.dateInscription = Objects.requireNonNull(dateInscription, "La date est obligatoire.");
        this.biographie = Objects.requireNonNull(biographie, "La biographie ne peut pas etre nulle.");
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getPseudo() {
        return pseudo;
    }

    public String getEmail() {
        return email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public String getBiographie() {
        return biographie;
    }

    public ListeSimple<Publication> getPublications() {
        return publications;
    }

    public ListeCirculaire<Story> getStories() {
        return stories;
    }

    public File<Message> getMessagesRecus() {
        return messagesRecus;
    }

    public Pile<Integer> getHistorique() {
        return historique;
    }

    public void modifierProfil(String nom, String prenom, String pseudo, String email,
            String motDePasse, String biographie) {
        this.nom = texteObligatoire(nom, "Le nom");
        this.prenom = texteObligatoire(prenom, "Le prenom");
        this.pseudo = texteObligatoire(pseudo, "Le pseudo");
        this.email = texteObligatoire(email, "L'email");
        this.motDePasse = texteObligatoire(motDePasse, "Le mot de passe");
        this.biographie = Objects.requireNonNull(biographie, "La biographie ne peut pas etre nulle.");
    }

    @Override
    public int compareTo(Utilisateur autre) {
        return Integer.compare(id, autre.id);
    }

    private static String texteObligatoire(String valeur, String champ) {
        Objects.requireNonNull(valeur, champ + " est obligatoire.");
        if (valeur.trim().isEmpty()) {
            throw new IllegalArgumentException(champ + " est obligatoire.");
        }
        return valeur.trim();
    }

    @Override
    public String toString() {
        return "Utilisateur #" + id + " | " + prenom + " " + nom + " | @" + pseudo
                + " | " + email + " | inscrit le " + dateInscription
                + (biographie.isEmpty() ? "" : "\n  " + biographie);
    }
}
