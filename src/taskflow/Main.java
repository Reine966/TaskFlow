package taskflow;

import taskflow.service.TaskManager;
import taskflow.ui.ConsoleMenu;

/**
 * Point d'entrée de l'application TaskFlow.
 */
public class Main {

    public static void main(String[] args) {
        new ConsoleMenu(new TaskManager()).run();
    }
}