package taskflow.storage;

import java.time.LocalDate;
import taskflow.model.Priority;
import taskflow.model.Status;
import taskflow.model.Task;
import taskflow.service.DueDateParser;

/**
 * Lit une ligne du fichier de données et vérifie chacun de ses champs.
 */
public final class TaskLineParser {

    private static final int FIELD_COUNT = 5;

    private TaskLineParser() {
    }

    /**
     * Convertit une ligne du fichier en tâche.
     *
     * @throws CorruptedDataException si la ligne est mal formée
     */
    public static Task parse(String line, int lineNumber) {
        String[] fields = line.split("(?<!\\\\);", -1);
        if (fields.length != FIELD_COUNT) {
            throw corruptedLine(lineNumber, FIELD_COUNT + " champs attendus, " + fields.length + " trouvé(s)");
        }
        int id = parseId(fields[0], lineNumber);
        Priority priority = Priority.fromLabel(fields[1]);
        if (priority == null) {
            throw corruptedLine(lineNumber, "priorité inconnue « " + fields[1] + " »");
        }
        LocalDate date = parseDueDate(fields[2], lineNumber);
        Status status = Status.fromLabel(fields[3]);
        if (status == null) {
            throw corruptedLine(lineNumber, "statut inconnu « " + fields[3] + " »");
        }
        String title = fields[4].replace("\\;", ";");
        if (title.isBlank()) {
            throw corruptedLine(lineNumber, "titre vide");
        }
        return new Task(id, title, priority, date, status);
    }

    private static int parseId(String text, int lineNumber) {
        int id;
        try {
            id = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw corruptedLine(lineNumber, "identifiant non numérique « " + text + " »");
        }
        if (id <= 0) {
            throw corruptedLine(lineNumber, "identifiant non positif « " + text + " »");
        }
        return id;
    }

    private static LocalDate parseDueDate(String text, int lineNumber) {
        try {
            return DueDateParser.parse(text);
        } catch (IllegalArgumentException e) {
            throw corruptedLine(lineNumber, "échéance invalide « " + text + " »");
        }
    }

    private static CorruptedDataException corruptedLine(int lineNumber, String reason) {
        return new CorruptedDataException("ligne " + lineNumber + " : " + reason + ".");
    }
}
