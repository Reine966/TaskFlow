package taskflow;

import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import taskflow.service.TaskManager;
import taskflow.storage.CorruptedDataException;
import taskflow.storage.TaskStorage;
import taskflow.ui.ConsoleMenu;

/**
 * Point d'entrée de l'application TaskFlow.
 */
public class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private static final String DATA_FILE = "taskflow-data.csv";

    public static void main(String[] args) {
        LOG.info("Démarrage de TaskFlow (fichier de données : {})", DATA_FILE);
        try {
            new ConsoleMenu(new TaskManager(), new TaskStorage(Path.of(DATA_FILE))).run();
            LOG.info("Arrêt de TaskFlow");
        } catch (CorruptedDataException e) {
            LOG.error("Fichier de données {} illisible ou mal formé : démarrage interrompu", DATA_FILE, e);
            System.out.println("Fichier de données corrompu (" + DATA_FILE + ") : " + e.getMessage());
            System.out.println("Démarrage interrompu. Le fichier n'a pas été modifié.");
            System.exit(1);
        }
    }
}
