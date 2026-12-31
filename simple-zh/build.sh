#!/usr/bin/env bash
set -euo pipefail
: "${S:?tools prefix}" "${SIGN:?private signing directory}"
mkdir -p out
work=$(mktemp -d out/build.XXXXXXXX)
jar=$S/share/java/com.android.android-23.jar
mkdir -p "$work"/{classes,assets,src}
cp speech/*.mp3 "$work/assets/"
python3 -c 'import json, pathlib; assert set(json.load(open("prompts.json")))=={p.stem for p in pathlib.Path("speech").glob("*.mp3")}'
source ./inputs.sh
javac --release 8 -encoding UTF-8 -classpath "$jar" -d "$work/classes" Base.java Play.java "$work"/src/*.java
java -cp "$S/share/java/com.android.dx.jar" com.android.dx.command.Main --dex --output="$work/classes.dex" "$work/classes"
aapt package -M AndroidManifest.xml -S res -I "$jar" -F "$work/base.apk"
(cd "$work" && zip -0qr base.apk classes.dex assets && if test -d lib; then zip -0qr base.apk lib; fi)
zipalign 4 "$work/base.apk" "$work/aligned.apk"
signer=$S/share/java/apksigner.jar
java -jar "$signer" sign --ks "$SIGN/release.p12" --ks-pass "file:$SIGN/password" --out "$work/Play.apk" "$work/aligned.apk"
java -jar "$signer" verify "$work/Play.apk"
echo "$work/Play.apk"
