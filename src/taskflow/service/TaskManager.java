package taskflow.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import taskflow.model.Priority;
import taskflow.model.Status;
import taskflow.model.Task;

/**
 * Gère la liste des tâches et l'attribution des identifiants.
 */
public class TaskManager {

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

    public void loadStorageLines(Stream<String> lines) {
        int idMax = nextId - 1;
        for (String line : (Iterable<String>) lines::iterator) {
            String[] con = line.split("(?<!\\\\);", -1);

            int id = Integer.parseInt(con[0]);
            Priority priority = Priority.fromLabel(con[1]);
            LocalDate date = DueDateParser.parse(con[2]);
            Status status = Status.parse(con[3]);
            String title = con[4].replace("\\;", ";");

            idMax = Math.max(idMax, id);

            nextId = id;
            Task task = addTask(title, priority, date);
            task.setStatus(status);
        }

        nextId = idMax + 1;
    }
}
