package taskflow.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StatusTest {

    @Test
    @DisplayName("Un libellé connu, quelle que soit la casse, donne le statut correspondant")
    void fromLabelReconnaitLeLibelleSansTenirCompteDeLaCasse() {
        // Arrange
        String libelle = "terminée";

        // Act
        Status statut = Status.fromLabel(libelle);

        // Assert
        assertEquals(Status.TERMINEE, statut);
    }

    @Test
    @DisplayName("Un libellé inconnu ne donne aucun statut")
    void fromLabelRetourneNullPourUnLibelleInconnu() {
        // Arrange
        String libelle = "En cours";

        // Act
        Status statut = Status.fromLabel(libelle);

        // Assert
        assertNull(statut);
    }
}
