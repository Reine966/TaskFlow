package taskflow;

import java.nio.file.Path;
import taskflow.service.TaskManager;
import taskflow.storage.TaskStorage;
import taskflow.ui.ConsoleMenu;

/**
 * Point d'entrée de l'application TaskFlow.
 */
public class Main {

    private static final String DATA_FILE = "taskflow-data.csv";

    public static void main(String[] args) {
        new ConsoleMenu(new TaskManager(), new TaskStorage(Path.of(DATA_FILE))).run();
    }
}