#!/usr/bin/env python3
"""Verify cost repository links, release metadata, and public-tree hygiene."""
from __future__ import annotations

import json
from pathlib import Path
import re
import subprocess
import sys
from urllib.parse import unquote, urlsplit
import xml.etree.ElementTree as ET


ROOT = Path(__file__).resolve().parents[1]
DOCUMENTS = (
    "README.md",
    "CONTRIBUTING.md",
    "PRIVACY.md",
    "SECURITY.md",
    "docs/BUILDING.md",
    "docs/decisions-bookkeeping-app.md",
)
ANDROID = "{http://schemas.android.com/apk/res/android}"
FORBIDDEN_SUFFIXES = {".apk", ".aab", ".jks", ".keystore"}
FORBIDDEN_NAMES = {"local.properties", "keystore.properties", ".env"}
SECRET_PATTERNS = {
    "private key": re.compile(r"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----"),
    "GitHub token": re.compile(r"\b(?:gh[pousr]_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,})"),
    "OpenAI-style key": re.compile(r"\bsk-[A-Za-z0-9_-]{20,}"),
    "local Windows user path": re.compile(r"(?i)C:\\Users\\"),
}


def fail(message: str) -> None:
    raise ValueError(message)


def tracked_files() -> list[str]:
    result = subprocess.run(
        ["git", "ls-files", "-z", "--cached", "--others", "--exclude-standard"],
        cwd=ROOT,
        check=True,
        capture_output=True,
    )
    return [item.decode("utf-8") for item in result.stdout.split(b"\0") if item]


def path_for(source: str, link: str) -> Path | None:
    parsed = urlsplit(link)
    if parsed.scheme or parsed.netloc or not parsed.path:
        return None
    target = (ROOT / source).parent.joinpath(unquote(parsed.path)).resolve()
    if not target.is_relative_to(ROOT):
        fail(f"{source}: link escapes repository: {link}")
    return target


def check_links() -> int:
    checked = 0
    images: set[Path] = set()
    for source in DOCUMENTS:
        document = ROOT / source
        if not document.is_file():
            fail(f"Required document is missing: {source}")
        text = document.read_text(encoding="utf-8")
        links = [
            (link, is_image)
            for is_image, link in re.findall(r"(!?)\[[^\]\n]+\]\(([^)\n]+)\)", text)
        ]
        links += [(link, True) for link in re.findall(r'<img[^>]+src="([^"]+)"', text)]
        for raw, is_image in links:
            target = path_for(source, raw.strip().strip("<>"))
            if target is None:
                continue
            checked += 1
            if not target.exists():
                fail(f"{source}: local link target is missing: {raw}")
            if is_image:
                images.add(target)
    for image in (ROOT / "docs/images").glob("*.png"):
        if image.resolve() not in images:
            fail(f"Unreferenced documentation image: {image.relative_to(ROOT)}")
    return checked


def check_version() -> str:
    version_file = ROOT / "version.json"
    data = json.loads(version_file.read_text(encoding="utf-8"))
    app_version = data.get("appVersion")
    version_code = data.get("androidVersionCode")
    if not isinstance(app_version, str) or not re.fullmatch(r"\d+\.\d+\.\d+", app_version):
        fail("version.json: appVersion must use major.minor.patch")
    if type(version_code) is not int or not 1 <= version_code <= 2_100_000_000:
        fail("version.json: androidVersionCode is invalid")
    gradle = (ROOT / "app/build.gradle").read_text(encoding="utf-8")
    for required in (
        'rootProject.file("version.json")',
        "versionCode costVersion.androidVersionCode as int",
        "versionName costVersion.appVersion",
    ):
        if required not in gradle:
            fail(f"app/build.gradle does not read release metadata: {required}")
    if re.search(r"\bversion(?:Code|Name)\s+[\"']?\d", gradle):
        fail("app/build.gradle contains a duplicate hard-coded version")
    manifest = ET.parse(ROOT / "app/src/main/AndroidManifest.xml").getroot()
    if any(ANDROID + field in manifest.attrib for field in ("versionName", "versionCode")):
        fail("AndroidManifest.xml must not duplicate the app version")
    return app_version


def check_public_tree(files: list[str]) -> None:
    for file in files:
        path = Path(file)
        if path.suffix.lower() in FORBIDDEN_SUFFIXES or path.name in FORBIDDEN_NAMES:
            fail(f"Private or generated artifact is tracked: {file}")
        if file.startswith((".tmp/", "build/", "app/build/", ".gradle/")):
            fail(f"Local build output is tracked: {file}")
        if path.suffix.lower() in {".png", ".jpg", ".jpeg", ".jar", ".xml"}:
            continue
        text = (ROOT / file).read_text(encoding="utf-8")
        for label, pattern in SECRET_PATTERNS.items():
            if pattern.search(text):
                fail(f"Potential {label} in {file}")
    required = {
        "README.md",
        "LICENSE",
        "PRIVACY.md",
        "CONTRIBUTING.md",
        "SECURITY.md",
        "version.json",
        "gradlew",
        "gradlew.bat",
        "gradle/wrapper/gradle-wrapper.jar",
        ".github/workflows/android.yml",
    }
    missing = sorted(required - set(files))
    if missing:
        fail("Required public files are missing: " + ", ".join(missing))
    mode = subprocess.run(
        ["git", "ls-files", "-s", "gradlew"],
        cwd=ROOT,
        check=True,
        capture_output=True,
        text=True,
    ).stdout.split()
    if not mode or mode[0] != "100755":
        fail("gradlew must be executable in Git")


def check_offline_manifest() -> None:
    manifest = ET.parse(ROOT / "app/src/main/AndroidManifest.xml").getroot()
    permissions = {
        item.attrib.get(ANDROID + "name", "")
        for item in manifest.findall("uses-permission")
    }
    forbidden = {
        "android.permission.INTERNET",
        "android.permission.ACCESS_NETWORK_STATE",
        "android.permission.ACCESS_WIFI_STATE",
    }
    found = sorted(permissions & forbidden)
    if found:
        fail("Offline application declares network permission: " + ", ".join(found))


def main() -> None:
    files = tracked_files()
    version = check_version()
    checked = check_links()
    check_public_tree(files)
    check_offline_manifest()
    print(f"PASS: {checked} local links, version {version}, public tree and offline permissions")


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError, subprocess.CalledProcessError) as error:
        print(f"FAIL: {error}", file=sys.stderr)
        raise SystemExit(1)
