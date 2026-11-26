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

    // Largeurs des colonnes à largeur fixe (la colonne Titre est dynamique)
    private static final int ID_WIDTH = 4;
    private static final int PRIORITY_WIDTH = 8;
    private static final int DUE_DATE_WIDTH = 10;
    private static final int STATUS_WIDTH = 9;

    // Largeur du séparateur " | " entre deux colonnes
    private static final String COLUMN_SEPARATOR = " | ";

    private static final int COLUMN_COUNT = 5;

    public void print(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println(EMPTY_MESSAGE);
            return;
        }

        int titleWidth = titleWidth(tasks);
        String rowFormat = rowFormat(titleWidth);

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

    private String rowFormat(int titleWidth) {
        return "%-" + ID_WIDTH + "s"
                + COLUMN_SEPARATOR + "%-" + titleWidth + "s"
                + COLUMN_SEPARATOR + "%-" + PRIORITY_WIDTH + "s"
                + COLUMN_SEPARATOR + "%-" + DUE_DATE_WIDTH + "s"
                + COLUMN_SEPARATOR + "%-" + STATUS_WIDTH + "s%n";
    }

    private String separatorLine(int titleWidth) {
        int totalWidth = ID_WIDTH + titleWidth + PRIORITY_WIDTH + DUE_DATE_WIDTH + STATUS_WIDTH
                + COLUMN_SEPARATOR.length() * (COLUMN_COUNT - 1);
        return "-".repeat(totalWidth);
    }
}
