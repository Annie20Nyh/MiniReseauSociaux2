package structures;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Comparator;

/**
 * Liste chaînée bidirectionnelle : chaque élément connaît le précédent
 * et le suivant. Elle permet notamment un parcours dans les deux sens.
 */
public class ListeDouble<T> implements Iterable<T> {
    private static final class Noeud<T> {
        private final T valeur;
        private Noeud<T> precedent;
        private Noeud<T> suivant;

        private Noeud(T valeur) {
            this.valeur = valeur;
        }
    }

    private Noeud<T> tete;
    private Noeud<T> queue;
    private int taille;

    /** Ajoute une valeur à la fin de la liste. */
    public void ajouter(T valeur) {
        Noeud<T> nouveau = new Noeud<>(valeur);
        nouveau.precedent = queue;
        if (queue == null) {
            tete = nouveau;
        } else {
            queue.suivant = nouveau;
        }
        queue = nouveau;
        taille++;
    }

    /** Insère une valeur à sa place selon l'ordre donné par le comparateur. */
    public void ajouterOrdonne(T valeur, Comparator<? super T> comparateur) {
        Objects.requireNonNull(comparateur);
        Noeud<T> nouveau = new Noeud<>(valeur);
        Noeud<T> courant = tete;
        while (courant != null && comparateur.compare(courant.valeur, valeur) <= 0) {
            courant = courant.suivant;
        }
        if (courant == null) {
            ajouter(valeur);
            return;
        }
        nouveau.suivant = courant;
        nouveau.precedent = courant.precedent;
        if (courant.precedent == null) {
            tete = nouveau;
        } else {
            courant.precedent.suivant = nouveau;
        }
        courant.precedent = nouveau;
        taille++;
    }

    /** Supprime la première occurrence de la valeur indiquée. */
    public boolean supprimer(T valeur) {
        Noeud<T> courant = tete;
        while (courant != null && !Objects.equals(courant.valeur, valeur)) {
            courant = courant.suivant;
        }
        if (courant == null) {
            return false;
        }
        if (courant.precedent == null) {
            tete = courant.suivant;
        } else {
            courant.precedent.suivant = courant.suivant;
        }
        if (courant.suivant == null) {
            queue = courant.precedent;
        } else {
            courant.suivant.precedent = courant.precedent;
        }
        taille--;
        return true;
    }

    /** Recherche une valeur et retourne l'élément trouvé, ou {@code null}. */
    public T rechercher(T valeur) {
        for (T element : this) {
            if (Objects.equals(element, valeur)) {
                return element;
            }
        }
        return null;
    }

    /** Retourne une liste contenant les valeurs parcourues depuis la fin. */
    public ListeSimple<T> parcoursArriere() {
        ListeSimple<T> resultat = new ListeSimple<>();
        Noeud<T> courant = queue;
        while (courant != null) {
            resultat.ajouter(courant.valeur);
            courant = courant.precedent;
        }
        return resultat;
    }

    /** Retourne le nombre d'éléments de la liste. */
    public int taille() {
        return taille;
    }

    /** Indique si la liste ne contient aucun élément. */
    public boolean estVide() {
        return taille == 0;
    }

    /** Parcourt la liste de la tête vers la fin. */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Noeud<T> courant = tete;

            @Override
            public boolean hasNext() {
                return courant != null;
            }

            @Override
            public T next() {
                if (courant == null) {
                    throw new NoSuchElementException();
                }
                T valeur = courant.valeur;
                courant = courant.suivant;
                return valeur;
            }
        };
    }
}
