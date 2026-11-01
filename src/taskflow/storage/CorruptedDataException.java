package taskflow.storage;

/**
 * Signale un fichier de données présent, mais illisible ou mal formé.
 * Le démarrage est alors interrompu pour ne pas écraser le fichier.
 */
public class CorruptedDataException extends RuntimeException {

    public CorruptedDataException(String message) {
        super(message);
    }

    public CorruptedDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
