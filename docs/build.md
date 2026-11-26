# Construction de TaskFlow avec Maven

Ce document décrit la structure du projet Maven, les dépendances de TaskFlow 1.1.0, le plugin qui produit le JAR exécutable et le problème Log4j rencontré avec Apache POI.

## 1. Construire et lancer

Aucune installation de Maven n'est nécessaire : le Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/`) télécharge la version prévue. Prérequis : un JDK 22 (même version que dans le README et dans `maven.compiler.release`).

```
./mvnw clean package
java -jar target/taskflow-1.1.0-SNAPSHOT.jar
```

## 2. Structure du projet et rôle de chaque partie du `pom.xml`

```
taskflow/
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/        Maven Wrapper (versionnés)
├── src/main/java/               code source
├── src/main/resources/          logback.xml
└── target/, logs/               produits à l'exécution, ignorés par Git
```

| Partie du `pom.xml` | Rôle |
|---|---|
| Coordonnées (`groupId`, `artifactId`, `version`) | Identifient l'artefact : `ca.inf1763.equipe03:taskflow:1.1.0-SNAPSHOT` pendant le développement, `1.1.0` à la livraison. |
| `<properties>` | `maven.compiler.release` fixe la version de Java ; `project.build.sourceEncoding` impose UTF-8 (accents des sources) ; `main.class` évite de répéter la classe principale. |
| `<dependencies>` | Bibliothèques déclarées, chacune avec une version explicite. |
| `<pluginManagement>` | Fixe la version des plugins que le cycle de vie utilise sans qu'on les déclare (clean, resources, surefire, install, deploy). Le build est ainsi identique chez tous. |
| `<plugins>` | Plugins que nous configurons : `maven-compiler-plugin` (compilation), `maven-jar-plugin` (JAR et classe principale), `maven-shade-plugin` (JAR exécutable avec dépendances, section 4). |

## 3. Dépendances

### 3.1 Déclarées (directes)

| Dépendance | Version | Portée | Rôle |
|---|---|---|---|
| `ch.qos.logback:logback-classic` | 1.6.8 | compile | Implémentation de l'API SLF4J : écrit le journal dans `logs/taskflow.log`. |
| `org.apache.poi:poi-ooxml` | 6.0.0 | compile | Écriture du classeur Excel (.xlsx) pour l'export. |
| `org.apache.logging.log4j:log4j-to-slf4j` | 2.26.1 | compile | Pont qui redirige l'API Log4j 2 (utilisée par POI) vers SLF4J (section 5). |

Aucune dépendance n'est déclarée avec la portée `test` ou `provided` pour l'instant : les tests automatisés arrivent au mini-projet 3.

### 3.2 Arbre complet commenté

Sortie de `./mvnw dependency:tree`:

```
ca.inf1763.equipe03:taskflow:jar:1.1.0-SNAPSHOT
+- ch.qos.logback:logback-classic:jar:1.6.8:compile
|  +- ch.qos.logback:logback-core:jar:1.6.8:compile
|  \- org.slf4j:slf4j-api:jar:2.0.19:compile
+- org.apache.poi:poi-ooxml:jar:6.0.0:compile
|  +- org.apache.poi:poi:jar:6.0.0:compile
|  |  +- commons-codec:commons-codec:jar:1.23.0:compile
|  |  +- org.apache.commons:commons-math3:jar:3.6.1:compile
|  |  \- com.zaxxer:SparseBitSet:jar:1.3:compile
|  +- org.apache.poi:poi-ooxml-lite:jar:6.0.0:compile
|  +- org.apache.xmlbeans:xmlbeans:jar:5.4.1:compile
|  +- org.apache.commons:commons-compress:jar:1.28.0:compile
|  |  \- org.apache.commons:commons-lang3:jar:3.18.0:compile
|  +- commons-io:commons-io:jar:2.22.0:compile
|  +- com.github.virtuald:curvesapi:jar:1.08:compile
|  +- org.apache.logging.log4j:log4j-api:jar:2.26.1:compile
|  \- org.apache.commons:commons-collections4:jar:4.6.0:compile
\- org.apache.logging.log4j:log4j-to-slf4j:jar:2.26.1:compile
```

L'arbre compte 3 dépendances directes et 14 transitives.

Comment lire cette sortie :

- **Directes** : les trois lignes au premier niveau, celles de la section 3.1.
- **Transitives** : tout ce qui est indenté dessous. Maven les ajoute parce que la bibliothèque déclarée en a besoin. `logback-classic` apporte `logback-core` et `slf4j-api` (2.0.19). `poi-ooxml` en apporte onze : le module `poi` de base (avec `commons-codec`, `commons-math3` et `SparseBitSet`), `poi-ooxml-lite` et `xmlbeans` (classes du format OOXML), `commons-compress` (avec `commons-lang3`), `commons-io`, `curvesapi`, `commons-collections4` et `log4j-api` 2.26.1.
- **`log4j-to-slf4j` n'a aucun enfant dans l'arbre** : ses deux dépendances, `log4j-api` et `slf4j-api`, sont déjà dans l'arbre à la même version ou à une version retenue, et `dependency:tree` n'affiche une dépendance qu'une seule fois. `-Dverbose` (ci-dessous) les montre. Le pont et `log4j-api` ont la même version (2.26.1), comme prévu à la section 5.
- **Portée** : la dernière colonne de chaque ligne. Les 17 artefacts de l'arbre sont en `compile`. Une dépendance `compile` est nécessaire à la compilation et à l'exécution. Les portées `test` et `provided` ne sont pas copiées dans le JAR livré.
- **Dépendances optionnelles de POI** (signature numérique, PDF, SVG) : elles n'apparaissent pas dans l'arbre, car Maven ne suit pas les dépendances marquées `optional`. L'export de TaskFlow n'en a pas besoin.

Pour voir aussi les versions écartées lors d'un conflit (utile pour `slf4j-api`, voir 3.4) :

```
./mvnw dependency:tree -Dverbose
```

### 3.3 Effet sur la taille du JAR livré

Le plugin shade copie dans le JAR toutes les dépendances de portée `compile` et `runtime`, directes et transitives. La taille du JAR est donc celle de nos classes plus celle de chaque bibliothèque de l'arbre. Le poids vient presque entièrement de POI et de ses dépendances (en particulier `poi-ooxml-lite` et `xmlbeans`, qui contiennent les classes du format OOXML) ; SLF4J, Logback et le pont Log4j sont petits en comparaison.

Tailles mesurées avec `ls -l target/*.jar` (JAR construit avec POI) :

| Fichier | Taille |
|---|---|
| `original-taskflow-1.1.0-SNAPSHOT.jar` (nos classes seules) | 30 733 octets (≈ 31 ko) |
| `taskflow-1.1.0-SNAPSHOT.jar` (avec dépendances) | 21 159 657 octets (≈ 21,2 Mo) |

Le JAR fusionné est environ 690 fois plus gros que le JAR de nos seules classes (21 159 657 octets contre 30 733) : l'essentiel de ce poids vient des dépendances, surtout de POI. C'est le prix d'un fichier unique qui n'a besoin que de Java, et d'une bibliothèque reconnue plutôt que d'écrire soi-même le format .xlsx.

### 3.4 Pourquoi `slf4j-api` apparaît sans être déclaré

Nous déclarons `logback-classic`, qui implémente l'API SLF4J : son propre `pom.xml` déclare `slf4j-api` comme dépendance de portée `compile`. Maven suit cette déclaration (dépendance transitive) et ajoute `slf4j-api` au classpath. C'est ce qui rend possible `import org.slf4j.Logger` dans notre code sans l'avoir déclaré. Dans notre arbre, c'est `org.slf4j:slf4j-api:2.0.19`. `log4j-to-slf4j` dépend aussi de `slf4j-api`, ce qui est cohérent : les deux se rattachent à la même API.

Remarque de maintenance : notre code compile contre `slf4j-api` sans l'avoir déclaré, ce qui dépend d'une dépendance transitive. Si on voulait fixer cette version nous-mêmes, il faudrait la déclarer ; nous ne le faisons pas ici, car la version choisie par Logback est celle qui lui convient.

### 3.5 Justification des versions

Les versions suivent la gestion sémantique (MAJEUR.MINEUR.CORRECTIF) : un changement de MAJEUR peut casser la compatibilité, un changement de MINEUR ajoute des fonctions compatibles, un changement de CORRECTIF ne fait que corriger. Nous avons retenu la dernière version stable de chaque bibliothèque au début du mini-projet ; aucune n'est une préversion ou un SNAPSHOT.

| Dépendance | Version | Justification |
|---|---|---|
| `logback-classic` | 1.6.8 | Dernière version de la série 1.6, que le site de Logback présente comme la série stable (version du 19 novembre 2026). Elle exige JDK 11 à l'exécution : compatible avec JDK 22. |
| `poi-ooxml` | 6.0.0 | Dernière version publiée de POI (22 octobre 2026), sans mention de préversion. Changement de MAJEUR par rapport à 5.5.1 : POI 6 exige JDK 17 au minimum, ce qui convient à notre JDK 22. |
| `log4j-to-slf4j` | 2.26.1 | Version de la même série que le `log4j-api` fourni par POI 6.0.0 (2.26.1, d'après les notes de changements de POI). Le pont doit correspondre à l'API qu'il remplace ; nous n'avons donc pas pris 2.25.5, plus tardif en date mais dans la série précédente. |

## 4. Le JAR exécutable : `maven-shade-plugin`

Un JAR Maven ordinaire ne contient que nos classes ; `java -jar` échouerait faute de `slf4j-api`, POI, etc. Le plugin shade produit un « JAR fusionné » (*uber-JAR*) qui contient aussi toutes les dépendances.

Phases du cycle de vie mobilisées par `./mvnw clean package` :

| Phase | Plugin | Effet |
|---|---|---|
| `clean` | maven-clean-plugin | Supprime `target/`. |
| `process-resources` | maven-resources-plugin | Copie `src/main/resources/` (dont `logback.xml`) dans `target/classes`. |
| `compile` | maven-compiler-plugin | Compile `src/main/java`. |
| `test` | maven-surefire-plugin | Exécute les tests (aucun pour l'instant). |
| `package` | maven-jar-plugin, puis maven-shade-plugin | Le premier produit le JAR de nos classes ; le second le remplace par le JAR fusionné et conserve l'original sous `original-taskflow-….jar`. |

Configuration du plugin shade (tout est justifié dans le `pom.xml`) :

- **`ManifestResourceTransformer`** : écrit `Main-Class: taskflow.Main` dans le manifeste du JAR fusionné pour que `java -jar` sache quoi lancer.
- **`ServicesResourceTransformer`** : plusieurs JAR déclarent le même fichier `META-INF/services/...` (c'est ainsi que SLF4J trouve Logback et que Log4j trouve son fournisseur). Sans fusion, un seul de ces fichiers survivrait et le pont ne serait plus détecté.
- **Filtres** : retirent les `module-info.class` (un seul serait gardé, ce qui n'a pas de sens dans un JAR fusionné) et les signatures `*.SF`, `*.DSA`, `*.RSA` (elles deviennent invalides une fois les fichiers mélangés et feraient échouer le démarrage).
- **`createDependencyReducedPom=false`** : évite de générer un `pom.xml` modifié dans le dossier du projet.

Le build affiche des avertissements « overlapping resources » du plugin shade (par exemple pour `META-INF/MANIFEST.MF`, `DEPENDENCIES`, `LICENSE` et `NOTICE`). Ils signalent que plusieurs JAR contiennent un fichier du même nom et qu'un seul exemplaire est copié dans le JAR fusionné. Ils sont sans conséquence pour le démarrage de TaskFlow.

## 5. Le problème Log4j et sa solution

### 5.1 Ce qui se passe

TaskFlow journalise avec l'API SLF4J et Logback. Apache POI, lui, journalise avec l'API de Log4j 2 (`log4j-api`). Cette bibliothèque n'est qu'une **API** : elle définit comment demander un journal, pas comment l'écrire. Quand POI l'utilise et qu'aucune implémentation n'est présente, Log4j affiche dans la console un message d'erreur de son `StatusLogger` (de la forme « Log4j2 could not find a logging implementation… » ; le libellé exact varie selon la version) et se rabat sur un journal minimal dans la console.

Deux conséquences pour TaskFlow : le message pollue la console, qui doit rester réservée aux messages destinés à l'utilisateur ; et les messages de POI échappent à `logback.xml`, donc ne vont pas dans `logs/taskflow.log`.

### 5.2 La solution retenue : une seule implémentation

Les entreprises ne gardent qu'une seule implémentation de journalisation par application, puis redirigent les autres API vers elle avec des **ponts** (*bridges*). Ici :

```
Notre code      → API SLF4J ─────────────────────┐
Apache POI      → API Log4j 2 → log4j-to-slf4j ──┤→ SLF4J → Logback → logs/taskflow.log
```

`log4j-to-slf4j` est une implémentation de l'API Log4j 2 dont le seul rôle est de transmettre chaque message à SLF4J. Nous l'avons ajouté au `pom.xml` avec la même version que le `log4j-api` apporté par POI (2.26.1 dans l'arbre de la section 3.2). Résultat : plus de message dans la console, et tous les journaux (les nôtres et ceux de POI) suivent les mêmes règles de `logback.xml` (format, niveau, fichier).

Choix écartés :

- Ajouter `log4j-core` (l'implémentation native de Log4j) : cela ferait coexister deux implémentations avec deux configurations, ce que la solution cherche à éviter.
- `log4j-slf4j2-impl` : il fait le chemin inverse (SLF4J vers Log4j) ; il serait utile si Log4j était notre implémentation, pas ici.
- Un `-D` ou un fichier de configuration Log4j pour faire taire le message : cela cache le symptôme, et les messages de POI resteraient hors de notre journal.

**À ne pas faire** : ajouter `log4j-core` à côté du pont. Les deux seraient en concurrence pour implémenter l'API Log4j 2.

### 5.3 Vérification

Après un export, la console ne doit afficher aucun message de Log4j (scénario 9 de la section 8 de l'énoncé). Les messages de POI, s'il y en a, apparaissent dans `logs/taskflow.log` avec le format défini dans `logback.xml`. Si les messages de POI sont trop bavards, on règle leur niveau dans `logback.xml` (par exemple `<logger name="org.apache.poi" level="WARN"/>`).
