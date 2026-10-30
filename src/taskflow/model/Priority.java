package taskflow.model;

/**
 * Niveaux de priorité possibles pour une tâche.
 */
public enum Priority {
    BASSE("Basse"),
    NORMALE("Normale"),
    ELEVEE("Élevée");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}