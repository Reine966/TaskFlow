package taskflow.ui;

import java.io.Console;
import java.nio.charset.Charset;
import java.util.Scanner;
import taskflow.model.Task;
import taskflow.service.TaskManager;

/**
 * Menu console : lit les choix de l'utilisateur et affiche les résultats.
 */
public class ConsoleMenu {

    private final TaskManager taskManager;
    private final Scanner scanner;

    public ConsoleMenu(TaskManager taskManager) {
        this.taskManager = taskManager;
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
            System.out.println();
            System.out.println("=== TaskFlow ===");
            System.out.println("1. Ajouter une tâche");
            System.out.println("2. Afficher les tâches");
            System.out.print("Votre choix : ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String choice = scanner.nextLine().trim();
            if (choice.equals("1")) {
                addTask();
            } else if (choice.equals("2")) {
                new TaskListPrinter().print(taskManager.getTasks());
            }
        }
    }

    private void addTask() {
        while (true) {
            System.out.print("Titre (ou « annuler ») : ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String title = scanner.nextLine();
            if (title.trim().equalsIgnoreCase("annuler")) {
                System.out.println("Ajout annulé.");
                return;
            }
            try {
                Task task = taskManager.addTask(title);
                System.out.println("Tâche ajoutée avec l'identifiant " + task.getId() + " : " + task.getTitle());
                return;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + " Corrigez la saisie ou tapez « annuler ».");
            }
        }
    }
}