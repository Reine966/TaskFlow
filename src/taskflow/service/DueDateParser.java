package taskflow.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Lit et valide une échéance saisie au format AAAA-MM-JJ.
 */
public final class DueDateParser {

    // STRICT refuse les dates impossibles comme 2026-02-30 au lieu de les corriger.
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private DueDateParser() {
    }

    /**
     * Convertit la saisie en date.
     *
     * @return la date lue, ou null si la saisie est vide (aucune échéance)
     * @throws IllegalArgumentException si le format est incorrect ou la date impossible
     */
    public static LocalDate parse(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(input.trim(), FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Échéance invalide : « " + input.trim()
                    + " ». Utilisez le format AAAA-MM-JJ avec une date réelle (ex. 2026-11-15).");
        }
    }
}
