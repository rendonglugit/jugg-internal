#!/usr/bin/env python3
"""Maintain and build the reviewed internal fork without publishing artifacts."""
import argparse
import hashlib
import io
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
BASELINE = ROOT / "internal/privacy-baseline.json"
UPSTREAM = "https://github.com/tencentmusic/jugg.git"
NETWORK = re.compile(r"https?://|okhttp|java\.net|Socket|JSch|rsync|upload|telemetry|report_event|ProcessBuilder|\.execute\(", re.I)


def run(args, **kwargs):
    return subprocess.run(args, cwd=ROOT, check=True, **kwargs)


def git(*args):
    return run(["git", *args], capture_output=True, text=True).stdout.strip()


def checked_relative_link(path, names):
    """Retain upstream tracked relative symlinks without following or archiving outside files."""
    link = os.readlink(path)
    if os.path.isabs(link):
        raise SystemExit(f"Absolute source symlink refused: {path.name}")
    try:
        target = (path.parent / link).resolve(strict=True)
        relative = target.relative_to(ROOT.resolve()).as_posix()
    except (ValueError, OSError, RuntimeError):
        raise SystemExit(f"Source symlink escapes repository or is broken: {path.name}")
    if relative not in names or not target.is_file():
        raise SystemExit(f"Source symlink must refer to a tracked regular file: {path.name}")
    return link


def source_archive(destination):
    import tarfile
    names = set(filter(None, git("ls-files", "--cached", "-z").split("\0")))
    with tarfile.open(destination, "w:gz", compresslevel=1, dereference=False) as tar:
        for name in sorted(names):
            path = ROOT / name
            if path.is_symlink():
                checked_relative_link(path, names)
            elif not path.is_file():
                raise SystemExit(f"Cannot include non-regular tracked source: {name}")
            try:
                path.parent.resolve().relative_to(ROOT.resolve())
            except ValueError:
                raise SystemExit(f"Source parent escapes repository: {name}")
            tar.add(path, arcname=name, recursive=False)


def snapshot():
    files = git("ls-files", "--cached", "--others", "--exclude-standard", "-z").split("\0")
    result = {}
    for name in sorted(set(files)):
        if not name or ("/src/test/" in name and "/privacy/" not in name and
                        not name.endswith("diagnostics/IssueReportBundleBuilderTest.kt")) or "/src/androidTest/" in name:
            continue
        selected = (name.startswith(("main/", "idea/", "jvmti_agent/", "deploy_compat/",
                                    "platform_compat/", "aapt2-inclink/", "cmd_line/", "custom_compilers/",
                                    "gradle/", "docs/skills/", "tools/", "third_party/", ".github/workflows/"))
                    or name in ("build.gradle", "settings.gradle", "gradle.properties", "gradlew", "gradlew.bat", ".gitattributes", ".gitmodules")
                    or name in ("internal/manage.py", "internal/build.gradle", "internal/test_manage.py")
                    or "/src/test/java/com/sickworm/intellij/jugg/privacy/" in name)
        path = ROOT / name
        if selected and path.is_symlink():
            link = checked_relative_link(path, set(files))
            result[name] = hashlib.sha256(b"symlink\0" + os.fsencode(link)).hexdigest()
        elif selected and path.is_file():
            result[name] = hashlib.sha256(path.read_bytes()).hexdigest()
    return result


def audit(accept=False):
    active_workflows = list((ROOT / ".github/workflows").glob("*.yml")) + list((ROOT / ".github/workflows").glob("*.yaml"))
    if active_workflows:
        raise SystemExit("Disable or move upstream GitHub workflows before internal builds.")
    current = snapshot()
    previous = json.loads(BASELINE.read_text())["files"] if BASELINE.exists() else {}
    changed = sorted(name for name in current.keys() | previous.keys() if current.get(name) != previous.get(name))
    if accept:
        BASELINE.write_text(json.dumps({"upstream": git("merge-base", "HEAD", "refs/internal/upstream"),
                                        "files": current}, indent=2, sort_keys=True) + "\n")
        print(f"Recorded human-reviewed baseline: {len(current)} files.")
        return
    if changed:
        print("Privacy review required; build refused. Changed production/build inputs:")
        for name in changed:
            print(f"  {name}")
            path = ROOT / name
            if path.is_file() and path.stat().st_size < 1_000_000:
                lines = path.read_text(errors="replace").splitlines()
                for number, line in enumerate(lines, 1):
                    if NETWORK.search(line):
                        print(f"    line {number}: network/process-related content (inspect locally)")
        raise SystemExit(1)
    print(f"Privacy baseline matched: {len(current)} files. This is a review gate, not a proof of zero network traffic.")


def sync(ref):
    if git("status", "--porcelain"):
        raise SystemExit("Commit or stash local changes before syncing.")
    if git("branch", "--show-current") in ("main", "master"):
        raise SystemExit("Switch to your internal branch before syncing.")
    if git("remote", "get-url", "upstream") != UPSTREAM:
        raise SystemExit("The upstream remote must point to the official repository.")
    run(["git", "fetch", "upstream", ref])
    run(["git", "update-ref", "refs/internal/upstream", "FETCH_HEAD"])
    run(["git", "merge", "--no-ff", "--no-edit", "-m",
         f"[feature][repo] sync upstream {ref} for internal builds", "FETCH_HEAD"])
    audit()


def inspect_jar(data, label):
    forbidden = (b"okhttp3/Request", b"java/net/HttpURLConnection", b"java/net/URLConnection",
                 b"com/jcraft/jsch/JSch", b"com/jcraft/jsch/Session", b"java/net/http/HttpClient", b"com/sun/net/httpserver", b"java/net/ServerSocket", b"java/net/Socket")
    seen = set()
    with zipfile.ZipFile(io.BytesIO(data)) as jar:
        for name in jar.namelist():
            if name.endswith("/InstallJuggSkillsDialog.class"):
                raise SystemExit("Removed agent installation UI found in JAR")
            if name.startswith("docs/skills/") or name.endswith("docs-skills.zip"):
                raise SystemExit("Agent skills or CLI payload found in JAR")
            if re.search(r"(^|/)(sshpass[^/]*|askpass\.exe)$", name, re.I):
                raise SystemExit("Remote SSH helper executable found in JAR")
            if name.endswith("config/servers.json"):
                raise SystemExit("Backend server configuration found in JAR")
            if name == "META-INF/plugin.xml":
                descriptor = jar.read(name).decode()
                if "<id>com.sickworm.jugg.internal</id>" not in descriptor:
                    raise SystemExit("Unexpected plugin ID")
                if any(action in descriptor for action in ("jugg.ReportIssueAction", "jugg.InstallSkillAction", "jugg.CheckJuggUpdateAction")):
                    raise SystemExit("Disabled feature action found in plugin descriptor")
                seen.add("descriptor")
            if name.startswith("com/sickworm/intellij/jugg/") and name.endswith(".class"):
                bytecode = jar.read(name)
                if any(symbol in bytecode for symbol in forbidden):
                    raise SystemExit(f"Forbidden outbound transport in {label}!{name}")
                if name.endswith("/McpLocalServer.class") and any(symbol in bytecode for symbol in (b"com/sun/net/httpserver", b"java/net/ServerSocket", b"java/net/InetSocketAddress")):
                    raise SystemExit("MCP listener transport found in local-only plugin")
                if name.endswith(("/JuggSkillInstaller.class", "/JuggHookInstaller.class", "/JuggCliAutoUpdater.class", "/CodexPermissionRuleInstaller.class")) and any(symbol in bytecode for symbol in (b"java/io/FileOutputStream", b"java/nio/file/Files", b"java/util/zip/ZipInputStream", b"java/lang/ProcessBuilder")):
                    raise SystemExit("Agent installer/updater write implementation found in local-only plugin")
                seen.add(name)
    return seen


def verify_zip(path):
    seen = set()
    with zipfile.ZipFile(path) as archive:
        for entry in archive.namelist():
            if re.search(r"(^|/)(sshpass[^/]*|askpass\.exe)$", entry, re.I):
                raise SystemExit("Remote SSH helper executable found in ZIP")
            if entry.endswith("config/servers.json"):
                raise SystemExit("Backend server configuration found in ZIP")
            if "/docs/skills/" in entry or entry.endswith("docs-skills.zip") or "/standalone/" in entry or entry.endswith("standalone_bundle_manifest.json"):
                raise SystemExit("Agent skills or CLI payload found in ZIP")
            if re.match(r"(okhttp|jsch)-.*\.jar$", Path(entry).name):
                raise SystemExit("Unused network transport library found in local-only ZIP")
            if entry.endswith(".jar"):
                seen.update(inspect_jar(archive.read(entry), entry))
    required = ["server/JuggServer", "server/JuggServerChooser", "server/PublicUpdateChecker",
                "diagnostics/IssueReportUploader", "gradle/compile/RemoteGradleCompileClient",
                "ai/mcp/McpLocalServer"]
    if "descriptor" not in seen or any("com/sickworm/intellij/jugg/" + name + ".class" not in seen for name in required):
        raise SystemExit("Plugin descriptor or privacy boundary classes missing")
    print(f"Verified local-only plugin ID, disabled feature packaging, and outbound transport exclusions: {path.name}")


def build(offline=False):
    if git("status", "--porcelain"):
        raise SystemExit("Commit reviewed changes and remove untracked files before building a distributable plugin.")
    revision = git("rev-parse", "HEAD")
    audit()
    run([sys.executable, "-m", "unittest", "internal.test_manage"])
    env = os.environ.copy()
    if not env.get("JAVA_HOME") and sys.platform == "darwin":
        env["JAVA_HOME"] = subprocess.check_output(["/usr/libexec/java_home", "-v", "17"], text=True).strip()
    sdk = env.get("ANDROID_HOME") or env.get("ANDROID_SDK_ROOT")
    if not sdk and sys.platform == "darwin":
        sdk = str(Path.home() / "Library/Android/sdk")
    if sdk:
        env["ANDROID_HOME"] = sdk
    args = [str(ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")), ":main:internalPrivacyTest",
            ":idea:buildPlugin", "--console=plain", "--no-daemon", "--max-workers=4",
            "-Dorg.gradle.internal.http.connectionTimeout=20000",
            "-Dorg.gradle.internal.http.socketTimeout=30000"]
    if offline:
        args.append("--offline")
    run(args, env=env)
    audit()
    if git("status", "--porcelain") or git("rev-parse", "HEAD") != revision:
        raise SystemExit("Build changed checkout or revision; refusing distributable source archive.")
    artifacts = list((ROOT / "idea/build/distributions").glob("*.zip"))
    if len(artifacts) != 1:
        raise SystemExit("Expected exactly one plugin ZIP")
    artifact = artifacts[0]
    verify_zip(artifact)
    output = ROOT / "internal/dist"
    output.mkdir(exist_ok=True)
    shutil.copy2(artifact, output / artifact.name)
    source = output / "jugg-internal-source.tar.gz"
    # Only tracked, reviewed source; preserve safe upstream relative links without following them.
    source_archive(source)
    metadata = {"revision": revision, "dirty": bool(git("status", "--porcelain")),
                "upstream_reviewed": json.loads(BASELINE.read_text())["upstream"],
                "files": {p.name: hashlib.sha256(p.read_bytes()).hexdigest()
                          for p in (output / artifact.name, source)}}
    (output / "BUILD.json").write_text(json.dumps(metadata, indent=2) + "\n")
    (output / "SHA256SUMS").write_text("".join(f"{digest}  {name}\n" for name, digest in metadata["files"].items()))
    print(f"Internal artifacts and corresponding source: {output}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest="command", required=True)
    commands.add_parser("audit").add_argument("--accept-reviewed", action="store_true")
    commands.add_parser("sync").add_argument("--ref", default="main", help="Official branch or tag")
    commands.add_parser("build").add_argument("--offline", action="store_true")
    commands.add_parser("verify-zip").add_argument("path", type=Path)
    args = parser.parse_args()
    if args.command == "audit":
        audit(args.accept_reviewed)
    elif args.command == "sync":
        sync(args.ref)
    elif args.command == "build":
        build(args.offline)
    else:
        verify_zip(args.path)


if __name__ == "__main__":
    main()
