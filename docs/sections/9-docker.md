# 9. Contribuer

Cette section décrit le processus suivi par l'équipe pour toute modification de TaskFlow, qu'il s'agisse de code, de configuration ou de documentation. La règle est simple : **chaque changement passe par une Issue, une branche dédiée et une pull request dont le pipeline est vert**. Aucun commit n'est poussé directement sur la branche principale.

## 9.1 Les Issues et le tableau de suivi

Tout travail commence par une Issue dans l'onglet *Issues* du dépôt. Une Issue contient :

- un titre court qui décrit le résultat attendu (par exemple « Ajouter la commande de résumé pour le service de rapports »);
- une description et, pour une fonctionnalité, le récit utilisateur et ses critères d'acceptation;
- une étiquette qui indique le volet : `tests`, `configuration`, `docker`, `ci`, `cd`, `documentation` ou `bug`;
- une personne assignée.

Chaque Issue est ajoutée au tableau GitHub Projects de l'équipe, qui comporte les colonnes **À faire**, **En cours**, **En revue** et **Terminé**. Une Issue passe dans *En cours* quand sa branche est créée, dans *En revue* quand la pull request est ouverte, et dans *Terminé* automatiquement à la fusion de la pull request (Figure 9.1).

> ![Capture : le tableau GitHub Projects avec ses colonnes et des cartes dans chacune.] (../captures/tableau_projet.png)
>
> **Figure 9.1 – Tableau GitHub Projects de l'équipe : chaque carte correspond à une Issue et sa colonne indique son état.**

## 9.2 Les branches

On ne travaille jamais directement sur `main`. Chaque Issue a sa branche, créée à partir d'une branche `main` à jour. Le nom suit la forme `<type>/<numéro-issue>-<description-courte>` :

| Préfixe | Usage | Exemple |
|---|---|---|
| `feat/` | Nouvelle fonctionnalité | `feat/24-resume-rapports` |
| `fix/` | Correction d'une anomalie | `fix/31-taches-en-retard` |
| `test/` | Ajout ou amélioration de tests | `test/18-tests-persistance` |
| `config/` | Configuration et secrets | `config/22-environnements` |
| `docker/` | Dockerfile, Compose | `docker/27-volume-donnees` |
| `ci/` | Pipeline GitHub Actions | `ci/29-job-publier` |
| `docs/` | Documentation | `docs/35-section-docker` |

Dossier : racine du dépôt (`taskflow/`), dans Git Bash

```bash
git switch main
git pull
git switch -c feat/24-resume-rapports
```

Résultat attendu :

```
Switched to a new branch 'feat/24-resume-rapports'
```

## 9.3 Les commits

Un commit correspond à **un seul changement cohérent** et son message, en français, suit la forme `<type>: <description à l'impératif>`, avec les mêmes types que les branches :

```
feat: ajouter la commande de résumé des tâches
test: vérifier le masquage de la clé d'accès
fix: corriger la détection des tâches échues aujourd'hui
```

Avant chaque commit, on vérifie que le projet se construit et que les tests passent :

Dossier : racine du dépôt

```bash
./mvnw verify
git add .
git commit -m "feat: ajouter la commande de résumé des tâches"
git push -u origin feat/24-resume-rapports
```

Résultat attendu de `./mvnw verify` : `BUILD SUCCESS` (voir la section 4).

Points de vigilance :

- ne jamais ajouter le fichier `.env` ni aucune valeur secrète (le fichier `.gitignore` l'exclut déjà; vérifier avec `git status` avant `git add`);
- **correction d'une anomalie** : la pull request `fix/…` contient d'abord un commit qui ajoute un test qui échoue, poussé seul, puis un second commit qui corrige le code. L'historique de la pull request montre ainsi le pipeline rouge, puis vert (voir la section 7).

## 9.4 Les pull requests

Une fois la branche poussée, on ouvre une pull request vers `main`, depuis la page du dépôt (bouton *Compare & pull request*) ou avec GitHub CLI :

Dossier : racine du dépôt

```bash
gh pr create --base main --fill
```

La pull request contient :

- un titre qui suit la même forme que les commits;
- une description de ce qui change et de la façon de le vérifier;
- la ligne `Closes #24`, qui lie l'Issue et la ferme automatiquement à la fusion;
- au moins un autre membre de l'équipe désigné comme réviseur.

## 9.5 La revue

Le réviseur vérifie que :

- le changement correspond à l'Issue et à ses critères d'acceptation;
- le code est lisible et les nouveaux comportements sont couverts par des tests avec assertions;
- aucun test n'a été supprimé ou désactivé (`@Disabled`, test vidé), et `-DskipTests` n'apparaît nulle part;
- aucun secret n'apparaît dans les fichiers, les captures ou l'historique;
- la documentation est mise à jour si une commande ou un paramètre change.

Il laisse ses commentaires dans l'onglet *Files changed*, puis choisit *Approve* ou *Request changes*. L'auteur répond en poussant de nouveaux commits sur la même branche; le pipeline se relance automatiquement.

## 9.6 Les conditions de fusion

Une pull request ne peut être fusionnée que si **toutes** les conditions suivantes sont remplies. Elles sont imposées par la règle de protection de `main` (voir la section 7) :

1. le job `build` du pipeline est vert;
2. au moins une approbation d'un autre membre de l'équipe;
3. la branche est à jour avec `main`;
4. aucune conversation de revue n'est restée ouverte.

Personne, y compris le propriétaire du dépôt, ne peut contourner cette règle. La fusion se fait avec *Create a merge commit*, afin de conserver dans l'historique les commits rouge puis vert des corrections. La branche est ensuite supprimée (bouton *Delete branch*), et chacun met à jour sa copie locale :

Dossier : racine du dépôt

```bash
git switch main
git pull
```

La liste des pull requests fusionnées (onglet *Pull requests*, filtre *Closed*, puis *Merged*) montre que chaque changement a suivi ce processus (Figure 9.2).

> ![Capture : l'onglet Pull requests filtré sur les PR fusionnées, avec les coches vertes du pipeline visibles.] (../captures/liste_merges.png)
>
> **Figure 9.2 – Pull requests fusionnées : chacune a passé le pipeline et a été approuvée avant la fusion.**
