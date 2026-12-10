package taskflow.config;

/**
 * Signale une configuration invalide : environnement inconnu ou paramètre obligatoire absent.
 * TaskFlow s'arrête alors au démarrage, avec un message qui nomme la variable à définir.
 */
public class ConfigException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ConfigException(String message) {
        super(message);
    }
}
