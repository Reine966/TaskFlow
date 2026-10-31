# Organisation de l'équipe TaskFlow

## Objectif du produit

TaskFlow est une application Java en console destinée à l'équipe de soutien d'une entreprise de services informatiques. Elle permet de conserver une liste de tâches, de leur attribuer une priorité et une échéance, de les marquer comme terminées et de retrouver les données à la prochaine utilisation.

## Équipe

| Membre | Compte GitHub | Récits de l'itération 1 | Récits de l'itération 2 |
|---|---|---|---|
| Essi Wolanyo Yoxo (coordination) | [Reine966](https://github.com/Reine966) | US-01 | US-11, US-15 |
| Husunu Kodzovi Cadet Godwin | [Godwin31-dot](https://github.com/Godwin31-dot) | US-02 | US-06, US-07 |
| Kossi Koffi Isaac | [isaackossi2-maker](https://github.com/isaackossi2-maker) | US-03 | US-08, US-09 |
| Koumi Mawulom Ida | [kim12koum](https://github.com/kim12koum) | US-04 | US-10, US-14 |
| Xavier Manuel Onana Onana | [OOXM](https://github.com/OOXM) | US-05 | US-12, US-13 |

La coordination comprend le suivi du calendrier, du tableau et de la remise. Elle ne remplace pas la participation au code et aux vérifications : chaque membre réalise ses récits et relit le travail des autres.

## Règles de fonctionnement

- **Communication :** le groupe WhatsApp de l'équipe sert aux échanges courants. Les décisions et le détail du travail sont notés sur GitHub (Issues, pull requests) ou dans ce document.
- **Prise de décision :** les décisions qui touchent le produit, le backlog ou la méthode sont prises ensemble sur WhatsApp, puis notées dans la section « Ajustements ».
- **Blocages :** un blocage est signalé tout de suite sur WhatsApp et noté en commentaire de l'Issue concernée.
- **Revue :** une demande de revue est traitée dans les 3 heures. Le commentaire précise ce qui a été relu et essayé.
- **Intégration :** aucun push direct sur `main` après l'initialisation du dépôt. GitHub n'impose pas cette règle (compte gratuit, dépôt privé) : c'est un engagement de l'équipe.

### Processus d'un récit

Un récit correspond à une Issue, une branche et une pull request.

1. Mettre `main` à jour et créer une branche `feature/US-XX-nom-du-recit`.
2. Faire des commits cohérents, avec des messages explicites.
3. Ouvrir une pull request contenant `Closes #` suivi du numéro de l'Issue.
4. Faire relire la pull request par un autre membre.
5. Apporter les corrections demandées.
6. Fusionner dans `main` après l'approbation, puis vérifier le tableau.

## Backlog

Le backlog est constitué des [Issues GitHub](https://github.com/Reine966/TaskFlow/issues), avec les récits utilisateurs, leurs critères d'acceptation, leur priorité et leur estimation. Il contient 15 récits répartis dans deux jalons, « Itération 1 » et « Itération 2 ». Le texte complet de chaque récit se trouve uniquement dans son Issue, pour éviter les copies contradictoires.

### Priorités et estimations

L'ordre de réalisation suit les dépendances : d'abord la base de l'application, ensuite l'ajout et l'affichage, puis les modifications de tâches, la sauvegarde et les cas d'erreur de fichier.

L'estimation est un effort relatif en points (1, 2, 3, 5 ou 8), décidé en équipe. Le total est de 39 points.

| Ordre | Récit | Points | Itération |
|---|---|---|---|
| 1 | US-01 Ajouter une tâche avec un titre seulement | 5 | 1 |
| 2 | US-02 Ajouter une tâche avec une priorité choisie | 2 | 1 |
| 3 | US-03 Ajouter une tâche avec une échéance | 3 | 1 |
| 4 | US-04 Afficher la liste des tâches | 3 | 1 |
| 5 | US-05 Quitter l'application proprement | 1 | 1 |
| 6 | US-06 Marquer une tâche comme terminée | 2 | 2 |
| 7 | US-07 Modifier la priorité d'une tâche | 2 | 2 |
| 8 | US-08 Attribuer une échéance à une tâche existante | 3 | 2 |
| 9 | US-09 Modifier l'échéance d'une tâche | 1 | 2 |
| 10 | US-10 Retirer l'échéance d'une tâche | 1 | 2 |
| 11 | US-11 Sauvegarder les tâches dans un fichier | 5 | 2 |
| 12 | US-12 Recharger automatiquement les tâches au démarrage | 5 | 2 |
| 13 | US-13 Démarrer avec une liste vide si le fichier est absent | 1 | 2 |
| 14 | US-14 Être averti d'un fichier de données corrompu au démarrage | 3 | 2 |
| 15 | US-15 Être averti d'un échec de sauvegarde | 2 | 2 |

## Définition de terminé

Un élément est terminé lorsque toutes ces conditions sont remplies :

- ses critères d'acceptation sont satisfaits ;
- les vérifications pertinentes ont été réalisées et leurs résultats notés dans la pull request ;
- un autre membre a relu la pull request et décrit ce qu'il a relu ou essayé ;
- le changement est fusionné dans `main`, et le programme y compile et s'exécute ;
- la documentation utile est à jour (README, `docs/verification.md`).

## Tableau de suivi

Le [tableau TaskFlow – Suivi](https://github.com/users/Reine966/projects/1) suit le développement de TaskFlow. Ses cartes sont des récits utilisateurs ; les tâches techniques et les anomalies se distinguent par leur étiquette.

| État | Condition d'entrée |
|---|---|
| À faire | L'Issue est créée, le travail n'a pas commencé. |
| En cours | Le membre responsable travaille sur sa branche. |
| À vérifier | La pull request est ouverte et attend une revue. |
| Terminé | La pull request est fusionnée et la définition de terminé est respectée. |

Chaque membre déplace seulement ses propres cartes. Une carte bloquée reste dans sa colonne, et le blocage est noté en commentaire de l'Issue.

## Itérations

### Itération 1

- **Objectif :** ajouter et afficher des tâches, utiliser le menu et quitter proprement.
- **Récits :** US-01 à US-05.
- **Principales tâches :** créer le modèle (`Task`, `Priority`, `Status`), `TaskManager` et le menu console, puis ajouter la priorité, l'échéance, l'affichage et la sortie.
- **Version obtenue :** à compléter à la fin de l'itération.
- **Vérifications :** à compléter à la fin de l'itération.
- **Observations et ajustements :** à compléter à la fin de l'itération.

### Itération 2

- **Objectif :** terminer une tâche, modifier sa priorité et son échéance, sauvegarder et recharger les données, gérer les erreurs de fichier.
- **Récits :** US-06 à US-15.
- **Principales tâches :** à compléter au début de l'itération.
- **Version obtenue :** à compléter à la fin de l'itération.
- **Vérifications :** à compléter à la fin de l'itération.
- **Observations et ajustements :** à compléter à la fin de l'itération.

## Ajustements

| Date | Décision | Raison |
|---|---|---|
| 2026-10-29 | Faire de la pull request obligatoire une règle d'équipe. | GitHub n'applique pas la protection de branche sur ce dépôt. |
| 2026-10-29 | Donner à chaque membre un récit à l'itération 1 et deux à l'itération 2. | Chacun doit contribuer aux deux itérations. |
| 2026-10-30 | Corriger les automatismes du tableau : une Issue se ferme à l'arrivée dans Terminé, et une pull request liée place la carte dans À vérifier. | Déplacer une carte dans À vérifier fermait l'Issue par erreur. |
| 2026-10-30 | Chaque membre déplace seulement ses propres cartes. | GitHub ne peut pas limiter ces déplacements, et une carte a été déplacée par un autre membre. |
| 2026-10-30 | Resserrer le calendrier : itération 1 le 31 octobre à midi, itération 2 le 1er novembre à 18 h, et revue dans les 3 heures. | Il restait moins de 3 jours avant la remise. |

## Contributions

À compléter avant la remise, avec les liens vers les Issues, les pull requests et les revues de chaque membre.

| Membre | Récits réalisés (Issues et pull requests) | Revues effectuées | Vérifications |
|---|---|---|---|
| Essi Wolanyo Yoxo | US-01 : [Issue #2](https://github.com/Reine966/TaskFlow/issues/2), [PR #14](https://github.com/Reine966/TaskFlow/pull/14) | À compléter | À compléter |
| Husunu Kodzovi Cadet Godwin | À compléter | [PR #14](https://github.com/Reine966/TaskFlow/pull/14) | À compléter |
| Kossi Koffi Isaac | À compléter | À compléter | À compléter |
| Koumi Mawulom Ida | À compléter | À compléter | À compléter |
| Xavier Manuel Onana Onana | À compléter | À compléter | À compléter |
