import os
import unittest
from unittest.mock import patch

from release_trigger import conventional_level, main, marker_level, next_version, release_message


class ReleaseTriggerTest(unittest.TestCase):
    def test_marker_locations_and_levels(self):
        self.assertEqual(marker_level("fix: repair cache [release]"), "patch")
        self.assertEqual(marker_level(None, "docs: publish", "[release=minor]"), "minor")
        self.assertEqual(marker_level("docs: publish", None, "feat/release-mode[release=major]"), "major")
        self.assertIsNone(marker_level("fix: normal change", "feature/release-notes"))

    def test_starred_branch_is_default_release_trigger(self):
        self.assertEqual(marker_level("feat: normal change", None, "feat/new-screen-*"), "patch")
        self.assertEqual(marker_level("fix*: repair cache"), "patch")
        self.assertEqual(marker_level("feat*: add screen"), "patch")
        self.assertEqual(marker_level(None, None, "feat/new-screen-*[release=minor]"), "minor")

    def test_generated_release_body_is_not_a_trigger(self):
        generated_pr = {
            "title": "chore: release 1.2.0",
            "body": ":robot: I have created a release *beep* *boop*",
            "head": {"ref": "release-please--branches--master--components--poite"},
        }
        with patch("release_trigger.gh", side_effect=[[generated_pr], []]), \
                patch.object(os, "environ", {
                    "GITHUB_REPOSITORY": "Jntmkk/poite",
                    "GITHUB_SHA": "abc",
                    "HEAD_COMMIT_MESSAGE": "chore: release 1.2.0 (#3)",
                    "GITHUB_OUTPUT": "/dev/null",
                }), patch("sys.argv", ["release_trigger.py"]):
            self.assertEqual(main(), 0)

    def test_conventional_commit_takes_precedence(self):
        self.assertEqual(conventional_level("feat: add page [release]"), "minor")
        self.assertEqual(conventional_level("fix!: migrate settings [release]"), "major")
        self.assertEqual(conventional_level("docs: guide\n\nBREAKING CHANGE: config"), "major")
        self.assertIsNone(conventional_level("docs: guide [release]"))
        self.assertEqual(release_message("fix*: repair cache"), "fix: repair cache")
        self.assertEqual(release_message("feat*: add screen"), "feat: add screen")

    def test_fallback_bumps_patch(self):
        self.assertEqual(next_version("1.2.3\n", "patch"), "1.2.4")
        self.assertEqual(next_version("1.2.3", "minor"), "1.3.0")
        self.assertEqual(next_version("1.2.3", "major"), "2.0.0")
        with self.assertRaises(ValueError):
            next_version("1.2", "patch")


if __name__ == "__main__":
    unittest.main()
