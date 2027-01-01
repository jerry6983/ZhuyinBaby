#!/bin/bash
# 在模擬器打開每個畫面並截圖
ROT=$1; mkdir -p shots; P=com.jerry.zhuyinbaby
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell settings put secure immersive_mode_confirmations confirmed
adb shell settings put system accelerometer_rotation 0; adb shell settings put system user_rotation $1; adb shell wm user-rotation lock $1; adb shell settings put global hide_error_dialogs 1; sleep 4
adb exec-out screencap -p > /tmp/p.png; read W H < <(python3 -c "import struct;d=open('/tmp/p.png','rb').read(24);print(*struct.unpack('>II',d[16:24]))"); echo "SIZE $W $H"
adb logcat -c
tap() { adb shell input tap $((W*$1/100)) $((H*$2/100)); }
go() { adb shell am force-stop com.google.android.apps.nexuslauncher; adb shell am force-stop $P; adb shell wm user-rotation lock $ROT; adb shell am start -W -n $P/.MainActivity --es go "$1" >/dev/null; sleep ${2:-4}; }
shot() { adb exec-out screencap -p > shots/$1.png; }
L=0; [ $W -gt $H ] && L=1
go home 6; for s in home all book parent sleep; do go $s 5; shot $s; done
go home 5; [ $L = 1 ] && tap 25 45 || tap 50 42; sleep 1.2; shot wave
go meet 5; shot meet; for i in 1 2 3; do [ $L = 1 ] && tap 68 45 || tap 50 62; sleep 1; done; shot meet3
go paint 4; shot paint; for y in 44 47 50 53 56 59 62 65 68 71 74 77 80 83 86 89 92; do if [ $L = 1 ]; then adb shell input swipe $((W*46/100)) $((H*(y*2-90)/100)) $((W*92/100)) $((H*(y*2-90)/100)) 200; else adb shell input swipe $((W*8/100)) $((H*y/100)) $((W*92/100)) $((H*y/100)) 200; fi; [ $y = 65 ] && shot paint_mid; done; sleep 0.3; shot paint_done
go find2 4; shot find2; go find3 4; shot find3
if [ $L = 1 ]; then for x in 52 92; do tap $x 62; sleep 0.8; shot find3_$x; done; else for x in 18 82; do tap $x 82; sleep 0.8; shot find3_$x; done; fi
go feed 4; shot feed; [ $L = 1 ] && tap 50 26 || tap 50 19; sleep 1.6; shot fed; sleep 4; shot finish
go game6 4; shot finish6
adb logcat -d | grep -E "FATAL|AndroidRuntime|$P.*Exception" > shots/crash.txt || true
adb logcat -d | grep -i -E "zhuyinbaby" | tail -60 > shots/log.txt || true
exit 0
