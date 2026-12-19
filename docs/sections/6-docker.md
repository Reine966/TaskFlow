# 6. Docker

TaskFlow est livré sous forme d'**image Docker** : l'image contient l'environnement d'exécution Java 22 (JRE) et le JAR de TaskFlow. Un poste qui n'a que Docker peut donc lancer TaskFlow, sans installer Java. Cette section explique comment construire l'image, lancer TaskFlow dans un **conteneur**, conserver les tâches dans un **volume**, récupérer les exports Excel par un **montage de dossier**, utiliser Docker Compose, puis faire le ménage.

Toutes les commandes sont écrites pour **Git Bash sous Windows**. Les différences pour macOS et Linux sont signalées en 6.7.

## 6.1 Prérequis

- Docker Desktop installé et démarré (le moteur doit afficher « Engine running »). Sous Windows, Docker Desktop utilise WSL 2.
- Le dépôt TaskFlow cloné, et le fichier `.env` créé à partir de `.env.example` (voir la section 5.5). La clé `RAPPORTS_CLE` y est obligatoire : sans elle, TaskFlow refuse de démarrer.
- Le JDK, seulement pour construire le JAR (section 2).

## 6.2 Le Dockerfile

Le fichier `Dockerfile`, à la racine du dépôt, décrit l'image :

```dockerfile
FROM eclipse-temurin:22.0.2_9-jre
COPY target/taskflow-*.jar /app/taskflow.jar
WORKDIR /app/donnees
ENTRYPOINT ["java", "-jar", "/app/taskflow.jar"]
```

| Instruction | Rôle |
|---|---|
| `FROM eclipse-temurin:22.0.2_9-jre` | Image de base officielle, avec une version précise. Elle contient seulement le JRE (pas le JDK complet), ce qui garde l'image légère. |
| `COPY target/taskflow-*.jar /app/taskflow.jar` | Copie le JAR exécutable produit par `./mvnw clean package`. Le motif ne prend pas `original-taskflow-*.jar`, le JAR sans dépendances. |
| `WORKDIR /app/donnees` | Dossier de travail : le fichier de données et le journal (`logs/`) y sont écrits. C'est ce dossier qu'on monte sur un volume. |
| `ENTRYPOINT ["java", "-jar", "/app/taskflow.jar"]` | Lance TaskFlow au démarrage du conteneur. |

Le Dockerfile ne contient **aucune variable secrète** : `APP_ENV`, `RAPPORTS_CLE`, `TASKFLOW_DONNEES` et `TASKFLOW_EXPORTS` sont donnés au lancement. Le fichier `.dockerignore` exclut `.git`, `.env` et les fichiers inutiles à l'image, pour qu'aucun secret n'entre dans l'image.

## 6.3 Construire l'image

Dans le dossier `TaskFlow` (la racine du dépôt), construire d'abord le JAR, puis l'image `taskflow:1.2.0` :

```bash
./mvnw clean package
docker build -t taskflow:1.2.0 .
```

Résultat attendu : Maven se termine par `BUILD SUCCESS`, puis Docker se termine par :

```
naming to docker.io/library/taskflow:1.2.0 done
```

Pour vérifier que l'image existe, toujours dans le dossier `TaskFlow` :

```bash
docker images taskflow
```

Résultat attendu :

```
IMAGE            ID             DISK USAGE   CONTENT SIZE   EXTRA
taskflow:1.2.0   775ab9a9ded3        432MB          116MB
```

L'identifiant (`ID`) change à chaque construction (figure [[fig:6-docker-images]]).

![docker images montre l'image taskflow:1.2.0](../captures/6-docker-images.png)

*Figure 6.1 – La commande `docker images` montre l'image `taskflow:1.2.0`.*

## 6.4 Lancer TaskFlow dans un conteneur

TaskFlow lit ses commandes au clavier : le conteneur se lance en **mode interactif** avec `-it`. La configuration vient du fichier `.env` (`--env-file`), et l'option `-e` choisit l'environnement. L'option `--rm` supprime le conteneur quand TaskFlow se ferme.

### 6.4.1 Particularités de Git Bash

Sous Windows, Git Bash convertit automatiquement les chemins qui commencent par `/` (par exemple `/app/donnees` deviendrait `C:/Program Files/Git/app/donnees`). Cette conversion casse les chemins **à l'intérieur du conteneur** : avec `-e TASKFLOW_DONNEES=/app/donnees/taskflow-data.csv`, TaskFlow reçoit `C:/Program Files/Git/app/donnees/taskflow-data.csv` et la sauvegarde échoue. Avant les commandes Docker de cette section, désactiver la conversion une fois par terminal :

```bash
export MSYS_NO_PATHCONV=1
```

Pour un montage de dossier, Docker a besoin du chemin Windows du dossier : on utilise `$(pwd -W)` (par exemple `C:/Users/.../TaskFlow`) et non `$(pwd)` (`/c/Users/.../TaskFlow`).

### 6.4.2 Premier lancement

Dans le dossier `TaskFlow` :

```bash
export MSYS_NO_PATHCONV=1
docker run -it --rm --env-file .env -e APP_ENV=dev taskflow:1.2.0
```

Résultat attendu : le menu de TaskFlow s'affiche.

```
=== TaskFlow ===
0. Quitter
1. Ajouter une tâche
...
7. Exporter vers Excel
8. Envoyer le résumé
Votre choix :
```

Sans volume, les tâches sont écrites dans le conteneur et **disparaissent** avec lui. La section suivante règle ce problème.

## 6.5 Conserver les tâches dans un volume

Un **volume nommé** est un espace de stockage géré par Docker, qui existe indépendamment des conteneurs. On le monte sur `/app/donnees` et on indique à TaskFlow d'y écrire son fichier de données avec la variable `TASKFLOW_DONNEES`.

Dans le dossier `TaskFlow` :

```bash
export MSYS_NO_PATHCONV=1
docker run -it --rm --env-file .env -e APP_ENV=dev \
  -e TASKFLOW_DONNEES=/app/donnees/taskflow-data.csv \
  -v taskflow-donnees:/app/donnees \
  taskflow:1.2.0
```

Dans TaskFlow : ajouter une tâche (choix `1`), sauvegarder (choix `6`), puis quitter (choix `0`). Le conteneur est alors supprimé, grâce à `--rm`.

Relancer **exactement la même commande** : un nouveau conteneur démarre. Le choix `2` affiche la tâche ajoutée au lancement précédent (figure [[fig:6-volume-taches]]).

```
ID   | Titre                   | Priorité | Échéance   | Statut
------------------------------------------------------------------
1    | Preparer la demo Docker | Normale  | Aucune     | À faire
Total : 1 tâche(s).
```

![La tâche est affichée dans un nouveau conteneur](../captures/6-volume-taches.png)

*Figure 6.2 – Les tâches sont retrouvées dans un nouveau conteneur, après la suppression du précédent.*

Pour voir le volume, dans n'importe quel dossier :

```bash
docker volume ls
```

Résultat attendu : une ligne `local     taskflow-donnees`.

## 6.6 Récupérer les exports Excel par un montage de dossier

Un classeur exporté dans le conteneur reste dans le conteneur. Pour le récupérer sur le poste, on **monte un dossier du dépôt**, `exports/`, sur `/app/exports`, et on indique ce dossier à TaskFlow avec `TASKFLOW_EXPORTS`. Le dossier `exports/` est ignoré par Git (`.gitignore`) : les classeurs ne sont jamais versionnés.

Dans le dossier `TaskFlow` :

```bash
export MSYS_NO_PATHCONV=1
mkdir -p exports
docker run -it --rm --env-file .env -e APP_ENV=dev \
  -e TASKFLOW_DONNEES=/app/donnees/taskflow-data.csv \
  -e TASKFLOW_EXPORTS=/app/exports \
  -v taskflow-donnees:/app/donnees \
  -v "$(pwd -W)/exports:/app/exports" \
  taskflow:1.2.0
```

Dans TaskFlow : choisir `7`, puis appuyer sur Entrée pour garder le nom proposé. Résultat attendu :

```
Export réussi : 1 tâche(s) exportée(s) dans /app/exports/taskflow-export.xlsx.
```

Le chemin affiché est celui **dans le conteneur**. Sur le poste, le classeur se trouve dans `TaskFlow/exports/taskflow-export.xlsx` et s'ouvre dans Excel (figure [[fig:6-export-explorateur]]).

![Le classeur taskflow-export dans le dossier exports](../captures/6-export-explorateur.png)

*Figure 6.3 – Le classeur exporté par le conteneur apparaît dans le dossier `exports` du dépôt, dans l'Explorateur de fichiers.*

## 6.7 Différences pour macOS et Linux

- `export MSYS_NO_PATHCONV=1` est inutile (la variable n'a aucun effet hors de Git Bash).
- Remplacer `$(pwd -W)` par `$(pwd)` dans les montages de dossier.
- Les autres commandes sont identiques.

## 6.8 Docker Compose

Le fichier `compose.yaml`, à la racine du dépôt, décrit le service `taskflow` en un seul endroit. Il remplace les longues commandes `docker run` des sections 6.5 et 6.6 :

```yaml
services:
  taskflow:
    build: .
    image: taskflow:1.2.0
    env_file: .env
    environment:
      APP_ENV: ${APP_ENV:-dev}
      TASKFLOW_DONNEES: /app/donnees/taskflow-data.csv
      TASKFLOW_EXPORTS: /app/exports
    stdin_open: true
    tty: true
    volumes:
      - taskflow-donnees:/app/donnees
      - ./exports:/app/exports

volumes:
  taskflow-donnees:
```

| Élément | Rôle |
|---|---|
| `build: .` et `image: taskflow:1.2.0` | Construit l'image à partir du `Dockerfile` et lui donne le nom `taskflow:1.2.0`. |
| `env_file: .env` | Lit la configuration locale, dont la clé `RAPPORTS_CLE`. Aucune valeur secrète n'est écrite dans `compose.yaml`. |
| `environment` | L'environnement (`APP_ENV` du fichier `.env`, ou `dev`), le fichier de données dans le volume et le dossier des exports. |
| `stdin_open` et `tty` | L'équivalent de `-it` : TaskFlow peut lire le clavier. |
| `volumes` | Le volume nommé pour les données et le montage du dossier `./exports` du dépôt, ignoré par Git. |

Compose préfixe le volume par le nom du projet (le nom du dossier, en minuscules) : le volume s'appelle `taskflow_taskflow-donnees`. Il est donc distinct du volume `taskflow-donnees` utilisé avec `docker run`.

TaskFlow étant interactif, on ne le lance pas avec `docker compose up`, mais avec `docker compose run`. Dans le dossier `TaskFlow`, après avoir construit le JAR (`./mvnw clean package`) :

```bash
export MSYS_NO_PATHCONV=1
docker compose run --rm --build taskflow
```

Résultat attendu : Compose construit l'image si nécessaire et crée le conteneur (figure [[fig:6-compose-run]]), puis le menu de TaskFlow s'affiche (figure [[fig:6-compose-menu]]). Les tâches sauvegardées et les exports se comportent comme en 6.5 et 6.6.

![docker compose run construit l'image et crée le conteneur](../captures/6-compose-run.png)

*Figure 6.4 – `docker compose run` construit l'image `taskflow:1.2.0` et crée le conteneur.*

![Le menu de TaskFlow lancé par Compose](../captures/6-compose-menu.png)

*Figure 6.5 – Le menu de TaskFlow dans le conteneur lancé par Compose. La liste est vide : Compose utilise son propre volume, `taskflow_taskflow-donnees`.*

## 6.9 Faire le ménage

Avec Docker Compose, dans le dossier `TaskFlow` :

```bash
docker compose down -v
```

Cette commande supprime les conteneurs et le réseau créés par Compose et, avec `-v`, **le volume `taskflow_taskflow-donnees`, donc les tâches qu'il contient**.

Pour les conteneurs lancés avec `docker run`, dans n'importe quel dossier :

```bash
docker volume rm taskflow-donnees
docker image rm taskflow:1.2.0
```

Résultat attendu : chaque commande affiche le nom de l'élément supprimé. Les conteneurs lancés avec `--rm` sont déjà supprimés ; un volume encore utilisé par un conteneur ne peut pas être supprimé.

Les classeurs du dossier `exports/` restent sur le poste : on les supprime à la main si besoin.
