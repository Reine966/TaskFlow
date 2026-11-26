package taskflow.service;

import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import taskflow.model.Priority;
import taskflow.model.Status;
import taskflow.model.Task;
import taskflow.storage.CorruptedDataException;
import taskflow.storage.TaskLineParser;

/**
 * Gère la liste des tâches et l'attribution des identifiants.
 */
public class TaskManager {

    private static final int FIELD_COUNT = 5;

    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    /**
     * Crée une tâche avec les valeurs par défaut : priorité Normale,
     * aucune échéance et statut À faire.
     *
     * @throws IllegalArgumentException si le titre est vide
     */
    public Task addTask(String title) {
        return addTask(title, Priority.NORMALE);
    }

    /**
     * Crée une tâche avec la priorité choisie, aucune échéance et statut À faire.
     *
     * @throws IllegalArgumentException si le titre est vide
     */
    public Task addTask(String title, Priority priority) {
        return addTask(title, priority, null);
    }

    /**
     * Crée une tâche avec la priorité et l'échéance choisies, et le statut À faire.
     *
     * @param dueDate l'échéance, ou null si la tâche n'en a pas
     * @throws IllegalArgumentException si le titre est vide
     */
    public Task addTask(String title, Priority priority, LocalDate dueDate) {
        Task task = new Task(nextId, title, priority, dueDate, Status.A_FAIRE);
        tasks.add(task);
        nextId++;
        return task;
    }

    /**
     * Recherche une tâche par son identifiant.
     *
     * @return la tâche correspondante, ou null si aucune tâche n'a cet identifiant
     */
    public Task findTask(int id) {
        for (Task task : tasks) {
            if (task.getId() == id) {
                return task;
            }
        }
        return null;
    }

    public List<Task> getTasks() {
        return Collections.unmodifiableList(tasks);
    }

    /**
     * Charge les tâches à partir des lignes du fichier de données.
     *
     * @throws CorruptedDataException si une ligne est mal formée ou si la lecture échoue
     */
    public void loadStorageLines(Stream<String> lines) {
        int idMax = nextId - 1;
        int lineNumber = 0;
        try (lines) {
            for (String line : (Iterable<String>) lines::iterator) {
                lineNumber++;
                String[] fields = line.split("(?<!\\\\);", -1);
                if (fields.length != FIELD_COUNT) {
                    throw TaskLineParser.corruptedLine(lineNumber, FIELD_COUNT + " champs attendus, " + fields.length + " trouvé(s)");
                }

                int id = TaskLineParser.parseId(fields[0], lineNumber);
                Priority priority = Priority.fromLabel(fields[1]);
                if (priority == null) {
                    throw TaskLineParser.corruptedLine(lineNumber, "priorité inconnue « " + fields[1] + " »");
                }
                LocalDate date = TaskLineParser.parseDueDate(fields[2], lineNumber);
                Status status = Status.fromLabel(fields[3]);
                if (status == null) {
                    throw TaskLineParser.corruptedLine(lineNumber, "statut inconnu « " + fields[3] + " »");
                }
                String title = fields[4].replace("\\;", ";");
                if (title.isBlank()) {
                    throw TaskLineParser.corruptedLine(lineNumber, "titre vide");
                }
                if (findTask(id) != null) {
                    throw TaskLineParser.corruptedLine(lineNumber, "identifiant en double « " + id + " »");
                }

                idMax = Math.max(idMax, id);

                nextId = id;
                Task task = addTask(title, priority, date);
                task.setStatus(status);
            }
        } catch (UncheckedIOException e) {
            throw new CorruptedDataException("lecture impossible ou encodage invalide après la ligne " + lineNumber + ".", e);
        }

        nextId = idMax + 1;
    }
}
