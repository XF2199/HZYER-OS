#!/usr/bin/env sh
set -eu
VERSION="8.13"
ROOT="${HOME}/.win10-desktop-gradle"
DIST="${ROOT}/gradle-${VERSION}"
if [ ! -x "${DIST}/bin/gradle" ]; then
  mkdir -p "${ROOT}"
  echo "[Windows10 Desktop] Downloading Gradle ${VERSION} ..."
  curl -fL "https://services.gradle.org/distributions/gradle-${VERSION}-bin.zip" -o "${ROOT}/gradle.zip"
  unzip -oq "${ROOT}/gradle.zip" -d "${ROOT}"
fi
exec "${DIST}/bin/gradle" "$@"
