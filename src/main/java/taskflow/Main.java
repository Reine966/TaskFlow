package taskflow;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import taskflow.config.AppConfig;
import taskflow.config.ConfigException;
import taskflow.service.TaskManager;
import taskflow.storage.CorruptedDataException;
import taskflow.storage.TaskStorage;
import taskflow.ui.ConsoleMenu;

/**
 * Point d'entrée de l'application TaskFlow.
 */
public class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        AppConfig config;
        try {
            config = AppConfig.load(System.getenv(), systemProperties());
        } catch (ConfigException e) {
            LOG.error("Configuration invalide : {}", e.getMessage());
            System.out.println("Configuration invalide : " + e.getMessage());
            System.out.println("Démarrage interrompu.");
            System.exit(1);
            return;
        }

        Path dataFile = config.getDataFile();
        LOG.info("Démarrage de TaskFlow (environnement : {}, fichier de données : {})", config.getEnvironment(), dataFile);
        try {
            new ConsoleMenu(new TaskManager(), new TaskStorage(dataFile), config).run();
            LOG.info("Arrêt de TaskFlow");
        } catch (CorruptedDataException e) {
            LOG.error("Fichier de données {} illisible ou mal formé : démarrage interrompu", dataFile, e);
            System.out.println("Fichier de données corrompu (" + dataFile + ") : " + e.getMessage());
            System.out.println("Démarrage interrompu. Le fichier n'a pas été modifié.");
            System.exit(1);
        }
    }

    /**
     * Copie les paramètres -D de la JVM dans une table, pour les donner à AppConfig.
     */
    private static Map<String, String> systemProperties() {
        Map<String, String> properties = new HashMap<>();
        for (String name : System.getProperties().stringPropertyNames()) {
            properties.put(name, System.getProperty(name));
        }
        return properties;
    }
}
