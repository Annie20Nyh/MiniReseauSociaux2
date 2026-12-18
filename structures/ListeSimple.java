package structures;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Liste chaînée dont chaque élément pointe vers le suivant.
 * Elle est utilisée pour conserver des ensembles d'éléments sans
 * dépendre des collections de Java.
 */
public class ListeSimple<T> implements Iterable<T> {
    private static final class Noeud<T> {
        private final T valeur;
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
        if (tete == null) {
            tete = nouveau;
        } else {
            queue.suivant = nouveau;
        }
        queue = nouveau;
        taille++;
    }

    /** Supprime la première occurrence de la valeur indiquée. */
    public boolean supprimer(T valeur) {
        Noeud<T> precedent = null;
        Noeud<T> courant = tete;
        while (courant != null) {
            if (Objects.equals(courant.valeur, valeur)) {
                if (precedent == null) {
                    tete = courant.suivant;
                } else {
                    precedent.suivant = courant.suivant;
                }
                if (courant == queue) {
                    queue = precedent;
                }
                taille--;
                return true;
            }
            precedent = courant;
            courant = courant.suivant;
        }
        return false;
    }

    /** Supprime toutes les valeurs correspondant à la condition. */
    public int supprimerSi(Predicate<? super T> condition) {
        Objects.requireNonNull(condition);
        int supprimes = 0;
        Noeud<T> precedent = null;
        Noeud<T> courant = tete;
        while (courant != null) {
            if (condition.test(courant.valeur)) {
                if (precedent == null) {
                    tete = courant.suivant;
                } else {
                    precedent.suivant = courant.suivant;
                }
                if (courant == queue) {
                    queue = precedent;
                }
                taille--;
                supprimes++;
            } else {
                precedent = courant;
            }
            courant = courant.suivant;
        }
        return supprimes;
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

    /** Retourne la valeur située à l'index demandé. */
    public T obtenir(int index) {
        verifierIndex(index);
        Noeud<T> courant = tete;
        for (int i = 0; i < index; i++) {
            courant = courant.suivant;
        }
        return courant.valeur;
    }

    /** Retourne le nombre d'éléments de la liste. */
    public int taille() {
        return taille;
    }

    /** Indique si la liste ne contient aucun élément. */
    public boolean estVide() {
        return taille == 0;
    }

    /** Parcourt la liste depuis la tête jusqu'à la fin. */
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

    private void verifierIndex(int index) {
        if (index < 0 || index >= taille) {
            throw new IndexOutOfBoundsException("Index : " + index + ", taille : " + taille);
        }
    }
}
