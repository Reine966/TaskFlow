package taskflow.ui;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import taskflow.model.Priority;
import taskflow.model.Status;
import taskflow.model.Task;

class TaskListPrinterTest {

    private final PrintStream sortieOriginale = System.out;
    private ByteArrayOutputStream sortie;
    private TaskListPrinter printer;

    @BeforeEach
    void capturerLaSortie() {
        sortie = new ByteArrayOutputStream();
        System.setOut(new PrintStream(sortie, true, StandardCharsets.UTF_8));
        printer = new TaskListPrinter();
    }

    @AfterEach
    void restaurerLaSortie() {
        System.setOut(sortieOriginale);
    }

    private List<String> lignesAffichees() {
        return sortie.toString(StandardCharsets.UTF_8).lines().toList();
    }

    @Test
    @DisplayName("Une liste vide affiche seulement le message « Aucune tâche pour le moment. »")
    void listeVideAfficheLeMessage() {
        // Arrange
        List<Task> taches = List.of();

        // Act
        printer.print(taches);

        // Assert
        assertEquals(List.of("Aucune tâche pour le moment."), lignesAffichees());
    }

    @Test
    @DisplayName("Une liste de tâches affiche l'en-tête, le séparateur, une ligne par tâche et le total")
    void listeAfficheEnTeteLignesEtTotal() {
        // Arrange
        List<Task> taches = List.of(
                new Task(1, "Écrire le rapport", Priority.ELEVEE, LocalDate.of(2026, 12, 20), Status.A_FAIRE),
                new Task(2, "Relire", Priority.BASSE, null, Status.TERMINEE));

        // Act
        printer.print(taches);

        // Assert
        List<String> lignes = lignesAffichees();
        assertAll(
                () -> assertEquals(5, lignes.size()),
                () -> assertTrue(lignes.get(0).startsWith("ID   | Titre")),
                () -> assertTrue(lignes.get(1).matches("-+")),
                () -> assertTrue(lignes.get(2).contains("Écrire le rapport")),
                () -> assertTrue(lignes.get(2).contains("Élevée")),
                () -> assertTrue(lignes.get(2).contains("2026-12-20")),
                () -> assertTrue(lignes.get(2).contains("À faire")),
                () -> assertEquals("Total : 2 tâche(s).", lignes.get(4)));
    }

    @Test
    @DisplayName("Une tâche sans échéance affiche « Aucune » dans la colonne Échéance")
    void tacheSansEcheanceAfficheAucune() {
        // Arrange
        List<Task> taches = List.of(new Task(1, "Relire", Priority.NORMALE, null, Status.A_FAIRE));

        // Act
        printer.print(taches);

        // Assert
        String ligneTache = lignesAffichees().get(2);
        assertEquals("1    | Relire | Normale  | Aucune     | À faire  ", ligneTache);
    }

    @Test
    @DisplayName("La colonne Titre s'élargit au titre le plus long et le séparateur suit la même largeur")
    void colonneTitreSAdapteAuTitreLePlusLong() {
        // Arrange
        String titreLong = "Préparer la démonstration finale";
        List<Task> taches = List.of(
                new Task(1, "Court", Priority.BASSE, null, Status.A_FAIRE),
                new Task(2, titreLong, Priority.BASSE, null, Status.A_FAIRE));

        // Act
        printer.print(taches);

        // Assert
        List<String> lignes = lignesAffichees();
        assertAll(
                () -> assertEquals(lignes.get(0).length(), lignes.get(1).length()),
                () -> assertEquals(lignes.get(2).length(), lignes.get(3).length()),
                () -> assertTrue(lignes.get(3).contains(titreLong)),
                () -> assertTrue(lignes.get(2).contains("Court" + " ".repeat(titreLong.length() - "Court".length()) + " | ")));
    }
}
