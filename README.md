# TaskFlow

Application Java en console pour gérer une liste de tâches (INF1763 - Mini-projets 1 à 3).

**Version actuelle : 1.2.0.** La documentation complète du projet (démarrage, architecture, tests, configuration, Docker, pipeline, livraison) est dans le document Word [docs/Documentation_TaskFlow.docx](docs/Documentation_TaskFlow.docx).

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
- Exporter les tâches dans un classeur Excel (.xlsx), avec l'option 7.
- Envoyer un résumé des tâches (par statut et en retard) au service de rapports, avec l'option 8. L'envoi est simulé.
- Quitter proprement, avec la possibilité de sauvegarder avant de partir.
- Tenir un journal de ce que fait l'application dans `logs/taskflow.log`.

## Installer sans les sources
Il suffit de Docker. Chaque version validée est publiée dans le [paquet public taskflow](https://github.com/Reine966/TaskFlow/pkgs/container/taskflow) du GitHub Container Registry. L'installation d'une version et le retour à la précédente sont décrits dans la section 8 de la [documentation](docs/Documentation_TaskFlow.docx).

## Prérequis
- JDK 22 (testé avec 22.0.2)
- Maven n'a pas besoin d'être installé : le Maven Wrapper (`mvnw`, `mvnw.cmd`) télécharge automatiquement la bonne version (Maven 3.10.2) au premier lancement. Une connexion Internet est nécessaire la première fois.

## Configurer
TaskFlow refuse de démarrer sans la clé du service de rapports. Créer le fichier `.env`, ignoré par Git, puis y renseigner `RAPPORTS_CLE` :
```
cp .env.example .env
```
L'environnement (`dev`, `test` ou `prod`) est choisi par `APP_ENV`. Tous les paramètres sont décrits dans la section 5 de la [documentation](docs/Documentation_TaskFlow.docx).

## Construire et exécuter
Depuis la racine du projet, construire avec :
```
./mvnw clean verify
```
Cette commande compile, lance les tests JUnit et produit le rapport de couverture `target/site/jacoco/index.html`. Sous Windows (cmd ou PowerShell), utiliser `mvnw.cmd clean verify`.

Le JAR est produit dans `target/`. Il contient toutes les bibliothèques (Logback, Apache POI), grâce à `maven-shade-plugin`. Pour lancer l'application, dans Git Bash :
```
set -a; . ./.env; set +a
java -jar target/taskflow-1.2.0.jar
```
Avec Docker, après la construction du JAR :
```
docker compose run --rm --build taskflow
```
La construction et les dépendances sont expliquées dans [docs/build.md](docs/build.md).

Les sources suivent la structure standard de Maven : `src/main/java/taskflow/`.

## Rejouer les scénarios de vérification
Après la construction, depuis Git Bash, à la racine du projet :
```
verification/rejouer.sh
```
Chaque scénario de `verification/scenarios/` est comparé à sa référence dans `verification/references/`. Les références ont été produites avec la version 1.0.0. Elles n'ont changé que par l'ajout des lignes `7. Exporter vers Excel` et `8. Envoyer le résumé` au menu, et par le scénario 11 (voir [docs/verification.md](docs/verification.md)). Le refactoring est décrit dans [docs/refactoring.md](docs/refactoring.md).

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
7. Exporter vers Excel
8. Envoyer le résumé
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
La commande « 6. Sauvegarder » du menu écrit les tâches dans `taskflow-data.csv`, dans le dossier depuis lequel l'application est lancée (le dossier courant), et non dans le dossier du JAR. La variable `TASKFLOW_DONNEES` permet de choisir un autre chemin. Avec la commande `java -jar target/taskflow-1.2.0.jar` lancée depuis la racine du projet, le fichier est donc à la racine du projet, comme avec la version 1.0.0.

Les fichiers sauvegardés par les versions 1.0.0 et 1.1.0 gardent le même format et sont rechargés sans perte (scénario `08-donnees-v1`).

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

## Export Excel
L'option « 7. Exporter vers Excel » écrit les tâches dans un classeur Excel (.xlsx), avec la bibliothèque Apache POI.
- **Nom du fichier :** l'application le demande. Entrée seule utilise le nom par défaut `taskflow-export.xlsx`. Si le nom saisi ne se termine pas par `.xlsx`, l'extension est ajoutée. Taper `annuler` revient au menu sans rien exporter.
- **Emplacement :** comme le fichier de données, le classeur est créé dans le dossier de lancement, ou dans celui donné par la variable `TASKFLOW_EXPORTS`. Un nom qui contient un chemin relatif est placé sous ce dossier. Un fichier existant du même nom est remplacé.
- **Contenu :** une feuille « Tâches », avec une ligne d'en-tête (ID, Titre, Priorité, Échéance, Statut), puis une ligne par tâche, avec les mêmes libellés que l'option 2. L'échéance est une date Excel au format AAAA-MM-JJ ; la cellule est vide si la tâche n'a pas d'échéance.
- **Liste vide :** aucun fichier n'est créé, et le message « Aucune tâche à exporter : aucun fichier n'a été créé. » s'affiche.
- **Échec :** si le classeur ne peut pas être écrit (dossier inexistant, fichier ouvert dans Excel…), un message d'échec s'affiche et aucun export réussi n'est annoncé. L'écriture passe par un fichier temporaire : un fichier existant reste intact. L'échec est journalisé, et les tâches restent en mémoire.
- L'export ne modifie pas le fichier de données `taskflow-data.csv`.

## Journal
L'application tient un journal avec SLF4J et Logback, pour comprendre après coup ce qui s'est passé.
- **Emplacement :** `logs/taskflow.log`, dans le dossier de lancement. Le dossier `logs/` est créé au besoin, et le journal est complété à chaque lancement.
- **Format :** une ligne par événement, avec la date, le niveau, la classe et le message, par exemple `2026-11-25 23:18:44.540 INFO  taskflow.ui.ConsoleMenu - Sauvegarde réussie : 2 tâche(s) dans taskflow-data.csv`.
- **Événements :**
  - INFO : démarrage et arrêt, tâches chargées, actions sur les tâches, sauvegarde et export réussis ;
  - WARN : saisie refusée, identifiant inconnu, tâche déjà terminée ;
  - ERROR : fichier de données illisible ou mal formé, échec d'une sauvegarde ou d'un export, avec l'exception.
- **Confidentialité :** le journal contient les identifiants des tâches, jamais leur titre ni les saisies de l'utilisateur.
- Le journal n'affiche rien dans la console : les messages destinés à l'utilisateur sont inchangés.
- La configuration se trouve dans `src/main/resources/logback.xml`.

## Limites et anomalies connues
- Il n'est pas possible de supprimer une tâche ni de modifier son titre.
- Par défaut, le fichier de données dépend du dossier de lancement : lancer l'application depuis un autre dossier donne une autre liste.
- Une ligne vide au milieu du fichier de données est traitée comme une erreur, et le démarrage s'arrête.
- Le journal est toujours écrit dans le dossier de lancement, et non dans celui du JAR.
- L'envoi du résumé est simulé : aucun appel réseau n'est fait.
- Le JAR pèse environ 21 Mo, parce qu'il contient Apache POI et ses dépendances.
- Le journal n'est pas limité en taille : il grossit à chaque lancement.
- Les anomalies constatées lors des vérifications sont listées dans [docs/verification.md](docs/verification.md).
