#!/usr/bin/env python3
import argparse
import hashlib
import re
import shutil
from pathlib import Path

ABIS = {'armeabi-v7a': 'armv7', 'arm64-v8a': 'arm64'}
VERSION_PATTERN = re.compile(r'v(0|[1-9][0-9]{0,2})\.(0|[1-9][0-9]{0,2})\.(0|[1-9][0-9]{0,2})')
MAX_BASE_VERSION_CODE = 209_999_999


def version_code(tag: str) -> int:
    match = VERSION_PATTERN.fullmatch(tag)
    if match is None:
        raise ValueError('tag must have the form vMAJOR.MINOR.PATCH (components 0-999, no leading zeros)')
    major, minor, patch = map(int, match.groups())
    code = major * 1_000_000 + minor * 1_000 + patch + 1
    if code > MAX_BASE_VERSION_CODE:
        raise ValueError(f'tag exceeds the Android versionCode range (maximum base {MAX_BASE_VERSION_CODE})')
    return code


def package_release(source: Path, output: Path, tag: str) -> list[Path]:
    version_code(tag)
    if not source.is_dir():
        raise FileNotFoundError(f'APK directory not found: {source}')

    candidates = {}
    for abi in ABIS:
        matches = sorted(source.glob(f'*-{abi}-release.apk'))
        if len(matches) != 1:
            raise ValueError(f'expected exactly one {abi} APK, found {len(matches)}')
        if matches[0].stat().st_size == 0:
            raise ValueError(f'APK is empty: {matches[0]}')
        candidates[abi] = matches[0]

    output.mkdir(parents=True, exist_ok=True)
    packaged = []
    for abi, label in ABIS.items():
        destination = output / f'devsurf-{tag}-{label}.apk'
        shutil.copy2(candidates[abi], destination)
        packaged.append(destination)

    checksums = []
    for path in packaged:
        digest = hashlib.sha256()
        with path.open('rb') as apk:
            for chunk in iter(lambda: apk.read(1024 * 1024), b''):
                digest.update(chunk)
        checksums.append(f'{digest.hexdigest()}  {path.name}\n')
    (output / 'SHA256SUMS').write_text(''.join(checksums), encoding='utf-8')
    return packaged


def main() -> None:
    parser = argparse.ArgumentParser(description='Package DevSurf release APKs and checksums')
    parser.add_argument('--tag', required=True)
    parser.add_argument('--source', type=Path, default=Path('app/build/outputs/apk/release'))
    parser.add_argument('--output', type=Path, default=Path('dist'))
    parser.add_argument('--version-code', action='store_true', help='Print the Android base version code and exit')
    args = parser.parse_args()
    try:
        if args.version_code:
            print(version_code(args.tag))
            return
        for path in package_release(args.source, args.output, args.tag):
            print(path)
    except (ValueError, OSError) as error:
        parser.exit(1, f'{error}\n')


if __name__ == '__main__':
    main()
