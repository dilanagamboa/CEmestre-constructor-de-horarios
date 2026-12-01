#!/usr/bin/env bash
# corre las cuatro etapas de CEmestre en orden: C, Racket, Prolog y Java
# cada etapa lee lo que escribió la anterior y el script se detiene en la primera que falle
set -euo pipefail

uso() {
    cat <<'EOF'
uso: ./run_all.sh [opciones]

  -p, --preferencias ARCHIVO   preferencias de Racket (por defecto data/preferencias.json)
  -l, --politica ARCHIVO       política de Prolog (por defecto data/politica.pl)
  -c, --consola                Java imprime en la terminal en lugar de abrir la interfaz
  -s, --sin-compilar-java      usa el jar ya generado en java/target/cemestre.jar
  -h, --help                   muestra esta ayuda
EOF
}

fallar() {
    echo "run_all: $1" >&2
    exit 1
}

# convierte una ruta relativa en absoluta antes de movernos a la raíz del repositorio
absoluta() {
    case "$1" in
        /*) echo "$1" ;;
        *) echo "$PWD/$1" ;;
    esac
}

PREFERENCIAS="data/preferencias.json"
POLITICA="data/politica.pl"
MODO_JAVA=()
COMPILAR_JAVA=1

while [ $# -gt 0 ]; do
    case "$1" in
        -p|--preferencias)
            [ $# -ge 2 ] || fallar "falta el archivo de $1"
            PREFERENCIAS="$(absoluta "$2")"
            shift 2 ;;
        -l|--politica)
            [ $# -ge 2 ] || fallar "falta el archivo de $1"
            POLITICA="$(absoluta "$2")"
            shift 2 ;;
        -c|--consola)
            MODO_JAVA=(--consola)
            shift ;;
        -s|--sin-compilar-java)
            COMPILAR_JAVA=0
            shift ;;
        -h|--help)
            uso
            exit 0 ;;
        *)
            uso >&2
            fallar "opción desconocida: $1" ;;
    esac
done

cd "$(dirname "${BASH_SOURCE[0]}")"

# swi-prolog lee los archivos con la codificación del sistema
export LANG="${LANG:-C.UTF-8}"

# rutas intermedias fijas: son el contrato entre etapas
CATALOGO_COMP="data/salida_computadores.json"
CATALOGO_FIS="data/salida_fisica.json"
COMBINACIONES="data/combinaciones.jsonl"
RESULTADOS="data/resultados.jsonl"
JAR="java/target/cemestre.jar"

for herramienta in gcc make racket swipl java; do
    command -v "$herramienta" >/dev/null || fallar "no se encontró '$herramienta' en el PATH"
done
if [ "$COMPILAR_JAVA" -eq 1 ]; then
    command -v mvn >/dev/null || fallar "no se encontró 'mvn' (use --sin-compilar-java si ya tiene el jar)"
fi
[ -f "$PREFERENCIAS" ] || fallar "no existe el archivo de preferencias $PREFERENCIAS"
[ -f "$POLITICA" ] || fallar "no existe el archivo de política $POLITICA"

etapa() {
    local nombre="$1"
    shift
    echo
    echo "== $nombre"
    "$@" || fallar "falló la etapa: $nombre (código $?)"
}

etapa "Etapa 1 (C): compilación" make -s cemestre
etapa "Etapa 1 (C): catálogo de Computadores" ./cemestre data/catalogo_computadores.csv \
    data/historial_computadores.csv "$CATALOGO_COMP" computadores data/areas_computadores.csv
etapa "Etapa 1 (C): catálogo de Física" ./cemestre data/catalogo_fisica.csv \
    data/historial_fisica.csv "$CATALOGO_FIS" fisica data/areas_fisica.csv

etapa "Etapa 2 (Racket): combinaciones" racket racket/src/main.rkt \
    "$PREFERENCIAS" "$COMBINACIONES" "$CATALOGO_COMP" "$CATALOGO_FIS"
# sin combinaciones no hay nada que evaluar ni mostrar
[ -s "$COMBINACIONES" ] || fallar "Racket no generó combinaciones con las preferencias de $PREFERENCIAS"

etapa "Etapa 3 (Prolog): evaluación de la política" swipl -q -g main -t halt prolog/src/main.pl \
    "$COMBINACIONES" "$POLITICA" "$RESULTADOS"

if [ "$COMPILAR_JAVA" -eq 1 ]; then
    etapa "Etapa 4 (Java): empaquetado" mvn -q -f java/pom.xml package -DskipTests
fi
[ -f "$JAR" ] || fallar "no existe $JAR (compile sin --sin-compilar-java)"

echo
echo "Combinaciones: $(wc -l < "$COMBINACIONES") · válidas según Prolog: $(grep -c '"cumple":true' "$RESULTADOS" || true)"
etapa "Etapa 4 (Java): interfaz" java -jar "$JAR" "${MODO_JAVA[@]}" --resultados "$RESULTADOS" \
    --catalogo "$CATALOGO_COMP" --catalogo "$CATALOGO_FIS"