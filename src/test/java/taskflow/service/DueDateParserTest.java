package taskflow.service;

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
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("DueDateParser - lecture et validation des échéances")
class DueDateParserTest {

    @Test
    @DisplayName("Une date valide au format AAAA-MM-JJ est convertie en LocalDate")
    void parse_dateValide_retourneLaDate() {
        // Arrange
        String saisie = "2026-11-15";

        // Act
        LocalDate resultat = DueDateParser.parse(saisie);

        // Assert
        assertEquals(LocalDate.of(2026, 11, 15), resultat);
    }

    @Test
    @DisplayName("Les espaces autour de la date sont ignorés")
    void parse_dateAvecEspaces_retourneLaDate() {
        // Arrange
        String saisie = "   2026-12-25  ";

        // Act
        LocalDate resultat = DueDateParser.parse(saisie);

        // Assert
        assertEquals(LocalDate.of(2026, 12, 25), resultat);
    }

    @ParameterizedTest(name = "saisie [{0}] -> aucune échéance")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    @DisplayName("Une saisie vide ou absente signifie qu'il n'y a pas d'échéance")
    void parse_saisieVide_retourneNull(String saisie) {
        // Arrange : la saisie est fournie par la source du test

        // Act
        LocalDate resultat = DueDateParser.parse(saisie);

        // Assert
        assertNull(resultat);
    }

    @ParameterizedTest(name = "saisie [{0}] refusée")
    @CsvSource({
            "15-11-2026",
            "2026/11/15",
            "2026-1-5",
            "2026-13-01",
            "2026-04-31",
            "demain"
    })
    @DisplayName("Un format incorrect ou une date impossible est refusé avec un message clair")
    void parse_saisieInvalide_lanceException(String saisie) {
        // Arrange : la saisie est fournie par la source du test

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DueDateParser.parse(saisie));

        // Assert
        assertAll(
                () -> assertTrue(exception.getMessage().contains(saisie),
                        "Le message doit rappeler la saisie refusée"),
                () -> assertTrue(exception.getMessage().contains("AAAA-MM-JJ"),
                        "Le message doit indiquer le format attendu"));
    }

    @Test
    @DisplayName("Fin février : le 28 est accepté, le 29 refusé en année normale et accepté en année bissextile")
    void parse_finFevrier_respecteLesAnneesBissextiles() {
        // Arrange
        String juste_avant = "2026-02-28";
        String juste_apres = "2026-02-29";
        String bissextile = "2028-02-29";

        // Act et Assert
        assertAll(
                () -> assertEquals(LocalDate.of(2026, 2, 28), DueDateParser.parse(juste_avant)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> DueDateParser.parse(juste_apres)),
                () -> assertEquals(LocalDate.of(2028, 2, 29), DueDateParser.parse(bissextile)));
    }
}
