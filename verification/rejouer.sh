#!/usr/bin/env bash
# Rejoue chaque scénario de verification/scenarios et compare sa sortie à la référence.
#
# Usage, depuis Git Bash, à la racine du projet :
#   verification/rejouer.sh                 compare avec verification/references
#   verification/rejouer.sh --references    régénère les références (uniquement avec la v1.0.0)
#
# Par défaut, le script lance le JAR exécutable produit par Maven dans target/
# (taskflow-*.jar, sans original-taskflow-*.jar), qui contient aussi les dépendances
# (SLF4J, Logback, POI) : construire d'abord le projet avec ./mvnw clean package.
# Pour lancer un autre programme, définir TASKFLOW_CMD (chemin absolu, sans espaces) :
#   TASKFLOW_CMD="java -Dstdout.encoding=UTF-8 -jar /c/autre/taskflow.jar" verification/rejouer.sh
#
# Chaque scénario s'exécute dans un dossier temporaire vide. Si verification/donnees
# contient un fichier portant le nom du scénario (NN-nom.csv), il y est copié comme
# fichier de données. Si un fichier NN-nom.suite.txt existe, le programme est relancé
# dans le même dossier avec ces saisies, pour vérifier le rechargement.

set -u

cd "$(dirname "$0")"
DIR="$(pwd)"

# TaskFlow exige la clé RAPPORTS_CLE au démarrage. Elle vient de l'environnement (secret du
# pipeline) ou du fichier .env local, jamais du dépôt.
if [ -f "$DIR/../.env" ]; then
    set -a
    . "$DIR/../.env"
    set +a
fi
if [ -z "${RAPPORTS_CLE:-}" ]; then
    echo "RAPPORTS_CLE n'est pas définie : créer le fichier .env à partir de .env.example, ou exporter la variable."
    exit 1
fi
# Chaque scénario part de son propre dossier temporaire : on ignore les chemins éventuels du .env.
unset TASKFLOW_DONNEES TASKFLOW_EXPORTS
# La commande est gardée dans un tableau pour que le chemin du projet puisse contenir des espaces.
if [ -n "${TASKFLOW_CMD:-}" ]; then
    read -r -a CMD <<< "$TASKFLOW_CMD"
else
    # Le motif ne dépend pas de la version, pour fonctionner aussi en 1.1.0. Il ne
    # correspond pas à original-taskflow-*.jar, le JAR sans dépendances laissé par shade.
    JAR=""
    for candidat in "$DIR"/../target/taskflow-*.jar; do
        if [ -f "$candidat" ]; then
            JAR="$candidat"
            break
        fi
    done
    if [ -z "$JAR" ]; then
        echo "Aucun JAR dans target/ : construire d'abord avec ./mvnw clean package"
        exit 1
    fi
    CMD=(java -Dstdout.encoding=UTF-8 -jar "$JAR")
fi
MODE="${1:-}"
echecs=0

for scenario in scenarios/*.txt; do
    nom="$(basename "$scenario" .txt)"
    case "$nom" in *.suite) continue ;; esac

    travail="$(mktemp -d)"
    if [ -f "donnees/$nom.csv" ]; then
        cp "donnees/$nom.csv" "$travail/taskflow-data.csv"
    fi

    (
        cd "$travail"
        "${CMD[@]}" < "$DIR/$scenario"
        echo "[code de sortie : $?]"
        if [ -f "$DIR/scenarios/$nom.suite.txt" ]; then
            echo "--- redémarrage ---"
            "${CMD[@]}" < "$DIR/scenarios/$nom.suite.txt"
            echo "[code de sortie : $?]"
        fi
    ) > "$travail/sortie.txt" 2>&1

    # Les références ont été produites sous Windows (fins de ligne CRLF); sous Linux et macOS,
    # Java écrit des LF. On retire les \r des deux côtés avant de comparer : seule cette
    # différence est ignorée. (tr existe partout, contrairement à diff --strip-trailing-cr.)
    tr -d '\r' < "references/$nom.txt" > "$travail/attendu.txt" 2> /dev/null
    tr -d '\r' < "$travail/sortie.txt" > "$travail/obtenu.txt"

    if [ "$MODE" = "--references" ]; then
        cp "$travail/sortie.txt" "references/$nom.txt"
        echo "Référence créée : $nom"
    elif diff "$travail/attendu.txt" "$travail/obtenu.txt" > /dev/null; then
        echo "OK     $nom"
    else
        echo "ÉCHEC  $nom"
        diff "$travail/attendu.txt" "$travail/obtenu.txt"
        echecs=$((echecs + 1))
    fi

    rm -rf "$travail"
done

if [ "$MODE" = "--references" ]; then
    exit 0
fi
echo "$echecs scénario(s) en échec."
[ "$echecs" -eq 0 ]
