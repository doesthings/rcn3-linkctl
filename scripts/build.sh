#!/bin/sh
# Builds the companion APK without Gradle: javac + aapt2 + d8 + zipalign + apksigner.
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
SDK=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}

JAR=""
for jar in "$SDK"/platforms/android-*/android.jar; do
    [ -f "$jar" ] && JAR="$jar"
done
[ -n "$JAR" ] || { echo "error: android.jar not found" >&2; exit 1; }

tool() {
    found=""
    for cand in "$SDK"/build-tools/*/"$1"; do
        [ -x "$cand" ] && found="$cand"
    done
    [ -n "$found" ] || { echo "error: $1 not found in $SDK/build-tools" >&2; exit 1; }
    printf '%s' "$found"
}
AAPT2=$(tool aapt2); D8=$(tool d8); ZIPALIGN=$(tool zipalign); APKSIGNER=$(tool apksigner)

WORK="$ROOT/build"
rm -rf "$WORK"
mkdir -p "$WORK/classes" "$WORK/dex" "$WORK/stage"

# Generate R.java first so the app sources compile.
"$AAPT2" link -o "$WORK/res-only.apk" -I "$JAR" \
    --manifest "$ROOT/app/src/main/AndroidManifest.xml" \
    --min-sdk-version 24 --target-sdk-version 34 \
    --java "$WORK/gen" \
    "$("$AAPT2" compile --dir "$ROOT/app/src/main/res" -o "$WORK/res.zip" && printf '%s' "$WORK/res.zip")"
find "$ROOT/app/src/main/java" "$WORK/gen" -name '*.java' > "$WORK/sources.txt"
javac --release 8 -cp "$JAR" -d "$WORK/classes" @"$WORK/sources.txt"
"$D8" --min-api 24 --output "$WORK/dex" $(find "$WORK/classes" -name '*.class')

"$AAPT2" link -o "$WORK/unsigned.apk" -I "$JAR" \
    --manifest "$ROOT/app/src/main/AndroidManifest.xml" \
    --min-sdk-version 24 --target-sdk-version 34 "$WORK/res.zip"

cp "$WORK/dex/classes.dex" "$WORK/stage/classes.dex"
(cd "$WORK/stage" && zip -qr ../withdex.apk classes.dex)
# merge dex into the aapt2 apk (replace/add classes.dex)
python3 - "$WORK/unsigned.apk" "$WORK/withdex.apk" "$WORK/merged.apk" <<'PY'
import sys, zipfile
out_path = sys.argv[3]
zin = zipfile.ZipFile(sys.argv[1])
extra = zipfile.ZipFile(sys.argv[2])
dex = extra.read("classes.dex")
zout = zipfile.ZipFile(out_path, "w", zipfile.ZIP_DEFLATED)
seen = set()
for item in zin.infolist():
    data = zin.read(item.filename)
    if item.filename == "classes.dex":
        data = dex
    seen.add(item.filename)
    info = zipfile.ZipInfo(item.filename, date_time=item.date_time)
    info.compress_type = item.compress_type
    info.external_attr = item.external_attr
    zout.writestr(info, data)
if "classes.dex" not in seen:
    zout.writestr("classes.dex", dex)
zout.close()
PY

"$ZIPALIGN" -f -p 4 "$WORK/merged.apk" "$WORK/aligned.apk"

KEYSTORE="$ROOT/keystore/linkctl-control.keystore"
mkdir -p "$(dirname "$KEYSTORE")"
if [ ! -f "$KEYSTORE" ]; then
    keytool -genkeypair -keystore "$KEYSTORE" -storepass linkctl-control \
        -keypass linkctl-control -alias linkctl -keyalg RSA -keysize 2048 \
        -validity 36500 -dname "CN=LinkCtl Control, O=LinkCtl" >/dev/null 2>&1
fi
mkdir -p "$ROOT/app/build"
"$APKSIGNER" sign --ks "$KEYSTORE" --ks-pass pass:linkctl-control \
    --key-pass pass:linkctl-control --ks-key-alias linkctl \
    --out "$ROOT/app/build/linkctl-control.apk" "$WORK/aligned.apk"
"$APKSIGNER" verify "$ROOT/app/build/linkctl-control.apk"
echo "wrote $ROOT/app/build/linkctl-control.apk"
