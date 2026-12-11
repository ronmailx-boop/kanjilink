#!/usr/bin/env bash
# mix.sh VOICE.mp3 MUSIC.mp3 OUT.mp3  -> 37.5 s: voice on top, music looped, ducked under the voice, faded out, loudnorm -16 LUFS
set -euo pipefail
ffmpeg -hide_banner -loglevel error -y -i "$1" -stream_loop -1 -i "$2" -filter_complex \
"[1:a]aformat=sample_rates=44100:channel_layouts=stereo,volume=0.30,atrim=0:37.5,afade=t=in:d=0.6,afade=t=out:st=35.3:d=2.2[m];\
[0:a]aformat=sample_rates=44100:channel_layouts=stereo,apad=whole_dur=37.5,asplit=2[v][sc];\
[m][sc]sidechaincompress=threshold=0.02:ratio=6:attack=30:release=500[md];\
[v][md]amix=inputs=2:duration=first:normalize=0,atrim=0:37.5,loudnorm=I=-16:TP=-1.5:LRA=11[out]" \
-map "[out]" -ar 44100 -c:a libmp3lame -b:a 192k "$3"
