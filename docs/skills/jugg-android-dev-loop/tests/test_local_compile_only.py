import os
from pathlib import Path
import subprocess
import sys
import unittest
from unittest.mock import patch

SCRIPTS = Path(__file__).resolve().parents[1] / "scripts"
sys.path.insert(0, str(SCRIPTS / "py"))

import jugglib


class LocalCompileOnlyTest(unittest.TestCase):
    def test_direct_entry_and_helper_cannot_contact_network(self):
        env = dict(os.environ, HTTP_PROXY="http://127.0.0.1:1",
                   HTTPS_PROXY="http://127.0.0.1:1")
        result = subprocess.run([sys.executable, str(SCRIPTS / "jugg.py"), "compile"],
                                env=env, capture_output=True, text=True)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("disabled", result.stderr)
        with patch("urllib.request.urlopen", side_effect=AssertionError("network attempted")):
            self.assertFalse(jugglib.ping_port(12320))
            with self.assertRaises(RuntimeError):
                jugglib.resolve_port()
            with self.assertRaises(RuntimeError):
                jugglib.http_post(12320, "{}")


if __name__ == "__main__":
    unittest.main()
