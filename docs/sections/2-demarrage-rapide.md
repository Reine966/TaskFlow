# 2. Démarrage rapide

Cette section mène d'un clone neuf du dépôt à TaskFlow en marche. Toutes les commandes sont écrites pour **Git Bash sous Windows**. Sous macOS ou Linux, elles sont identiques dans un terminal, sauf indication contraire.

## 2.1 Les prérequis

| Outil | Version | Rôle |
|---|---|---|
| JDK | **22** (testé avec 22.0.2, par exemple Eclipse Temurin 22) | Construire et lancer TaskFlow sans Docker |
| Git et Git Bash | toute version récente | Récupérer le dépôt et lancer les commandes |
| Docker Desktop | toute version récente, démarré | Lancer TaskFlow dans un conteneur (section 6) |
| Connexion Internet | — | Au premier lancement, le Maven Wrapper télécharge Maven et les dépendances |

Maven n'a **pas** besoin d'être installé : le Maven Wrapper (`mvnw`) s'en charge.

Pour vérifier Java, dans Git Bash :

```
java -version
```

Résultat attendu : une ligne qui commence par `java version "22` ou `openjdk version "22`.

## 2.2 De zéro à TaskFlow en marche, avec Java

**1. Récupérer le dépôt.** Dans le dossier où l'on veut le placer :

```
git clone https://github.com/Reine966/TaskFlow.git
cd TaskFlow
```

**2. Créer le fichier de configuration local.** Depuis le dossier `TaskFlow` :

```
cp .env.example .env
```

Ouvrir `.env` dans un éditeur, puis renseigner `RAPPORTS_CLE=` avec la clé de test fournie séparément, sans espace ni guillemet. Sans cette clé, TaskFlow refuse de démarrer (section 5).

**3. Construire et tester.** Depuis le dossier `TaskFlow` :

```
./mvnw clean verify
```

Résultat attendu : `Tests run: …, Failures: 0, Errors: 0` puis `BUILD SUCCESS`. Le JAR exécutable est produit dans `target/taskflow-1.2.0.jar`.

**4. Lancer TaskFlow.** Depuis le dossier `TaskFlow`, la première commande charge les variables de `.env` dans le terminal :

```
set -a; . ./.env; set +a
java -jar target/taskflow-1.2.0.jar
```

Résultat attendu : le menu de TaskFlow s'affiche.

```
=== TaskFlow ===
0. Quitter
1. Ajouter une tâche
…
Votre choix :
```

Taper `0` pour quitter. Les tâches sont sauvegardées dans `taskflow-data.csv`, dans le dossier de lancement.

## 2.3 De zéro à TaskFlow en marche, avec Docker

Après les étapes 1 et 2 ci-dessus, avec Docker Desktop démarré, depuis le dossier `TaskFlow` :

```
./mvnw clean package
docker compose run --rm taskflow
```

Résultat attendu : l'image est construite, puis le menu de TaskFlow s'affiche dans le conteneur. La section 6 détaille Docker, et la section 8 explique comment installer une version publiée sans les sources.

## 2.4 Vérifier qu'aucun comportement n'a changé

Depuis le dossier `TaskFlow`, après `./mvnw clean package` :

```
verification/rejouer.sh
```

Résultat attendu : `OK` pour chaque scénario, puis `0 scénario(s) en échec.`
