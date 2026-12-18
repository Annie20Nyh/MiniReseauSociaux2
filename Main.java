import java.util.Scanner;

import modeles.Message;
import modeles.Publication;
import modeles.Story;
import modeles.Utilisateur;
import services.GestionReseau;
import structures.ListeSimple;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final GestionReseau reseau = new GestionReseau();
    private static boolean continuer = true;

    public static void main(String[] args) {
        while (continuer) {
            afficherMenuPrincipal();
            switch (lireTexte("Votre choix : ")) {
                case "1":
                    menuUtilisateurs();
                    break;
                case "2":
                    menuPublications();
                    break;
                case "3":
                    menuRelations();
                    break;
                case "4":
                    menuStories();
                    break;
                case "5":
                    menuMessages();
                    break;
                case "6":
                    menuHistorique();
                    break;
                case "0":
                    continuer = false;
                    System.out.println("Au revoir !");
                    break;
                default:
                    System.out.println("Choix invalide.");
            }
        }
    }

    private static void afficherMenuPrincipal() {
        System.out.println("\n=== MINI-RESEAU SOCIAL ===");
        System.out.println("1. Gestion des utilisateurs");
        System.out.println("2. Publications et fil d'actualite");
        System.out.println("3. Relations et suggestions d'amis");
        System.out.println("4. Stories");
        System.out.println("5. Messagerie");
        System.out.println("6. Historique des profils");
        System.out.println("0. Quitter");
    }

    private static void menuUtilisateurs() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- Utilisateurs ---");
            System.out.println("1. Inscrire");
            System.out.println("2. Rechercher par identifiant");
            System.out.println("3. Rechercher par pseudo");
            System.out.println("4. Modifier un profil");
            System.out.println("5. Supprimer un compte");
            System.out.println("6. Afficher tous les utilisateurs");
            System.out.println("0. Retour");
            switch (lireTexte("Votre choix : ")) {
                case "1":
                    inscrireUtilisateur();
                    break;
                case "2":
                    afficherUtilisateur(reseau.rechercherUtilisateur(lireId("Identifiant : ")));
                    break;
                case "3":
                    afficherUtilisateur(reseau.rechercherParPseudo(lireTexte("Pseudo : ")));
                    break;
                case "4":
                    modifierUtilisateur();
                    break;
                case "5":
                    supprimerUtilisateur();
                    break;
                case "6":
                    afficherUtilisateurs(reseau.utilisateurs());
                    break;
                case "0":
                    retour = true;
                    break;
                default:
                    System.out.println("Choix invalide.");
            }
        }
    }

    private static void inscrireUtilisateur() {
        try {
            Utilisateur utilisateur = reseau.inscrire(
                    lireTexte("Nom : "),
                    lireTexte("Prenom : "),
                    lireTexte("Pseudo : "),
                    lireTexte("Email : "),
                    lireTexte("Mot de passe : "),
                    lireTexte("Biographie : "));
            System.out.println("Inscription reussie. Votre identifiant est " + utilisateur.getId());
        } catch (IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void modifierUtilisateur() {
        int id = lireId("Identifiant du profil : ");
        Utilisateur utilisateur = reseau.rechercherUtilisateur(id);
        if (utilisateur == null) {
            System.out.println("Utilisateur introuvable.");
            return;
        }
        System.out.println("Laissez un champ vide pour le conserver.");
        try {
            boolean modifie = reseau.modifierProfil(id,
                    valeurOuDefaut(lireTexte("Nom [" + utilisateur.getNom() + "] : "), utilisateur.getNom()),
                    valeurOuDefaut(lireTexte("Prenom [" + utilisateur.getPrenom() + "] : "), utilisateur.getPrenom()),
                    valeurOuDefaut(lireTexte("Pseudo [" + utilisateur.getPseudo() + "] : "), utilisateur.getPseudo()),
                    valeurOuDefaut(lireTexte("Email [" + utilisateur.getEmail() + "] : "), utilisateur.getEmail()),
                    valeurOuDefaut(lireTexte("Mot de passe [inchange] : "), utilisateur.getMotDePasse()),
                    valeurOuDefaut(lireTexte("Biographie [" + utilisateur.getBiographie() + "] : "),
                            utilisateur.getBiographie()));
            System.out.println(modifie ? "Profil modifie." : "Utilisateur introuvable.");
        } catch (IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void supprimerUtilisateur() {
        int id = lireId("Identifiant a supprimer : ");
        System.out.println(reseau.supprimerUtilisateur(id)
                ? "Compte supprime." : "Utilisateur introuvable.");
    }

    private static void menuPublications() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- Publications et fil ---");
            System.out.println("1. Publier");
            System.out.println("2. Voir les publications d'un utilisateur");
            System.out.println("3. Voir les plus recentes");
            System.out.println("4. Modifier une publication");
            System.out.println("5. Supprimer une publication");
            System.out.println("6. Aimer une publication");
            System.out.println("7. Retirer un J'aime");
            System.out.println("8. Afficher le fil d'actualite d'un utilisateur");
            System.out.println("0. Retour");
            switch (lireTexte("Votre choix : ")) {
                case "1":
                    try {
                        Publication p = reseau.publier(lireId("Identifiant auteur : "),
                                lireTexte("Contenu : "));
                        System.out.println("Publication creee, numero " + p.getId());
                    } catch (IllegalArgumentException e) {
                        afficherErreur(e);
                    }
                    break;
                case "2":
                    afficherPublications(reseau.publicationsUtilisateur(lireId("Identifiant utilisateur : ")));
                    break;
                case "3":
                    afficherPublications(reseau.publicationsRecentes());
                    break;
                case "4":
                    modifierPublication();
                    break;
                case "5":
                    System.out.println(reseau.supprimerPublication(lireId("Identifiant auteur : "),
                            lireId("Identifiant publication : "))
                            ? "Publication supprimee." : "Publication introuvable ou non autorisee.");
                    break;
                case "6":
                    aimerPublication(true);
                    break;
                case "7":
                    aimerPublication(false);
                    break;
                case "8":
                    afficherPublications(reseau.filActualite(lireId("Identifiant utilisateur : ")));
                    break;
                case "0":
                    retour = true;
                    break;
                default:
                    System.out.println("Choix invalide.");
            }
        }
    }

    private static void modifierPublication() {
        int auteurId = lireId("Identifiant auteur : ");
        int publicationId = lireId("Identifiant publication : ");
        String contenu = lireTexte("Nouveau contenu : ");
        try {
            System.out.println(reseau.modifierPublication(auteurId, publicationId, contenu)
                    ? "Publication modifiee." : "Publication introuvable ou non autorisee.");
        } catch (IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void aimerPublication(boolean aimer) {
        int utilisateurId = lireId("Votre identifiant : ");
        int publicationId = lireId("Identifiant publication : ");
        try {
            boolean resultat = aimer
                    ? reseau.aimerPublication(utilisateurId, publicationId)
                    : reseau.retirerJaime(utilisateurId, publicationId);
            System.out.println(resultat ? "Action effectuee." : "Action impossible (deja faite ou introuvable).");
        } catch (IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void menuRelations() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- Relations ---");
            System.out.println("1. Ajouter un ami");
            System.out.println("2. Supprimer un ami");
            System.out.println("3. Voir les amis");
            System.out.println("4. Suggestions d'amis");
            System.out.println("5. Amis communs");
            System.out.println("6. Parcours BFS");
            System.out.println("7. Parcours DFS");
            System.out.println("0. Retour");
            switch (lireTexte("Votre choix : ")) {
                case "1":
                    modifierAmitie(true);
                    break;
                case "2":
                    modifierAmitie(false);
                    break;
                case "3": {
                    int id = lireId("Identifiant utilisateur : ");
                    try {
                        System.out.println("Nombre d'amis : " + reseau.nombreAmis(id));
                        afficherUtilisateurs(reseau.amis(id));
                    } catch (IllegalArgumentException e) {
                        afficherErreur(e);
                    }
                    break;
                }
                case "4":
                    afficherSuggestions(lireId("Identifiant utilisateur : "));
                    break;
                case "5":
                    afficherAmisCommuns();
                    break;
                case "6":
                    afficherParcours(lireId("Identifiant de depart : "), true);
                    break;
                case "7":
                    afficherParcours(lireId("Identifiant de depart : "), false);
                    break;
                case "0":
                    retour = true;
                    break;
                default:
                    System.out.println("Choix invalide.");
            }
        }
    }

    private static void modifierAmitie(boolean ajouter) {
        int id1 = lireId("Premier identifiant : ");
        int id2 = lireId("Second identifiant : ");
        try {
            boolean succes = ajouter ? reseau.ajouterAmi(id1, id2) : reseau.supprimerAmi(id1, id2);
            System.out.println(succes ? "Relation mise a jour." : "Relation deja existante ou introuvable.");
        } catch (IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void afficherAmisCommuns() {
        int id1 = lireId("Premier identifiant : ");
        int id2 = lireId("Second identifiant : ");
        try {
            afficherUtilisateurs(reseau.amisCommuns(id1, id2));
        } catch (IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void afficherSuggestions(int id) {
        try {
            System.out.println("Suggestions :");
            afficherUtilisateurs(reseau.suggestionsAmis(id));
        } catch (IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void afficherParcours(int id, boolean largeur) {
        try {
            ListeSimple<Utilisateur> resultat = largeur
                    ? reseau.parcoursBfs(id) : reseau.parcoursDfs(id);
            afficherUtilisateurs(resultat);
        } catch (IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void menuStories() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- Stories ---");
            System.out.println("1. Publier une story");
            System.out.println("2. Consulter les stories disponibles");
            System.out.println("3. Supprimer une story");
            System.out.println("0. Retour");
            switch (lireTexte("Votre choix : ")) {
                case "1":
                    try {
                        Story story = reseau.publierStory(lireId("Identifiant auteur : "),
                                lireTexte("Texte : "));
                        System.out.println("Story publiee, numero " + story.getId());
                    } catch (IllegalArgumentException e) {
                        afficherErreur(e);
                    }
                    break;
                case "2":
                    afficherStories(reseau.storiesDisponibles());
                    break;
                case "3":
                    int auteurId = lireId("Identifiant auteur : ");
                    int storyId = lireId("Identifiant story : ");
                    System.out.println(reseau.supprimerStory(auteurId, storyId)
                            ? "Story supprimee." : "Story introuvable ou non autorisee.");
                    break;
                case "0":
                    retour = true;
                    break;
                default:
                    System.out.println("Choix invalide.");
            }
        }
    }

    private static void menuMessages() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- Messagerie ---");
            System.out.println("1. Envoyer un message");
            System.out.println("2. Voir les messages recus");
            System.out.println("3. Voir les messages envoyes");
            System.out.println("4. Traiter le prochain message recu");
            System.out.println("5. Marquer un message comme lu");
            System.out.println("0. Retour");
            switch (lireTexte("Votre choix : ")) {
                case "1":
                    try {
                        Message message = reseau.envoyerMessage(lireId("Votre identifiant : "),
                                lireId("Destinataire : "), lireTexte("Message : "));
                        System.out.println("Message envoye, numero " + message.getId());
                    } catch (IllegalArgumentException e) {
                        afficherErreur(e);
                    }
                    break;
                case "2":
                    afficherMessages(reseau.messagesRecus(lireId("Identifiant utilisateur : ")));
                    break;
                case "3":
                    afficherMessages(reseau.messagesEnvoyes(lireId("Identifiant utilisateur : ")));
                    break;
                case "4":
                    traiterMessage();
                    break;
                case "5":
                    marquerMessageLu();
                    break;
                case "0":
                    retour = true;
                    break;
                default:
                    System.out.println("Choix invalide.");
            }
        }
    }

    private static void traiterMessage() {
        try {
            Message message = reseau.traiterMessageSuivant(lireId("Identifiant utilisateur : "));
            System.out.println(message == null ? "Aucun message en attente." : message);
        } catch (IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void marquerMessageLu() {
        try {
            boolean succes = reseau.marquerMessageCommeLu(lireId("Identifiant utilisateur : "),
                    lireId("Identifiant message : "));
            System.out.println(succes ? "Message marque comme lu." : "Message introuvable.");
        } catch (IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void menuHistorique() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- Historique des profils ---");
            System.out.println("1. Consulter un profil (ajouter a l'historique)");
            System.out.println("2. Afficher l'historique");
            System.out.println("3. Revenir au profil precedent");
            System.out.println("4. Effacer l'historique");
            System.out.println("0. Retour");
            switch (lireTexte("Votre choix : ")) {
                case "1":
                    consulterProfil();
                    break;
                case "2":
                    afficherHistorique();
                    break;
                case "3":
                    revenirProfil();
                    break;
                case "4":
                    try {
                        int nombre = reseau.effacerHistorique(lireId("Votre identifiant : "));
                        System.out.println(nombre + " consultation(s) effacee(s).");
                    } catch (IllegalArgumentException e) {
                        afficherErreur(e);
                    }
                    break;
                case "0":
                    retour = true;
                    break;
                default:
                    System.out.println("Choix invalide.");
            }
        }
    }

    private static void consulterProfil() {
        int utilisateurId = lireId("Votre identifiant : ");
        int profilId = lireId("Identifiant du profil consulte : ");
        try {
            reseau.enregistrerConsultation(utilisateurId, profilId);
            afficherUtilisateur(reseau.rechercherUtilisateur(profilId));
        } catch (IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void afficherHistorique() {
        try {
            afficherUtilisateurs(reseau.historique(lireId("Votre identifiant : ")));
        } catch (IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void revenirProfil() {
        try {
            Utilisateur precedent = reseau.revenirProfilPrecedent(lireId("Votre identifiant : "));
            afficherUtilisateur(precedent);
        } catch (IllegalArgumentException e) {
            afficherErreur(e);
        }
    }

    private static void afficherUtilisateur(Utilisateur utilisateur) {
        if (utilisateur == null) {
            System.out.println("Utilisateur introuvable.");
            return;
        }
        System.out.println(utilisateur);
    }

    private static void afficherUtilisateurs(Iterable<Utilisateur> utilisateurs) {
        boolean vide = true;
        for (Utilisateur utilisateur : utilisateurs) {
            System.out.println(utilisateur);
            vide = false;
        }
        if (vide) {
            System.out.println("Aucun resultat.");
        }
    }

    private static void afficherPublications(Iterable<Publication> publications) {
        boolean vide = true;
        for (Publication publication : publications) {
            System.out.println(publication + "\n");
            vide = false;
        }
        if (vide) {
            System.out.println("Aucune publication.");
        }
    }

    private static void afficherMessages(Iterable<Message> messages) {
        boolean vide = true;
        for (Message message : messages) {
            System.out.println(message);
            vide = false;
        }
        if (vide) {
            System.out.println("Aucun message.");
        }
    }

    private static void afficherStories(Iterable<Story> stories) {
        boolean vide = true;
        for (Story story : stories) {
            System.out.println(story);
            vide = false;
        }
        if (vide) {
            System.out.println("Aucune story disponible.");
        }
    }

    private static String lireTexte(String invite) {
        System.out.print(invite);
        return SCANNER.nextLine().trim();
    }

    private static int lireId(String invite) {
        while (true) {
            String valeur = lireTexte(invite);
            try {
                return Integer.parseInt(valeur);
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un identifiant numerique.");
            }
        }
    }

    private static String valeurOuDefaut(String valeur, String defaut) {
        return valeur.isEmpty() ? defaut : valeur;
    }

    private static void afficherErreur(IllegalArgumentException erreur) {
        System.out.println("Operation impossible : " + erreur.getMessage());
    }
}
