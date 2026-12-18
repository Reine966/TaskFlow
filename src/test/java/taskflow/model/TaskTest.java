package taskflow.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TaskTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 18);

    private static Task tache(LocalDate echeance, Status statut) {
        return new Task(1, "Rendre le rapport", Priority.NORMALE, echeance, statut);
    }

    @Test
    @DisplayName("Une tâche à faire dont l'échéance est passée est en retard")
    void tacheAFaireAvecEcheancePasseeEstEnRetard() {
        // Arrange
        Task tache = tache(AUJOURDHUI.minusDays(1), Status.A_FAIRE);

        // Act
        boolean enRetard = tache.isOverdue(AUJOURDHUI);

        // Assert
        assertTrue(enRetard);
    }

    @Test
    @DisplayName("Une tâche dont l'échéance tombe aujourd'hui n'est pas encore en retard")
    void tacheAvecEcheanceAujourdhuiNEstPasEnRetard() {
        // Arrange
        Task tache = tache(AUJOURDHUI, Status.A_FAIRE);

        // Act
        boolean enRetard = tache.isOverdue(AUJOURDHUI);

        // Assert
        assertFalse(enRetard);
    }

    @Test
    @DisplayName("Une tâche dont l'échéance est à venir n'est pas en retard")
    void tacheAvecEcheanceAVenirNEstPasEnRetard() {
        // Arrange
        Task tache = tache(AUJOURDHUI.plusDays(3), Status.A_FAIRE);

        // Act
        boolean enRetard = tache.isOverdue(AUJOURDHUI);

        // Assert
        assertFalse(enRetard);
    }

    @Test
    @DisplayName("Une tâche terminée n'est jamais en retard, même avec une échéance passée")
    void tacheTermineeAvecEcheancePasseeNEstPasEnRetard() {
        // Arrange
        Task tache = tache(AUJOURDHUI.minusDays(10), Status.TERMINEE);

        // Act
        boolean enRetard = tache.isOverdue(AUJOURDHUI);

        // Assert
        assertFalse(enRetard);
    }

    @Test
    @DisplayName("Une tâche sans échéance n'est jamais en retard")
    void tacheSansEcheanceNEstPasEnRetard() {
        // Arrange
        Task tache = tache(null, Status.A_FAIRE);

        // Act
        boolean enRetard = tache.isOverdue(AUJOURDHUI);

        // Assert
        assertFalse(enRetard);
    }
}
