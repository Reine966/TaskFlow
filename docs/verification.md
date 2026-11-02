# Vérification manuelle de TaskFlow

Ce document présente les scénarios exécutés sur la version finale. Les données utilisées sont fictives.

## Préparation

Depuis la racine du projet, avec le JDK 22 :

```powershell
javac -encoding UTF-8 -d out -sourcepath src src/taskflow/Main.java
```

Pour démarrer avec une liste vide, supprimer le fichier de données s'il existe, puis lancer l'application :

```powershell
Remove-Item taskflow-data.csv -ErrorAction SilentlyContinue
java -cp out taskflow.Main
```

**Version vérifiée (commit) :** à remplir

Les fichiers de test se trouvent dans [donnees-test](donnees-test).

## Scénarios

| # | Scénario | Données et étapes | Résultat attendu | Résultat observé | Conclusion | Exécuté par |
|---|---|---|---|---|---|---|
| 1 | Liste vide | Démarrer sans fichier de données, puis choisir l'option 2. | Un message indique qu'aucune tâche n'est présente. | À remplir | À remplir | À remplir |
| 2 | Ajout valide | Option 1, titre `Mettre à jour le guide utilisateur`, Entrée à la priorité et à l'échéance, puis option 2. | La tâche reçoit l'identifiant 1, la priorité Normale, aucune échéance et le statut À faire. | À remplir | À remplir | À remplir |
| 3 | Titre invalide | Option 1, titre vide, puis titre composé d'espaces, puis `annuler`. Option 2. | Chaque titre est refusé avec un message, et aucune tâche n'est ajoutée. | À remplir | À remplir | À remplir |
| 4 | Liste de plusieurs tâches | Ajouter `Vérifier la sauvegarde du serveur` (Élevée, `2026-12-15`) et `Préparer un poste de travail` (Basse, sans échéance). Option 2. | Toutes les tâches sont affichées avec leur identifiant, titre, priorité, échéance ou absence d'échéance, et statut. | À remplir | À remplir | À remplir |
| 5 | Tâche terminée | Avec les tâches du scénario 4, option 3 sur la première tâche, puis option 2. Refaire l'option 3 sur la même tâche. | Seul le statut de cette tâche passe à Terminée. La deuxième tentative est signalée, sans modification. | À remplir | À remplir | À remplir |
| 6 | Identifiant inconnu | Avec des tâches existantes, utiliser l'identifiant `999` avec les options 3, 4 et 5, puis option 2. | Un message signale l'identifiant inconnu, et les données restent inchangées. | À remplir | À remplir | À remplir |
| 7 | Priorité | Option 4 sur une tâche : essayer `Basse`, `Normale`, `Élevée`, puis `Urgente`. Option 2 après chaque essai. | Les trois valeurs autorisées sont acceptées. `Urgente` est refusée, et la priorité reste inchangée. | À remplir | À remplir | À remplir |
| 8 | Échéance | Option 5 sur une tâche sans échéance, sous-option 1 : attribuer `2026-12-15`, modifier en `2025-01-10`, essayer `2026/12/15` et `2026-02-30`. Sous-option 2 : retirer l'échéance. Option 2 après chaque essai. | L'ajout, la modification (date passée incluse) et le retrait fonctionnent. Le format incorrect et la date impossible sont refusés, sans changer l'échéance. | À remplir | À remplir | À remplir |
| 9 | Sauvegarde et redémarrage | Créer une tâche terminée avec échéance et une tâche à faire sans échéance. Option 6, option 0 en répondant `N`, relancer, puis option 2. | Toutes les informations sont retrouvées, y compris les identifiants, les statuts et l'échéance absente. | À remplir | À remplir | À remplir |
| 10 | Ajout après rechargement | À la suite du scénario 9, ajouter `Nouvelle tâche de test`, puis option 2. | La nouvelle tâche reçoit un identifiant distinct de ceux des tâches chargées. | À remplir | À remplir | À remplir |
| 11a | Fichier absent | Supprimer `taskflow-data.csv`, puis démarrer. | L'application démarre avec une liste vide. | À remplir | À remplir | À remplir |
| 11b | Fichier mal formé | Copier `docs/donnees-test/fichier-mal-forme.csv` vers `taskflow-data.csv`, noter son empreinte, démarrer, puis comparer l'empreinte (voir la commande ci-dessous). | Un message clair s'affiche, le démarrage s'interrompt et le fichier reste identique. | À remplir | À remplir | À remplir |
| 12 | Échec d'écriture | Copier `docs/donnees-test/fichier-valide.csv` vers `taskflow-data.csv`, lancer `attrib +R taskflow-data.csv`, démarrer, ajouter une tâche, puis option 6. Après le test, lancer `attrib -R taskflow-data.csv`. | Un message signale l'échec, sans message de réussite, et l'application continue. | À remplir | À remplir | À remplir |

Commande pour le scénario 11b, à lancer avant et après le démarrage :

```powershell
Get-FileHash taskflow-data.csv
```

## Parcours complet

Le parcours de la section 5 de l'énoncé a été suivi sur la version vérifiée.

**Résultat observé :** à remplir

**Exécuté par :** à remplir

## Anomalies connues

À remplir avec les anomalies constatées, en précisant celles qui ne sont pas corrigées.
