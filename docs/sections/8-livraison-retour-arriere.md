# 8. Livraison et retour arrière

## 8.1 Où se trouvent les images

À chaque fusion dans la branche principale, le job `publier` du pipeline (section 7) construit l'image Docker à partir du JAR testé par le job `build`, puis la publie dans le **GitHub Container Registry** :

- nom de l'image : `ghcr.io/reine966/taskflow` ;
- page du paquet : https://github.com/Reine966/TaskFlow/pkgs/container/taskflow ;
- le paquet est **public** : aucune connexion n'est nécessaire pour récupérer une image (figure [[fig:8-paquet-versions]]).

*Figure 8.1 – La page du paquet taskflow : paquet public, avec plusieurs versions publiées et leurs deux étiquettes. (Capture à ajouter : `docs/captures/8-paquet-versions.png`.)*

## 8.2 Le choix des étiquettes

Chaque image publiée porte **deux étiquettes uniques et traçables**, et jamais `latest` seule :

| Étiquette | Exemple | Ce qu'elle permet de retrouver |
|---|---|---|
| `<version>-run<numéro du run>` | `1.2.0-run35` | La version de TaskFlow (celle du `pom.xml`) et le run du pipeline qui l'a produite |
| `sha-<identifiant court du commit>` | `sha-fd20069` | Le commit exact de la branche principale |

Les images produites pendant le développement portent une version `1.2.0-SNAPSHOT` (par exemple `1.2.0-SNAPSHOT-run44`). L'image de la livraison porte la version `1.2.0`.

## 8.3 Installer une version publiée

Sur un poste qui n'a **que Docker Desktop** (ni Java, ni les sources), dans Git Bash, depuis un dossier quelconque, par exemple `~/taskflow` :

**Particularité de Git Bash sous Windows :** Git Bash transforme les chemins qui commencent par `/`, comme `/app/donnees`, en chemins Windows (`C:/Program Files/Git/app/donnees`), ce qui empêche TaskFlow d'écrire dans le volume. Avant les commandes `docker`, dans le même terminal :

```
export MSYS_NO_PATHCONV=1
```

Sous macOS ou Linux, cette ligne est inutile.

**1. Créer le fichier de configuration.** Le fichier `.env` contient l'environnement et la clé secrète, fournie séparément. Il ne doit contenir ni espace ni guillemet :

```
mkdir -p ~/taskflow && cd ~/taskflow
printf 'APP_ENV=prod\nRAPPORTS_CLE=\n' > .env
```

Ouvrir ensuite `~/taskflow/.env` dans un éditeur, puis compléter la ligne `RAPPORTS_CLE=`.

**2. Récupérer l'image** de la version voulue, depuis `~/taskflow` :

```
docker pull ghcr.io/reine966/taskflow:1.2.0-run35
```

Résultat attendu : `Status: Downloaded newer image for ghcr.io/reine966/taskflow:1.2.0-run35`.

**3. Lancer TaskFlow**, avec la configuration et un volume nommé pour les données, depuis `~/taskflow` :

```
docker run -it --rm --env-file .env -e TASKFLOW_DONNEES=/app/donnees/taskflow-data.csv -v taskflow-prod:/app/donnees ghcr.io/reine966/taskflow:1.2.0-run35
```

Résultat attendu : le menu de TaskFlow s'affiche. Les tâches sauvegardées (option 6) sont écrites dans le volume `taskflow-prod`, et elles restent après la fermeture du conteneur.

## 8.4 Revenir à la version précédente

Si la dernière version pose problème, on relance simplement l'**image précédente**, avec **le même volume** : rien n'est recompilé, et les tâches enregistrées sont conservées.

**1. Récupérer la version précédente**, depuis `~/taskflow` :

```
docker pull ghcr.io/reine966/taskflow:1.2.0-SNAPSHOT-run44
```

**2. La lancer avec le même volume `taskflow-prod`**, depuis `~/taskflow` :

```
docker run -it --rm --env-file .env -e TASKFLOW_DONNEES=/app/donnees/taskflow-data.csv -v taskflow-prod:/app/donnees ghcr.io/reine966/taskflow:1.2.0-SNAPSHOT-run44
```

Résultat attendu (figure [[fig:8-retour-arriere]]) : le menu s'affiche, et l'option 2 montre les mêmes tâches qu'avec la version 1.2.0. Le format du fichier de données n'a pas changé depuis la version 1.0.0, donc chaque version relit les données des autres.

**3. Pour revenir ensuite à la version 1.2.0**, relancer la commande de l'étape 8.3 avec l'étiquette `1.2.0-run35`.

*Figure 8.2 – Le passage de la version 1.2.0 à la version précédente, avec les mêmes tâches. (Capture à ajouter : `docs/captures/8-retour-arriere.png`.)*

## 8.5 Faire le ménage

Le volume des données n'est supprimé que sur demande, depuis n'importe quel dossier :

```
docker volume rm taskflow-prod
```

Attention : cette commande efface les tâches enregistrées dans le volume.

Sous macOS ou Linux, les commandes sont identiques dans un terminal, sans la ligne `export MSYS_NO_PATHCONV=1`.
