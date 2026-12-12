#!/usr/bin/env bash
# Only a disposable CI emulator may be modified. Install a fresh copy of the
# same candidate APK, without retaining any package data or test APK.
set -euo pipefail
pkg=com.felipeserver.nous.spatial.sample
[[ "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" == 1 ]] || { echo "Disposable emulator required" >&2; exit 1; }
mkdir -p captures/library-install
app="$(find spatial-sample/build/outputs/apk/debug -maxdepth 1 -name '*.apk' -print -quit)"
test -s "$app"
sha256sum "$app" > captures/library-install/apk.sha256
if adb shell pm path "$pkg" | grep -q '^package:'; then
  adb uninstall "$pkg" | tee captures/library-install/uninstall.txt
fi
if adb shell pm path "$pkg" | grep -q '^package:'; then
  echo "Existing sample package was not removed" >&2
  exit 1
fi
adb install "$app" | tee captures/library-install/install.txt
grep -q '^Success' captures/library-install/install.txt
adb shell pm path "$pkg" | tee captures/library-install/installed-package.txt
grep -q '^package:' captures/library-install/installed-package.txt
# Package manager's real launcher resolution; do not imply the library is
# currently the launcher. The default must remain unchanged until migration.
adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -p "$pkg" | tee captures/library-install/launcher.txt
grep -Eq 'com\.felipeserver\.nous\.spatial\.sample/(\.ContinuousCatalogueActivity|com\.felipeserver\.nous\.spatial\.sample\.ContinuousCatalogueActivity)$' captures/library-install/launcher.txt
