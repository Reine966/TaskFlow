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

---

# Mini-projet 2 : qualité du code et automatisation du build

## Objectif

Livrer la version 1.1.0 : un code assaini sans changement de comportement, une construction Maven identique pour tous, un journal et un export Excel, puis un JAR exécutable publié dans une release GitHub.

## Organisation

Remise le vendredi 27 novembre 2026. Chaque membre a réalisé au moins un refactoring et au moins une tâche des volets B, C ou D. Le travail s'est fait dans cet ordre, pour éviter les conflits :

1. filet de sécurité, puis refactorings en parallèle, sauf R3 (après R2) et R4 (après R1) ;
2. passage à Maven, pendant lequel personne ne modifiait le code ;
3. journal, export Excel et JAR en parallèle ;
4. correction du message Log4j et documentation de la construction ;
5. documentation, version 1.1.0, étiquette et release.

Le tableau GitHub Projects suit ces éléments, avec les étiquettes `tâche technique`, `récit utilisateur` et `anomalie`.

## Backlog du mini-projet 2

| Élément | Type | Issue | Pull request | Responsable |
|---|---|---|---|---|
| Filet de sécurité (scénarios rejouables) | Tâche technique | [#34](https://github.com/Reine966/TaskFlow/issues/34) | [#35](https://github.com/Reine966/TaskFlow/pull/35) | Essi Wolanyo Yoxo |
| R1 Rename | Refactoring | [#37](https://github.com/Reine966/TaskFlow/issues/37) | [#38](https://github.com/Reine966/TaskFlow/pull/38) | Kossi Koffi Isaac |
| R2 Extract Method | Refactoring | [#39](https://github.com/Reine966/TaskFlow/issues/39) | [#42](https://github.com/Reine966/TaskFlow/pull/42) | Husunu Kodzovi Cadet Godwin |
| R3 Énumération du menu | Refactoring | [#40](https://github.com/Reine966/TaskFlow/issues/40) | [#45](https://github.com/Reine966/TaskFlow/pull/45) | Koumi Mawulom Ida |
| R4 Extract Class (lecture du fichier) | Refactoring | [#36](https://github.com/Reine966/TaskFlow/issues/36) | [#44](https://github.com/Reine966/TaskFlow/pull/44) | Essi Wolanyo Yoxo |
| R5 Constantes pour les messages | Refactoring | [#41](https://github.com/Reine966/TaskFlow/issues/41) | [#43](https://github.com/Reine966/TaskFlow/pull/43) | Kossi Koffi Isaac |
| R6 Constantes pour les largeurs | Refactoring | [#46](https://github.com/Reine966/TaskFlow/issues/46) | [#47](https://github.com/Reine966/TaskFlow/pull/47) | Xavier Manuel Onana Onana |
| Documentation du refactoring | Tâche technique | [#49](https://github.com/Reine966/TaskFlow/issues/49) | [#50](https://github.com/Reine966/TaskFlow/pull/50) | Essi Wolanyo Yoxo |
| Volet B : Maven et Maven Wrapper | Tâche technique | [#48](https://github.com/Reine966/TaskFlow/issues/48) | [#51](https://github.com/Reine966/TaskFlow/pull/51) | Husunu Kodzovi Cadet Godwin |
| Volet D : JAR exécutable | Tâche technique | [#52](https://github.com/Reine966/TaskFlow/issues/52) | [#54](https://github.com/Reine966/TaskFlow/pull/54) | Essi Wolanyo Yoxo |
| Volet C : journal SLF4J et Logback | Tâche technique | [#53](https://github.com/Reine966/TaskFlow/issues/53) | [#55](https://github.com/Reine966/TaskFlow/pull/55) | Kossi Koffi Isaac |
| Anomalie : `quit()` en fin de saisie | Anomalie | [#56](https://github.com/Reine966/TaskFlow/issues/56) | [#57](https://github.com/Reine966/TaskFlow/pull/57), [#58](https://github.com/Reine966/TaskFlow/pull/58) | Kossi Koffi Isaac |
| Anomalie : saisies recopiées dans le journal | Anomalie | [#59](https://github.com/Reine966/TaskFlow/issues/59) | [#60](https://github.com/Reine966/TaskFlow/pull/60) | Kossi Koffi Isaac |
| Volet C : export Excel, récits US-16 et US-17 | Récits utilisateurs | [#61](https://github.com/Reine966/TaskFlow/issues/61), [#63](https://github.com/Reine966/TaskFlow/issues/63) | [#62](https://github.com/Reine966/TaskFlow/pull/62) | Koumi Mawulom Ida |
| Volet C : message Log4j et `docs/build.md` | Tâche technique | [#64](https://github.com/Reine966/TaskFlow/issues/64) | [#66](https://github.com/Reine966/TaskFlow/pull/66) | Xavier Manuel Onana Onana |
| Documentation de la version 1.1.0 | Tâche technique | [#65](https://github.com/Reine966/TaskFlow/issues/65) | Branche `docs/livraison-1.1.0` | Essi Wolanyo Yoxo |
| Version 1.1.0, étiquette et release | Tâche technique | [#69](https://github.com/Reine966/TaskFlow/issues/69) | Commit de version, étiquette `v1.1.0` et [release v1.1.0](https://github.com/Reine966/TaskFlow/releases/tag/v1.1.0) | Essi Wolanyo Yoxo |

R7 (code dupliqué entre `Priority.fromLabel` et `Status.fromLabel`) a été diagnostiquée mais pas traitée, faute de temps. Voir [refactoring.md](refactoring.md).

## Contributions au mini-projet 2

| Membre | Refactoring | Volets B, C ou D | Autres |
|---|---|---|---|
| Essi Wolanyo Yoxo | R4 | D : JAR exécutable, version et release | Filet de sécurité, coordination, documentation |
| Husunu Kodzovi Cadet Godwin | R2 | B : Maven et Maven Wrapper | |
| Kossi Koffi Isaac | R1, R5 | C : journal | Correction de deux anomalies |
| Koumi Mawulom Ida | R3 | C : export Excel | |
| Xavier Manuel Onana Onana | R6 | C : message Log4j et `docs/build.md` | |

Tous les membres ont validé le diagnostic sur le groupe de l'équipe avant les refactorings. *À confirmer par l'équipe.*

## Ajustements du mini-projet 2

| Date | Décision | Raison |
|---|---|---|
| 2026-11-25 | Donner R6 à un membre disponible plus tard, et transférer R5 à un autre membre | Le refactoring de ce membre devait toucher un fichier que personne d'autre ne modifiait |
| 2026-11-25 | Aucune modification du code pendant le passage à Maven | Le déplacement des fichiers aurait créé des conflits dans toutes les branches ouvertes |
| 2026-11-25 | Utiliser les dernières versions stables, en écartant `log4j-to-slf4j` 3.0.0-beta2 et `slf4j-api` 2.1.0-alpha1 | L'énoncé (5.4) refuse les préversions |
| 2026-11-26 | Mettre à jour les références dans la PR de l'export, en montrant que seule la ligne de l'option 7 change | Une nouvelle option modifie l'affichage du menu : ce n'est pas un refactoring |
