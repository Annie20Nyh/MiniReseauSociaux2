package structures;

import java.util.Objects;

/**
 * Graphe non orienté représenté par des listes d'adjacence.
 * Chaque sommet contient la liste de ses voisins ; une relation entre deux
 * sommets est donc enregistrée dans les deux directions.
 */
public class Graphe<T> {
    private static final class Sommet<T> {
        private final T valeur;
        private final ListeSimple<T> voisins = new ListeSimple<>();

        private Sommet(T valeur) {
            this.valeur = valeur;
        }
    }

    private final ListeSimple<Sommet<T>> sommets = new ListeSimple<>();

    /** Ajoute un sommet s'il n'existe pas déjà. */
    public boolean ajouterSommet(T valeur) {
        if (valeur == null || trouverSommet(valeur) != null) {
            return false;
        }
        sommets.ajouter(new Sommet<>(valeur));
        return true;
    }

    /** Ajoute une relation réciproque entre deux sommets existants. */
    public boolean ajouterArete(T premier, T second) {
        Sommet<T> a = trouverSommet(premier);
        Sommet<T> b = trouverSommet(second);
        if (a == null || b == null || a == b || sontVoisins(a, second)) {
            return false;
        }
        a.voisins.ajouter(second);
        b.voisins.ajouter(premier);
        return true;
    }

    /** Supprime la relation réciproque entre deux sommets. */
    public boolean supprimerArete(T premier, T second) {
        Sommet<T> a = trouverSommet(premier);
        Sommet<T> b = trouverSommet(second);
        if (a == null || b == null || !sontVoisins(a, second)) {
            return false;
        }
        a.voisins.supprimer(second);
        b.voisins.supprimer(premier);
        return true;
    }

    /** Supprime un sommet et toutes les relations qui lui sont liées. */
    public boolean supprimerSommet(T valeur) {
        Sommet<T> cible = trouverSommet(valeur);
        if (cible == null) {
            return false;
        }
        for (T voisin : cible.voisins) {
            Sommet<T> sommetVoisin = trouverSommet(voisin);
            if (sommetVoisin != null) {
                sommetVoisin.voisins.supprimer(valeur);
            }
        }
        sommets.supprimer(cible);
        return true;
    }

    /** Indique si deux valeurs sont reliées directement. */
    public boolean sontVoisins(T premier, T second) {
        Sommet<T> sommet = trouverSommet(premier);
        return sommet != null && sontVoisins(sommet, second);
    }

    /** Retourne le nombre de voisins directs d'un sommet. */
    public int degre(T valeur) {
        Sommet<T> sommet = trouverSommet(valeur);
        return sommet == null ? 0 : sommet.voisins.taille();
    }

    /** Retourne une copie de la liste des voisins directs d'un sommet. */
    public ListeSimple<T> obtenirVoisins(T valeur) {
        Sommet<T> sommet = trouverSommet(valeur);
        ListeSimple<T> resultat = new ListeSimple<>();
        if (sommet != null) {
            for (T voisin : sommet.voisins) {
                resultat.ajouter(voisin);
            }
        }
        return resultat;
    }

    /** Effectue un parcours en largeur à partir du sommet donné (BFS). */
    public ListeSimple<T> parcoursLargeur(T depart) {
        ListeSimple<T> resultat = new ListeSimple<>();
        if (trouverSommet(depart) == null) {
            return resultat;
        }
        File<T> aVisiter = new File<>();
        ListeSimple<T> visites = new ListeSimple<>();
        aVisiter.enfiler(depart);
        visites.ajouter(depart);
        while (!aVisiter.estVide()) {
            T valeur = aVisiter.defiler();
            resultat.ajouter(valeur);
            for (T voisin : obtenirVoisins(valeur)) {
                if (!contient(visites, voisin)) {
                    visites.ajouter(voisin);
                    aVisiter.enfiler(voisin);
                }
            }
        }
        return resultat;
    }

    /** Effectue un parcours en profondeur à partir du sommet donné (DFS). */
    public ListeSimple<T> parcoursProfondeur(T depart) {
        ListeSimple<T> resultat = new ListeSimple<>();
        if (trouverSommet(depart) == null) {
            return resultat;
        }
        Pile<T> aVisiter = new Pile<>();
        ListeSimple<T> visites = new ListeSimple<>();
        aVisiter.empiler(depart);
        while (!aVisiter.estVide()) {
            T valeur = aVisiter.depiler();
            if (!contient(visites, valeur)) {
                visites.ajouter(valeur);
                resultat.ajouter(valeur);
                ListeSimple<T> voisins = obtenirVoisins(valeur);
                for (int i = voisins.taille() - 1; i >= 0; i--) {
                    T voisin = voisins.obtenir(i);
                    if (!contient(visites, voisin)) {
                        aVisiter.empiler(voisin);
                    }
                }
            }
        }
        return resultat;
    }

    /** Retourne les voisins communs à deux sommets. */
    public ListeSimple<T> amisCommuns(T premier, T second) {
        ListeSimple<T> resultat = new ListeSimple<>();
        ListeSimple<T> voisinsPremier = obtenirVoisins(premier);
        ListeSimple<T> voisinsSecond = obtenirVoisins(second);
        for (T ami : voisinsPremier) {
            if (contient(voisinsSecond, ami)) {
                resultat.ajouter(ami);
            }
        }
        return resultat;
    }

    /** Propose les voisins des voisins qui ne sont pas déjà des voisins directs. */
    public ListeSimple<T> suggestions(T valeur) {
        ListeSimple<T> resultat = new ListeSimple<>();
        for (T ami : obtenirVoisins(valeur)) {
            for (T candidat : obtenirVoisins(ami)) {
                if (!Objects.equals(valeur, candidat)
                        && !sontVoisins(valeur, candidat)
                        && !contient(resultat, candidat)) {
                    resultat.ajouter(candidat);
                }
            }
        }
        return resultat;
    }

    private Sommet<T> trouverSommet(T valeur) {
        if (valeur == null) {
            return null;
        }
        for (Sommet<T> sommet : sommets) {
            if (Objects.equals(sommet.valeur, valeur)) {
                return sommet;
            }
        }
        return null;
    }

    private boolean sontVoisins(Sommet<T> sommet, T valeur) {
        for (T voisin : sommet.voisins) {
            if (Objects.equals(voisin, valeur)) {
                return true;
            }
        }
        return false;
    }

    private boolean contient(ListeSimple<T> liste, T valeur) {
        for (T element : liste) {
            if (Objects.equals(element, valeur)) {
                return true;
            }
        }
        return false;
    }
}
