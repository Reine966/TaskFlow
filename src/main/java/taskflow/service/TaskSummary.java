package taskflow.service;

import java.time.LocalDate;
import java.util.List;
import taskflow.model.Status;
import taskflow.model.Task;

/**
 * Résumé des tâches envoyé au service de rapports : nombre de tâches par statut
 * et nombre de tâches en retard à une date donnée.
 *
 * @param date         la date du résumé
 * @param todoCount    le nombre de tâches À faire
 * @param doneCount    le nombre de tâches Terminées
 * @param overdueCount le nombre de tâches en retard à cette date
 */
public record TaskSummary(LocalDate date, int todoCount, int doneCount, int overdueCount) {

    /**
     * Calcule le résumé des tâches à la date donnée.
     *
     * @param tasks les tâches à résumer
     * @param today la date du jour, qui sert à repérer les tâches en retard
     */
    public static TaskSummary of(List<Task> tasks, LocalDate today) {
        int todoCount = 0;
        int doneCount = 0;
        int overdueCount = 0;
        for (Task task : tasks) {
            if (task.getStatus() == Status.TERMINEE) {
                doneCount++;
            } else {
                todoCount++;
            }
            if (task.isOverdue(today)) {
                overdueCount++;
            }
        }
        return new TaskSummary(today, todoCount, doneCount, overdueCount);
    }

    /** Le nombre total de tâches. */
    public int total() {
        return todoCount + doneCount;
    }
}
