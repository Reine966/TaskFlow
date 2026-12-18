package taskflow.ui;

/**
 * Options du menu principal, avec le code à saisir et le libellé affiché.
 */
public enum MenuOption {
    QUITTER("0", "Quitter"),
    AJOUTER("1", "Ajouter une tâche"),
    AFFICHER("2", "Afficher les tâches"),
    TERMINER("3", "Marquer une tâche comme terminée"),
    MODIFIER_PRIORITE("4", "Modifier la priorité d'une tâche"),
    GERER_ECHEANCE("5", "Gérer l'échéance d'une tâche"),
    SAUVEGARDER("6", "Sauvegarder"),
    EXPORTER("7", "Exporter vers Excel"),
    ENVOYER_RESUME("8", "Envoyer le résumé");

    private final String code;
    private final String label;

    MenuOption(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Retrouve l'option correspondant au code saisi.
     *
     * @return l'option correspondante, ou null si le code ne correspond à aucune
     */
    public static MenuOption fromCode(String code) {
        for (MenuOption option : values()) {
            if (option.code.equals(code)) {
                return option;
            }
        }
        return null;
    }
}
