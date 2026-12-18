package taskflow.model;

import java.time.LocalDate;

/**
 * Une tâche gérée par TaskFlow.
 */
public class Task {

    private final int id;
    private final String title;
    private Priority priority;
    private LocalDate dueDate; // null si la tâche n'a pas d'échéance
    private Status status;

    public Task(int id, String title, Priority priority, LocalDate dueDate, Status status) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire.");
        }
        this.id = id;
        this.title = title.trim();
        this.priority = priority;
        this.dueDate = dueDate;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    /**
     * Indique si la tâche est en retard à la date donnée : elle a une échéance
     * antérieure à cette date et elle n'est pas terminée. Une tâche dont
     * l'échéance tombe ce jour-là n'est pas encore en retard.
     *
     * @param today la date du jour
     */
    public boolean isOverdue(LocalDate today) {
        return dueDate != null && status != Status.TERMINEE && dueDate.isBefore(today);
    }
}