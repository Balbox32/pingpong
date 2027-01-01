#!/bin/bash
# first line of ci/mode: build | client ; the remaining lines list the scenes to photograph
mkdir -p ci/out; rm -rf ci/out/*
MODE=$(head -1 ci/mode); tail -n +2 ci/mode > /tmp/shots; export SHOTS_FILE=/tmp/shots
gradle build -x test --console=plain --no-daemon > /tmp/build.log 2>&1; RC=$?
if [ $RC -ne 0 ]; then grep -vE "^> Task .*(UP-TO-DATE|NO-SOURCE)|^Picked up" /tmp/build.log | head -c 200000 > ci/out/build.log; echo "BUILD FAILED" > ci/out/status; exit 1; fi
echo "BUILD OK" > ci/out/status
if [ "$MODE" = jar -o "$MODE" = server ]; then cp build/libs/*.jar ci/out/; rm -f ci/out/*-sources.jar; fi
if [ "$MODE" = server ]; then
  mkdir -p run; echo eula=true > run/eula.txt; printf 'online-mode=false\nlevel-seed=7\n' > run/server.properties
  (sleep 75; echo "execute in minecraft:the_end run locate structure endupdate:observatory"; echo "execute in minecraft:the_end run locate biome endupdate:inkfen"; echo "execute in minecraft:the_end run forceload add 1600 1600 1750 1750"; sleep 45; echo stop; sleep 15) | timeout 220 gradle runServer --console=plain --no-daemon > /tmp/server.log 2>&1
  grep -v "^> Task" /tmp/server.log | tail -c 40000 > ci/out/server.log
fi
if [ "$MODE" = client ]; then
  sudo apt-get update -qq >/dev/null; sudo apt-get install -y -qq xvfb libgl1-mesa-dri mesa-utils libopenal1 > /dev/null; pip install -q --break-system-packages pillow >/dev/null 2>&1
  export LIBGL_ALWAYS_SOFTWARE=1 ALSOFT_DRIVERS=null
  ( while sleep 4; do if [ $(grep -c 'Preparing spawn area' /tmp/client.log 2>/dev/null || echo 0) -gt 24 ]; then for p in $(pgrep -f devlaunchinjector); do jstack $p >> ci/out/jstack.txt 2>/dev/null; done; break; fi; done ) &
  ( sleep 600; for p in $(pgrep -f devlaunchinjector); do jstack $p > ci/out/jstack-late.txt 2>/dev/null; done ) &
  for try in 1 2; do
  timeout 780 xvfb-run -a -s "-screen 0 1920x1080x24" gradle runClientGameTest --console=plain --no-daemon > /tmp/client.log 2>&1; RC=$?
    grep -q 'Timeout loading world' /tmp/client.log || break
  done
  echo "CLIENT exit $RC" >> ci/out/status
  grep -vE "UBO, capacity|Can't keep up" /tmp/client.log > /tmp/c2.log; head -c 90000 /tmp/c2.log > ci/out/client-head.log; tail -c 60000 /tmp/c2.log > ci/out/client-tail.log
  find build/run run -name "*.png" -path "*screenshots*" 2>/dev/null | while read f; do python3 - "$f" <<'P' || cp "$f" ci/out/
import sys,os
from PIL import Image
f=sys.argv[1]; Image.open(f).convert('RGB').save('ci/out/'+os.path.basename(f)[:-4]+'.jpg',quality=88)
P
  done
  find build/run run -path "*crash-reports*" -name "*.txt" 2>/dev/null | while read f; do cp "$f" ci/out/; done
fi
exit 0
