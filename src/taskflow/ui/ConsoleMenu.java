package taskflow.ui;

import java.io.Console;
import java.io.IOException;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Scanner;
import taskflow.model.Priority;
import taskflow.model.Status;
import taskflow.model.Task;
import taskflow.service.DueDateParser;
import taskflow.service.TaskManager;
import taskflow.storage.TaskStorage;

/**
 * Menu console : lit les choix de l'utilisateur et affiche les résultats.
 */
public class ConsoleMenu {

    /** Mot que l'utilisateur tape pour abandonner une saisie en cours. */
    private static final String CANCEL_WORD = "annuler";
    /** Rappel affiché dans les invites de saisie. */
    private static final String CANCEL_HINT = "(ou « " + CANCEL_WORD + " »)";
    /** Consigne affichée après une saisie refusée. */
    private static final String FIX_OR_CANCEL = "Corrigez la saisie ou tapez « " + CANCEL_WORD + " ».";
    /** Confirmation affichée quand l'utilisateur abandonne l'ajout d'une tâche. */
    private static final String ADD_CANCELLED = "Ajout annulé.";

    private final TaskManager taskManager;
    private final TaskStorage taskStorage;
    private final Scanner scanner;

    public ConsoleMenu(TaskManager taskManager, TaskStorage taskStorage) {
        this.taskStorage = taskStorage;
        this.taskManager = taskManager;
        this.taskManager.loadStorageLines(this.taskStorage.getLines());
        this.scanner = new Scanner(System.in, inputCharset());
    }

    /**
     * Utilise l'encodage du terminal pour lire correctement les accents sous Windows.
     */
    private static Charset inputCharset() {
        Console console = System.console();
        return console != null ? console.charset() : Charset.defaultCharset();
    }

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

    /**
     * Exécute l'option du menu correspondant au choix saisi.
     *
     * @param choice le choix saisi, sans espaces autour
     * @return false si l'utilisateur quitte l'application, true sinon
     */
    private boolean handleChoice(String choice) {
        if (choice.equals("1")) {
            addTask();
        } else if (choice.equals("2")) {
            new TaskListPrinter().print(taskManager.getTasks());
        } else if (choice.equals("3")) {
            markTaskDone();
        } else if (choice.equals("4")) {
            changeTaskPriority();
        } else if (choice.equals("5")) {
            manageDueDate();
        } else if (choice.equals("6")) {
            saveTasks();
        } else if (choice.equals("0")) {
            if (quit()) {
                return false;
            }
        } else {
            System.out.println("Choix invalide : « " + choice + " ». Choisissez une option du menu.");
        }
        return true;
    }

    /**
     * Affiche le menu principal et l'invite de saisie du choix.
     */
    private void printMenu() {
        System.out.println();
        System.out.println("=== TaskFlow ===");
        System.out.println("0. Quitter");
        System.out.println("1. Ajouter une tâche");
        System.out.println("2. Afficher les tâches");
        System.out.println("3. Marquer une tâche comme terminée");
        System.out.println("4. Modifier la priorité d'une tâche");
        System.out.println("5. Gérer l'échéance d'une tâche");
        System.out.println("6. Sauvegarder");
        System.out.print("Votre choix : ");
    }

    private boolean quit() {
        int size = taskManager.getTasks().size();
        if (size > 0) {
            System.out.println("Il existe " + size + " tâche(s).");
            System.out.print("Voulez-vous sauvegarder avant de quitter ? (O/N) : ");

            while (true) {
                String choice = scanner.nextLine().trim();
                if (choice.equalsIgnoreCase("O")) {
                    saveTasks();
                    break;
                } else if (choice.equalsIgnoreCase("N")) {
                    break;
                } else {
                    System.out.print("Choix invalide : « " + choice + " ». Répondez O ou N : ");
                }
            }
        }
        System.out.println("Au revoir!");
        return true;
    }

    private void saveTasks() {
        try {
            taskStorage.save(taskManager.getTasks());
            System.out.println("Sauvegarde réussie : " + taskManager.getTasks().size() + " tâche(s) enregistrée(s).");
        } catch (IOException e) {
            System.out.println("Échec de la sauvegarde : impossible d'écrire dans " + taskStorage.getFile() + ".");
            System.out.println("Vérifiez que le fichier n'est pas en lecture seule ni ouvert dans un autre programme.");
            System.out.println("Vos tâches restent en mémoire : vous pouvez réessayer.");
        }
    }

    private void addTask() {
        while (true) {
            System.out.print("Titre " + CANCEL_HINT + " : ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String title = scanner.nextLine();
            if (title.trim().equalsIgnoreCase(CANCEL_WORD)) {
                System.out.println(ADD_CANCELLED);
                return;
            }
            if (title.isBlank()) {
                System.out.println("Le titre est obligatoire. " + FIX_OR_CANCEL);
                continue;
            }
            Priority priority = readPriority(Priority.NORMALE);
            if (priority == null) {
                System.out.println(ADD_CANCELLED);
                return;
            }
            Optional<LocalDate> dueDate = readDueDate();
            if (dueDate == null) {
                System.out.println(ADD_CANCELLED);
                return;
            }
            try {
                Task task = taskManager.addTask(title, priority, dueDate.orElse(null));
                System.out.println("Tâche ajoutée avec l'identifiant " + task.getId() + " : " + task.getTitle()
                        + " (priorité " + task.getPriority().getLabel() + ", " + formatDueDate(task) + ")");
                return;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + " " + FIX_OR_CANCEL);
            }
        }
    }

    /**
     * Demande la priorité de la tâche. Une saisie vide donne la priorité par défaut.
     *
     * @param defaultPriority la priorité utilisée si la saisie est vide
     * @return la priorité choisie, ou null si l'utilisateur annule
     */
    private Priority readPriority(Priority defaultPriority) {
        while (true) {
            System.out.print("Priorité (Basse, Normale, Élevée) [" + defaultPriority.getLabel() + "] " + CANCEL_HINT + " : ");
            if (!scanner.hasNextLine()) {
                return null;
            }
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return defaultPriority;
            }
            if (input.equalsIgnoreCase(CANCEL_WORD)) {
                return null;
            }
            Priority priority = Priority.fromLabel(input);
            if (priority != null) {
                return priority;
            }
            System.out.println("Priorité invalide : « " + input + " ». Choisissez Basse, Normale ou Élevée, ou tapez « " + CANCEL_WORD + " ».");
        }
    }

    /**
     * Demande l'échéance de la tâche. Une saisie vide signifie « aucune échéance ».
     *
     * @return la date choisie, Optional.empty() si aucune échéance, ou null si l'utilisateur annule
     */
    private Optional<LocalDate> readDueDate() {
        while (true) {
            System.out.print("Échéance (AAAA-MM-JJ) [aucune] " + CANCEL_HINT + " : ");
            if (!scanner.hasNextLine()) {
                return null;
            }
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase(CANCEL_WORD)) {
                return null;
            }
            try {
                return Optional.ofNullable(DueDateParser.parse(input));
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + " " + FIX_OR_CANCEL);
            }
        }
    }

    /**
     * Passe au statut Terminée la tâche dont l'identifiant est saisi.
     * Un identifiant invalide ou inconnu, ou une tâche déjà terminée, ne modifie rien.
     */
    private void markTaskDone() {
        Task task = readExistingTask();
        if (task == null) {
            return;
        }
        if (task.getStatus() == Status.TERMINEE) {
            System.out.println("La tâche " + task.getId() + " est déjà terminée.");
            return;
        }
        task.setStatus(Status.TERMINEE);
        System.out.println("Tâche " + task.getId() + " marquée comme terminée : " + task.getTitle());
    }

    /**
     * Modifie la priorité de la tâche dont l'identifiant est saisi.
     * Un identifiant invalide ou inconnu, une saisie vide ou une annulation ne modifie rien.
     */
    private void changeTaskPriority() {
        Task task = readExistingTask();
        if (task == null) {
            return;
        }
        System.out.println("Priorité actuelle : " + task.getPriority().getLabel());
        Priority priority = readPriority(task.getPriority());
        if (priority == null) {
            System.out.println("Modification annulée. La priorité reste " + task.getPriority().getLabel() + ".");
            return;
        }
        if (priority == task.getPriority()) {
            System.out.println("La priorité reste " + priority.getLabel() + ".");
            return;
        }
        task.setPriority(priority);
        System.out.println("Priorité de la tâche " + task.getId() + " modifiée : " + priority.getLabel());
    }

    /**
     * Sous-menu de gestion de l'échéance d'une tâche.
     */
    private void manageDueDate() {
        System.out.println("1. Attribuer ou modifier l'échéance");
        System.out.println("2. Retirer l'échéance");
        System.out.print("Votre choix " + CANCEL_HINT + " : ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String choice = scanner.nextLine().trim();
        if (choice.equals("1")) {
            assignDueDate();
        } else if (choice.equals("2")) {
            removeDueDate();
        } else if (!choice.equalsIgnoreCase(CANCEL_WORD)) {
            System.out.println("Choix invalide : « " + choice + " ». Aucune modification.");
        }
    }

    /**
     * Retire l'échéance de la tâche dont l'identifiant est saisi.
     * Un identifiant invalide ou inconnu, ou une tâche sans échéance, ne modifie rien.
     */
    private void removeDueDate() {
        Task task = readExistingTask();
        if (task == null) {
            return;
        }
        LocalDate dueDate = task.getDueDate();
        if (dueDate == null) {
            System.out.println("La tâche " + task.getId() + " n'a pas d'échéance : rien à retirer.");
            return;
        }
        task.setDueDate(null);
        System.out.println("Échéance " + dueDate + " retirée de la tâche " + task.getId() + " : " + task.getTitle());
    }

    /**
     * Attribue une échéance à une tâche qui n'en a pas, ou remplace son échéance actuelle.
     * Une date invalide est refusée et l'échéance actuelle reste inchangée.
     */
    private void assignDueDate() {
        Task task = readExistingTask();
        if (task == null) {
            return;
        }
        LocalDate currentDueDate = task.getDueDate();
        if (currentDueDate != null) {
            System.out.println("Échéance actuelle de la tâche " + task.getId() + " : " + currentDueDate);
        }
        while (true) {
            System.out.print((currentDueDate == null ? "Échéance à attribuer" : "Nouvelle échéance")
                    + " (AAAA-MM-JJ) " + CANCEL_HINT + " : ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String input = scanner.nextLine().trim();
            if (input.isEmpty() || input.equalsIgnoreCase(CANCEL_WORD)) {
                System.out.println("Aucune modification : la tâche " + task.getId()
                        + (currentDueDate == null ? " reste sans échéance." : " garde l'échéance " + currentDueDate + "."));
                return;
            }
            try {
                LocalDate dueDate = DueDateParser.parse(input);
                task.setDueDate(dueDate);
                if (currentDueDate == null) {
                    System.out.println("Échéance " + dueDate + " attribuée à la tâche " + task.getId() + " : " + task.getTitle());
                } else {
                    System.out.println("Échéance de la tâche " + task.getId() + " modifiée : " + currentDueDate
                            + " remplacée par " + dueDate + " (" + task.getTitle() + ")");
                }
                return;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + " " + FIX_OR_CANCEL);
            }
        }
    }

    /**
     * Demande l'identifiant d'une tâche et la recherche.
     * Affiche un message si la saisie n'est pas un nombre ou si l'identifiant est inconnu.
     *
     * @return la tâche trouvée, ou null si elle n'existe pas
     */
    private Task readExistingTask() {
        System.out.print("Identifiant de la tâche : ");
        if (!scanner.hasNextLine()) {
            return null;
        }
        String input = scanner.nextLine().trim();
        int id;
        try {
            id = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Identifiant invalide : « " + input + " ». Saisissez un nombre.");
            return null;
        }
        Task task = taskManager.findTask(id);
        if (task == null) {
            System.out.println("Aucune tâche avec l'identifiant " + id + ".");
        }
        return task;
    }

    private static String formatDueDate(Task task) {
        return task.getDueDate() == null ? "aucune échéance" : "échéance " + task.getDueDate();
    }
}
