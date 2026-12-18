package taskflow.ui;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class MenuOptionTest {

    @ParameterizedTest(name = "le code {0} donne l''option {1}")
    @CsvSource({
            "0, QUITTER",
            "1, AJOUTER",
            "2, AFFICHER",
            "3, TERMINER",
            "4, MODIFIER_PRIORITE",
            "5, GERER_ECHEANCE",
            "6, SAUVEGARDER",
            "7, EXPORTER"
    })
    @DisplayName("Chaque code du menu donne l'option correspondante")
    void fromCodeRetrouveChaqueOption(String code, MenuOption attendue) {
        // Arrange : le code et l'option attendue sont fournis par @CsvSource

        // Act
        MenuOption option = MenuOption.fromCode(code);

        // Assert
        assertEquals(attendue, option);
    }

    @ParameterizedTest(name = "le code « {0} » ne donne aucune option")
    @ValueSource(strings = {"", "-1", "99", "a", " 1"})
    @DisplayName("Un code qui ne figure pas au menu ne donne aucune option")
    void fromCodeRetourneNullPourUnCodeInconnu(String code) {
        // Arrange : le code est fourni par @ValueSource

        // Act
        MenuOption option = MenuOption.fromCode(code);

        // Assert
        assertNull(option);
    }

    @Test
    @DisplayName("Un code absent (null) ne donne aucune option")
    void fromCodeRetourneNullPourUnCodeNull() {
        // Arrange
        String code = null;

        // Act
        MenuOption option = MenuOption.fromCode(code);

        // Assert
        assertNull(option);
    }

    @Test
    @DisplayName("Une option expose le code à saisir et le libellé affiché dans le menu")
    void optionExposeCodeEtLibelle() {
        // Arrange
        MenuOption option = MenuOption.EXPORTER;

        // Act
        String code = option.getCode();
        String libelle = option.getLabel();

        // Assert
        assertAll(
                () -> assertEquals("7", code),
                () -> assertEquals("Exporter vers Excel", libelle));
    }
}
