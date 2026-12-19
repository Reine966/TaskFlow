# 9. Contribuer

Cette section décrit le processus suivi par l'équipe pour toute modification de TaskFlow, qu'il s'agisse de code, de configuration ou de documentation. La règle est simple : **chaque changement passe par une Issue, une branche dédiée et une pull request dont le pipeline est vert**. Aucun commit n'est poussé directement sur la branche principale.

## 9.1 Les Issues et le tableau de suivi

Tout travail commence par une Issue dans l'onglet *Issues* du dépôt. Une Issue contient :

- un titre court qui décrit le résultat attendu (par exemple « Volet B - Configuration par environnement et clé secrète ») ;
- une description et, pour une fonctionnalité, le récit utilisateur et ses critères d'acceptation (le modèle `.github/ISSUE_TEMPLATE/recit-utilisateur.md` les prépare) ;
- une étiquette qui indique sa nature : `récit utilisateur`, `tâche technique` ou `anomalie` ;
- une personne assignée.

Chaque Issue est ajoutée au tableau GitHub Projects de l'équipe, **TaskFlow – Suivi**, qui comporte les colonnes **À faire**, **En cours**, **À vérifier** et **Terminé**. Une carte passe dans *En cours* quand sa branche est créée, dans *À vérifier* quand la pull request est ouverte, et dans *Terminé* automatiquement à la fusion de la pull request (figure [[fig:tableau_projet]]).

![Tableau GitHub Projects de l'équipe : chaque carte correspond à une Issue, et sa colonne indique son état.](../captures/tableau_projet.png)

## 9.2 Les branches

On ne travaille jamais directement sur `main`. Chaque Issue a sa branche, créée à partir d'une branche `main` à jour. Le nom suit la forme `<type>/<description-courte>` :

| Préfixe | Usage | Exemple réel du dépôt |
|---|---|---|
| `feature/` | Nouvelle fonctionnalité ou nouveau fichier de configuration | `feature/resume-rapports`, `feature/dockerfile` |
| `fix/` | Correction d'une anomalie | `fix/masque-cle-courte` |
| `test/` | Ajout de tests | `test/logique-persistance` |
| `build/` | Construction Maven et version | `build/junit-jacoco` |
| `ci/` | Pipeline GitHub Actions | `ci/publier` |
| `docs/` | Documentation | `docs/section-4-tests` |

Depuis la racine du dépôt, dans Git Bash :

```
git switch main
git pull
git switch -c feature/resume-rapports
```

Résultat attendu :

```
Switched to a new branch 'feature/resume-rapports'
```

## 9.3 Les commits

Un commit correspond à **un seul changement cohérent**. Son message, en français, décrit le changement à l'infinitif et se termine par le numéro de l'Issue, par exemple :

```
Volet B : configuration par environnement, ordre de priorité et clé secrète (#75)
Ajouter un test qui échoue : une clé courte apparaît dans la clé masquée (#92)
Corriger la clé masquée : une clé de 4 caractères ou moins n'affiche que **** (#92)
```

Avant chaque commit, on vérifie que le projet se construit et que les tests passent. Depuis la racine du dépôt :

```
./mvnw verify
git status
git add <fichiers modifiés>
git commit -m "Volet B : ajouter la commande de résumé (#76)"
git push -u origin feature/resume-rapports
```

Résultat attendu de `./mvnw verify` : `BUILD SUCCESS` (voir la section 4).

Points de vigilance :

- ne jamais ajouter le fichier `.env` ni aucune valeur secrète. Le fichier `.gitignore` l'exclut déjà, et `git status` permet de vérifier la liste avant `git add` ;
- **correction d'une anomalie** : la pull request `fix/…` contient d'abord un commit qui ajoute un test qui échoue, poussé seul, puis un second commit qui corrige le code. L'historique de la pull request montre ainsi le pipeline rouge, puis vert (voir les sections 4.4 et 7).

## 9.4 Les pull requests

Une fois la branche poussée, on ouvre une pull request vers `main` depuis la page du dépôt : bouton *Compare & pull request*, ou onglet *Pull requests*, puis *New pull request*.

La pull request contient :

- un titre qui décrit le changement ;
- une description de ce qui change et de la façon de le vérifier ;
- la ligne `Closes #` suivie du numéro de l'Issue, qui lie l'Issue et la ferme automatiquement à la fusion.

## 9.5 La revue

Un autre membre de l'équipe peut relire la pull request avant la fusion. Le réviseur vérifie que :

- le changement correspond à l'Issue et à ses critères d'acceptation ;
- le code est lisible, et les nouveaux comportements sont couverts par des tests avec assertions ;
- aucun test n'a été supprimé ou désactivé (`@Disabled`, test vidé), et `-DskipTests` n'apparaît nulle part ;
- aucun secret n'apparaît dans les fichiers, les captures ou l'historique ;
- la documentation est mise à jour si une commande ou un paramètre change.

Il laisse ses commentaires dans l'onglet *Files changed*, puis choisit *Approve* ou *Request changes*. L'auteur répond en poussant de nouveaux commits sur la même branche, et le pipeline se relance automatiquement.

## 9.6 Les conditions de fusion

Une pull request ne peut être fusionnée que si **toutes** les conditions suivantes sont remplies. Elles sont imposées par la règle de protection de `main` (voir la section 7) :

1. le changement arrive par une pull request ;
2. le job `build` du pipeline est vert ;
3. la branche est à jour avec `main` : sinon, GitHub affiche *This branch is out-of-date with the base branch*, et le bouton *Update branch* intègre les derniers changements, ce qui relance le pipeline.

Personne, y compris le propriétaire du dépôt, ne peut contourner cette règle. La fusion se fait avec *Create a merge commit*, afin de conserver dans l'historique les commits rouge puis vert des corrections. La branche est ensuite supprimée (bouton *Delete branch*), et chacun met à jour sa copie locale. Depuis la racine du dépôt :

```
git switch main
git pull
```

La liste des pull requests fusionnées (onglet *Pull requests*, filtre *Closed*) montre que chaque changement a suivi ce processus (figure [[fig:liste_merges]]).

![Pull requests fusionnées : chacune est passée par le pipeline, dont le résultat est indiqué par une coche verte.](../captures/liste_merges.png)
