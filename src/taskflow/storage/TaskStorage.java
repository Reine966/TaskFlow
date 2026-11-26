package taskflow.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import taskflow.model.Task;
import java.util.stream.Stream;

/**
 * Écrit les tâches dans un fichier texte UTF-8, à raison d'une tâche par ligne :
 * identifiant;priorité;échéance;statut;titre
 *
 * Le titre est placé en dernier pour qu'il puisse contenir le séparateur « ; ».
 */
public class TaskStorage {

    private static final String SEPARATOR = ";";

    private final Path file;

    public TaskStorage(Path file) {
        this.file = file;
    }

    /**
     * @return les lignes du fichier de données, ou aucune ligne si le fichier est absent
     * @throws CorruptedDataException si le fichier existe, mais ne peut pas être ouvert
     */
    private Stream<String> getLines(){
        try {
            if (Files.exists(file)) {
                return Files.lines(file);
            }
        } catch (IOException e) {
            throw new CorruptedDataException("lecture impossible.", e);
        }

        return Stream.empty();
    }

    /**
     * Lit toutes les tâches du fichier de données.
     *
     * @return les tâches lues, ou une liste vide si le fichier est absent
     * @throws CorruptedDataException si le fichier est illisible ou mal formé
     */
    public List<Task> load() {
        List<Task> tasks = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        int lineNumber = 0;
        try (Stream<String> lines = getLines()) {
            for (String line : (Iterable<String>) lines::iterator) {
                lineNumber++;
                Task task = TaskLineParser.parse(line, lineNumber);
                if (!ids.add(task.getId())) {
                    throw new CorruptedDataException("ligne " + lineNumber + " : identifiant en double « " + task.getId() + " ».");
                }
                tasks.add(task);
            }
        } catch (UncheckedIOException e) {
            throw new CorruptedDataException("lecture impossible ou encodage invalide après la ligne " + lineNumber + ".", e);
        }
        return tasks;
    }

    /**
     * Écrit d'abord un fichier temporaire, puis remplace le fichier de données :
     * un échec en cours d'écriture ne laisse donc jamais un fichier à moitié écrit.
     *
     * @throws IOException si l'écriture est impossible
     */
    public void save(List<Task> tasks) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Task task : tasks) {
            lines.add(toLine(task));
        }
        Path temporaryFile = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.write(temporaryFile, lines, StandardCharsets.UTF_8);
            Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    public Path getFile() {
        return file;
    }

    private String toLine(Task task) {
        String dueDate = task.getDueDate() == null ? "" : task.getDueDate().toString();

        StringBuilder sb = new StringBuilder();
        String name = task.getTitle();

        for (int i = 0; i < name.length(); i++) {
            char current = name.charAt(i);

            if (current == ';') {
                sb.append('\\');
            }

            sb.append(current);
        }

        return String.join(SEPARATOR,
                String.valueOf(task.getId()),
                task.getPriority().name(),
                dueDate,
                task.getStatus().name(),
                sb.toString());
    }
}
