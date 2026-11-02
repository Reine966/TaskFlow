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
- **Version obtenue :** le commit `5d9f3d3` permet d'ajouter et d'afficher des tâches. L'option Quitter (US-05) a été fusionnée plus tard, dans le commit `1868d29`.
- **Vérifications :** essais manuels décrits dans chaque pull request et revues. La revue de la [PR #16](https://github.com/Reine966/TaskFlow/pull/16) a montré que les titres longs étaient coupés, ce qui a été corrigé avant la fusion.
- **Observations et ajustements :** US-05 n'a pas été terminé à la date prévue, donc l'itération 2 a commencé avant la fin de l'itération 1. Les premières fusions ont aussi créé des conflits dans le menu, d'où la numérotation fixe des options (voir « Ajustements »). *À confirmer à la réunion d'équipe.*

### Itération 2

- **Objectif :** terminer une tâche, modifier sa priorité et son échéance, sauvegarder et recharger les données, gérer les erreurs de fichier.
- **Récits :** US-06 à US-15.
- **Principales tâches :** ajouter les options du menu, créer `TaskStorage`, charger le fichier au démarrage, valider chaque ligne et signaler les erreurs d'écriture et de lecture.
- **Version obtenue :** version complète, à partir du commit `c47fc31`. *Numéro du commit final à confirmer avant la remise.*
- **Vérifications :** les scénarios sont décrits dans [verification.md](verification.md).
- **Observations et ajustements :** les vérifications ont montré que les identifiants n'étaient pas conservés au rechargement (5 et 9 devenaient 1 et 2). Le défaut a été corrigé avant la fin de l'itération. Plusieurs récits modifiaient le même menu et ont demandé des résolutions de conflit. *À confirmer et compléter à la réunion d'équipe.*

## Ajustements

| Date | Décision | Raison |
|---|---|---|
| 2026-10-29 | Faire de la pull request obligatoire une règle d'équipe. | GitHub n'applique pas la protection de branche sur ce dépôt. |
| 2026-10-29 | Donner à chaque membre un récit à l'itération 1 et deux à l'itération 2. | Chacun doit contribuer aux deux itérations. |
| 2026-10-30 | Corriger les automatismes du tableau : une Issue se ferme à l'arrivée dans Terminé, et une pull request liée place la carte dans À vérifier. | Déplacer une carte dans À vérifier fermait l'Issue par erreur. |
| 2026-10-30 | Chaque membre déplace seulement ses propres cartes. | GitHub ne peut pas limiter ces déplacements, et une carte a été déplacée par un autre membre. |
| 2026-10-30 | Resserrer le calendrier : itération 1 le 31 octobre à midi, itération 2 le 1er novembre à 18 h, et revue dans les 3 heures. | Il restait moins de 3 jours avant la remise. |
| 2026-10-30 | Fixer la numérotation du menu : 0 Quitter, 1 Ajouter, 2 Afficher, 3 Terminer, 4 Priorité, 5 Échéance, 6 Sauvegarder. | Plusieurs récits ajoutaient une option au même endroit du menu. |
| 2026-11-01 | Réaliser US-14 après la fusion de US-12. | US-14 valide le chargement créé par US-12. |

## Contributions

| Membre | Récits réalisés | Revues effectuées | Vérifications |
|---|---|---|---|
| Essi Wolanyo Yoxo | US-01 ([Issue #2](https://github.com/Reine966/TaskFlow/issues/2), [PR #14](https://github.com/Reine966/TaskFlow/pull/14)), US-11 ([Issue #10](https://github.com/Reine966/TaskFlow/issues/10), [PR #19](https://github.com/Reine966/TaskFlow/pull/19)), US-15 ([Issue #11](https://github.com/Reine966/TaskFlow/issues/11), [PR #23](https://github.com/Reine966/TaskFlow/pull/23)) | [PR #16](https://github.com/Reine966/TaskFlow/pull/16) | À compléter |
| Husunu Kodzovi Cadet Godwin | US-02 ([Issue #4](https://github.com/Reine966/TaskFlow/issues/4), [PR #15](https://github.com/Reine966/TaskFlow/pull/15)), US-06 ([Issue #8](https://github.com/Reine966/TaskFlow/issues/8), [PR #20](https://github.com/Reine966/TaskFlow/pull/20)), US-07 ([Issue #9](https://github.com/Reine966/TaskFlow/issues/9), [PR #22](https://github.com/Reine966/TaskFlow/pull/22)) | [PR #14](https://github.com/Reine966/TaskFlow/pull/14), [PR #30](https://github.com/Reine966/TaskFlow/pull/30) ; autres à confirmer | À compléter |
| Kossi Koffi Isaac | US-03 ([Issue #3](https://github.com/Reine966/TaskFlow/issues/3), [PR #18](https://github.com/Reine966/TaskFlow/pull/18)), US-08 ([PR #21](https://github.com/Reine966/TaskFlow/pull/21)), US-09 ([Issue #13](https://github.com/Reine966/TaskFlow/issues/13), [PR #24](https://github.com/Reine966/TaskFlow/pull/24)) | [PR #16](https://github.com/Reine966/TaskFlow/pull/16), [PR #19](https://github.com/Reine966/TaskFlow/pull/19), [PR #23](https://github.com/Reine966/TaskFlow/pull/23) | À compléter |
| Koumi Mawulom Ida | US-04 ([Issue #5](https://github.com/Reine966/TaskFlow/issues/5), [PR #16](https://github.com/Reine966/TaskFlow/pull/16)), US-10 ([Issue #6](https://github.com/Reine966/TaskFlow/issues/6), [PR #25](https://github.com/Reine966/TaskFlow/pull/25)), US-14 ([Issue #7](https://github.com/Reine966/TaskFlow/issues/7), [PR #32](https://github.com/Reine966/TaskFlow/pull/32)) | À compléter | À compléter |
| Xavier Manuel Onana Onana | US-05 ([PR #29](https://github.com/Reine966/TaskFlow/pull/29)), US-12 ([PR #30](https://github.com/Reine966/TaskFlow/pull/30), [PR #31](https://github.com/Reine966/TaskFlow/pull/31)), US-13 (lien à compléter) | [PR #17](https://github.com/Reine966/TaskFlow/pull/17), à confirmer | À compléter |

La colonne « Récits réalisés » est à compléter avec le lien de l'Issue lorsqu'il manque.
