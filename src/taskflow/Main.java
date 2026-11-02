package taskflow;

import java.nio.file.Path;
import taskflow.service.TaskManager;
import taskflow.storage.CorruptedDataException;
import taskflow.storage.TaskStorage;
import taskflow.ui.ConsoleMenu;

/**
 * Point d'entrée de l'application TaskFlow.
 */
public class Main {

    private static final String DATA_FILE = "taskflow-data.csv";

    public static void main(String[] args) {
        try {
            new ConsoleMenu(new TaskManager(), new TaskStorage(Path.of(DATA_FILE))).run();
        } catch (CorruptedDataException e) {
            System.out.println("Fichier de données corrompu (" + DATA_FILE + ") : " + e.getMessage());
            System.out.println("Démarrage interrompu. Le fichier n'a pas été modifié.");
            System.exit(1);
        }
    }
}