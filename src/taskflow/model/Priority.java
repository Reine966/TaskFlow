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

    /**
     * Retrouve une priorité à partir de son libellé (« Élevée ») ou de son nom
     * (« ELEVEE »), sans tenir compte des majuscules.
     *
     * @return la priorité correspondante, ou null si la saisie ne correspond à aucune
     */
    public static Priority fromLabel(String text) {
        for (Priority priority : values()) {
            if (priority.label.equalsIgnoreCase(text) || priority.name().equalsIgnoreCase(text)) {
                return priority;
            }
        }
        return null;
    }
}