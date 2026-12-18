# 1. Présentation

## 1.1 Ce que fait TaskFlow, et pour qui

TaskFlow est un outil interne de gestion de tâches, utilisé en ligne de commande par l'équipe de soutien d'une entreprise de services informatiques. L'équipe y suit son travail courant : vérifier des sauvegardes, préparer des postes, mettre à jour de la documentation ou traiter des demandes internes. TaskFlow montre ce qui reste à faire, ce qui est prioritaire et ce qui est terminé, et il conserve les tâches d'une utilisation à l'autre.

Ce document s'adresse à une personne qui découvre le projet : un nouveau membre de l'équipe de développement ou l'équipe d'exploitation. Il explique chaque partie et donne les commandes pour la reproduire.

## 1.2 Les fonctionnalités

**Mini-projet 1 (version 1.0.0) : gérer les tâches**
- Ajouter une tâche avec un titre, une priorité (Basse, Normale ou Élevée) et une échéance facultative.
- Afficher toutes les tâches en colonnes : identifiant, titre, priorité, échéance et statut.
- Marquer une tâche comme terminée, modifier sa priorité, attribuer, modifier ou retirer son échéance.
- Sauvegarder les tâches dans un fichier, et les recharger automatiquement au démarrage.
- Refuser les saisies invalides, et signaler un fichier de données absent ou corrompu.

**Mini-projet 2 (version 1.1.0) : qualité et livraison**
- Code restructuré par refactoring, sans changement de comportement.
- Construction avec Maven et le Maven Wrapper, et JAR exécutable qui contient ses dépendances.
- Export des tâches vers un classeur Excel (.xlsx).
- Journal des événements dans `logs/taskflow.log`.

**Mini-projet 3 (version 1.2.0) : pipeline DevOps**
- Tests automatisés JUnit, et rapport de couverture JaCoCo.
- Configuration par environnement (dev, test, prod), avec une clé secrète jamais versionnée.
- Résumé des tâches envoyé au service de rapports : nombre de tâches par statut et en retard (envoi simulé).
- Image Docker, avec un volume pour les données et un dossier partagé pour les exports.
- Pipeline GitHub Actions qui construit et teste chaque changement, puis publie l'image de chaque version validée.

## 1.3 La version

Ce document décrit **TaskFlow 1.2.0**, étiquette `v1.2.0` du dépôt https://github.com/Reine966/TaskFlow.

## 1.4 L'équipe

Équipe 3 du cours INF1763 (UQO, automne 2026) :

| Membre | Compte GitHub |
|---|---|
| Essi Wolanyo Yoxo (coordination) | Reine966 |
| Husunu Kodzovi Cadet Godwin | Godwin31-dot |
| Kossi Koffi Isaac | isaackossi2-maker |
| Koumi Mawulom Ida | kim12koum |
| Xavier Manuel Onana Onana | OOXM |

La figure [[fig:1-menu]] montre TaskFlow en marche, avec son menu.

*Figure 1 – TaskFlow 1.2.0 en marche, menu principal affiché. (Capture à ajouter : `docs/captures/1-menu.png`.)*
