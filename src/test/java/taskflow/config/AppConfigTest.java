package taskflow.config;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Les variables d'environnement et les paramètres -D sont simulés par des Map :
 * aucun test ne lit ni ne modifie la configuration réelle du poste.
 * La clé utilisée ici est une valeur fictive, propre aux tests.
 */
class AppConfigTest {

    private static final String CLE_FICTIVE = "fictive123";

    private Map<String, String> variables;
    private Map<String, String> parametresD;

    @BeforeEach
    void preparerUneConfigurationMinimale() {
        variables = new HashMap<>();
        variables.put("RAPPORTS_CLE", CLE_FICTIVE);
        parametresD = new HashMap<>();
    }

    @Test
    @DisplayName("Sans APP_ENV, l'environnement dev est choisi avec les valeurs du fichier de base")
    void environnementParDefautEstDev() {
        // Arrange : seule la clé est définie

        // Act
        AppConfig config = AppConfig.load(variables, parametresD);

        // Assert
        assertAll(
                () -> assertEquals("dev", config.getEnvironment()),
                () -> assertEquals(Path.of("taskflow-data.csv"), config.getDataFile()),
                () -> assertEquals(Path.of("."), config.getExportsDirectory()),
                () -> assertEquals("http://localhost:8080/rapports", config.getReportsUrl()));
    }

    @Test
    @DisplayName("Le fichier de l'environnement test remplace l'adresse du fichier de base")
    void fichierDEnvironnementRemplaceLaBase() {
        // Arrange
        variables.put("APP_ENV", "test");

        // Act
        AppConfig config = AppConfig.load(variables, parametresD);

        // Assert
        assertAll(
                () -> assertEquals("test", config.getEnvironment()),
                () -> assertEquals("https://rapports-test.example.com/api", config.getReportsUrl()),
                () -> assertEquals(Path.of("taskflow-data.csv"), config.getDataFile()));
    }

    @Test
    @DisplayName("Une variable d'environnement l'emporte sur le fichier de l'environnement")
    void variableDEnvironnementLEmporteSurLeFichier() {
        // Arrange
        variables.put("APP_ENV", "prod");
        variables.put("RAPPORTS_URL", "https://variable.example.com");
        variables.put("TASKFLOW_DONNEES", "/donnees/taches.csv");

        // Act
        AppConfig config = AppConfig.load(variables, parametresD);

        // Assert
        assertAll(
                () -> assertEquals("https://variable.example.com", config.getReportsUrl()),
                () -> assertEquals(Path.of("/donnees/taches.csv"), config.getDataFile()));
    }

    @Test
    @DisplayName("Un paramètre -D l'emporte sur la variable d'environnement et sur les fichiers")
    void parametreDLEmporteSurTout() {
        // Arrange
        variables.put("APP_ENV", "prod");
        variables.put("RAPPORTS_URL", "https://variable.example.com");
        parametresD.put("rapports.url", "https://parametre.example.com");

        // Act
        AppConfig config = AppConfig.load(variables, parametresD);

        // Assert
        assertEquals("https://parametre.example.com", config.getReportsUrl());
    }

    @Test
    @DisplayName("Une clé rapports.cle absente arrête le démarrage en nommant RAPPORTS_CLE")
    void cleAbsenteEstRefusee() {
        // Arrange
        variables.remove("RAPPORTS_CLE");

        // Act
        ConfigException erreur = assertThrows(ConfigException.class, () -> AppConfig.load(variables, parametresD));

        // Assert
        assertTrue(erreur.getMessage().contains("RAPPORTS_CLE"), erreur.getMessage());
    }

    @Test
    @DisplayName("Une clé rapports.cle faite seulement d'espaces est refusée comme une clé absente")
    void cleVideEstRefusee() {
        // Arrange
        variables.put("RAPPORTS_CLE", "   ");

        // Act
        ConfigException erreur = assertThrows(ConfigException.class, () -> AppConfig.load(variables, parametresD));

        // Assert
        assertTrue(erreur.getMessage().contains("RAPPORTS_CLE"), erreur.getMessage());
    }

    @Test
    @DisplayName("Un environnement inconnu arrête le démarrage en nommant APP_ENV")
    void environnementInconnuEstRefuse() {
        // Arrange
        variables.put("APP_ENV", "recette");

        // Act
        ConfigException erreur = assertThrows(ConfigException.class, () -> AppConfig.load(variables, parametresD));

        // Assert
        assertTrue(erreur.getMessage().contains("APP_ENV"), erreur.getMessage());
    }

    @Test
    @DisplayName("La clé affichée ne montre que ses 4 premiers caractères suivis de ****")
    void cleMasqueeNeMontreQueQuatreCaracteres() {
        // Arrange : la clé fictive fait 10 caractères

        // Act
        AppConfig config = AppConfig.load(variables, parametresD);

        // Assert
        assertEquals("fict****", config.getMaskedReportsKey());
    }

    @Test
    @DisplayName("Une clé de 4 caractères ou moins n'apparaît pas : seul le masque est affiché")
    void cleCourteNApparaitPasDansLaCleMasquee() {
        // Arrange : une clé fictive de 3 caractères
        variables.put("RAPPORTS_CLE", "abc");

        // Act
        AppConfig config = AppConfig.load(variables, parametresD);

        // Assert
        String cleMasquee = config.getMaskedReportsKey();
        assertAll(
                () -> assertFalse(cleMasquee.contains("abc"), cleMasquee),
                () -> assertEquals("****", cleMasquee));
    }
}
