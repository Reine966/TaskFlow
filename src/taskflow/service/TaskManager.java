package taskflow.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
        Task task = new Task(nextId, title, Priority.NORMALE, null, Status.A_FAIRE);
        tasks.add(task);
        nextId++;
        return task;
    }

    public List<Task> getTasks() {
        return Collections.unmodifiableList(tasks);
    }
}