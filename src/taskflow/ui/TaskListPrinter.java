package taskflow.ui;

import java.util.List;
import taskflow.model.Task;

/**
 * Affiche la liste des tâches dans la console (US-04).
 *
 * Chaque tâche occupe une ligne, avec des colonnes alignées :
 * identifiant, titre, priorité, échéance (ou « Aucune ») et statut.
 * La colonne Titre s'adapte au titre le plus long pour l'afficher au complet.
 */
public class TaskListPrinter {

    private static final String TITLE_HEADER = "Titre";
    private static final String EMPTY_MESSAGE = "Aucune tâche pour le moment.";
    private static final String NO_DUE_DATE = "Aucune";

    public void print(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println(EMPTY_MESSAGE);
            return;
        }

        int titleWidth = titleWidth(tasks);
        String rowFormat = "%-4s | %-" + titleWidth + "s | %-8s | %-10s | %-9s%n";

        System.out.printf(rowFormat, "ID", TITLE_HEADER, "Priorité", "Échéance", "Statut");
        System.out.println(separatorLine(titleWidth));

        for (Task task : tasks) {
            System.out.printf(rowFormat,
                    task.getId(),
                    task.getTitle(),
                    task.getPriority().getLabel(),
                    task.getDueDate() == null ? NO_DUE_DATE : task.getDueDate().toString(),
                    task.getStatus().getLabel());
        }

        System.out.println("Total : " + tasks.size() + " tâche(s).");
    }

    private int titleWidth(List<Task> tasks) {
        int width = TITLE_HEADER.length();
        for (Task task : tasks) {
            width = Math.max(width, task.getTitle().length());
        }
        return width;
    }

    private String separatorLine(int titleWidth) {
        return "-".repeat(4 + 3 + titleWidth + 3 + 8 + 3 + 10 + 3 + 9);
    }
}
