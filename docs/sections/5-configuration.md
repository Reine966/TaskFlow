# 5. Configuration

TaskFlow s'adapte à chaque environnement **sans recompiler** : le même JAR et la même image Docker servent partout. Les réglages viennent de fichiers `.properties`, de variables d'environnement et de paramètres `-D`. La clé d'accès au service de rapports est un secret : elle n'est écrite dans aucun fichier du dépôt.

## 5.1 Les environnements

L'environnement est choisi par la variable `APP_ENV` :

| Valeur de `APP_ENV` | Usage | Fichier lu en plus de la base |
|---|---|---|
| `dev` (par défaut, si `APP_ENV` est absente ou vide) | Développement sur un poste | `application-dev.properties` |
| `test` | Pipeline d'intégration continue | `application-test.properties` |
| `prod` | Postes de l'équipe de soutien | `application-prod.properties` |

Ces fichiers se trouvent dans `src/main/resources/`, avec le fichier de base `application.properties`. Ils sont inclus dans le JAR.

## 5.2 Les paramètres

| Clé | Variable d'environnement | Rôle | Obligatoire | Secret |
|---|---|---|---|---|
| `taskflow.donnees` | `TASKFLOW_DONNEES` | Chemin du fichier de données | Oui (défaut fourni) | Non |
| `taskflow.exports` | `TASKFLOW_EXPORTS` | Dossier des classeurs Excel | Oui (défaut fourni) | Non |
| `rapports.url` | `RAPPORTS_URL` | Adresse du service de rapports | Oui (défaut fourni) | Non |
| `rapports.cle` | `RAPPORTS_CLE` | Clé d'accès au service de rapports | **Oui, à fournir** | **Oui** |
| — | `APP_ENV` | Choix de l'environnement (`dev` par défaut) | Non | Non |

Leur valeur dans chaque environnement (« défaut » : la valeur du fichier de base s'applique) :

| Clé | Valeur par défaut (fichier de base) | dev | test | prod |
|---|---|---|---|---|
| `taskflow.donnees` | `taskflow-data.csv` (dossier de lancement) | défaut | défaut | défaut |
| `taskflow.exports` | `.` (dossier de lancement) | défaut | défaut | défaut |
| `rapports.url` | `http://localhost:8080/rapports` | `http://localhost:8080/rapports` | `https://rapports-test.example.com/api` | `https://rapports.example.com/api` |
| `rapports.cle` | aucune | aucune | aucune | aucune |

La variable d'environnement d'une clé est son nom en majuscules, avec `_` à la place du point : `rapports.url` donne `RAPPORTS_URL`.

## 5.3 L'ordre de priorité

Pour chaque clé, TaskFlow prend la première valeur trouvée, du plus fort au plus faible :

1. le paramètre `-D` de la ligne de commande, par exemple `java -Drapports.url=https://autre.example.com -jar target/taskflow-1.2.0.jar` ;
2. la variable d'environnement, par exemple `RAPPORTS_URL` ;
3. le fichier de l'environnement, `application-<env>.properties` ;
4. le fichier de base, `application.properties`.

## 5.4 Échouer tôt

TaskFlow vérifie sa configuration **au démarrage**, avant d'afficher le menu. Il s'arrête, avec le code de sortie 1 et un message qui nomme la variable à définir (figure [[fig:5-secret-manquant]]), dans deux cas :

- la clé `rapports.cle` est absente ou vide :

```
Configuration invalide : La clé d'accès au service de rapports est absente : définissez la variable d'environnement RAPPORTS_CLE.
Démarrage interrompu.
```

- `APP_ENV` désigne un environnement inconnu, par exemple `APP_ENV=recette` :

```
Configuration invalide : Environnement inconnu « recette » : définissez la variable APP_ENV avec dev, test ou prod.
Démarrage interrompu.
```

Pour reproduire ce cas sans modifier `.env`, depuis la racine du dépôt, dans Git Bash :

```
env -u RAPPORTS_CLE java -jar target/taskflow-1.2.0.jar
```

*Figure 5.2 – Le message obtenu quand le secret manque : TaskFlow s'arrête et nomme la variable RAPPORTS_CLE. (Capture à ajouter : `docs/captures/5-secret-manquant.png`.)*

## 5.5 Créer le fichier .env

Le fichier `.env` contient la configuration locale, dont la clé secrète. Il est ignoré par Git. Le fichier `.env.example`, versionné, liste chaque variable attendue, sans valeur secrète.

Depuis la racine du dépôt, dans Git Bash :

```
cp .env.example .env
```

Ouvrir ensuite `.env` dans un éditeur, puis renseigner `RAPPORTS_CLE=` avec la clé de test fournie séparément (jamais dans le dépôt). La valeur ne doit contenir **ni espace ni guillemet**.

Résultat attendu : `git status` ne montre pas `.env`, car il est ignoré.

## 5.6 Lancer TaskFlow dans un environnement

Depuis la racine du dépôt, dans Git Bash, après `./mvnw clean package`. La première commande charge les variables de `.env` dans le terminal :

```
set -a; . ./.env; set +a
APP_ENV=dev java -jar target/taskflow-1.2.0.jar
```

Pour l'environnement de production, sans modifier `.env` :

```
APP_ENV=prod java -jar target/taskflow-1.2.0.jar
```

L'adresse du service de rapports change selon l'environnement : elle s'affiche avec la commande de résumé (option 8). Pour le montrer sans afficher la clé masquée, depuis la racine du dépôt :

```
printf '8\n0\n' | APP_ENV=dev java -jar target/taskflow-1.2.0.jar | grep -E 'En retard|Envoi'
printf '8\n0\n' | APP_ENV=prod java -jar target/taskflow-1.2.0.jar | grep -E 'En retard|Envoi'
```

Résultat attendu (figure [[fig:5-deux-environnements]]) : `Envoi au service de rapports : http://localhost:8080/rapports` en dev, et `https://rapports.example.com/api` en prod. Le même JAR est utilisé dans les deux cas, sans recompiler.

*Figure 5.1 – TaskFlow lancé dans les environnements dev et prod : le résumé affiche deux adresses différentes. (Capture à ajouter : `docs/captures/5-deux-environnements.png`.)*

Sous macOS ou Linux, les commandes sont identiques.
