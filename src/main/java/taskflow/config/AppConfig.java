package taskflow.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/**
 * Configuration de TaskFlow pour un environnement (dev, test ou prod).
 *
 * Chaque paramètre est lu dans cet ordre de priorité, du plus fort au plus faible :
 * paramètre -D, variable d'environnement, fichier application-&lt;env&gt;.properties,
 * fichier application.properties. La variable d'environnement d'une clé est son nom
 * en majuscules, avec « _ » à la place du point (rapports.url donne RAPPORTS_URL).
 */
public final class AppConfig {

    public static final String ENVIRONMENT_VARIABLE = "APP_ENV";
    public static final String DEFAULT_ENVIRONMENT = "dev";
    public static final List<String> ENVIRONMENTS = List.of("dev", "test", "prod");

    public static final String DATA_FILE_KEY = "taskflow.donnees";
    public static final String EXPORTS_KEY = "taskflow.exports";
    public static final String REPORTS_URL_KEY = "rapports.url";
    public static final String REPORTS_KEY_KEY = "rapports.cle";

    private static final String BASE_FILE = "/application.properties";
    private static final int VISIBLE_KEY_CHARACTERS = 4;
    private static final String KEY_MASK = "****";

    private final String environment;
    private final Path dataFile;
    private final Path exportsDirectory;
    private final String reportsUrl;
    private final String reportsKey;

    private AppConfig(String environment, Path dataFile, Path exportsDirectory, String reportsUrl, String reportsKey) {
        this.environment = environment;
        this.dataFile = dataFile;
        this.exportsDirectory = exportsDirectory;
        this.reportsUrl = reportsUrl;
        this.reportsKey = reportsKey;
    }

    /**
     * Lit la configuration. Les variables et les paramètres sont reçus en argument,
     * pour pouvoir tester cette classe sans modifier le système.
     *
     * @param environmentVariables les variables d'environnement (System.getenv() au lancement)
     * @param systemProperties les paramètres -D (System.getProperties() au lancement)
     * @throws ConfigException si APP_ENV désigne un environnement inconnu, ou si un paramètre
     *         obligatoire, comme la clé rapports.cle, est absent ou vide
     */
    public static AppConfig load(Map<String, String> environmentVariables, Map<String, String> systemProperties) {
        String environment = environmentVariables.getOrDefault(ENVIRONMENT_VARIABLE, "").trim();
        if (environment.isEmpty()) {
            environment = DEFAULT_ENVIRONMENT;
        }
        if (!ENVIRONMENTS.contains(environment)) {
            throw new ConfigException("Environnement inconnu « " + environment + " » : définissez la variable "
                    + ENVIRONMENT_VARIABLE + " avec dev, test ou prod.");
        }

        Properties files = new Properties();
        readInto(files, BASE_FILE);
        readInto(files, "/application-" + environment + ".properties");

        String reportsKey = resolve(REPORTS_KEY_KEY, files, environmentVariables, systemProperties);
        if (reportsKey == null || reportsKey.isBlank()) {
            throw new ConfigException("La clé d'accès au service de rapports est absente : définissez la variable "
                    + "d'environnement " + toVariableName(REPORTS_KEY_KEY) + ".");
        }

        return new AppConfig(environment,
                Path.of(required(DATA_FILE_KEY, files, environmentVariables, systemProperties)),
                Path.of(required(EXPORTS_KEY, files, environmentVariables, systemProperties)),
                required(REPORTS_URL_KEY, files, environmentVariables, systemProperties),
                reportsKey.trim());
    }

    /**
     * Donne le nom de la variable d'environnement qui correspond à une clé.
     */
    public static String toVariableName(String key) {
        return key.toUpperCase(Locale.ROOT).replace('.', '_');
    }

    private static String required(String key, Properties files, Map<String, String> environmentVariables,
            Map<String, String> systemProperties) {
        String value = resolve(key, files, environmentVariables, systemProperties);
        if (value == null || value.isBlank()) {
            throw new ConfigException("Le paramètre " + key + " est absent : définissez la variable d'environnement "
                    + toVariableName(key) + ".");
        }
        return value.trim();
    }

    private static String resolve(String key, Properties files, Map<String, String> environmentVariables,
            Map<String, String> systemProperties) {
        String fromSystemProperty = systemProperties.get(key);
        if (fromSystemProperty != null && !fromSystemProperty.isBlank()) {
            return fromSystemProperty;
        }
        String fromEnvironment = environmentVariables.get(toVariableName(key));
        if (fromEnvironment != null && !fromEnvironment.isBlank()) {
            return fromEnvironment;
        }
        return files.getProperty(key);
    }

    private static void readInto(Properties properties, String resource) {
        try (InputStream in = AppConfig.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new ConfigException("Fichier de configuration introuvable : " + resource.substring(1) + ".");
            }
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ConfigException("Fichier de configuration illisible : " + resource.substring(1) + ".");
        }
    }

    public String getEnvironment() {
        return environment;
    }

    public Path getDataFile() {
        return dataFile;
    }

    public Path getExportsDirectory() {
        return exportsDirectory;
    }

    public String getReportsUrl() {
        return reportsUrl;
    }

    /**
     * @return la clé d'accès réduite à ses 4 premiers caractères, suivis de ****.
     *         Une clé de 4 caractères ou moins n'est pas montrée du tout : seul **** est affiché.
     */
    public String getMaskedReportsKey() {
        if (reportsKey.length() <= VISIBLE_KEY_CHARACTERS) {
            return KEY_MASK;
        }
        return reportsKey.substring(0, VISIBLE_KEY_CHARACTERS) + KEY_MASK;
    }
}
