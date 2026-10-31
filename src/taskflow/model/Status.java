package taskflow.model;

/**
 * Statuts possibles pour une tâche.
 */
public enum Status {
    A_FAIRE("À faire"),
    TERMINEE("Terminée");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Status parse(String text) {
        for (Status priority : values()) {
            if (priority.label.equalsIgnoreCase(text) || priority.name().equalsIgnoreCase(text)) {
                return priority;
            }
        }
        return null;
    }
}