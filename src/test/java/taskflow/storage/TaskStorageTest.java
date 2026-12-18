package taskflow.storage;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import taskflow.model.Priority;
import taskflow.model.Status;
import taskflow.model.Task;

class TaskStorageTest {

    // JUnit crée un dossier temporaire neuf pour chaque test, puis le supprime.
    @TempDir
    Path dossierTemporaire;

    private Path fichier;
    private TaskStorage stockage;

    @BeforeEach
    void preparerUnFichierDansLeDossierTemporaire() {
        fichier = dossierTemporaire.resolve("taskflow-data.csv");
        stockage = new TaskStorage(fichier);
    }

    @Test
    @DisplayName("Des tâches sauvegardées puis rechargées sont identiques aux tâches d'origine")
    void sauvegardePuisRechargementRedonneLesMemesTaches() throws IOException {
        // Arrange
        List<Task> taches = List.of(
                new Task(1, "Acheter pain; lait", Priority.ELEVEE, LocalDate.of(2026, 12, 15), Status.A_FAIRE),
                new Task(2, "Relire le chapitre 3", Priority.BASSE, null, Status.TERMINEE));

        // Act
        stockage.save(taches);
        List<Task> rechargees = new TaskStorage(fichier).load();

        // Assert
        assertEquals(taches.size(), rechargees.size());
        for (int i = 0; i < taches.size(); i++) {
            Task attendue = taches.get(i);
            Task obtenue = rechargees.get(i);
            assertAll("tâche " + attendue.getId(),
                    () -> assertEquals(attendue.getId(), obtenue.getId()),
                    () -> assertEquals(attendue.getTitle(), obtenue.getTitle()),
                    () -> assertEquals(attendue.getPriority(), obtenue.getPriority()),
                    () -> assertEquals(attendue.getDueDate(), obtenue.getDueDate()),
                    () -> assertEquals(attendue.getStatus(), obtenue.getStatus()));
        }
    }

    @Test
    @DisplayName("Un fichier de données absent donne une liste de tâches vide")
    void fichierAbsentDonneUneListeVide() {
        // Arrange : le fichier n'a jamais été créé

        // Act
        List<Task> taches = stockage.load();

        // Assert
        assertTrue(taches.isEmpty());
    }

    @Test
    @DisplayName("Une nouvelle sauvegarde remplace le contenu précédent et ne laisse pas de fichier temporaire")
    void sauvegardeRemplaceLeFichierSansLaisserDeFichierTemporaire() throws IOException {
        // Arrange
        stockage.save(List.of(
                new Task(1, "Ancienne tâche", Priority.NORMALE, null, Status.A_FAIRE),
                new Task(2, "Autre ancienne tâche", Priority.NORMALE, null, Status.A_FAIRE)));

        // Act
        stockage.save(List.of(new Task(5, "Nouvelle tâche", Priority.NORMALE, null, Status.A_FAIRE)));

        // Assert
        assertAll(
                () -> assertEquals(List.of("5;NORMALE;;A_FAIRE;Nouvelle tâche"),
                        Files.readAllLines(fichier, StandardCharsets.UTF_8)),
                () -> assertFalse(Files.exists(dossierTemporaire.resolve("taskflow-data.csv.tmp"))));
    }

    @Test
    @DisplayName("Un identifiant en double dans le fichier est refusé au chargement")
    void identifiantEnDoubleEstRefuse() throws IOException {
        // Arrange
        Files.write(fichier, List.of(
                "1;NORMALE;;A_FAIRE;Première tâche",
                "1;BASSE;;A_FAIRE;Même identifiant"), StandardCharsets.UTF_8);

        // Act
        CorruptedDataException erreur = assertThrows(CorruptedDataException.class, () -> stockage.load());

        // Assert
        assertTrue(erreur.getMessage().contains("ligne 2 : identifiant en double"), erreur.getMessage());
    }

    @Test
    @DisplayName("Une ligne mal formée bloque le chargement et indique son numéro")
    void ligneMalFormeeBloqueLeChargement() throws IOException {
        // Arrange
        Files.write(fichier, List.of(
                "1;NORMALE;;A_FAIRE;Tâche correcte",
                "2;NORMALE;;A_FAIRE;Tâche correcte",
                "3;NORMALE;pas-une-date;A_FAIRE;Tâche abîmée"), StandardCharsets.UTF_8);

        // Act
        CorruptedDataException erreur = assertThrows(CorruptedDataException.class, () -> stockage.load());

        // Assert
        assertTrue(erreur.getMessage().startsWith("ligne 3 : échéance invalide"), erreur.getMessage());
    }
}
