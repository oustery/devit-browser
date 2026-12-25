import hashlib
import tempfile
import unittest
from pathlib import Path

from scripts.package_release import MAX_BASE_VERSION_CODE, package_release, version_code


class PackageReleaseTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.source = self.root / 'release'
        self.source.mkdir()
        self.output = self.root / 'dist'

    def apk(self, name, content=b'apk'):
        path = self.source / name
        path.write_bytes(content)
        return path

    def test_packages_both_abis_and_checksums(self):
        self.apk('app-armeabi-v7a-release.apk', b'armv7')
        self.apk('app-arm64-v8a-release.apk', b'arm64')
        packaged = package_release(self.source, self.output, 'v1.2.3')
        self.assertEqual([p.name for p in packaged], ['devsurf-v1.2.3-armv7.apk', 'devsurf-v1.2.3-arm64.apk'])
        checksums = (self.output / 'SHA256SUMS').read_text().splitlines()
        self.assertEqual(checksums, [f'{hashlib.sha256(p.read_bytes()).hexdigest()}  {p.name}' for p in packaged])

    def test_rejects_missing_abi(self):
        self.apk('app-arm64-v8a-release.apk')
        with self.assertRaisesRegex(ValueError, 'armeabi-v7a'):
            package_release(self.source, self.output, 'v1.2.3')

    def test_rejects_duplicate_abi(self):
        self.apk('app-arm64-v8a-release.apk')
        self.apk('app-armeabi-v7a-release.apk')
        self.apk('another-armeabi-v7a-release.apk')
        with self.assertRaisesRegex(ValueError, 'exactly one armeabi-v7a'):
            package_release(self.source, self.output, 'v1.2.3')
        self.assertFalse(self.output.exists())

    def test_rejects_invalid_tag(self):
        for tag in ('1.2.3', 'v01.2.3', 'v1.2.3-rc1', 'v1.2.3/other', 'v1.2.1000'):
            with self.subTest(tag=tag), self.assertRaisesRegex(ValueError, 'vMAJOR.MINOR.PATCH'):
                package_release(self.source, self.output, tag)

    def test_rejects_empty_apk(self):
        self.apk('app-armeabi-v7a-release.apk', b'')
        self.apk('app-arm64-v8a-release.apk')
        with self.assertRaisesRegex(ValueError, 'APK is empty'):
            package_release(self.source, self.output, 'v1.2.3')

    def test_version_codes_are_positive_and_monotonic(self):
        self.assertEqual(version_code('v0.0.0'), 1)
        self.assertEqual(version_code('v0.0.1'), 2)
        self.assertEqual(version_code('v1.2.3'), 1_002_004)
        self.assertLess(version_code('v1.2.3'), version_code('v1.2.4'))
        self.assertLess(version_code('v1.2.999'), version_code('v1.3.0'))
        self.assertLess(version_code('v1.999.999'), version_code('v2.0.0'))
        self.assertEqual(version_code('v209.999.998'), MAX_BASE_VERSION_CODE)
        with self.assertRaisesRegex(ValueError, 'Android versionCode range'):
            version_code('v209.999.999')


if __name__ == '__main__':
    unittest.main()
