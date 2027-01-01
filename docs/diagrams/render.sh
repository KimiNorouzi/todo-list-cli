#!/usr/bin/env bash
# Draws every diagram again. Needs Python 3, Java, Graphviz and plantuml.jar:
#   PLANTUML_JAR=/path/to/plantuml.jar ./render.sh
set -e
cd "$(dirname "$0")"
python3 domain-stories/render.py
java -Djava.awt.headless=true -jar "${PLANTUML_JAR:?set PLANTUML_JAR first}" -tsvg -nometadata -o ../images uml/*.puml
