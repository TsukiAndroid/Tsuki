#!/usr/bin/env python3
"""Sign an already-built Kotatsu parser dex bundle without executing parser build code."""

import argparse
import base64
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile
import zipfile

MAX_BUNDLE_SIZE = 64 * 1024 * 1024
DEX_NAME = re.compile(r"classes[0-9]{0,2}\.dex\Z")
SAFE_NAME = re.compile(r"[A-Za-z0-9._-]{1,120}\.zip\Z")
SAFE_REVISION = re.compile(r"[A-Za-z0-9._-]{1,64}\Z")
SHA256 = re.compile(r"[0-9a-f]{64}\Z")


def run_openssl(args, data=None):
    return subprocess.run(
        ["openssl", *args],
        input=data,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        check=True,
    ).stdout


def sha256_file(path):
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--bundle", required=True, type=Path)
    parser.add_argument("--api", required=True, type=int)
    parser.add_argument("--version", required=True, type=int)
    parser.add_argument("--revision", required=True)
    parser.add_argument("--public-key", required=True)
    parser.add_argument("--output-dir", required=True, type=Path)
    args = parser.parse_args()

    private_pem = os.environ.get("PARSERS_SIGNING_KEY", "")
    if "-----BEGIN PRIVATE KEY-----" not in private_pem:
        raise SystemExit("PARSERS_SIGNING_KEY must be a PKCS#8 PEM private key.")

    api = args.api
    version = args.version
    revision = args.revision
    min_sdk = 26
    if api <= 0 or version <= 0 or not SAFE_REVISION.fullmatch(revision):
        raise SystemExit("Unexpected parser bundle metadata.")

    bundle = args.bundle
    if not bundle.is_file() or not SAFE_NAME.fullmatch(bundle.name):
        raise SystemExit("The parser archive has an unexpected name.")
    archive_size = bundle.stat().st_size
    if archive_size <= 0 or archive_size > MAX_BUNDLE_SIZE:
        raise SystemExit("The parser archive size is outside the accepted limit.")
    archive_hash = sha256_file(bundle)

    dex_files = []
    with zipfile.ZipFile(bundle, "r") as archive:
        entries = sorted((info for info in archive.infolist() if not info.is_dir()), key=lambda info: info.filename)
        if not entries or len(entries) > 16:
            raise SystemExit("The parser archive must contain between 1 and 16 dex files.")
        if sum(info.file_size for info in entries) > MAX_BUNDLE_SIZE:
            raise SystemExit("The uncompressed parser dex files exceed the accepted size limit.")
        for info in entries:
            if not DEX_NAME.fullmatch(info.filename):
                raise SystemExit(f"Unexpected entry in parser archive: {info.filename}")
            if info.file_size <= 0 or info.file_size > MAX_BUNDLE_SIZE:\n                raise SystemExit(f"Unexpected dex size: {info.filename}")\n            data = archive.read(info)
            dex_files.append({
                "name": info.filename,
                "size": len(data),
                "sha256": hashlib.sha256(data).hexdigest(),
            })

    payload_object = {
        "format": 1,
        "api": api,
        "version": version,
        "revision": revision,
        "minSdk": min_sdk,
        "file": bundle.name,
        "size": archive_size,
        "sha256": archive_hash,
        "dex": dex_files,
    }
    payload = json.dumps(payload_object, separators=(",", ":"), ensure_ascii=False).encode("utf-8")

    args.output_dir.mkdir(parents=True, exist_ok=True)
    manifest_path = args.output_dir / f"parsers-v{api}.json"

    with tempfile.TemporaryDirectory(prefix="tsuki-parser-sign-") as temp:
        temp_dir = Path(temp)
        private_path = temp_dir / "private.pem"
        public_der_path = temp_dir / "public.der"
        public_pem_path = temp_dir / "public.pem"
        signature_path = temp_dir / "signature.der"

        private_path.write_text(private_pem, encoding="utf-8")
        private_path.chmod(0o600)
        public_der_path.write_bytes(base64.b64decode(args.public_key, validate=True))
        run_openssl(["pkey", "-pubin", "-inform", "DER", "-in", str(public_der_path),
                     "-pubout", "-out", str(public_pem_path)])
        signature = run_openssl(["dgst", "-sha256", "-sign", str(private_path)], payload)
        signature_path.write_bytes(signature)
        run_openssl(["dgst", "-sha256", "-verify", str(public_pem_path),
                     "-signature", str(signature_path)], payload)

    envelope = {
        "payload": base64.b64encode(payload).decode("ascii"),
        "signature": base64.b64encode(signature).decode("ascii"),
    }
    manifest_path.write_text(json.dumps(envelope, separators=(",", ":")) + "\n", encoding="utf-8")
    print(f"Signed parser bundle {revision} (API {api}, version {version})")
    print(f"Manifest: {manifest_path}")


if __name__ == "__main__":
    main()
