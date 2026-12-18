package structures;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Liste circulaire bidirectionnelle : après le dernier élément,
 * la navigation reprend au premier, et inversement.
 * Elle convient notamment à des stories que l'on parcourt en boucle.
 */
public class ListeCirculaire<T> implements Iterable<T> {
    private static final class Noeud<T> {
        private final T valeur;
        private Noeud<T> precedent;
        private Noeud<T> suivant;

        private Noeud(T valeur) {
            this.valeur = valeur;
        }
    }

    private Noeud<T> tete;
    private Noeud<T> courant;
    private int taille;

    /** Ajoute une valeur à la liste et maintient sa circularité. */
    public void ajouter(T valeur) {
        Noeud<T> nouveau = new Noeud<>(valeur);
        if (tete == null) {
            tete = nouveau;
            nouveau.suivant = nouveau;
            nouveau.precedent = nouveau;
            courant = nouveau;
        } else {
            Noeud<T> queue = tete.precedent;
            nouveau.suivant = tete;
            nouveau.precedent = queue;
            queue.suivant = nouveau;
            tete.precedent = nouveau;
        }
        taille++;
    }

    /** Supprime la première occurrence de la valeur indiquée. */
    public boolean supprimer(T valeur) {
        Noeud<T> noeud = rechercherNoeud(valeur);
        if (noeud == null) {
            return false;
        }
        supprimerNoeud(noeud);
        return true;
    }

    /** Recherche une valeur et retourne l'élément trouvé, ou {@code null}. */
    public T rechercher(T valeur) {
        Noeud<T> noeud = rechercherNoeud(valeur);
        return noeud == null ? null : noeud.valeur;
    }

    /** Retourne l'élément courant puis avance vers l'élément suivant. */
    public T suivant() {
        if (courant == null) {
            return null;
        }
        T valeur = courant.valeur;
        courant = courant.suivant;
        return valeur;
    }

    /** Retourne l'élément courant puis recule vers l'élément précédent. */
    public T precedent() {
        if (courant == null) {
            return null;
        }
        T valeur = courant.valeur;
        courant = courant.precedent;
        return valeur;
    }

    /** Supprime toutes les valeurs correspondant à la condition. */
    public int supprimerSi(Predicate<? super T> condition) {
        Objects.requireNonNull(condition);
        int supprimes = 0;
        int aVisiter = taille;
        Noeud<T> noeud = tete;
        for (int i = 0; i < aVisiter && taille > 0; i++) {
            Noeud<T> suivant = noeud.suivant;
            if (condition.test(noeud.valeur)) {
                supprimerNoeud(noeud);
                supprimes++;
            }
            noeud = suivant;
        }
        return supprimes;
    }

    /** Retourne le nombre d'éléments de la liste. */
    public int taille() {
        return taille;
    }

    /** Indique si la liste ne contient aucun élément. */
    public boolean estVide() {
        return taille == 0;
    }

    /** Parcourt une fois tous les éléments de la liste. */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Noeud<T> noeud = tete;
            private int restants = taille;

            @Override
            public boolean hasNext() {
                return restants > 0;
            }

            @Override
            public T next() {
                if (restants == 0) {
                    throw new NoSuchElementException();
                }
                T valeur = noeud.valeur;
                noeud = noeud.suivant;
                restants--;
                return valeur;
            }
        };
    }

    private Noeud<T> rechercherNoeud(T valeur) {
        Noeud<T> noeud = tete;
        for (int i = 0; i < taille; i++) {
            if (Objects.equals(noeud.valeur, valeur)) {
                return noeud;
            }
            noeud = noeud.suivant;
        }
        return null;
    }

    private void supprimerNoeud(Noeud<T> noeud) {
        if (taille == 1) {
            tete = null;
            courant = null;
        } else {
            noeud.precedent.suivant = noeud.suivant;
            noeud.suivant.precedent = noeud.precedent;
            if (tete == noeud) {
                tete = noeud.suivant;
            }
            if (courant == noeud) {
                courant = noeud.suivant;
            }
        }
        taille--;
    }
}
