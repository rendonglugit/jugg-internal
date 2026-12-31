import contextlib
import io
import tempfile
import tarfile
import unittest
from pathlib import Path
from unittest.mock import patch
import zipfile

from internal import manage


class InternalMaintenanceTest(unittest.TestCase):
    def test_changed_added_and_deleted_production_inputs_block_builds(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            source = root / "main/src/main/example.kt"
            source.parent.mkdir(parents=True)
            source.write_text("reviewed local code")
            baseline = root / "baseline.json"

            def git(*args):
                if args[0] == "ls-files":
                    return "\0".join(str(p.relative_to(root)) for p in root.rglob("*") if p.is_file())
                return "a" * 40

            with patch.object(manage, "ROOT", root), patch.object(manage, "BASELINE", baseline), \
                    patch.object(manage, "git", git), contextlib.redirect_stdout(io.StringIO()):
                manage.audit(accept=True)
                manage.audit()
                source.write_text("changed local code")
                with self.assertRaises(SystemExit):
                    manage.audit()
                source.write_text("reviewed local code")
                extra = root / "main/libs/new.jar"
                extra.parent.mkdir()
                extra.write_bytes(b"unreviewed executable")
                with self.assertRaises(SystemExit):
                    manage.audit()
                extra.unlink()
                source.unlink()
                with self.assertRaises(SystemExit):
                    manage.audit()

    def test_dirty_workspace_stops_sync_before_network_or_merge(self):
        with patch.object(manage, "git", return_value=" M private.kt"), patch.object(manage, "run") as run:
            with self.assertRaises(SystemExit):
                manage.sync("main")
            run.assert_not_called()

    def test_build_refuses_dirty_source_before_running_build_tools(self):
        with patch.object(manage, "git", return_value="?? local-secrets.txt"), patch.object(manage, "run") as run:
            with self.assertRaises(SystemExit):
                manage.build()
            run.assert_not_called()

    def test_zip_guard_rejects_local_only_feature_payload(self):
        for entry, data in (
            ("jugg/docs/skills/docs-skills.zip", b"payload"),
            ("jugg/lib/okhttp-4.12.0.jar", b"library"),
            ("jugg/lib/jsch-0.2.16.jar", b"library"),
            ("jugg/standalone/jugg-standalone-test.zip", b"payload"),
            ("jugg/tools/darwin/sshpass-aarch64-15", b"helper"),
            ("jugg/tools/windows/rsync/askpass.exe", b"helper"),
        ):
            with tempfile.TemporaryDirectory() as directory:
                artifact = Path(directory) / "plugin.zip"
                with zipfile.ZipFile(artifact, "w") as archive:
                    archive.writestr(entry, data)
                with self.assertRaises(SystemExit):
                    manage.verify_zip(artifact)

    def test_source_archive_preserves_internal_symlinks_and_rejects_external(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory) / "repo"
            root.mkdir()
            target = root / "target.txt"
            target.write_text("tracked contents")
            link = root / "link.txt"
            try:
                link.symlink_to("target.txt")
            except (OSError, NotImplementedError):
                self.skipTest("symlinks not available")
            archive = Path(directory) / "archive.tar.gz"
            with patch.object(manage, "ROOT", root), patch.object(manage, "git", return_value="target.txt\0link.txt"):
                manage.source_archive(archive)
                with tarfile.open(archive) as tar:
                    self.assertTrue(tar.getmember("link.txt").issym())
                    self.assertEqual("target.txt", tar.getmember("link.txt").linkname)
                link.unlink()
                outside = Path(directory) / "private.txt"
                outside.write_text("outside")
                link.symlink_to("../private.txt")
                with self.assertRaises(SystemExit):
                    manage.source_archive(archive)

    def test_zip_guard_rejects_backend_config_and_outbound_transport(self):
        for forbidden in ("jugg/config/servers.json", "jugg/lib/main.jar"):
            with tempfile.TemporaryDirectory() as directory:
                artifact = Path(directory) / "plugin.zip"
                with zipfile.ZipFile(artifact, "w") as archive:
                    if forbidden.endswith(".jar"):
                        jar = io.BytesIO()
                        with zipfile.ZipFile(jar, "w") as nested:
                            nested.writestr("com/sickworm/intellij/jugg/NewUploader.class", b"okhttp3/Request")
                        archive.writestr(forbidden, jar.getvalue())
                    else:
                        archive.writestr(forbidden, "[]")
                with self.assertRaises(SystemExit):
                    manage.verify_zip(artifact)


if __name__ == "__main__":
    unittest.main()
