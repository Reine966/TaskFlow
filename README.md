# TaskFlow

Application Java en console pour gérer une liste de tâches (INF1763 - Mini-projet 1).

## Équipe
- À compléter

## Prérequis
- JDK 22 (testé avec 22.0.2)

## Compiler et exécuter
Depuis la racine du projet :
```
javac -encoding UTF-8 -d out -sourcepath src src/taskflow/Main.java
java -cp out taskflow.Main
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
- Le titre est le dernier champ et peut donc contenir `;`. Si c'est le cas, TaskFlow sauvegarder les `;` en `\;`.

Au démarrage, si le fichier existe mais est illisible ou contient une ligne mal formée, l'application affiche un message, s'arrête et ne modifie pas le fichier.
