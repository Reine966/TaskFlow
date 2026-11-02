# TaskFlow

Application Java en console pour gérer une liste de tâches (INF1763 - Mini-projet 1).

## Équipe
- Essi Wolanyo Yoxo ([Reine966](https://github.com/Reine966)), coordination
- Husunu Kodzovi Cadet Godwin ([Godwin31-dot](https://github.com/Godwin31-dot))
- Kossi Koffi Isaac ([isaackossi2-maker](https://github.com/isaackossi2-maker))
- Koumi Mawulom Ida ([kim12koum](https://github.com/kim12koum))
- Xavier Manuel Onana Onana ([OOXM](https://github.com/OOXM))

L'organisation du travail est décrite dans [docs/organisation.md](docs/organisation.md), et les vérifications dans [docs/verification.md](docs/verification.md).

## Fonctionnalités
- Ajouter une tâche avec un titre, une priorité (Basse, Normale ou Élevée) et une échéance facultative.
- Afficher toutes les tâches avec leur identifiant, leur titre, leur priorité, leur échéance et leur statut.
- Marquer une tâche comme terminée.
- Modifier la priorité d'une tâche.
- Attribuer, modifier ou retirer l'échéance d'une tâche.
- Sauvegarder les tâches dans un fichier local et les recharger automatiquement au démarrage.
- Quitter proprement, avec la possibilité de sauvegarder avant de partir.

## Prérequis
- JDK 22 (testé avec 22.0.2)

## Compiler et exécuter
Depuis la racine du projet :
```
javac -encoding UTF-8 -d out -sourcepath src src/taskflow/Main.java
java -cp out taskflow.Main
```

## Exemple d'utilisation
```
=== TaskFlow ===
0. Quitter
1. Ajouter une tâche
2. Afficher les tâches
3. Marquer une tâche comme terminée
4. Modifier la priorité d'une tâche
5. Gérer l'échéance d'une tâche
6. Sauvegarder
Votre choix : 1
Titre (ou « annuler ») : Vérifier la sauvegarde du serveur
Priorité (Basse, Normale, Élevée) [Normale] (ou « annuler ») : Élevée
Échéance (AAAA-MM-JJ) [aucune] (ou « annuler ») : 2026-12-15
Tâche ajoutée avec l'identifiant 1 : Vérifier la sauvegarde du serveur (priorité Élevée, échéance 2026-12-15)
```

L'option 2 affiche ensuite :
```
ID   | Titre                             | Priorité | Échéance   | Statut
1    | Vérifier la sauvegarde du serveur | Élevée   | 2026-12-15 | À faire
```

## Fichier de données
La commande « 6. Sauvegarder » du menu écrit les tâches dans `taskflow-data.csv`, dans le dossier depuis lequel l'application est lancée.

Le fichier est en texte UTF-8, avec une tâche par ligne et des champs séparés par `;` :
```
identifiant;priorité;échéance;statut;titre
1;ELEVEE;2026-11-15;A_FAIRE;Vérifier la sauvegarde du serveur
2;NORMALE;;TERMINEE;Mettre à jour le guide utilisateur
```
- `priorité` vaut `BASSE`, `NORMALE` ou `ELEVEE`, et `statut` vaut `A_FAIRE` ou `TERMINEE`.
- `échéance` est au format AAAA-MM-JJ, ou vide si la tâche n'en a pas.
- Le titre est le dernier champ. S'il contient `;`, ce caractère est écrit `\;` dans le fichier.

## Sauvegarde et rechargement
- **Sauvegarde :** elle se fait avec l'option 6, ou à la sortie si l'utilisateur répond `O`. L'écriture passe par un fichier temporaire, qui remplace ensuite le fichier de données. Si elle échoue, un message l'indique, le fichier existant reste intact et les tâches restent en mémoire.
- **Rechargement :** il se fait automatiquement au démarrage. Les identifiants sont conservés, et une nouvelle tâche reçoit le plus grand identifiant chargé plus 1.
- **Fichier absent :** l'application démarre avec une liste vide.
- **Fichier illisible ou mal formé :** l'application affiche un message, s'arrête et ne modifie pas le fichier.

## Limites et anomalies connues
- Il n'est pas possible de supprimer une tâche ni de modifier son titre.
- Le fichier de données dépend du dossier de lancement : lancer l'application depuis un autre dossier donne une autre liste.
- Une ligne vide au milieu du fichier de données est traitée comme une erreur, et le démarrage s'arrête.
- Les anomalies constatées lors des vérifications sont listées dans [docs/verification.md](docs/verification.md).
