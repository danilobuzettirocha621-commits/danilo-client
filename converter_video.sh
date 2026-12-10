#!/usr/bin/env bash
# Uso: ./converter_video.sh video.mp4 [segundos] [largura] [inicio] [corte_lados_px]
# Gera os quadros (15 fps) e o audio em src/main/resources/assets/danilo_aura/
# Precisa do ffmpeg instalado.
set -e
IN="$1"; SECS="${2:-15}"; WIDTH="${3:-420}"; START="${4:-0}"; SIDE="${5:-0}"
OUT="src/main/resources/assets/danilo_aura"
mkdir -p "$OUT/textures/gui/bg" "$OUT/sounds"
rm -f "$OUT"/textures/gui/bg/f_*.png
ffmpeg -y -ss "$START" -t "$SECS" -i "$IN" \
  -vf "crop=iw-2*${SIDE}:ih:${SIDE}:0,fps=15,scale=${WIDTH}:-2" -start_number 1 "$OUT/textures/gui/bg/f_%d.png"
ffmpeg -y -ss "$START" -t "$SECS" -i "$IN" -vn -c:a libvorbis -q:a 4 -ac 2 "$OUT/sounds/menu_music.ogg"
echo "Pronto: $(ls "$OUT"/textures/gui/bg | wc -l) quadros + audio."
