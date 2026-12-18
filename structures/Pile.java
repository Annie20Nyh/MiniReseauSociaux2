package structures;

import java.util.NoSuchElementException;
import java.util.Iterator;

/**
 * Pile d'éléments de type {@code T}.
 * Le dernier élément ajouté est retiré en premier (principe LIFO).
 * Dans le projet, elle peut représenter l'historique des profils consultés.
 */
public class Pile<T> implements Iterable<T> {
    private static final class Noeud<T> {
        private final T valeur;
        private final Noeud<T> suivant;

        private Noeud(T valeur, Noeud<T> suivant) {
            this.valeur = valeur;
            this.suivant = suivant;
        }
    }

    private Noeud<T> sommet;
    private int taille;

    /** Ajoute une valeur au sommet de la pile. */
    public void empiler(T valeur) {
        sommet = new Noeud<>(valeur, sommet);
        taille++;
    }

    /** Retire et retourne la valeur située au sommet. */
    public T depiler() {
        if (estVide()) {
            throw new NoSuchElementException("La pile est vide.");
        }
        T valeur = sommet.valeur;
        sommet = sommet.suivant;
        taille--;
        return valeur;
    }

    /** Consulte le sommet sans modifier la pile. */
    public T consulterSommet() {
        if (estVide()) {
            throw new NoSuchElementException("La pile est vide.");
        }
        return sommet.valeur;
    }

    /** Indique si aucun élément n'est présent. */
    public boolean estVide() {
        return sommet == null;
    }

    /** Retourne le nombre d'éléments empilés. */
    public int taille() {
        return taille;
    }

    /** Parcourt la pile du sommet vers la base. */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Noeud<T> courant = sommet;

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
