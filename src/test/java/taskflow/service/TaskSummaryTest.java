package taskflow.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import taskflow.model.Priority;
import taskflow.model.Status;
import taskflow.model.Task;

class TaskSummaryTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 18);

    private static Task tache(int id, LocalDate echeance, Status statut) {
        return new Task(id, "Tâche " + id, Priority.NORMALE, echeance, statut);
    }

    @Test
    @DisplayName("Le résumé d'une liste vide ne compte aucune tâche")
    void resumeDUneListeVideEstAZero() {
        // Act
        TaskSummary resume = TaskSummary.of(List.of(), AUJOURDHUI);

        // Assert
        assertAll(
                () -> assertEquals(AUJOURDHUI, resume.date()),
                () -> assertEquals(0, resume.todoCount()),
                () -> assertEquals(0, resume.doneCount()),
                () -> assertEquals(0, resume.overdueCount()),
                () -> assertEquals(0, resume.total()));
    }

    @Test
    @DisplayName("Le résumé compte les tâches À faire et Terminées, et leur total")
    void resumeCompteLesTachesParStatut() {
        // Arrange
        List<Task> taches = List.of(
                tache(1, null, Status.A_FAIRE),
                tache(2, null, Status.A_FAIRE),
                tache(3, null, Status.TERMINEE));

        // Act
        TaskSummary resume = TaskSummary.of(taches, AUJOURDHUI);

        // Assert
        assertAll(
                () -> assertEquals(2, resume.todoCount()),
                () -> assertEquals(1, resume.doneCount()),
                () -> assertEquals(3, resume.total()));
    }

    @Test
    @DisplayName("Le résumé ne compte en retard que les tâches non terminées à l'échéance passée")
    void resumeCompteSeulementLesTachesEnRetard() {
        // Arrange
        List<Task> taches = List.of(
                tache(1, AUJOURDHUI.minusDays(2), Status.A_FAIRE),   // en retard
                tache(2, AUJOURDHUI.minusDays(1), Status.A_FAIRE),   // en retard
                tache(3, AUJOURDHUI, Status.A_FAIRE),                // échéance aujourd'hui
                tache(4, AUJOURDHUI.minusDays(5), Status.TERMINEE),  // terminée
                tache(5, null, Status.A_FAIRE));                     // sans échéance

        // Act
        TaskSummary resume = TaskSummary.of(taches, AUJOURDHUI);

        // Assert
        assertAll(
                () -> assertEquals(2, resume.overdueCount()),
                () -> assertEquals(4, resume.todoCount()),
                () -> assertEquals(1, resume.doneCount()));
    }

    @Test
    @DisplayName("Le résumé dépend de la date donnée")
    void resumeDependDeLaDate() {
        // Arrange
        List<Task> taches = List.of(tache(1, AUJOURDHUI, Status.A_FAIRE));

        // Act
        TaskSummary aujourdhui = TaskSummary.of(taches, AUJOURDHUI);
        TaskSummary demain = TaskSummary.of(taches, AUJOURDHUI.plusDays(1));

        // Assert
        assertAll(
                () -> assertEquals(0, aujourdhui.overdueCount()),
                () -> assertEquals(1, demain.overdueCount()),
                () -> assertEquals(AUJOURDHUI.plusDays(1), demain.date()));
    }
}
