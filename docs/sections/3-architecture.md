# 3. Architecture

TaskFlow est une application Java en console, organisée en couches. Chaque couche a une seule responsabilité : le dialogue avec l'utilisateur, la gestion des tâches, la lecture et l'écriture du fichier, l'export et la configuration sont dans des classes distinctes. Ce découpage vient du refactoring du mini-projet 2 (voir `docs/refactoring.md`).

## 3.1 Les classes principales

Toutes les classes se trouvent dans `src/main/java/taskflow/`.

| Paquetage | Classe | Responsabilité |
|---|---|---|
| `taskflow` | `Main` | Point d'entrée : lit la configuration, crée les objets et lance le menu. Arrête le programme avec un message clair si la configuration ou le fichier de données est invalide. |
| `taskflow.config` | `AppConfig` | Lit la configuration de l'environnement choisi par `APP_ENV` (dev, test ou prod), en appliquant l'ordre de priorité : paramètre `-D`, variable d'environnement, fichier de l'environnement, fichier de base. Masque la clé secrète. |
| `taskflow.config` | `ConfigException` | Signale une configuration invalide : environnement inconnu ou clé `rapports.cle` absente. |
| `taskflow.model` | `Task` | Une tâche : identifiant, titre, priorité, échéance facultative et statut. Refuse un titre vide. |
| `taskflow.model` | `Priority`, `Status` | Les valeurs permises : Basse, Normale ou Élevée, et À faire ou Terminée. |
| `taskflow.service` | `TaskManager` | Gère la liste des tâches en mémoire : ajout, recherche par identifiant, attribution des identifiants. |
| `taskflow.service` | `DueDateParser` | Valide une échéance au format AAAA-MM-JJ et refuse les dates impossibles, comme le 2026-02-30. |
| `taskflow.service` | `TaskSummary` | Calcule le résumé des tâches : nombre par statut et nombre de tâches en retard à une date donnée. |
| `taskflow.storage` | `TaskStorage` | Lit et écrit le fichier de données. L'écriture passe par un fichier temporaire, pour ne jamais laisser un fichier à moitié écrit. |
| `taskflow.storage` | `TaskLineParser` | Convertit une ligne du fichier en tâche, et vérifie chacun de ses champs. |
| `taskflow.storage` | `CorruptedDataException` | Signale un fichier de données illisible ou mal formé. |
| `taskflow.export` | `ExcelExporter` | Écrit les tâches dans un classeur Excel (.xlsx), avec Apache POI. |
| `taskflow.ui` | `ConsoleMenu` | Dialogue avec l'utilisateur : affiche le menu, lit les saisies, affiche les messages. C'est la seule classe qui lit le clavier. |
| `taskflow.ui` | `MenuOption` | Les options du menu, avec leur numéro et leur libellé. |
| `taskflow.ui` | `TaskListPrinter` | Affiche la liste des tâches en colonnes alignées. |

Le chemin d'un lancement est le suivant : `Main` lit la configuration avec `AppConfig`, puis crée `TaskManager` et `TaskStorage`. `ConsoleMenu` recharge les tâches du fichier avec `TaskStorage`, puis appelle `TaskManager`, `TaskStorage` ou `ExcelExporter` selon le choix de l'utilisateur.

## 3.2 L'arborescence du dépôt

```
TaskFlow/
├── .github/
│   ├── ISSUE_TEMPLATE/recit-utilisateur.md   modèle d'Issue pour les récits utilisateurs
│   └── workflows/ci.yml                      pipeline d'intégration et de livraison continues
├── .mvn/wrapper/                             réglages du Maven Wrapper
├── docs/
│   ├── Documentation_TaskFlow.docx           ce document
│   ├── sections/, captures/                  texte et captures à partir desquels ce document est assemblé
│   └── build.md, refactoring.md…             documents des mini-projets 1 et 2
├── src/
│   ├── main/java/taskflow/                   code de l'application (classes décrites en 3.1)
│   ├── main/resources/                       configuration : application*.properties et logback.xml
│   └── test/java/taskflow/                   tests JUnit (une classe de test par classe testée)
├── verification/
│   ├── scenarios/                            saisies des scénarios rejouables
│   ├── references/                           sorties attendues de ces scénarios
│   ├── donnees/                              fichiers de données de départ des scénarios
│   └── rejouer.sh                            rejoue les scénarios et compare les sorties avec diff
├── .dockerignore                             fichiers exclus de l'image Docker
├── .env.example                              modèle du fichier .env, sans valeur secrète
├── .gitignore                                fichiers ignorés par Git (target/, logs/, .env…)
├── compose.yaml                              service Docker Compose de TaskFlow
├── Dockerfile                                construction de l'image Docker
├── mvnw, mvnw.cmd                            Maven Wrapper : construire sans installer Maven
├── pom.xml                                   description du projet Maven : dépendances, plugins, version
└── README.md                                 présentation rapide et lien vers ce document
```

Certains dossiers et fichiers sont produits localement et ne sont jamais versionnés : `target/` (construction Maven), `logs/` (journal), `.env` (clé secrète locale), `taskflow-data.csv` (données) et le dossier des exports Excel.

Les figures [[fig:3-arborescence-vscode-1]] à [[fig:3-arborescence-vscode-3]] montrent cette arborescence dans VS Code : d'abord le code de l'application, puis la configuration et les tests, enfin les fichiers de la racine.

*Figure 3 – L'arborescence dans VS Code (1/3) : .github/workflows et les paquetages du code de l'application. (Capture à ajouter : `docs/captures/3-arborescence-vscode-1.png`.)*

*Figure 3 – L'arborescence dans VS Code (2/3) : les derniers paquetages, la configuration (src/main/resources) et le début des tests. (Capture à ajouter : `docs/captures/3-arborescence-vscode-2.png`.)*

*Figure 3 – L'arborescence dans VS Code (3/3) : les tests, puis les fichiers de la racine (Dockerfile, compose.yaml, .env.example, pom.xml…). (Capture à ajouter : `docs/captures/3-arborescence-vscode-3.png`.)*
