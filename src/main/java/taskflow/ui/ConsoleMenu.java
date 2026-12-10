package taskflow.ui;

import java.io.Console;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import taskflow.config.AppConfig;
import taskflow.export.ExcelExporter;
import taskflow.model.Priority;
import taskflow.model.Status;
import taskflow.model.Task;
import taskflow.service.DueDateParser;
import taskflow.service.TaskManager;
import taskflow.service.TaskSummary;
import taskflow.storage.TaskStorage;

/**
 * Menu console : lit les choix de l'utilisateur et affiche les résultats.
 */
public class ConsoleMenu {

    // Le journal ne contient que des identifiants de tâches, jamais un titre ni une saisie de l'utilisateur.
    private static final Logger LOG = LoggerFactory.getLogger(ConsoleMenu.class);

    /** Mot que l'utilisateur tape pour abandonner une saisie en cours. */
    private static final String CANCEL_WORD = "annuler";
    /** Rappel affiché dans les invites de saisie. */
    private static final String CANCEL_HINT = "(ou « " + CANCEL_WORD + " »)";
    /** Consigne affichée après une saisie refusée. */
    private static final String FIX_OR_CANCEL = "Corrigez la saisie ou tapez « " + CANCEL_WORD + " ».";
    /** Confirmation affichée quand l'utilisateur abandonne l'ajout d'une tâche. */
    private static final String ADD_CANCELLED = "Ajout annulé.";
    /** Extension ajoutée au nom du fichier d'export s'il ne la contient pas déjà. */
    private static final String XLSX_EXTENSION = ".xlsx";

    private final TaskManager taskManager;
    private final TaskStorage taskStorage;
    private final AppConfig config;
    private final Scanner scanner;

    public ConsoleMenu(TaskManager taskManager, TaskStorage taskStorage, AppConfig config) {
        this.taskStorage = taskStorage;
        this.config = config;
        this.taskManager = taskManager;
        this.taskManager.loadTasks(this.taskStorage.load());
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
        MenuOption option = MenuOption.fromCode(choice);
        if (option == null) {
            LOG.warn("Choix de menu invalide refusé");
            System.out.println("Choix invalide : « " + choice + " ». Choisissez une option du menu.");
            return true;
        }
        switch (option) {
            case AJOUTER -> addTask();
            case AFFICHER -> new TaskListPrinter().print(taskManager.getTasks());
            case TERMINER -> markTaskDone();
            case MODIFIER_PRIORITE -> changeTaskPriority();
            case GERER_ECHEANCE -> manageDueDate();
            case SAUVEGARDER -> saveTasks();
            case EXPORTER -> exportTasks();
            case ENVOYER_RESUME -> sendSummary();
            case QUITTER -> {
                if (quit()) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Affiche le menu principal et l'invite de saisie du choix.
     */
    private void printMenu() {
        System.out.println();
        System.out.println("=== TaskFlow ===");
        for (MenuOption option : MenuOption.values()) {
            System.out.println(option.getCode() + ". " + option.getLabel());
        }
        System.out.print("Votre choix : ");
    }

    private boolean quit() {
        int size = taskManager.getTasks().size();
        if (size > 0) {
            System.out.println("Il existe " + size + " tâche(s).");
            System.out.print("Voulez-vous sauvegarder avant de quitter ? (O/N) : ");

            while (true) {
                if (!scanner.hasNextLine()) {
                    // Fin de la saisie sans réponse : on quitte sans sauvegarder, comme avec « N ».
                    System.out.println();
                    LOG.warn("Fin de saisie à la question de sauvegarde : arrêt sans sauvegarde");
                    break;
                }
                String choice = scanner.nextLine().trim();
                if (choice.equalsIgnoreCase("O")) {
                    saveTasks();
                    break;
                } else if (choice.equalsIgnoreCase("N")) {
                    break;
                } else {
                    LOG.warn("Réponse invalide refusée à la question de sauvegarde");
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
            LOG.info("Sauvegarde réussie : {} tâche(s) dans {}", taskManager.getTasks().size(), taskStorage.getFile());
            System.out.println("Sauvegarde réussie : " + taskManager.getTasks().size() + " tâche(s) enregistrée(s).");
        } catch (IOException e) {
            LOG.error("Échec de la sauvegarde dans {}", taskStorage.getFile(), e);
            System.out.println("Échec de la sauvegarde : impossible d'écrire dans " + taskStorage.getFile() + ".");
            System.out.println("Vérifiez que le fichier n'est pas en lecture seule ni ouvert dans un autre programme.");
            System.out.println("Vos tâches restent en mémoire : vous pouvez réessayer.");
        }
    }

    /**
     * Exporte les tâches dans un classeur Excel dont l'utilisateur choisit le nom.
     * Une liste vide ne crée aucun fichier ; un échec n'annonce jamais un export réussi.
     */
    private void exportTasks() {
        List<Task> tasks = taskManager.getTasks();
        if (tasks.isEmpty()) {
            LOG.info("Export non réalisé : aucune tâche à exporter");
            System.out.println("Aucune tâche à exporter : aucun fichier n'a été créé.");
            return;
        }
        System.out.print("Nom du fichier Excel (Entrée pour « " + ExcelExporter.DEFAULT_FILE_NAME + " ») "
                + CANCEL_HINT + " : ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase(CANCEL_WORD)) {
            System.out.println("Export annulé.");
            return;
        }
        String fileName = input.isEmpty() ? ExcelExporter.DEFAULT_FILE_NAME : input;
        if (!fileName.toLowerCase().endsWith(XLSX_EXTENSION)) {
            fileName += XLSX_EXTENSION;
        }
        try {
            // Le classeur est écrit dans le dossier taskflow.exports, sauf si le nom saisi contient un chemin absolu
            Path file = config.getExportsDirectory().resolve(fileName).normalize();
            new ExcelExporter().export(tasks, file);
            LOG.info("Export réussi : {} tâche(s) dans {}", tasks.size(), file);
            System.out.println("Export réussi : " + tasks.size() + " tâche(s) exportée(s) dans "
                    + file.toAbsolutePath() + ".");
        } catch (IOException | InvalidPathException e) {
            LOG.error("Échec de l'export dans {}", fileName, e);
            System.out.println("Échec de l'export : impossible d'écrire le fichier « " + fileName + " ».");
            System.out.println("Vérifiez que le dossier existe et que le fichier n'est pas ouvert dans Excel.");
            System.out.println("Aucun fichier n'a été exporté. Vos tâches restent en mémoire : vous pouvez réessayer.");
        }
    }

    /**
     * Envoie le résumé des tâches au service de rapports. L'envoi est simulé : aucun appel
     * réseau. La clé d'accès n'est jamais affichée en entier ni écrite dans le journal.
     */
    private void sendSummary() {
        TaskSummary summary = TaskSummary.of(taskManager.getTasks(), LocalDate.now());
        System.out.println("Résumé des tâches au " + summary.date() + " :");
        System.out.println("- " + Status.A_FAIRE.getLabel() + " : " + summary.todoCount());
        System.out.println("- " + Status.TERMINEE.getLabel() + " : " + summary.doneCount());
        System.out.println("- En retard : " + summary.overdueCount());
        System.out.println("Envoi au service de rapports : " + config.getReportsUrl());
        System.out.println("Clé d'accès : " + config.getMaskedReportsKey());
        System.out.println("Résumé envoyé (envoi simulé : aucun appel réseau).");
        LOG.info("Résumé envoyé au service de rapports : {} tâche(s), dont {} en retard",
                summary.total(), summary.overdueCount());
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
                LOG.warn("Titre vide refusé");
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
                LOG.info("Tâche {} ajoutée", task.getId());
                System.out.println("Tâche ajoutée avec l'identifiant " + task.getId() + " : " + task.getTitle()
                        + " (priorité " + task.getPriority().getLabel() + ", " + formatDueDate(task) + ")");
                return;
            } catch (IllegalArgumentException e) {
                LOG.warn("Tâche refusée : {}", e.getMessage());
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
            LOG.warn("Priorité invalide refusée");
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
                LOG.warn("Échéance invalide refusée");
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
            LOG.warn("Tâche {} déjà terminée : aucune modification", task.getId());
            System.out.println("La tâche " + task.getId() + " est déjà terminée.");
            return;
        }
        task.setStatus(Status.TERMINEE);
        LOG.info("Tâche {} marquée comme terminée", task.getId());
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
        LOG.info("Priorité de la tâche {} modifiée : {} -> {}", task.getId(), task.getPriority(), priority);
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
            LOG.warn("Choix invalide refusé dans le sous-menu de l'échéance");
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
            LOG.warn("Tâche {} sans échéance : rien à retirer", task.getId());
            System.out.println("La tâche " + task.getId() + " n'a pas d'échéance : rien à retirer.");
            return;
        }
        task.setDueDate(null);
        LOG.info("Échéance retirée de la tâche {}", task.getId());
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
                LOG.info("Échéance de la tâche {} : {} -> {}", task.getId(),
                        currentDueDate == null ? "aucune" : currentDueDate, dueDate);
                if (currentDueDate == null) {
                    System.out.println("Échéance " + dueDate + " attribuée à la tâche " + task.getId() + " : " + task.getTitle());
                } else {
                    System.out.println("Échéance de la tâche " + task.getId() + " modifiée : " + currentDueDate
                            + " remplacée par " + dueDate + " (" + task.getTitle() + ")");
                }
                return;
            } catch (IllegalArgumentException e) {
                LOG.warn("Échéance invalide refusée pour la tâche {}", task.getId());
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
            LOG.warn("Identifiant non numérique refusé");
            System.out.println("Identifiant invalide : « " + input + " ». Saisissez un nombre.");
            return null;
        }
        Task task = taskManager.findTask(id);
        if (task == null) {
            LOG.warn("Identifiant inconnu : {}", id);
            System.out.println("Aucune tâche avec l'identifiant " + id + ".");
        }
        return task;
    }

    private static String formatDueDate(Task task) {
        return task.getDueDate() == null ? "aucune échéance" : "échéance " + task.getDueDate();
    }
}
