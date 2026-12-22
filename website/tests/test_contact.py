"""Run the real PHP handler in a disposable directory, with no outgoing mail."""
import email
import email.policy
import json
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

PUBLIC = Path(__file__).resolve().parents[1] / "public"


@unittest.skipUnless(shutil.which("php"), "PHP CLI required for contact delivery tests")
class ContactTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.private = self.root / "clench-contact"
        self.private.mkdir()
        (self.private / "recipient.txt").write_text("inbox@example.invalid")
        public = self.root / "public"
        public.mkdir()
        for name in ("contact.php", "contact.html"):
            shutil.copyfile(PUBLIC / name, public / name)
        self.mail = self.root / "mail.txt"
        # The capture program runs in place of sendmail, not as an additional hook.
        (self.root / "capture").write_text("#!/bin/sh\ncat > mail.txt\n")
        (self.root / "capture").chmod(0o700)

    def submit(self, fields, origin="https://clench.net"):
        script = """
        if (ini_get('sendmail_path') !== './capture') exit(1);
        [$_POST, $_SERVER['HTTP_ORIGIN']] = json_decode(stream_get_contents(STDIN), true);
        $_SERVER['REQUEST_METHOD'] = 'POST';
        $_SERVER['REMOTE_ADDR'] = '192.0.2.1';
        register_shutdown_function(function () { fwrite(STDERR, (string)http_response_code()); });
        require 'public/contact.php';
        """
        result = subprocess.run(
            ["php", "-n", "-d", "sendmail_path=./capture", "-r", script],
            input=json.dumps([fields, origin]), capture_output=True, text=True,
            cwd=self.root, check=True, timeout=10,
        )
        return result.stderr, result.stdout

    def test_delivery_with_and_without_reply_address(self):
        for reply in ("", "reply@example.invalid"):
            text = "Question about Clench 🙂\nSecond line"
            status, _ = self.submit({"message": text, "reply": reply, "website": ""})
            self.assertEqual(status, "303")
            mail = email.message_from_bytes(self.mail.read_bytes(), policy=email.policy.default)
            self.assertEqual(mail["To"], "inbox@example.invalid")
            self.assertEqual(mail.get("Reply-To", ""), reply)
            self.assertEqual(mail.get_content(), text)
            self.mail.unlink()
        counters = (self.private / "limits.json").read_text()
        for value in ("192.0.2.1", "example.invalid", "Question"):
            self.assertNotIn(value, counters)

    def test_rejected_and_spam_submissions_send_nothing(self):
        self.assertEqual(self.submit({"message": "test", "website": "filled"})[0], "303")
        self.assertEqual(self.submit({"message": "test"}, "https://example.invalid")[0], "403")
        self.assertEqual(self.submit({"message": "   "})[0], "422")
        self.assertEqual(self.submit({"message": "a" * 4001})[0], "422")
        status, body = self.submit({"message": "A < B", "reply": "not an email"})
        self.assertEqual(status, "422")
        self.assertIn("A &lt; B", body)
        self.assertIn('role="alert"', body)
        self.assertFalse(self.mail.exists())

    def test_rate_limit(self):
        for _ in range(3):
            self.assertEqual(self.submit({"message": "hello"})[0], "303")
            self.mail.unlink()
        self.assertEqual(self.submit({"message": "hello"})[0], "429")
        self.assertFalse(self.mail.exists())
