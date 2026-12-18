package services;

import java.time.LocalDate;
import java.time.LocalDateTime;

import modeles.Message;
import modeles.Publication;
import modeles.Story;
import modeles.Utilisateur;
import structures.Graphe;
import structures.ListeCirculaire;
import structures.ListeDouble;
import structures.ListeSimple;

public class GestionReseau {
    private final GestionUtilisateurs gestionUtilisateurs = new GestionUtilisateurs();
    private final Graphe<Integer> relations = new Graphe<>();
    private final ListeSimple<Publication> publications = new ListeSimple<>();
    private final ListeSimple<Message> messages = new ListeSimple<>();
    private final ListeCirculaire<Story> stories = new ListeCirculaire<>();
    private int prochainIdPublication = 1;
    private int prochainIdMessage = 1;
    private int prochainIdStory = 1;

    public Utilisateur inscrire(String nom, String prenom, String pseudo, String email,
            String motDePasse, String biographie) {
        Utilisateur utilisateur = gestionUtilisateurs.inscrire(nom, prenom, pseudo, email,
                motDePasse, LocalDate.now(), biographie);
        relations.ajouterSommet(utilisateur.getId());
        return utilisateur;
    }

    public ListeSimple<Utilisateur> utilisateurs() {
        return gestionUtilisateurs.listerUtilisateurs();
    }

    public Utilisateur rechercherUtilisateur(int id) {
        return gestionUtilisateurs.rechercherParId(id);
    }

    public Utilisateur rechercherParPseudo(String pseudo) {
        return gestionUtilisateurs.rechercherParPseudo(pseudo);
    }

    public boolean modifierProfil(int id, String nom, String prenom, String pseudo,
            String email, String motDePasse, String biographie) {
        return gestionUtilisateurs.modifierProfil(id, nom, prenom, pseudo, email, motDePasse,
                biographie);
    }

    public boolean supprimerUtilisateur(int id) {
        Utilisateur utilisateur = rechercherUtilisateur(id);
        if (utilisateur == null) {
            return false;
        }
        for (Publication publication : publications) {
            publication.retirerJaimePar(id);
        }
        for (Utilisateur autre : utilisateurs()) {
            autre.getMessagesRecus().supprimerSi(message ->
                    message.getExpediteurId() == id || message.getDestinataireId() == id);
        }
        publications.supprimerSi(publication -> publication.getAuteurId() == id);
        messages.supprimerSi(message ->
                message.getExpediteurId() == id || message.getDestinataireId() == id);
        stories.supprimerSi(story -> story.getAuteurId() == id);
        relations.supprimerSommet(id);
        return gestionUtilisateurs.supprimer(id);
    }

    public Publication publier(int auteurId, String contenu) {
        Utilisateur auteur = exigerUtilisateur(auteurId);
        Publication publication = new Publication(prochainIdPublication++, contenu,
                LocalDateTime.now(), auteurId);
        auteur.getPublications().ajouter(publication);
        publications.ajouter(publication);
        return publication;
    }

    public boolean modifierPublication(int auteurId, int publicationId, String contenu) {
        Publication publication = rechercherPublication(publicationId);
        if (publication == null || publication.getAuteurId() != auteurId) {
            return false;
        }
        publication.modifierContenu(contenu);
        return true;
    }

    public boolean supprimerPublication(int auteurId, int publicationId) {
        Publication publication = rechercherPublication(publicationId);
        if (publication == null || publication.getAuteurId() != auteurId) {
            return false;
        }
        publications.supprimer(publication);
        Utilisateur auteur = rechercherUtilisateur(auteurId);
        if (auteur != null) {
            auteur.getPublications().supprimer(publication);
        }
        return true;
    }

    public Publication rechercherPublication(int id) {
        for (Publication publication : publications) {
            if (publication.getId() == id) {
                return publication;
            }
        }
        return null;
    }

    public ListeSimple<Publication> publicationsUtilisateur(int utilisateurId) {
        Utilisateur utilisateur = exigerUtilisateur(utilisateurId);
        ListeSimple<Publication> resultat = new ListeSimple<>();
        for (Publication publication : utilisateur.getPublications()) {
            resultat.ajouter(publication);
        }
        return resultat;
    }

    public ListeDouble<Publication> publicationsRecentes() {
        ListeDouble<Publication> resultat = new ListeDouble<>();
        for (Publication publication : publications) {
            resultat.ajouterOrdonne(publication,
                    (gauche, droite) -> droite.getDatePublication().compareTo(gauche.getDatePublication()));
        }
        return resultat;
    }

    public boolean aimerPublication(int utilisateurId, int publicationId) {
        exigerUtilisateur(utilisateurId);
        Publication publication = rechercherPublication(publicationId);
        return publication != null && publication.aimerPar(utilisateurId);
    }

    public boolean retirerJaime(int utilisateurId, int publicationId) {
        exigerUtilisateur(utilisateurId);
        Publication publication = rechercherPublication(publicationId);
        return publication != null && publication.retirerJaimePar(utilisateurId);
    }

    public ListeDouble<Publication> filActualite(int utilisateurId) {
        exigerUtilisateur(utilisateurId);
        ListeDouble<Publication> fil = new ListeDouble<>();
        for (Utilisateur auteur : utilisateurs()) {
            if (relations.sontVoisins(utilisateurId, auteur.getId())) {
                for (Publication publication : auteur.getPublications()) {
                    fil.ajouterOrdonne(publication, (a, b) ->
                            b.getDatePublication().compareTo(a.getDatePublication()));
                }
            }
        }
        return fil;
    }

    public Story publierStory(int auteurId, String texte) {
        Utilisateur auteur = exigerUtilisateur(auteurId);
        supprimerStoriesExpirees();
        Story story = new Story(prochainIdStory++, auteurId, texte, LocalDateTime.now());
        auteur.getStories().ajouter(story);
        stories.ajouter(story);
        return story;
    }

    public int supprimerStoriesExpirees() {
        LocalDateTime maintenant = LocalDateTime.now();
        int nombre = stories.supprimerSi(story -> story.estExpiree(maintenant));
        for (Utilisateur utilisateur : utilisateurs()) {
            utilisateur.getStories().supprimerSi(story -> story.estExpiree(maintenant));
        }
        return nombre;
    }

    public ListeCirculaire<Story> storiesDisponibles() {
        supprimerStoriesExpirees();
        ListeCirculaire<Story> resultat = new ListeCirculaire<>();
        for (Story story : stories) {
            resultat.ajouter(story);
        }
        return resultat;
    }

    public boolean supprimerStory(int auteurId, int storyId) {
        Utilisateur auteur = rechercherUtilisateur(auteurId);
        if (auteur == null) {
            return false;
        }
        Story cible = rechercherStory(storyId);
        if (cible == null || cible.getAuteurId() != auteurId) {
            return false;
        }
        auteur.getStories().supprimer(cible);
        stories.supprimer(cible);
        return true;
    }

    public Story rechercherStory(int storyId) {
        supprimerStoriesExpirees();
        for (Story story : stories) {
            if (story.getId() == storyId) {
                return story;
            }
        }
        return null;
    }

    public Message envoyerMessage(int expediteurId, int destinataireId, String contenu) {
        exigerUtilisateur(expediteurId);
        Utilisateur destinataire = exigerUtilisateur(destinataireId);
        Message message = new Message(prochainIdMessage++, expediteurId, destinataireId,
                contenu, LocalDateTime.now());
        destinataire.getMessagesRecus().enfiler(message);
        messages.ajouter(message);
        return message;
    }

    public ListeSimple<Message> messagesRecus(int utilisateurId) {
        exigerUtilisateur(utilisateurId);
        ListeSimple<Message> resultat = new ListeSimple<>();
        for (Message message : messages) {
            if (message.getDestinataireId() == utilisateurId) {
                resultat.ajouter(message);
            }
        }
        return resultat;
    }

    public ListeSimple<Message> messagesEnAttente(int utilisateurId) {
        Utilisateur utilisateur = exigerUtilisateur(utilisateurId);
        ListeSimple<Message> resultat = new ListeSimple<>();
        for (Message message : utilisateur.getMessagesRecus()) {
            resultat.ajouter(message);
        }
        return resultat;
    }

    public Message premierMessageEnAttente(int utilisateurId) {
        Utilisateur utilisateur = exigerUtilisateur(utilisateurId);
        return utilisateur.getMessagesRecus().estVide()
                ? null : utilisateur.getMessagesRecus().consulterPremier();
    }

    public ListeSimple<Message> messagesEnvoyes(int utilisateurId) {
        exigerUtilisateur(utilisateurId);
        ListeSimple<Message> resultat = new ListeSimple<>();
        for (Message message : messages) {
            if (message.getExpediteurId() == utilisateurId) {
                resultat.ajouter(message);
            }
        }
        return resultat;
    }

    public Message traiterMessageSuivant(int utilisateurId) {
        Utilisateur utilisateur = exigerUtilisateur(utilisateurId);
        if (utilisateur.getMessagesRecus().estVide()) {
            return null;
        }
        Message message = utilisateur.getMessagesRecus().defiler();
        message.marquerCommeLu();
        return message;
    }

    public boolean marquerMessageCommeLu(int utilisateurId, int messageId) {
        exigerUtilisateur(utilisateurId);
        for (Message message : messages) {
            if (message.getDestinataireId() == utilisateurId && message.getId() == messageId) {
                message.marquerCommeLu();
                return true;
            }
        }
        return false;
    }

    public boolean ajouterAmi(int premierId, int secondId) {
        exigerUtilisateur(premierId);
        exigerUtilisateur(secondId);
        return relations.ajouterArete(premierId, secondId);
    }

    public boolean supprimerAmi(int premierId, int secondId) {
        exigerUtilisateur(premierId);
        exigerUtilisateur(secondId);
        return relations.supprimerArete(premierId, secondId);
    }

    public boolean sontAmis(int premierId, int secondId) {
        return relations.sontVoisins(premierId, secondId);
    }

    public int nombreAmis(int utilisateurId) {
        exigerUtilisateur(utilisateurId);
        return relations.degre(utilisateurId);
    }

    public ListeSimple<Utilisateur> amis(int utilisateurId) {
        exigerUtilisateur(utilisateurId);
        return convertirUtilisateurs(relations.obtenirVoisins(utilisateurId));
    }

    public ListeSimple<Utilisateur> amisCommuns(int premierId, int secondId) {
        exigerUtilisateur(premierId);
        exigerUtilisateur(secondId);
        return convertirUtilisateurs(relations.amisCommuns(premierId, secondId));
    }

    public ListeSimple<Utilisateur> suggestionsAmis(int utilisateurId) {
        exigerUtilisateur(utilisateurId);
        return convertirUtilisateurs(relations.suggestions(utilisateurId));
    }

    public ListeSimple<Utilisateur> parcoursBfs(int utilisateurId) {
        exigerUtilisateur(utilisateurId);
        return convertirUtilisateurs(relations.parcoursLargeur(utilisateurId));
    }

    public ListeSimple<Utilisateur> parcoursDfs(int utilisateurId) {
        exigerUtilisateur(utilisateurId);
        return convertirUtilisateurs(relations.parcoursProfondeur(utilisateurId));
    }

    public void enregistrerConsultation(int utilisateurId, int profilId) {
        exigerUtilisateur(utilisateurId).getHistorique().empiler(exigerUtilisateur(profilId).getId());
    }

    public ListeSimple<Utilisateur> historique(int utilisateurId) {
        Utilisateur utilisateur = exigerUtilisateur(utilisateurId);
        ListeSimple<Utilisateur> resultat = new ListeSimple<>();
        for (Integer id : utilisateur.getHistorique()) {
            Utilisateur consulte = rechercherUtilisateur(id);
            if (consulte != null) {
                resultat.ajouter(consulte);
            }
        }
        return resultat;
    }

    public Utilisateur revenirProfilPrecedent(int utilisateurId) {
        Utilisateur utilisateur = exigerUtilisateur(utilisateurId);
        if (utilisateur.getHistorique().taille() < 2) {
            return null;
        }
        utilisateur.getHistorique().depiler();
        return rechercherUtilisateur(utilisateur.getHistorique().consulterSommet());
    }

    public int effacerHistorique(int utilisateurId) {
        Utilisateur utilisateur = exigerUtilisateur(utilisateurId);
        int nombre = utilisateur.getHistorique().taille();
        while (!utilisateur.getHistorique().estVide()) {
            utilisateur.getHistorique().depiler();
        }
        return nombre;
    }

    public structures.ArbreBinaire<Utilisateur> arbreUtilisateurs() {
        return gestionUtilisateurs.getArbre();
    }

    private ListeSimple<Utilisateur> convertirUtilisateurs(ListeSimple<Integer> identifiants) {
        ListeSimple<Utilisateur> resultat = new ListeSimple<>();
        for (Integer id : identifiants) {
            Utilisateur utilisateur = rechercherUtilisateur(id);
            if (utilisateur != null) {
                resultat.ajouter(utilisateur);
            }
        }
        return resultat;
    }

    private Utilisateur exigerUtilisateur(int id) {
        Utilisateur utilisateur = rechercherUtilisateur(id);
        if (utilisateur == null) {
            throw new IllegalArgumentException("Utilisateur introuvable : " + id);
        }
        return utilisateur;
    }
}
