package structures;

import java.util.function.ToIntFunction;

/**
 * Arbre binaire de recherche ordonné.
 * Les valeurs plus petites sont placées à gauche et les valeurs plus grandes
 * à droite selon l'ordre naturel de {@link Comparable}.
 */
public class ArbreBinaire<T extends Comparable<? super T>> {
    private static final class Noeud<T> {
        private T valeur;
        private Noeud<T> gauche;
        private Noeud<T> droite;

        private Noeud(T valeur) {
            this.valeur = valeur;
        }
    }

    private Noeud<T> racine;
    private int taille;

    /** Insère une valeur si elle n'existe pas déjà dans l'arbre. */
    public boolean inserer(T valeur) {
        if (valeur == null) {
            throw new IllegalArgumentException("La valeur ne peut pas etre nulle.");
        }
        if (racine == null) {
            racine = new Noeud<>(valeur);
            taille++;
            return true;
        }
        Noeud<T> courant = racine;
        while (true) {
            int comparaison = valeur.compareTo(courant.valeur);
            if (comparaison == 0) {
                return false;
            }
            if (comparaison < 0) {
                if (courant.gauche == null) {
                    courant.gauche = new Noeud<>(valeur);
                    taille++;
                    return true;
                }
                courant = courant.gauche;
            } else {
                if (courant.droite == null) {
                    courant.droite = new Noeud<>(valeur);
                    taille++;
                    return true;
                }
                courant = courant.droite;
            }
        }
    }

    /** Recherche une valeur selon l'ordre naturel. */
    public T rechercher(T valeur) {
        if (valeur == null) {
            return null;
        }
        Noeud<T> courant = racine;
        while (courant != null) {
            int comparaison = valeur.compareTo(courant.valeur);
            if (comparaison == 0) {
                return courant.valeur;
            }
            courant = comparaison < 0 ? courant.gauche : courant.droite;
        }
        return null;
    }

    /** Recherche une valeur à partir d'une clé entière extraite de ses éléments. */
    public T rechercherParCle(int cle, ToIntFunction<? super T> extracteurCle) {
        Noeud<T> courant = racine;
        while (courant != null) {
            int cleCourante = extracteurCle.applyAsInt(courant.valeur);
            if (cle == cleCourante) {
                return courant.valeur;
            }
            courant = cle < cleCourante ? courant.gauche : courant.droite;
        }
        return null;
    }

    /** Supprime une valeur de l'arbre lorsqu'elle existe. */
    public boolean supprimer(T valeur) {
        if (valeur == null) {
            return false;
        }
        int ancienneTaille = taille;
        racine = supprimer(racine, valeur);
        return taille < ancienneTaille;
    }

    /** Recherche puis supprime la valeur correspondant à une clé entière. */
    public boolean supprimerParCle(int cle, ToIntFunction<? super T> extracteurCle) {
        T valeur = rechercherParCle(cle, extracteurCle);
        return valeur != null && supprimer(valeur);
    }

    /** Retourne les valeurs dans l'ordre infixe : gauche, racine, droite. */
    public ListeSimple<T> parcoursInfixe() {
        ListeSimple<T> resultat = new ListeSimple<>();
        parcoursInfixe(racine, resultat);
        return resultat;
    }

    /** Retourne les valeurs dans l'ordre préfixe : racine, gauche, droite. */
    public ListeSimple<T> parcoursPrefixe() {
        ListeSimple<T> resultat = new ListeSimple<>();
        parcoursPrefixe(racine, resultat);
        return resultat;
    }

    /** Retourne les valeurs dans l'ordre postfixe : gauche, droite, racine. */
    public ListeSimple<T> parcoursPostfixe() {
        ListeSimple<T> resultat = new ListeSimple<>();
        parcoursPostfixe(racine, resultat);
        return resultat;
    }

    /** Indique si l'arbre ne contient aucun élément. */
    public boolean estVide() {
        return racine == null;
    }

    /** Retourne le nombre de valeurs présentes dans l'arbre. */
    public int taille() {
        return taille;
    }

    private Noeud<T> supprimer(Noeud<T> noeud, T valeur) {
        if (noeud == null) {
            return null;
        }
        int comparaison = valeur.compareTo(noeud.valeur);
        if (comparaison < 0) {
            noeud.gauche = supprimer(noeud.gauche, valeur);
        } else if (comparaison > 0) {
            noeud.droite = supprimer(noeud.droite, valeur);
        } else {
            taille--;
            if (noeud.gauche == null) {
                return noeud.droite;
            }
            if (noeud.droite == null) {
                return noeud.gauche;
            }
            Noeud<T> successeur = noeud.droite;
            while (successeur.gauche != null) {
                successeur = successeur.gauche;
            }
            noeud.valeur = successeur.valeur;
            noeud.droite = supprimerNoeudMinimum(noeud.droite);
        }
        return noeud;
    }

    private Noeud<T> supprimerNoeudMinimum(Noeud<T> noeud) {
        if (noeud.gauche == null) {
            return noeud.droite;
        }
        noeud.gauche = supprimerNoeudMinimum(noeud.gauche);
        return noeud;
    }

    private void parcoursInfixe(Noeud<T> noeud, ListeSimple<T> resultat) {
        if (noeud != null) {
            parcoursInfixe(noeud.gauche, resultat);
            resultat.ajouter(noeud.valeur);
            parcoursInfixe(noeud.droite, resultat);
        }
    }

    private void parcoursPrefixe(Noeud<T> noeud, ListeSimple<T> resultat) {
        if (noeud != null) {
            resultat.ajouter(noeud.valeur);
            parcoursPrefixe(noeud.gauche, resultat);
            parcoursPrefixe(noeud.droite, resultat);
        }
    }

    private void parcoursPostfixe(Noeud<T> noeud, ListeSimple<T> resultat) {
        if (noeud != null) {
            parcoursPostfixe(noeud.gauche, resultat);
            parcoursPostfixe(noeud.droite, resultat);
            resultat.ajouter(noeud.valeur);
        }
    }
}