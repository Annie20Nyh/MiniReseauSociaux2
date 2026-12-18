<<<<<<< HEAD
# MiniReseauSociaux2
=======
# Mini-reseau social en Java

Projet de structures de donnees : application console qui simule les fonctions
principales d'un petit reseau social. Les structures demandees sont implementees
manuellement dans le package `structures`; les collections interdites du
framework Java ne sont pas utilisees.

## Prerequis

- JDK Java 8 ou plus recent
- Un terminal ouvert a la racine du projet (`EXAMProjet`)

## Compiler et lancer

Depuis le dossier `EXAMProjet`, executer :

```bash
javac -d bin Main.java modeles/*.java structures/*.java services/*.java
java -cp bin Main
```

Le menu principal permet d'ouvrir les modules utilisateurs, publications,
relations, stories, messagerie et historique. Les sous-menus affichent les
operations disponibles; saisir `0` pour revenir en arriere ou quitter.

## Organisation du code

```text
Main.java                  Menus et interactions console
modeles/                   Objets du domaine : Utilisateur, Publication,
                           Message et Story
services/GestionUtilisateurs.java
                           Inscription, recherche, modification et suppression
                           des profils avec l'arbre binaire
services/GestionReseau.java
                           Coordination des publications, relations, stories,
                           messages et historique
structures/                Structures generiques implementees a la main
.vscode/settings.json      Configuration du projet Java dans VS Code
```

## Structures de donnees

| Classe | Fonctionnement et utilisation |
| --- | --- |
| `ArbreBinaire<T>` | Arbre de recherche ordonne; indexe les utilisateurs par identifiant. Fournit insertion, recherche, suppression et parcours infixe, prefixe et postfixe. |
| `ListeSimple<T>` | Liste chainee simple; conserve notamment les publications et les listes de resultats. |
| `ListeDouble<T>` | Liste chainee dans les deux sens; sert au fil d'actualite et au classement des publications recentes. |
| `ListeCirculaire<T>` | Liste chainee circulaire; organise les stories et permet d'avancer ou de reculer en boucle. |
| `File<T>` | Structure premier entre, premier sorti; conserve les messages recus a traiter. |
| `Pile<T>` | Structure dernier entre, premier sorti; conserve l'historique des profils consultes. |
| `Graphe<T>` | Graphe non oriente avec listes d'adjacence; represente les amities et fournit BFS, DFS, amis communs et suggestions. |

## Fonctions accessibles

### Utilisateurs

Inscrire un profil, le rechercher par identifiant ou pseudo, modifier ses
informations, supprimer le compte et afficher les utilisateurs dans l'ordre
croissant des identifiants. Les pseudos doivent etre uniques.

### Publications et fil d'actualite

Publier, modifier ou supprimer une publication, consulter celles d'un auteur,
afficher les plus recentes, aimer ou retirer un « J'aime » et voir les
publications des amis. Seul l'auteur peut modifier ou supprimer sa publication.
Un utilisateur ne peut aimer une publication qu'une seule fois.

### Relations

Ajouter ou retirer une amitie reciproque, afficher les amis, les amis communs
et les suggestions, et lancer les parcours en largeur (BFS) ou en profondeur
(DFS).

### Stories

Publier et supprimer une story, ou afficher les stories encore disponibles.
Une story expire 24 heures apres sa publication; les stories expirees sont
retirees lors de la consultation ou de la publication d'une story.

### Messagerie

Envoyer un message, consulter les messages recus ou envoyes, marquer un message
comme lu et traiter le prochain message de la file de reception.

### Historique

Enregistrer la consultation d'un profil, afficher l'historique, revenir au
profil precedent et effacer l'historique.

## A savoir

Les donnees sont conservees en memoire pendant l'execution du programme. Elles
sont reinitialisees lorsque l'application se ferme; aucune base de donnees ou
sauvegarde sur disque n'est configuree.
>>>>>>> 20603bd (first commit)
