# Vérification manuelle de TaskFlow

Ce document présente les scénarios réellement exécutés. Lorsqu'un scénario n'a pas été exécuté sur la version finale, le résultat observé indique la branche utilisée. Les données utilisées sont fictives.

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
| 1 | Liste vide | Démarrer sans fichier de données, puis choisir l'option 2. | Un message indique qu'aucune tâche n'est présente. | Sans fichier de données, sur la version finale : « Aucune tâche pour le moment. » | Réussi | Essi Wolanyo Yoxo |
| 2 | Ajout valide | Option 1, titre `Mettre à jour le guide utilisateur`, Entrée à la priorité et à l'échéance, puis option 2. | La tâche reçoit l'identifiant 1, la priorité Normale, aucune échéance et le statut À faire. | Sur la branche de US-15, avec le titre `Tâche de test` : identifiant 1, priorité Normale, échéance « Aucune », statut À faire. | Réussi | Essi Wolanyo Yoxo |
| 3 | Titre invalide | Option 1, titre vide, puis titre composé d'espaces, puis `annuler`. Option 2. | Chaque titre est refusé avec un message, et aucune tâche n'est ajoutée. | Titre composé d'espaces (branche de US-01) et titre vide (version finale) : « Le titre est obligatoire. Corrigez la saisie ou tapez « annuler ». ». `annuler` affiche « Ajout annulé. », puis l'option 2 affiche « Aucune tâche pour le moment. » | Réussi | Essi Wolanyo Yoxo |
| 4 | Liste de plusieurs tâches | Ajouter `Vérifier la sauvegarde du serveur` (Élevée, `2026-12-15`) et `Préparer un poste de travail` (Basse, sans échéance). Option 2. | Toutes les tâches sont affichées avec leur identifiant, titre, priorité, échéance ou absence d'échéance, et statut. | Sur la version finale : `1 \| vérifier la sauvegarde du serveur \| Élevée \| 2026-12-15` et `2 \| préparer un poste de travail \| Basse \| Aucune \| À faire`, avec « Total : 2 tâche(s). » | Réussi | Essi Wolanyo Yoxo |
| 5 | Tâche terminée | Avec les tâches du scénario 4, option 3 sur la première tâche, puis option 2. Refaire l'option 3 sur la même tâche. | Seul le statut de cette tâche passe à Terminée. La deuxième tentative est signalée, sans modification. | Sur la version finale : « Tâche 1 marquée comme terminée », la tâche 1 passe à Terminée et la tâche 2 reste À faire. La deuxième tentative affiche « La tâche 1 est déjà terminée. » | Réussi | Essi Wolanyo Yoxo |
| 6 | Identifiant inconnu | Avec des tâches existantes, utiliser l'identifiant `999` avec les options 3, 4 et 5, puis option 2. | Un message signale l'identifiant inconnu, et les données restent inchangées. | Options 3 et 4 (saisies redirigées, Java 21.0.6) : « Aucune tâche avec l'identifiant 999. », données inchangées. Option 5 : à remplir. | Réussi pour les options 3 et 4 ; option 5 à tester | Husunu Kodzovi Cadet Godwin ; option 5 à remplir |
| 7 | Priorité | Option 4 sur une tâche : essayer `Basse`, `Normale`, `Élevée`, puis `Urgente`. Option 2 après chaque essai. | Les trois valeurs autorisées sont acceptées. `Urgente` est refusée, et la priorité reste inchangée. | Saisies redirigées, Java 21.0.6 : « Priorité de la tâche 1 modifiée : … » pour Basse, Normale et Élevée, sans changement sur l'autre tâche. `Urgente` affiche « Priorité invalide : « Urgente ». … », puis `annuler` affiche « Modification annulée. La priorité reste Élevée. » | Réussi | Husunu Kodzovi Cadet Godwin |
| 8 | Échéance | Option 5 sur une tâche sans échéance, sous-option 1 : attribuer `2026-12-15`, modifier en `2025-01-10`, essayer `2026/12/15` et `2026-02-30`. Sous-option 2 : retirer l'échéance. Option 2 après chaque essai. | L'ajout, la modification (date passée incluse) et le retrait fonctionnent. Le format incorrect et la date impossible sont refusés, sans changer l'échéance. | À remplir | À remplir | À remplir |
| 9 | Sauvegarde et redémarrage | Créer une tâche terminée avec échéance et une tâche à faire sans échéance. Option 6, option 0 en répondant `N`, relancer, puis option 2. | Toutes les informations sont retrouvées, y compris les identifiants, les statuts et l'échéance absente. | À remplir | À remplir | À remplir |
| 10 | Ajout après rechargement | À la suite du scénario 9, ajouter `Nouvelle tâche de test`, puis option 2. | La nouvelle tâche reçoit un identifiant distinct de ceux des tâches chargées. | À remplir | À remplir | À remplir |
| 11a | Fichier absent | Supprimer `taskflow-data.csv`, puis démarrer. | L'application démarre avec une liste vide. | À remplir | À remplir | À remplir |
| 11b | Fichier mal formé | Copier `docs/donnees-test/fichier-mal-forme.csv` vers `taskflow-data.csv`, noter son empreinte, démarrer, puis comparer l'empreinte (voir la commande ci-dessous). | Un message clair s'affiche, le démarrage s'interrompt et le fichier reste identique. | À remplir | À remplir | À remplir |
| 12 | Échec d'écriture | Copier `docs/donnees-test/fichier-valide.csv` vers `taskflow-data.csv`, lancer `attrib +R taskflow-data.csv`, démarrer, ajouter une tâche, puis option 6. Après le test, lancer `attrib -R taskflow-data.csv`. | Un message signale l'échec, sans message de réussite, et l'application continue. | Sur la branche de US-15, avec un fichier en lecture seule : « Échec de la sauvegarde : impossible d'écrire dans taskflow-data.csv. », sans message de réussite. L'option 2 affiche encore la tâche, et aucun fichier `.tmp` ne reste. | Réussi | Essi Wolanyo Yoxo |

Commande pour le scénario 11b, à lancer avant et après le démarrage :

```powershell
Get-FileHash taskflow-data.csv
```

## Parcours complet

Le parcours de la section 5 de l'énoncé a été suivi sur la version vérifiée.

**Résultat observé :** à remplir

**Exécuté par :** à remplir

## Anomalies connues

### Anomalies corrigées

- Dans la modification de priorité, appuyer sur Entrée remettait la tâche en Normale. C'est corrigé par le commit `691c0ec` : la priorité actuelle est conservée.

### Anomalies non corrigées

À remplir après l'exécution de tous les scénarios.

### Limites des vérifications

- Les tests de Godwin ont été lancés avec Java 21.0.6 et des saisies redirigées, et non tapées dans un terminal. Le README indique le JDK 22.

---

# Vérifications du mini-projet 2 (version 1.1.0)

## Filet de sécurité et non-régression

Les scénarios rejouables sont décrits dans [refactoring.md](refactoring.md). Après chaque refactoring, ils ont été rejoués avec `verification/rejouer.sh`, et chaque pull request de refactoring indique les scénarios rejoués.

Les références de `verification/references/` ont été produites avec la v1.0.0. Depuis, elles n'ont changé qu'à deux occasions, toutes deux hors refactoring :
- [PR #62](https://github.com/Reine966/TaskFlow/pull/62) (export Excel) : ajout de la ligne `7. Exporter vers Excel` dans l'affichage du menu, 51 lignes ajoutées et aucune autre différence ;
- [PR #57](https://github.com/Reine966/TaskFlow/pull/57) et [#58](https://github.com/Reine966/TaskFlow/pull/58) (correction de `quit()`) : nouveau scénario 11, qui reproduit l'anomalie corrigée.

Commande de contrôle : `git diff de43f66 -- verification/references` (`de43f66` est le commit des références de la v1.0.0).

## Scénarios de l'énoncé (section 8)

| # | Scénario | Données et étapes | Résultat attendu | Résultat observé | Conclusion | Exécuté par |
|---|---|---|---|---|---|---|
| 1 | Non-régression | `./mvnw clean package`, puis `verification/rejouer.sh`, qui lance par défaut le JAR exécutable de `target/` depuis la [PR #68](https://github.com/Reine966/TaskFlow/pull/68) | `OK` pour les 11 scénarios, « 0 scénario(s) en échec » | Sur `main` (`47b51a8`, code final de la version 1.1.0), après `mvnw.cmd clean package` : OK pour les 11 scénarios, « 0 scénario(s) en échec » | Réussi | Essi Wolanyo Yoxo |
| 2 | Données de la version 1.0.0 | Scénario `08-donnees-v1` : fichier `verification/donnees/08-donnees-v1.csv` au format v1.0.0 (identifiants 5 et 9, accents, titre avec `;`) | Les 2 tâches sont rechargées sans perte, et la tâche suivante reçoit l'identifiant 10 | Sur `main` (`7982f64`), après `./mvnw clean package` : sortie identique à la référence (`OK 08-donnees-v1`), et la tâche ajoutée reçoit l'identifiant 10. Rejoué sur `95c3da8` (après la PR #68) : 11 scénarios OK | Réussi | Husunu Kodzovi Cadet Godwin |
| 3 | Construction depuis un clone neuf | Dans un dossier vide : `git clone https://github.com/Reine966/TaskFlow.git` sur `main` (`47b51a8`), avec le JDK 22.0.2 et sans Maven installé ; `./mvnw clean package` ; `java -jar target/taskflow-1.1.0-SNAPSHOT.jar` ; ajout de « Tache clone neuf », option 2, puis option 0 avec `O` | La construction réussit sans autre étape, et le JAR démarre | BUILD SUCCESS en 7,2 s. Deux JAR dans `target/` : `taskflow-1.1.0-SNAPSHOT.jar` (21,2 Mo, avec les dépendances) et `original-taskflow-1.1.0-SNAPSHOT.jar` (31 ko). Menu avec les options 0 à 7, tâche 1 ajoutée et affichée, « Sauvegarde réussie : 1 tâche(s) enregistrée(s). », puis « Au revoir! » (code 0). `taskflow-data.csv` et `logs/taskflow.log` créés dans le dossier de lancement | Réussi | Husunu Kodzovi Cadet Godwin |
| 4 | JAR de la release | Télécharger `taskflow-1.1.0.jar` depuis la release v1.1.0, puis `java -jar taskflow-1.1.0.jar` dans un dossier vide | Le menu s'affiche avec seulement Java | JAR téléchargé depuis la release, copié dans un dossier vide et lancé avec le JDK 22.0.2 : menu avec les options 0 à 7, option 2 « Aucune tâche pour le moment. », option 0 « Au revoir! ». Son empreinte SHA-256 (`0A1F06B1…ADBE04`) est identique à celle du JAR construit localement | Réussi | Essi Wolanyo Yoxo |
| 5 | Export nominal | Sur `main` (`47b51a8`), dans un dossier neuf : 3 tâches, dont « Vérifier la sauvegarde du serveur » (Élevée, 2026-12-15), « Mettre à jour le guide; version 1.1 » (Basse, sans échéance) et « Appeler le fournisseur » (Normale, 2026-12-01, terminée) ; option 7 avec le nom par défaut, puis ouverture dans Excel | En-tête, puis toutes les tâches avec les bonnes valeurs ; cellule vide sans échéance | « Export réussi : 3 tâche(s) exportée(s) dans …\taskflow-export.xlsx. » Dans Excel : en-tête ID, Titre, Priorité, Échéance, Statut, puis les 3 tâches avec les bonnes valeurs ; échéance vide pour la tâche 2, `;` conservé dans le titre, dates au format AAAA-MM-JJ. Journal : INFO « Export réussi : 3 tâche(s) » | Réussi | Koumi Mawulom Ida |
| 6 | Export d'une liste vide | Dossier vide, sans fichier de données ; option 7 | « Aucune tâche à exporter : aucun fichier n'a été créé. », sans fichier créé | Le message attendu s'affiche, et aucun fichier `.xlsx` n'est créé. Journal : INFO « Export non réalisé : aucune tâche à exporter » | Réussi | Koumi Mawulom Ida |
| 7 | Échec d'export | a) Avec les 3 tâches, option 7 vers `dossier-absent/rapport.xlsx` ; b) option 7 avec le nom par défaut, pendant que `taskflow-export.xlsx` est ouvert dans Excel | Message d'échec clair, aucun succès annoncé, une ligne ERROR dans `logs/taskflow.log` | a) « Échec de l'export : impossible d'écrire le fichier « dossier-absent/rapport.xlsx ». », puis les conseils ; aucun fichier créé, l'application continue ; ERROR avec `NoSuchFileException`. b) Même message pour `taskflow-export.xlsx`, aucun succès annoncé, le fichier ouvert n'est pas modifié (même taille, même heure) ; ERROR avec `FileSystemException` (fichier utilisé par un autre processus) | Réussi | Koumi Mawulom Ida |
| 8 | Journal | Sur `main` (`47b51a8`), JAR lancé dans un dossier vide : ajout d'une tâche, choix invalide `9`, export réussi, export vers un dossier inexistant, sauvegarde, quitter ; relance avec le fichier de données en lecture seule (échec de sauvegarde) ; relance avec `09-fichier-corrompu.csv` ; identifiant inconnu `99` et tâche terminée deux fois | Les événements INFO, WARN et ERROR de l'énoncé (5.1), sans titre de tâche ni saisie, et rien de nouveau dans la console | `logs/taskflow.log` contient : INFO pour le démarrage, l'arrêt, les tâches chargées, l'ajout, l'export réussi et la sauvegarde réussie ; WARN pour le choix invalide, l'identifiant inconnu et la tâche déjà terminée ; ERROR avec l'exception pour l'échec d'export (`NoSuchFileException`), l'échec de sauvegarde (`AccessDeniedException`) et le fichier mal formé (`CorruptedDataException`). Seuls les identifiants des tâches apparaissent, ni titre ni saisie. La console n'affiche que les messages habituels, sans aucune ligne de journal ni message Log4j ou SLF4J | Réussi | Kossi Koffi Isaac |
| 9 | Message Log4j | Export avec l'option 7 | Aucun message de Log4j dans la console | Export avec l'option 7 après l'ajout de log4j-to-slf4j 2.26.1 : aucun message de Log4j dans la console | Réussi | Xavier Manuel Onana Onana |

## Reproductibilité (énoncé 6.4)

| Vérification | Résultat observé | Conclusion | Exécuté par |
|---|---|---|---|
| Clone dans un dossier vide, `./mvnw clean package`, lancement du JAR, scénarios rejoués | Clone de `main` (`47b51a8`) dans un dossier vide : construction réussie sans Maven installé, JAR lancé, et `verification/rejouer.sh` donne 11 scénarios OK, « 0 scénario(s) en échec ». Le journal contient le démarrage, le chargement, l'ajout, la sauvegarde et l'arrêt, sans titre de tâche, et rien ne s'affiche dans la console | Réussi | Husunu Kodzovi Cadet Godwin |
| JAR téléchargé depuis la release v1.1.0, lancé avec seulement Java | Voir le scénario 4 : le JAR démarre dans un dossier vide avec seulement Java, et il est identique au JAR construit à partir de l'étiquette `v1.1.0` (même empreinte SHA-256) | Réussi | Essi Wolanyo Yoxo |

## Anomalies du mini-projet 2

### Anomalies corrigées

- `quit()` plantait (`NoSuchElementException`) si la saisie se terminait juste après l'option 0, sans réponse à la question de sauvegarde. Elle a été corrigée dans une branche `fix/` ([Issue #56](https://github.com/Reine966/TaskFlow/issues/56), [PR #57](https://github.com/Reine966/TaskFlow/pull/57) et [#58](https://github.com/Reine966/TaskFlow/pull/58)), et le scénario 11 la vérifie.
- Le journal recopiait les saisies refusées dans les messages WARN, ce qui pouvait y faire entrer des données personnelles. C'est corrigé par [Issue #59](https://github.com/Reine966/TaskFlow/issues/59) et [PR #60](https://github.com/Reine966/TaskFlow/pull/60).

### Anomalies non corrigées

Aucune anomalie n'a été constatée lors des scénarios du mini-projet 2. Les limites connues de l'application sont listées dans le [README](../README.md).

### Limites des vérifications du mini-projet 2

- Les scénarios 5, 6 et 7 ont été exécutés avec le JDK 25 ; le projet est compilé pour Java 22 (`maven.compiler.release`), et les scénarios 1 et 3 l'ont été avec le JDK 22.0.2.
- Les scénarios 1, 2, 3, 5 à 9 portent sur le commit `47b51a8`, dont le code est identique à celui de la version 1.1.0 : seul le numéro de version du `pom.xml` change ensuite.
