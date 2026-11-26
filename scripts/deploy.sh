#!/usr/bin/env bash
# Despliegue Blue/Green en ambiente de prueba (simulado en una sola máquina).
#   blue  -> puerto 8081      green -> puerto 8082
#   "router" (scripts/router.py) -> puerto 8080 y apunta al slot activo (runtime/active)
#
# Flujo:
#   1. Levanta la nueva versión en el slot INACTIVO.
#   2. Smoke test (/health) y acceptance tests (Selenium, mvn -Pacceptance) contra ese slot.
#   3. Si todo pasa -> cambia el tráfico al slot nuevo (switch).
#      Si falla     -> ROLLBACK: se detiene el slot nuevo y el tráfico sigue en el slot anterior.
set -uo pipefail

RUNTIME=runtime
mkdir -p "$RUNTIME"
JAR=$(ls target/tienda-pruebas-*.jar | head -n1)
VERSION="${APP_VERSION:-1.0.0}"
declare -A PORT=( [blue]=8081 [green]=8082 )

ACTIVE=$(cat "$RUNTIME/active" 2>/dev/null || echo "none")
if [ "$ACTIVE" = "blue" ]; then NEW=green; else NEW=blue; fi
NEW_PORT=${PORT[$NEW]}

log() { echo "[deploy] $*"; }

log "Slot activo: $ACTIVE | Nuevo slot: $NEW (puerto $NEW_PORT) | Versión: $VERSION"

# --- 1. Levantar nueva versión en el slot inactivo -------------------------------
[ -f "$RUNTIME/$NEW.pid" ] && kill "$(cat "$RUNTIME/$NEW.pid")" 2>/dev/null || true
PORT=$NEW_PORT APP_VERSION="$VERSION" nohup java -jar "$JAR" > "$RUNTIME/$NEW.log" 2>&1 &
echo $! > "$RUNTIME/$NEW.pid"

rollback() {
  log "ROLLBACK: $1"
  kill "$(cat "$RUNTIME/$NEW.pid")" 2>/dev/null || true
  rm -f "$RUNTIME/$NEW.pid"
  log "El tráfico permanece en el slot '$ACTIVE' (versión anterior)."
  exit 1
}

# --- 2a. Smoke test -----------------------------------------------------------------
for i in $(seq 1 20); do
  curl -fs "localhost:$NEW_PORT/health" > /dev/null && break
  sleep 1
done
curl -fs "localhost:$NEW_PORT/health" > /dev/null || rollback "el health check falló"

# Fallo simulado para demostrar el rollback en la evidencia
if [ "${SIMULATE_FAILURE:-false}" = "true" ] && [ "$ACTIVE" != "none" ]; then
  rollback "fallo simulado de la nueva versión (SIMULATE_FAILURE=true)"
fi

# --- 2b. Acceptance tests (Selenium) contra el slot nuevo --------------------------
log "Ejecutando acceptance tests contra http://localhost:$NEW_PORT"
mvn -B -q verify -Pacceptance -Dapp.url="http://localhost:$NEW_PORT" \
  || rollback "los acceptance tests fallaron"

# --- 3. Switch de tráfico ---------------------------------------------------------------
echo "$NEW" > "$RUNTIME/active"
if [ -f "$RUNTIME/router.pid" ]; then kill "$(cat "$RUNTIME/router.pid")" 2>/dev/null || true; fi
nohup python3 scripts/router.py "$NEW_PORT" > "$RUNTIME/router.log" 2>&1 &
echo $! > "$RUNTIME/router.pid"
sleep 1

# Apagar el slot anterior (se conserva hasta aquí para poder hacer rollback)
if [ "$ACTIVE" != "none" ] && [ -f "$RUNTIME/$ACTIVE.pid" ]; then
  kill "$(cat "$RUNTIME/$ACTIVE.pid")" 2>/dev/null || true
fi
log "OK: tráfico en '$NEW' -> $(curl -s localhost:8080/version)"
