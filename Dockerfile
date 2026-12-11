# Image de TaskFlow : seulement l'environnement d'exécution Java 22 (JRE), version précise.
FROM eclipse-temurin:22.0.2_9-jre

# Le JAR exécutable produit par ./mvnw clean package (le motif exclut original-taskflow-*.jar).
COPY target/taskflow-*.jar /app/taskflow.jar

# Dossier de travail : le fichier de données et le journal (logs/) y sont écrits.
# Un volume nommé monté sur ce dossier conserve les tâches après la suppression du conteneur.
WORKDIR /app/donnees

# Aucune variable secrète ici : APP_ENV, RAPPORTS_CLE, TASKFLOW_DONNEES et TASKFLOW_EXPORTS
# sont donnés au lancement (docker run --env-file .env -e ...).
ENTRYPOINT ["java", "-jar", "/app/taskflow.jar"]
