#!/usr/bin/env python3
from pathlib import Path
import re
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
resources = root / 'app/src/main/res'

for path in resources.rglob('*.xml'):
    ET.parse(path)


def strings(folder):
    values = ET.parse(resources / folder / 'strings.xml').getroot()
    result = {}
    for value in values.findall('string'):
        name = value.attrib['name']
        if name in result:
            raise ValueError(f'duplicate string: {folder}/{name}')
        if not re.fullmatch(r'[a-z][a-z0-9_]*', name):
            raise ValueError(f'invalid resource name: {name}')
        result[name] = value.text or ''
    return result


english = strings('values')
russian = strings('values-ru')
if english.keys() != russian.keys():
    raise ValueError(f'English/Russian keys differ: {sorted(english.keys() ^ russian.keys())}')
for name, text in english.items():
    placeholders = lambda value: sorted(re.findall(r'%[0-9]+\$[a-zA-Z]', value))
    if placeholders(text) != placeholders(russian[name]):
        raise ValueError(f'English/Russian placeholders differ: {name}')

references = set()
for path in (root / 'app/src/main').rglob('*.kt'):
    references.update(re.findall(r'R\.string\.([A-Za-z0-9_]+)', path.read_text()))
missing = references - english.keys()
if missing:
    raise ValueError(f'missing Kotlin string resources: {sorted(missing)}')
print(f'{len(english)} English/Russian strings and {len(references)} Kotlin references verified')
