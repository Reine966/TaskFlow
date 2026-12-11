package taskflow.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import taskflow.model.Priority;
import taskflow.model.Status;
import taskflow.model.Task;

class TaskManagerTest {

    private TaskManager manager;

    @BeforeEach
    void creerUnGestionnaireVide() {
        manager = new TaskManager();
    }

    @Test
    @DisplayName("Une tâche ajoutée avec un titre seul reçoit les valeurs par défaut")
    void ajoutAvecTitreSeulDonneLesValeursParDefaut() {
        // Arrange
        String titre = "Préparer la réunion";

        // Act
        Task tache = manager.addTask(titre);

        // Assert
        assertAll(
                () -> assertEquals(1, tache.getId()),
                () -> assertEquals(titre, tache.getTitle()),
                () -> assertEquals(Priority.NORMALE, tache.getPriority()),
                () -> assertNull(tache.getDueDate()),
                () -> assertEquals(Status.A_FAIRE, tache.getStatus()));
    }

    @Test
    @DisplayName("Une tâche ajoutée conserve la priorité et l'échéance choisies")
    void ajoutConserveLaPrioriteEtLEcheance() {
        // Arrange
        LocalDate echeance = LocalDate.of(2026, 12, 15);

        // Act
        Task tache = manager.addTask("Rendre le rapport", Priority.ELEVEE, echeance);

        // Assert
        assertAll(
                () -> assertEquals(Priority.ELEVEE, tache.getPriority()),
                () -> assertEquals(echeance, tache.getDueDate()));
    }

    @Test
    @DisplayName("Les tâches ajoutées reçoivent des identifiants qui se suivent")
    void ajoutsSuccessifsDonnentDesIdentifiantsConsecutifs() {
        // Arrange
        manager.addTask("Première tâche");

        // Act
        Task deuxieme = manager.addTask("Deuxième tâche");

        // Assert
        assertEquals(2, deuxieme.getId());
    }

    @Test
    @DisplayName("Le titre d'une tâche ajoutée est débarrassé des espaces autour")
    void ajoutRetireLesEspacesAutourDuTitre() {
        // Arrange
        String titre = "   Appeler le client  ";

        // Act
        Task tache = manager.addTask(titre);

        // Assert
        assertEquals("Appeler le client", tache.getTitle());
    }

    @Test
    @DisplayName("Un titre fait seulement d'espaces est refusé et aucune tâche n'est ajoutée")
    void ajoutAvecTitreVideEstRefuse() {
        // Arrange
        String titreVide = "   ";

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> manager.addTask(titreVide));
        assertEquals(0, manager.getTasks().size());
    }

    @Test
    @DisplayName("La recherche d'un identifiant existant retourne la tâche")
    void rechercheDUnIdentifiantExistant() {
        // Arrange
        manager.addTask("Première tâche");
        Task cherchee = manager.addTask("Deuxième tâche");

        // Act
        Task trouvee = manager.findTask(2);

        // Assert
        assertSame(cherchee, trouvee);
    }

    @Test
    @DisplayName("La recherche d'un identifiant inconnu ne retourne aucune tâche")
    void rechercheDUnIdentifiantInconnu() {
        // Arrange
        manager.addTask("Seule tâche");

        // Act
        Task trouvee = manager.findTask(99);

        // Assert
        assertNull(trouvee);
    }

    @Test
    @DisplayName("Une tâche marquée comme terminée garde ce statut dans la liste")
    void changementDeStatutEstConserve() {
        // Arrange
        Task tache = manager.addTask("Tâche à terminer");

        // Act
        tache.setStatus(Status.TERMINEE);

        // Assert
        assertEquals(Status.TERMINEE, manager.findTask(tache.getId()).getStatus());
    }

    @Test
    @DisplayName("La priorité d'une tâche peut être modifiée")
    void changementDePrioriteEstConserve() {
        // Arrange
        Task tache = manager.addTask("Tâche à prioriser");

        // Act
        tache.setPriority(Priority.BASSE);

        // Assert
        assertEquals(Priority.BASSE, manager.findTask(tache.getId()).getPriority());
    }

    @Test
    @DisplayName("L'échéance d'une tâche peut être modifiée puis retirée")
    void echeancePeutEtreModifieePuisRetiree() {
        // Arrange
        Task tache = manager.addTask("Tâche datée", Priority.NORMALE, LocalDate.of(2026, 12, 1));
        LocalDate nouvelleEcheance = LocalDate.of(2026, 12, 20);

        // Act
        tache.setDueDate(nouvelleEcheance);
        LocalDate apresModification = tache.getDueDate();
        tache.setDueDate(null);

        // Assert
        assertAll(
                () -> assertEquals(nouvelleEcheance, apresModification),
                () -> assertNull(tache.getDueDate()));
    }

    @Test
    @DisplayName("Après un chargement, la tâche suivante reçoit le plus grand identifiant chargé plus 1")
    void chargementFixeLeProchainIdentifiant() {
        // Arrange
        List<Task> chargees = List.of(
                new Task(7, "Tâche sept", Priority.NORMALE, null, Status.A_FAIRE),
                new Task(3, "Tâche trois", Priority.BASSE, null, Status.TERMINEE));

        // Act
        manager.loadTasks(chargees);
        Task nouvelle = manager.addTask("Nouvelle tâche");

        // Assert
        assertAll(
                () -> assertEquals(3, manager.getTasks().size()),
                () -> assertEquals(8, nouvelle.getId()));
    }

    @Test
    @DisplayName("La liste retournée ne peut pas être modifiée de l'extérieur")
    void listeDesTachesEstEnLectureSeule() {
        // Arrange
        manager.addTask("Tâche protégée");
        List<Task> taches = manager.getTasks();

        // Act + Assert
        assertThrows(UnsupportedOperationException.class, () -> taches.clear());
    }
}
