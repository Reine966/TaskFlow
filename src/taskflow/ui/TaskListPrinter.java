package taskflow.ui;

import java.util.List;
import taskflow.model.Task;

/**
 * Affiche la liste des tâches dans la console (US-04).
 *
 * Chaque tâche occupe une ligne, avec des colonnes alignées :
 * identifiant, titre, priorité, échéance (ou « Aucune ») et statut.
 */
public class TaskListPrinter {

    private static final int TITLE_MAX_WIDTH = 35;
    private static final String ROW_FORMAT = "%-4s | %-" + TITLE_MAX_WIDTH + "s | %-8s | %-10s | %-9s%n";
    private static final String EMPTY_MESSAGE = "Aucune tâche pour le moment.";
    private static final String NO_DUE_DATE = "Aucune";

    public void print(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println(EMPTY_MESSAGE);
            return;
        }

        System.out.printf(ROW_FORMAT, "ID", "Titre", "Priorité", "Échéance", "Statut");
        System.out.println(separatorLine());

        for (Task task : tasks) {
            System.out.printf(ROW_FORMAT,
                    task.getId(),
                    shorten(task.getTitle()),
                    task.getPriority().getLabel(),
                    task.getDueDate() == null ? NO_DUE_DATE : task.getDueDate().toString(),
                    task.getStatus().getLabel());
        }

        System.out.println("Total : " + tasks.size() + " tâche(s).");
    }

    private String shorten(String title) {
        if (title.length() <= TITLE_MAX_WIDTH) {
            return title;
        }
        return title.substring(0, TITLE_MAX_WIDTH - 3) + "...";
    }

    private String separatorLine() {
        return "-".repeat(4 + 3 + TITLE_MAX_WIDTH + 3 + 8 + 3 + 10 + 3 + 9);
    }
}
