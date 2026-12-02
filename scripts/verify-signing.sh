#!/usr/bin/env bash
set -euo pipefail

PACKAGE_NAME="com.samuderakepri"
KEY_ALIAS="SAMUDERAKEPRI"
SHA256_REGISTERED="F2:40:8C:93:E2:4F:0E:68:B2:47:1C:91:BE:F1:61:B3:78:CE:BD:FC:1B:B4:5A:ED:99:D4:44:06:E4:86:24:8E"
SHA256_VERIFIED="83:2C:F9:51:CC:3F:13:9A:8F:EC:06:65:E7:E4:76:9F:68:1F:33:EC:F5:81:94:C8:3A:5D:BB:DA:0F:9D:2F:06"
ASSETLINKS_FILE="public/.well-known/assetlinks.json"

echo "=== Verifikasi Signing Key & Digital Asset Links: ${PACKAGE_NAME} ==="
echo "Package Name      : ${PACKAGE_NAME}"
echo "Key Alias         : ${KEY_ALIAS}"
echo "SHA-256 Terdaftar : ${SHA256_REGISTERED}"
echo "SHA-256 Terverif. : ${SHA256_VERIFIED}"
echo

if [[ ! -f "${ASSETLINKS_FILE}" ]]; then
  echo "ERROR: ${ASSETLINKS_FILE} tidak ditemukan." >&2
  exit 1
fi

if grep -q "${PACKAGE_NAME}" "${ASSETLINKS_FILE}" \
  && grep -q "${SHA256_REGISTERED}" "${ASSETLINKS_FILE}" \
  && grep -q "${SHA256_VERIFIED}" "${ASSETLINKS_FILE}"; then
  echo "OK: ${ASSETLINKS_FILE} memuat ${PACKAGE_NAME} beserta kedua SHA-256 referensi."
else
  echo "ERROR: ${ASSETLINKS_FILE} belum sinkron dengan package/SHA-256 referensi." >&2
  exit 1
fi

if [[ $# -eq 0 ]]; then
  echo
  echo "Untuk memeriksa file .jks lokal secara langsung, jalankan:"
  echo "  keytool -list -v -keystore <file-keystore>.jks -alias ${KEY_ALIAS}"
  echo "atau:"
  echo "  npm run verify:signing -- <file-keystore>.jks"
  exit 0
fi

KEYSTORE_PATH="$1"
if [[ ! -f "${KEYSTORE_PATH}" ]]; then
  echo "ERROR: File keystore tidak ditemukan: ${KEYSTORE_PATH}" >&2
  exit 1
fi

if ! command -v keytool >/dev/null 2>&1; then
  echo "ERROR: Perintah 'keytool' tidak tersedia di environment ini. Jalankan secara lokal:" >&2
  echo "  keytool -list -v -keystore \"${KEYSTORE_PATH}\" -alias ${KEY_ALIAS}" >&2
  exit 1
fi

OUTPUT="$(keytool -list -v -keystore "${KEYSTORE_PATH}" -alias "${KEY_ALIAS}")"
FOUND_SHA256="$(echo "${OUTPUT}" | awk -F'SHA256:' '/SHA256:/ {gsub(/^[ \t]+|[ \t]+$/, "", $2); print toupper($2); exit}')"

echo "SHA-256 Keystore  : ${FOUND_SHA256:-tidak terbaca}"
if [[ "${FOUND_SHA256}" == "${SHA256_REGISTERED}" || "${FOUND_SHA256}" == "${SHA256_VERIFIED}" ]]; then
  echo "SUKSES: Sidik jari SHA-256 cocok dengan referensi resmi Samudera Kepri."
else
  echo "PERINGATAN: Sidik jari SHA-256 pada keystore tidak cocok dengan daftar referensi." >&2
  exit 2
fi
