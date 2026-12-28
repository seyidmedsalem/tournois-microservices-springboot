#!/bin/bash
# Compile et démarre les six services, puis ouvre l'application web.
# Ctrl+C arrête tout.
cd "$(dirname "$0")" || exit 1
ADRESSE=http://localhost:8888
JOURNAUX=target/journaux

MVN=$(command -v mvn)
if [ -z "$MVN" ]; then # Maven fourni avec IntelliJ
  MVN=$(ls -d "/Applications/IntelliJ IDEA"*.app/Contents/plugins/maven*/lib/maven3/bin/mvn 2>/dev/null | head -1)
fi
if [ -z "$MVN" ]; then
  echo "Maven est introuvable. Installe-le, ou utilise : docker compose up --build"
  exit 1
fi

for port in 8761 9999 7771 7772 7773 8888; do
  if nc -z localhost $port 2>/dev/null; then
    echo "Le port $port est déjà utilisé. Le projet tourne peut-être déjà : $ADRESSE"
    exit 1
  fi
done

echo "Compilation..."
bash "$MVN" -q -B -DskipTests package || exit 1
mkdir -p "$JOURNAUX"

PIDS=()
arreter() { trap - INT TERM EXIT; echo; echo "Arrêt des services."; kill "${PIDS[@]}" 2>/dev/null; wait 2>/dev/null; exit "${1:-0}"; }
trap arreter INT TERM EXIT

lancer() {
  (cd "$1" && exec java -Xmx256m -jar "target/$1-1.0.0.jar") > "$JOURNAUX/$1.log" 2>&1 &
  PIDS+=($!)
}
attendre() { # adresse, secondes
  for _ in $(seq "$2"); do
    curl -fs -o /dev/null "$1" && return 0
    sleep 1
  done
  echo "Pas de réponse de $1. Regarde les journaux dans $JOURNAUX."
  arreter 1
}

echo "Démarrage des services..."
lancer discovery-service
attendre http://localhost:8761/actuator/health 60
lancer config-service
attendre http://localhost:9999/actuator/health 60
lancer equipe-service
lancer tournoi-service
lancer match-service
lancer gateway-service
for chemin in equipes tournois matchs; do attendre "$ADRESSE/api/$chemin" 120; done

echo "C'est prêt : $ADRESSE   (Ctrl+C pour tout arrêter)"
command -v open >/dev/null && open "$ADRESSE"
wait
