# Refactoring de TaskFlow (mini-projet 2)

Ce document présente le filet de sécurité utilisé, le diagnostic des mauvaises odeurs et les refactorings réalisés. Les numéros de ligne renvoient à l'étiquette `v1.0.0`.

## Filet de sécurité

Avant toute modification, les comportements de la version 1.0.0 ont été figés dans des scénarios rejouables :

- `verification/scenarios/` : 10 fichiers de saisies (liste vide, ajout, titre invalide, priorité, échéance, statut, sauvegarde et rechargement, données de la v1.0.0, fichier corrompu, choix invalides) ;
- `verification/donnees/` : les fichiers de données de départ, dont un fichier au format de la v1.0.0 ;
- `verification/references/` : la sortie de chaque scénario, produite avec la v1.0.0 ;
- `verification/rejouer.sh` : il lance chaque scénario dans un dossier temporaire et compare sa sortie à la référence avec `diff`.

Après chaque petit pas de refactoring, le programme a été recompilé et le script relancé. La règle était qu'aucune ligne de `diff` ne s'affiche. Aucune sortie de référence n'a été modifiée par un refactoring.

Commande, depuis la racine dans PowerShell :

```powershell
javac -encoding UTF-8 -d out -sourcepath src src/taskflow/Main.java
& "C:\Program Files\Git\bin\bash.exe" verification/rejouer.sh
```

## Diagnostic

| ID | Odeur | Emplacement (v1.0.0) | Pourquoi c'est gênant | Refactoring |
|---|---|---|---|---|
| R1 | Nom mystérieux | `TaskManager.loadStorageLines`, l. 86 à 101 (`con`) ; `Status.parse`, l. 20, alors que `Priority` utilise `fromLabel` | `con[3]` ne dit pas quel champ est lu, et deux méthodes jumelles portent des noms différents | Rename |
| R2 | Méthode trop longue | `ConsoleMenu.run`, l. 40 à 76 | L'affichage du menu et le traitement du choix sont mêlés : chaque nouvelle option allonge la méthode | Extract Method |
| R3 | Valeurs magiques | `ConsoleMenu.run`, l. 44 à 50 et 56 à 68 (`"0"` à `"6"`) | Le numéro d'une option est écrit à deux endroits : en ajouter une, comme l'export Excel, risque une incohérence | Énumération |
| R4 | Couplage fort, faible cohésion | `TaskManager.loadStorageLines`, l. 80 à 120, et ses méthodes d'aide, l. 122 à 145 | Le format du fichier est connu par `TaskManager` (lecture) et par `TaskStorage` (écriture) : un changement de format touche deux couches | Extract Class, Move Method |
| R5 | Chaînes répétées | `ConsoleMenu` : `"annuler"` 15 fois, `"Ajout annulé."` l. 119, 128 et 133, `"Corrigez la saisie…"` l. 123, 142, 192 et 311 | Changer le mot d'annulation ou un message oblige à modifier une dizaine de lignes | Constantes |
| R6 | Nombres magiques | `TaskListPrinter`, l. 26 (largeurs `4`, `8`, `10`, `9`) et l. 52 (`4 + 3 + … + 9`) | Les largeurs sont écrites deux fois : en changer une désaligne le tableau | Constantes |
| R7 | Code dupliqué | `Priority.fromLabel`, l. 27 à 34, et `Status.parse`, l. 20 à 27 | Une correction devrait être faite deux fois | Non réalisé (voir plus bas) |

## Refactorings réalisés

| ID | Issue | Pull request | Auteur | Commits |
|---|---|---|---|---|
| R1 | [#37](https://github.com/Reine966/TaskFlow/issues/37) | [#38](https://github.com/Reine966/TaskFlow/pull/38) | Kossi Koffi Isaac | 2 |
| R2 | [#39](https://github.com/Reine966/TaskFlow/issues/39) | [#42](https://github.com/Reine966/TaskFlow/pull/42) | Husunu Kodzovi Cadet Godwin | 2 |
| R3 | [#40](https://github.com/Reine966/TaskFlow/issues/40) | [#45](https://github.com/Reine966/TaskFlow/pull/45) | Koumi Mawulom Ida | 3 |
| R4 | [#36](https://github.com/Reine966/TaskFlow/issues/36) | [#44](https://github.com/Reine966/TaskFlow/pull/44) | Essi Wolanyo Yoxo | 4 |
| R5 | [#41](https://github.com/Reine966/TaskFlow/issues/41) | [#43](https://github.com/Reine966/TaskFlow/pull/43) | Kossi Koffi Isaac | 3 |
| R6 | [#46](https://github.com/Reine966/TaskFlow/issues/46) | [#47](https://github.com/Reine966/TaskFlow/pull/47) | Xavier Manuel Onana Onana | 1 |

### R2 – Extract Method dans `ConsoleMenu.run`

Avant :

```java
public void run() {
    while (true) {
        System.out.println();
        System.out.println("=== TaskFlow ===");
        System.out.println("0. Quitter");
        // … 6 autres lignes d'affichage
        String choice = scanner.nextLine().trim();
        if (choice.equals("1")) {
            addTask();
        } else if (choice.equals("2")) {
        // … 6 autres branches
    }
}
```

Après :

```java
public void run() {
    while (true) {
        printMenu();
        if (!scanner.hasNextLine()) {
            return;
        }
        String choice = scanner.nextLine().trim();
        if (!handleChoice(choice)) {
            return;
        }
    }
}
```

Ce que ça facilite : `run` se lit d'un coup d'œil, et l'affichage du menu et le traitement du choix peuvent évoluer séparément, ce qui a préparé R3.

### R3 – Énumération pour les options du menu

Avant :

```java
System.out.println("6. Sauvegarder");
// …
} else if (choice.equals("6")) {
    saveTasks();
```

Après :

```java
SAUVEGARDER("6", "Sauvegarder");   // MenuOption
// …
for (MenuOption option : MenuOption.values()) {
    System.out.println(option.getCode() + ". " + option.getLabel());
}
// …
case SAUVEGARDER -> saveTasks();
```

Ce que ça facilite : le code et le libellé d'une option sont définis une seule fois. L'option d'export Excel s'ajoutera par une ligne dans `MenuOption` et un `case`, sans risque de décalage entre le menu affiché et l'action.

### R4 – Extract Class : la lecture du fichier quitte `TaskManager`

Avant, dans `TaskManager` :

```java
public void loadStorageLines(Stream<String> lines) {
    // …
    String[] con = line.split("(?<!\\\\);", -1);
    if (con.length != FIELD_COUNT) { … }
    int id = parseId(con[0], lineNumber);
    // … validation de chaque champ, échappement \;, doublons
}
```

Après :

```java
// ConsoleMenu
this.taskManager.loadTasks(this.taskStorage.load());

// TaskStorage.load() : lit les lignes et les confie au parseur
Task task = TaskLineParser.parse(line, lineNumber);

// TaskManager : ne fait plus que ranger les tâches
public void loadTasks(List<Task> loadedTasks) { … }
```

Ce que ça facilite : tout le format du fichier se trouve dans la couche `storage` (`TaskStorage` et la nouvelle classe `TaskLineParser`). `TaskManager` ne connaît plus le fichier. Un changement de format ne touche plus qu'une couche, et la journalisation des erreurs de lecture pourra se faire à un seul endroit.

### R5 – Constantes pour les chaînes répétées

Avant :

```java
if (title.trim().equalsIgnoreCase("annuler")) {
    System.out.println("Ajout annulé.");
// …
System.out.println(e.getMessage() + " Corrigez la saisie ou tapez « annuler ».");
```

Après :

```java
private static final String CANCEL_WORD = "annuler";
private static final String FIX_OR_CANCEL = "Corrigez la saisie ou tapez « " + CANCEL_WORD + " ».";
private static final String ADD_CANCELLED = "Ajout annulé.";
// …
if (title.trim().equalsIgnoreCase(CANCEL_WORD)) {
    System.out.println(ADD_CANCELLED);
```

Ce que ça facilite : le mot d'annulation et les messages se changent à un seul endroit, sans risque d'en oublier un.

### R6 – Constantes pour les largeurs du tableau

Avant :

```java
String rowFormat = "%-4s | %-" + titleWidth + "s | %-8s | %-10s | %-9s%n";
// …
return "-".repeat(4 + 3 + titleWidth + 3 + 8 + 3 + 10 + 3 + 9);
```

Après :

```java
private static final int ID_WIDTH = 4;
private static final int PRIORITY_WIDTH = 8;
// …
int totalWidth = ID_WIDTH + titleWidth + PRIORITY_WIDTH + DUE_DATE_WIDTH + STATUS_WIDTH
        + COLUMN_SEPARATOR.length() * (COLUMN_COUNT - 1);
```

Ce que ça facilite : une largeur se change à un seul endroit, et le séparateur reste toujours aligné avec les colonnes.

### R1 – Rename

`con` est devenu `fields`, et `Status.parse` est devenu `Status.fromLabel`, comme `Priority.fromLabel`. Le code se lit sans deviner le rôle des variables, et les deux énumérations s'utilisent de la même façon.

## Odeur non traitée

R7 (code dupliqué entre `Priority.fromLabel` et `Status.fromLabel`) n'a pas été traitée faute de temps. La duplication est courte, et R1 a déjà aligné les noms des deux méthodes.
