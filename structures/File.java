package structures;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * File d'éléments de type {@code T}.
 * Le premier élément ajouté est retiré en premier (principe FIFO).
 * Elle peut représenter, dans le projet, une liste de messages à traiter.
 */
public class File<T> implements Iterable<T> {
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

    //Ajoute une valeur à la fin de la file.

    public void enfiler(T valeur) {
        Noeud<T> nouveau = new Noeud<>(valeur);
        if (queue == null) {
            tete = nouveau;
        } else {
            queue.suivant = nouveau;
        }
        queue = nouveau;
        taille++;
    }

    /** Retire et retourne l'élément situé en tête de file. */
    public T defiler() {
        if (estVide()) {
            throw new NoSuchElementException("La file est vide.");
        }
        T valeur = tete.valeur;
        tete = tete.suivant;
        if (tete == null) {
            queue = null;
        }
        taille--;
        return valeur;
    }

    /** Consulte l'élément en tête sans retirer cet élément. */
    public T consulterPremier() {
        if (estVide()) {
            throw new NoSuchElementException("La file est vide.");
        }
        return tete.valeur;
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

    /** Indique si la file ne contient aucun élément. */
    public boolean estVide() {
        return tete == null;
    }

    /** Retourne le nombre d'éléments présents dans la file. */
    public int taille() {
        return taille;
    }

    /** Parcourt la file depuis la tête jusqu'à la fin. */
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
