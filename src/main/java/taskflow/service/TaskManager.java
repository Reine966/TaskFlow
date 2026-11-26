package taskflow.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import taskflow.model.Priority;
import taskflow.model.Status;
import taskflow.model.Task;

/**
 * Gère la liste des tâches et l'attribution des identifiants.
 */
public class TaskManager {

    private static final Logger LOG = LoggerFactory.getLogger(TaskManager.class);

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
     * Ajoute les tâches lues dans le fichier. La prochaine tâche créée reçoit
     * le plus grand identifiant chargé plus 1.
     */
    public void loadTasks(List<Task> loadedTasks) {
        int idMax = nextId - 1;
        for (Task task : loadedTasks) {
            idMax = Math.max(idMax, task.getId());
            tasks.add(task);
        }
        nextId = idMax + 1;
        LOG.info("{} tâche(s) chargée(s), prochain identifiant : {}", loadedTasks.size(), nextId);
    }
}
