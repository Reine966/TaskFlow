package taskflow.storage;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import taskflow.model.Priority;
import taskflow.model.Status;
import taskflow.model.Task;

class TaskLineParserTest {

    @Test
    @DisplayName("Une ligne complète et valide donne la tâche correspondante")
    void ligneValideDonneLaTache() {
        // Arrange
        String ligne = "4;ELEVEE;2026-12-15;TERMINEE;Rendre le rapport";

        // Act
        Task tache = TaskLineParser.parse(ligne, 1);

        // Assert
        assertAll(
                () -> assertEquals(4, tache.getId()),
                () -> assertEquals(Priority.ELEVEE, tache.getPriority()),
                () -> assertEquals(LocalDate.of(2026, 12, 15), tache.getDueDate()),
                () -> assertEquals(Status.TERMINEE, tache.getStatus()),
                () -> assertEquals("Rendre le rapport", tache.getTitle()));
    }

    @Test
    @DisplayName("Une ligne dont l'échéance est vide donne une tâche sans échéance")
    void echeanceVideDonneUneTacheSansEcheance() {
        // Arrange
        String ligne = "1;NORMALE;;A_FAIRE;Sans date";

        // Act
        Task tache = TaskLineParser.parse(ligne, 1);

        // Assert
        assertNull(tache.getDueDate());
    }

    @Test
    @DisplayName("Un point-virgule échappé dans le titre est rendu tel quel")
    void pointVirguleEchappeDansLeTitre() {
        // Arrange
        String ligne = "2;BASSE;;A_FAIRE;Acheter pain\\; lait";

        // Act
        Task tache = TaskLineParser.parse(ligne, 1);

        // Assert
        assertEquals("Acheter pain; lait", tache.getTitle());
    }

    @ParameterizedTest(name = "{1} : « {0} »")
    @DisplayName("Une ligne mal formée est refusée avec son numéro de ligne")
    @CsvSource(delimiter = '|', value = {
        "x;NORMALE;;A_FAIRE;Titre        | identifiant non numérique",
        "1;URGENTE;;A_FAIRE;Titre        | priorité inconnue",
        "1;NORMALE;2026-02-30;A_FAIRE;Titre | échéance invalide",
        "1;NORMALE;;EN_COURS;Titre       | statut inconnu",
        "1;NORMALE;;A_FAIRE;   | titre vide"
    })
    void ligneMalFormeeEstRefusee(String ligne, String raison) {
        // Arrange
        int numeroDeLigne = 4;

        // Act
        CorruptedDataException erreur = assertThrows(CorruptedDataException.class,
                () -> TaskLineParser.parse(ligne, numeroDeLigne));

        // Assert
        assertAll(
                () -> assertTrue(erreur.getMessage().startsWith("ligne 4 : "), erreur.getMessage()),
                () -> assertTrue(erreur.getMessage().contains(raison), erreur.getMessage()));
    }

    // Valeurs limites de la règle « l'identifiant est un entier strictement positif » : 0, 1 et 2.

    @Test
    @DisplayName("Limite de l'identifiant : 0, juste avant la limite, est refusé")
    void identifiantZeroEstRefuse() {
        // Arrange
        String ligne = "0;NORMALE;;A_FAIRE;Titre";

        // Act + Assert
        assertThrows(CorruptedDataException.class, () -> TaskLineParser.parse(ligne, 1));
    }

    @Test
    @DisplayName("Limite de l'identifiant : 1, sur la limite, est accepté")
    void identifiantUnEstAccepte() {
        // Arrange
        String ligne = "1;NORMALE;;A_FAIRE;Titre";

        // Act
        Task tache = TaskLineParser.parse(ligne, 1);

        // Assert
        assertEquals(1, tache.getId());
    }

    @Test
    @DisplayName("Limite de l'identifiant : 2, juste après la limite, est accepté")
    void identifiantDeuxEstAccepte() {
        // Arrange
        String ligne = "2;NORMALE;;A_FAIRE;Titre";

        // Act
        Task tache = TaskLineParser.parse(ligne, 1);

        // Assert
        assertEquals(2, tache.getId());
    }

    // Valeurs limites de la règle « une ligne contient exactement 5 champs » : 4, 5 et 6.

    @Test
    @DisplayName("Limite du nombre de champs : 4 champs, juste avant la limite, sont refusés")
    void quatreChampsSontRefuses() {
        // Arrange
        String ligne = "1;NORMALE;;A_FAIRE";

        // Act
        CorruptedDataException erreur = assertThrows(CorruptedDataException.class,
                () -> TaskLineParser.parse(ligne, 1));

        // Assert
        assertTrue(erreur.getMessage().contains("4 trouvé(s)"), erreur.getMessage());
    }

    @Test
    @DisplayName("Limite du nombre de champs : 5 champs, sur la limite, sont acceptés")
    void cinqChampsSontAcceptes() {
        // Arrange
        String ligne = "1;NORMALE;;A_FAIRE;Titre";

        // Act
        Task tache = TaskLineParser.parse(ligne, 1);

        // Assert
        assertEquals("Titre", tache.getTitle());
    }

    @Test
    @DisplayName("Limite du nombre de champs : 6 champs (point-virgule non échappé), juste après la limite, sont refusés")
    void sixChampsSontRefuses() {
        // Arrange
        String ligne = "1;NORMALE;;A_FAIRE;Acheter pain;lait";

        // Act
        CorruptedDataException erreur = assertThrows(CorruptedDataException.class,
                () -> TaskLineParser.parse(ligne, 1));

        // Assert
        assertTrue(erreur.getMessage().contains("6 trouvé(s)"), erreur.getMessage());
    }
}
