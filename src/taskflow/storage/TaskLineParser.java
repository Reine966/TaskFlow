package taskflow.storage;

import java.time.LocalDate;
import taskflow.service.DueDateParser;

/**
 * Lit une ligne du fichier de données et vérifie chacun de ses champs.
 */
public final class TaskLineParser {

    private TaskLineParser() {
    }

    public static int parseId(String text, int lineNumber) {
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

    public static LocalDate parseDueDate(String text, int lineNumber) {
        try {
            return DueDateParser.parse(text);
        } catch (IllegalArgumentException e) {
            throw corruptedLine(lineNumber, "échéance invalide « " + text + " »");
        }
    }

    public static CorruptedDataException corruptedLine(int lineNumber, String reason) {
        return new CorruptedDataException("ligne " + lineNumber + " : " + reason + ".");
    }
}
