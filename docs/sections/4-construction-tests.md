# 4. Construction et tests

TaskFlow se construit avec **Maven**, par le Maven Wrapper (`./mvnw`) fourni dans le dépôt : il n'est pas nécessaire d'installer Maven, seulement le JDK 22. Une seule commande compile le code, lance tous les tests automatisés, mesure la couverture de code et produit le JAR exécutable.

Toutes les commandes de cette section se lancent **dans Git Bash, depuis la racine du dépôt** (le dossier `TaskFlow`, qui contient `pom.xml`). Sous macOS et Linux, les commandes sont identiques.

## 4.1 Les commandes Maven

| Commande | Ce qu'elle fait | Résultat |
|---|---|---|
| `./mvnw clean verify` | Efface `target/`, compile, lance tous les tests, produit le rapport de couverture et le JAR | `BUILD SUCCESS`, rapport `target/site/jacoco/index.html`, JAR `target/taskflow-1.2.0.jar` |
| `./mvnw test` | Compile et lance seulement les tests, puis produit le rapport de couverture | `Tests run: …, Failures: 0`, rapport JaCoCo |
| `./mvnw -Dtest=TaskManagerTest test` | Lance une seule classe de test (utile pendant le développement) | Seulement les tests de `TaskManagerTest` |
| `./mvnw clean package` | Produit le JAR exécutable (les tests sont aussi lancés) | `target/taskflow-1.2.0.jar` |

C'est `./mvnw clean verify` qu'il faut lancer avant chaque pull request : c'est exactement ce que fait le pipeline d'intégration continue (section 7). Si un seul test échoue, la construction s'arrête avec `BUILD FAILURE` et aucun JAR n'est produit.

Dans le dossier `TaskFlow` :

```
./mvnw clean verify
```

Résultat attendu (extrait de la fin, figure [[fig:4-mvnw-verify]]) :

```
[INFO] Tests run: 83, Failures: 0, Errors: 0, Skipped: 0
[INFO] --- jacoco:0.8.16:report (report) @ taskflow ---
...
[INFO] BUILD SUCCESS
```

*Figure 4.1 – La fin de `./mvnw verify` : les 83 tests passent, aucun échec, et la construction se termine par BUILD SUCCESS. (Capture : `docs/captures/4-mvnw-verify.png`.)*

La première exécution télécharge Maven et les dépendances : elle prend une ou deux minutes. Les suivantes sont plus rapides.

## 4.2 Les outils de test dans le pom.xml

Deux éléments du `pom.xml` mettent en place les tests, chacun avec une version fixée :

- **JUnit Jupiter 6.1.3** (`org.junit.jupiter:junit-jupiter`), avec la portée `test` : il sert à compiler et lancer les tests, mais il n'est pas inclus dans le JAR livré.
- **Le plugin JaCoCo 0.8.16** (`org.jacoco:jacoco-maven-plugin`), avec deux exécutions :
  - `prepare-agent` : branche l'agent JaCoCo sur la JVM qui lance les tests, pour enregistrer les lignes exécutées dans `target/jacoco.exec` ;
  - `report`, rattachée à la phase `test` : transforme ces mesures en rapport HTML dans `target/site/jacoco/`.

Les tests sont lancés par le plugin Maven Surefire, pendant la phase `test`.

## 4.3 L'organisation des tests

Les tests se trouvent dans `src/test/java`, dans les mêmes paquetages que les classes testées. Il y a **une classe de test par classe testée**, nommée `<Classe>Test`.

| Classe de test | Classe testée | Cas | Ce qui est vérifié |
|---|---|---|---|
| `service/TaskManagerTest` | `TaskManager` | 12 | Ajout et valeurs par défaut, identifiants, titre vide refusé, recherche, changement de statut, de priorité et d'échéance, chargement |
| `storage/TaskLineParserTest` | `TaskLineParser` | 14 | Lecture d'une ligne du fichier, lignes mal formées (test paramétré), valeurs limites |
| `storage/TaskStorageTest` | `TaskStorage` | 5 | Persistance : sauvegarde dans un fichier temporaire, rechargement et comparaison |
| `config/AppConfigTest` | `AppConfig` | 9 | Environnement par défaut, fichier d'environnement, ordre de priorité, secret manquant refusé, clé masquée |
| `service/DueDateParserTest` | `DueDateParser` | 13 | Format AAAA-MM-JJ, dates impossibles, années bissextiles |
| `service/TaskSummaryTest` | `TaskSummary` | 4 | Résumé : nombre de tâches par statut et nombre de tâches en retard |
| `model/TaskTest` | `Task` | 5 | Détection des tâches en retard : échéance passée, aujourd'hui, à venir, tâche terminée, sans échéance |
| `model/StatusTest` | `Status` | 2 | Lecture d'un statut à partir de son libellé |
| `ui/MenuOptionTest` | `MenuOption` | 15 | Options du menu |
| `ui/TaskListPrinterTest` | `TaskListPrinter` | 4 | Affichage de la liste des tâches |

Au total, **83 cas de test** sont exécutés dans 10 classes de test.

Chaque test suit les mêmes règles :

- **Arrange-Act-Assert** : le test prépare les données (`// Arrange`), exécute l'action vérifiée (`// Act`), puis contrôle le résultat (`// Assert`) ;
- **un `@DisplayName` en français** qui décrit le comportement vérifié, par exemple « Un titre fait seulement d'espaces est refusé et aucune tâche n'est ajoutée » ;
- **au moins une assertion** : un test qui exécute du code sans rien vérifier ne prouve rien.

Les techniques suivantes sont utilisées :

| Technique | Exemple dans TaskFlow |
|---|---|
| Valeurs limites | `TaskLineParserTest` : identifiant 0 (refusé), 1 (accepté), 2 (accepté); nombre de champs 4 (refusé), 5 (accepté), 6 (refusé). `TaskTest` : échéance hier (en retard), aujourd'hui (pas encore en retard) et demain (pas en retard). `DueDateParserTest` : 28 et 29 février, en année normale et bissextile |
| Cas invalides (`assertThrows`) | Titre vide (`IllegalArgumentException`), ligne mal formée et identifiant en double (`CorruptedDataException`), clé absente et environnement inconnu (`ConfigException`) |
| Test paramétré (`@ParameterizedTest` avec `@CsvSource`) | `TaskLineParserTest` : cinq lignes invalides (identifiant non numérique, priorité inconnue, échéance impossible, statut inconnu, titre vide) passent par le même test |
| Organisation (`@BeforeEach`, `assertAll`) | `TaskManagerTest` crée un gestionnaire neuf avant chaque test; `assertAll` vérifie tous les champs d'une tâche en une fois et signale toutes les différences |
| Persistance | `TaskStorageTest` sauvegarde des tâches dans un dossier temporaire créé par JUnit (`@TempDir`), les recharge et compare chaque champ |
| Configuration sans toucher au système | `AppConfigTest` passe les variables d'environnement et les paramètres `-D` sous forme de `Map` : aucun test ne lit ni ne modifie la configuration du poste, et la clé utilisée est une valeur fictive |

## 4.4 Corriger une anomalie en commençant par un test rouge

Une anomalie est corrigée en deux commits, dans une branche `fix/` :

1. un premier commit ajoute **un test qui reproduit l'anomalie** : il échoue, et le pipeline de la pull request devient **rouge** ;
2. un second commit **corrige le code** : le test passe, et le pipeline redevient **vert**.

Exemple dans TaskFlow : l'Issue #92 (« La clé du service de rapports s'affiche en entier quand elle est courte »), corrigée par la pull request #105. Une clé de 4 caractères ou moins s'affichait en entier, suivie de `****`. Le test ajouté dans `AppConfigTest` a d'abord échoué, puis la correction de `AppConfig.getMaskedReportsKey()` l'a fait passer. La section 7 montre ce pipeline rouge puis vert.

Il est interdit de supprimer ou de désactiver un test pour faire passer la construction (`@Disabled`, test vidé), ou d'utiliser `-DskipTests`.

## 4.5 Ouvrir le rapport de couverture

Le rapport est produit à chaque `./mvnw verify` (ou `./mvnw test`). Dans le dossier `TaskFlow`, sous Windows avec Git Bash :

```
start target/site/jacoco/index.html
```

Sous macOS : `open target/site/jacoco/index.html`. Sous Linux : `xdg-open target/site/jacoco/index.html`.

Résultat attendu : le navigateur affiche la page d'accueil du rapport JaCoCo, avec un tableau des paquetages (figure [[fig:4-jacoco-accueil]]). Pour chaque paquetage, la colonne **Lines** donne le nombre total de lignes, et la colonne **Missed** juste avant elle le nombre de lignes qu'aucun test n'a exécutées. Les colonnes **Cov.** donnent la couverture des instructions et des branches (conditions). Un clic sur un paquetage, puis sur une classe, affiche son code source : les lignes exécutées par les tests sont **en vert**, les lignes jamais exécutées **en rouge**, et les conditions partiellement testées **en jaune**.

*Figure 4.2 – La page d'accueil du rapport JaCoCo : couverture de chaque paquetage de TaskFlow. (Capture : `docs/captures/4-jacoco-accueil.png`.)*

Le pipeline publie aussi ce rapport en artefact `rapport-couverture-jacoco` (section 7) : on peut le télécharger depuis un run, sans rien construire sur son poste.

## 4.6 La couverture obtenue

L'énoncé demande au moins **70 % de couverture des lignes** pour les classes de logique et de persistance, c'est-à-dire tout sauf `ConsoleMenu`, la classe qui dialogue avec l'utilisateur à la console.

| Classe | Lignes couvertes | Couverture |
|---|---|---|
| `TaskManager`, `TaskSummary`, `DueDateParser` | 44 / 44 | 100 % |
| `Task`, `Status`, `Priority` | 44 / 44 | 100 % |
| `TaskLineParser` | 26 / 26 | 100 % |
| `TaskStorage` | 42 / 47 | 89 % |
| `CorruptedDataException` | 2 / 4 | 50 % |
| `AppConfig`, `ConfigException` | 50 / 55 | 91 % |
| `MenuOption`, `TaskListPrinter` | 47 / 47 | 100 % |
| `ExcelExporter` | 0 / 34 | 0 % |
| `Main` | 0 / 26 | 0 % |
| **Total, sans `ConsoleMenu`** | **255 / 327** | **78 %** |

L'objectif de 70 % est atteint. Deux classes ne sont pas couvertes par les tests unitaires : `Main`, qui ne fait que lire la configuration et lancer le menu, et `ExcelExporter`, qui écrit le classeur. `Main` est exécutée à chaque lancement de TaskFlow, donc par chaque scénario de `verification/` et par le pipeline (section 7); l'export est vérifié en lançant l'option 7 (section 6).

La ligne **Total** de la page d'accueil du rapport (figure [[fig:4-jacoco-accueil]]) inclut `ConsoleMenu` : 327 lignes non couvertes sur 582, soit 44 % des lignes couvertes (47 % des instructions). Ce total n'est donc pas celui que l'énoncé fixe à 70 %. Dans le rapport, `ConsoleMenu` se trouve dans le paquetage `taskflow.ui` : les 255 lignes non couvertes de ce paquetage sont toutes celles de `ConsoleMenu`. En retirant ses 255 lignes du total (582 − 255 = 327 lignes), il reste 72 lignes non couvertes sur 327, soit 78 % de lignes couvertes, comme dans le tableau ci-dessus.

## 4.7 La vérification de bout en bout

Les tests unitaires vérifient chaque classe séparément. Les **scénarios** du mini-projet 2 vérifient l'application entière : le script rejoue des saisies enregistrées dans `verification/scenarios/` et compare la sortie à une référence (`verification/references/`). Il lit la clé dans le fichier `.env` (section 5) et lance le JAR construit par Maven.

Dans le dossier `TaskFlow`, après `./mvnw clean verify` :

```
bash verification/rejouer.sh
```

Résultat attendu (fin) :

```
OK     10-choix-invalide
OK     11-quitter-sans-reponse
0 scénario(s) en échec.
```

Le pipeline rejoue aussi un de ces scénarios à chaque pull request (section 7).
