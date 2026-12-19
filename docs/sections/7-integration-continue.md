# 7. Intégration continue

Chaque modification de TaskFlow est construite et testée automatiquement sur un serveur GitHub, sans dépendre du poste d'un membre de l'équipe. Le pipeline est décrit dans le fichier `.github/workflows/ci.yml` et exécuté par GitHub Actions. Une pull request ne peut être fusionnée dans `main` que si ce pipeline réussit (voir 7.5).

## 7.1 Déclenchement

Le pipeline `CI` démarre dans trois cas :

| Événement | Jobs exécutés | But |
|---|---|---|
| Ouverture ou mise à jour d'une pull request | `build` | Vérifier la modification **avant** la fusion |
| Push sur `main` (fusion d'une pull request) | `build`, puis `publier` | Vérifier la version fusionnée, puis publier son image Docker (section 8) |
| Lancement à la main (`workflow_dispatch`), avec le bouton *Run workflow* de l'onglet Actions | `build` | Relancer la vérification sans nouveau commit |

L'onglet **Actions** du dépôt garde l'historique de tous les runs, sur les pull requests comme sur `main` (figure [[fig:7-onglet-actions]]).

![L'onglet Actions et l'historique des runs](../captures/7-onglet-actions.png)

*Figure 7.1 – L'onglet Actions : les runs du pipeline CI sur les pull requests et sur la branche `main`.*

Le pipeline n'a que le droit de lire le dépôt (`permissions: contents: read`). Seul le job `publier` reçoit en plus le droit d'écrire des paquets, pour publier l'image.

## 7.2 Le job build

Le job `build` s'exécute sur un serveur Linux (`ubuntu-latest`) neuf à chaque fois. Ses étapes, dans l'ordre :

| Étape | Ce qu'elle fait |
|---|---|
| Récupérer le code | Télécharge le commit à tester (`actions/checkout`). |
| Installer Java 22 (Temurin) avec le cache Maven | Installe la même version de Java que celle du `pom.xml`. Le cache conserve les dépendances Maven d'un run à l'autre ; il est renouvelé quand le `pom.xml` change. |
| Construire et tester | Lance `./mvnw -B verify` : compilation, tests JUnit, rapport de couverture JaCoCo et JAR exécutable. Un seul test en échec fait échouer le job. |
| Rejouer le scénario 02-ajout-valide | Lance le JAR construit dans l'environnement `test`, lui fournit un scénario du mini-projet 2 au clavier et compare sa sortie à la référence avec `diff`. |
| Publier le JAR en artefact | Conserve le JAR `taskflow-*.jar` sous le nom `taskflow-jar`. |
| Publier le rapport de couverture en artefact | Conserve le rapport JaCoCo sous le nom `rapport-couverture-jacoco`, même si une étape précédente a échoué. |

Le pipeline utilise le Maven Wrapper du dépôt : il construit avec la même version de Maven que les postes de l'équipe. Aucune option ne saute les tests (pas de `-DskipTests`). La figure [[fig:7-build-reussi]] montre le journal de l'étape de construction.

![L'étape Construire et tester réussie](../captures/7-build-reussi.png)

*Figure 7.2 – Le journal de l'étape « Construire et tester » : BUILD SUCCESS.*

## 7.3 Le scénario rejoué avec le secret

Les tests unitaires ne suffisent pas : le pipeline vérifie aussi que le programme livré se comporte comme la version de référence. L'étape de rejeu :

1. définit `APP_ENV=test` et lit la clé `RAPPORTS_CLE` dans les **secrets du dépôt** (`${{ secrets.RAPPORTS_CLE }}`) : la clé n'est écrite ni dans le code ni dans `ci.yml`, et GitHub la masque dans le journal ;
2. s'arrête avec un message clair si le secret n'est pas défini ;
3. lance le JAR dans un dossier vide, avec le scénario `verification/scenarios/02-ajout-valide.txt` sur l'entrée standard ;
4. compare la sortie à `verification/references/02-ajout-valide.txt` avec `diff -u --strip-trailing-cr`. La moindre différence fait échouer le job.

L'option `--strip-trailing-cr` ignore seulement les fins de ligne : les références ont été produites sous Windows (CRLF) et le serveur Linux écrit des LF.

Le secret se configure une seule fois dans **Settings > Secrets and variables > Actions > New repository secret**, sous le nom `RAPPORTS_CLE` (figure [[fig:7-secret-depot]]). C'est le seul secret à créer.

![Le secret RAPPORTS_CLE du dépôt](../captures/7-secret-depot.png)

*Figure 7.3 – Le secret RAPPORTS_CLE dans les paramètres du dépôt, valeur masquée.*

## 7.4 Les artefacts

À la fin de chaque run, deux artefacts sont téléchargeables depuis la page du run (section **Artifacts**, figure [[fig:7-artefacts]]) :

| Artefact | Contenu | Utilisation |
|---|---|---|
| `taskflow-jar` | Le JAR exécutable testé | Récupéré par le job `publier` pour construire l'image Docker : on publie exactement ce qui a été testé. |
| `rapport-couverture-jacoco` | Le rapport HTML de couverture | Ouvrir `index.html` pour voir la couverture par classe (section 4). |

![Les artefacts du run](../captures/7-artefacts.png)

*Figure 7.4 – Les artefacts d'un run.*

### Le job publier

Sur `main`, quand `build` a réussi (`needs: build`), le job `publier` prend le relais :

1. il récupère le `Dockerfile` et l'artefact `taskflow-jar`, sans rien recompiler ;
2. il se connecte au GitHub Container Registry avec le jeton fourni par GitHub Actions ;
3. il construit l'image et la publie avec ses deux étiquettes (section 8.2).

Sur une pull request, ce job est ignoré (*skipped*) : c'est normal. Chaque job s'arrête de lui-même après 15 minutes (`timeout-minutes: 15`).

## 7.5 La protection de la branche main

La branche `main` est protégée par une règle (**Settings > Branches**), appliquée par GitHub :

- **Require a pull request before merging** : aucun push direct sur `main`, toute modification passe par une pull request (figure [[fig:7-protection-main-pr]]) ;
- **Require status checks to pass before merging**, avec le check **`build`** : le job `build` doit réussir avant la fusion (figure [[fig:7-protection-main-build]]) ;
- **Require branches to be up to date before merging** : la branche doit être à jour avec `main`, pour que `build` ait testé le code tel qu'il sera fusionné (figure [[fig:7-protection-main-build]]) ;
- **Do not allow bypassing the above settings** : la règle s'applique à tout le monde, y compris la propriétaire du dépôt et les administrateurs ; personne ne peut la contourner (figure [[fig:7-protection-main-bypass]]).

Une pull request dont le pipeline est rouge ne peut donc pas être fusionnée.

![L'option Require a pull request before merging cochée](../captures/7-protection-main-pr.jpg)

*Figure 7.5 – La règle de `main` exige une pull request avant toute fusion.*

![Le check build exigé avant la fusion](../captures/7-protection-main-build.jpg)

*Figure 7.6 – La règle exige la réussite du check `build` et une branche à jour avec `main`.*

![L'option Do not allow bypassing the above settings cochée](../captures/7-protection-main-bypass.jpg)

*Figure 7.7 – Personne, administrateurs compris, ne peut contourner la règle.*

## 7.6 Exemple : un pipeline rouge puis vert

La pull request #105 `fix/masque-cle-courte` (Issue #92) montre le pipeline en action. L'anomalie : `AppConfig.getMaskedReportsKey()` affichait en entier une clé de 4 caractères ou moins (`abc` donnait `abc****`).

1. **Premier commit** : un test qui échoue est ajouté dans `AppConfigTest`. Le job `build` est **rouge** : l'étape `./mvnw -B verify` signale `expected: <****> but was: <abc****>`, et les étapes suivantes ne sont pas exécutées (figure [[fig:7-pipeline-rouge]]).
2. **Deuxième commit** : la correction (une clé de 4 caractères ou moins n'affiche que `****`). Le job `build` redevient **vert** et la pull request peut être fusionnée (figure [[fig:7-pipeline-vert]]).

![Le pipeline rouge](../captures/7-pipeline-rouge.png)

*Figure 7.8 – Run n° 28 : après le test ajouté, l'étape « Construire et tester » échoue et les étapes suivantes ne sont pas exécutées.*

![Le pipeline vert](../captures/7-pipeline-vert.png)

*Figure 7.9 – Run n° 29 : après la correction, toutes les étapes du job build réussissent.*

## 7.7 Que faire quand le pipeline échoue

| Étape en échec | Cause probable | Action |
|---|---|---|
| Construire et tester | Un test échoue ou le code ne compile pas | Lancer `./mvnw verify` sur son poste, corriger, pousser un nouveau commit. |
| Rejouer le scénario | La sortie du programme a changé | Lire le `diff` dans le journal. Si le changement est voulu, la pull request met à jour la référence et l'explique. |
| Rejouer le scénario (« secret non défini ») | Le secret `RAPPORTS_CLE` manque | Le définir dans les secrets du dépôt (7.3). |
