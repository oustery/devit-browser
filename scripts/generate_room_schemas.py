#!/usr/bin/env python3
"""Generate deterministic Room v1 schema snapshots for the two databases."""
import hashlib
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'app' / 'schemas' / 'com.opensource.devsurf.data'


def field(name, affinity='TEXT', nullable=False):
    return {'fieldPath': name, 'columnName': name, 'affinity': affinity, 'notNull': not nullable}


def entity(name, fields, primary, auto=False):
    definitions = []
    for f in fields:
        definition = '`%s` %s' % (f['columnName'], f['affinity'])
        if auto and f['columnName'] in primary:
            definition += ' PRIMARY KEY AUTOINCREMENT'
        if f['notNull']:
            definition += ' NOT NULL'
        definitions.append(definition)
    if not auto:
        definitions.append('PRIMARY KEY(%s)' % ', '.join('`%s`' % p for p in primary))
    return {'tableName': name, 'createSql': 'CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (%s)' % ', '.join(definitions), 'fields': fields, 'primaryKey': {'autoGenerate': auto, 'columnNames': primary}, 'indices': [], 'foreignKeys': []}


def md5(value):
    return hashlib.md5(value.encode()).hexdigest()


def key(value):
    return value + '?:?'


def sorted_keys(values):
    return ''.join(key(value) for value in sorted(values, key=str.lower))


def identity(e):
    primary = e['primaryKey']
    fields = ['%s-%s-%s' % (f['columnName'], f['affinity'], str(f['notNull']).lower()) for f in e['fields']]
    primary_key = '%s-[%s]' % (str(primary['autoGenerate']).lower(), ', '.join(primary['columnNames']))
    return md5(key(e['tableName']) + key(primary_key) + sorted_keys(fields) + sorted_keys([]) + sorted_keys([]))


def schema(database, entities):
    digest = md5(sorted_keys([identity(e) for e in entities]))
    data = {'formatVersion': 1, 'database': {'version': 1, 'identityHash': digest, 'entities': entities, 'views': [], 'setupQueries': ['CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)', "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '%s')" % digest]}}
    path = OUT / database / '1.json'
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + '\n')
    print(path.relative_to(ROOT), digest)


browser = [
    entity('tabs', [field('tag'), field('url'), field('title'), field('extractedUrl', nullable=True), field('lastAccessed', 'INTEGER')], ['tag']),
    entity('page_history', [field('id', 'INTEGER'), field('url'), field('title'), field('visitedAt', 'INTEGER')], ['id'], True),
    entity('search_history', [field('id', 'INTEGER'), field('query'), field('createdAt', 'INTEGER')], ['id'], True),
    entity('console_history', [field('id', 'INTEGER'), field('command'), field('createdAt', 'INTEGER')], ['id'], True),
    entity('js_scripts', [field('id', 'INTEGER'), field('name'), field('fileName'), field('injectOnStart', 'INTEGER'), field('autoInject', 'INTEGER'), field('createdAt', 'INTEGER'), field('updatedAt', 'INTEGER')], ['id'], True),
    entity('site_permissions', [field('origin'), field('permission'), field('decision'), field('updatedAt', 'INTEGER')], ['origin', 'permission']),
]
tools = [
    entity('api_environments', [field('id', 'INTEGER'), field('name'), field('variablesJson')], ['id'], True),
    entity('api_collections', [field('id', 'INTEGER'), field('name'), field('parentId', 'INTEGER', True)], ['id'], True),
    entity('saved_api_requests', [field('id', 'INTEGER'), field('collectionId', 'INTEGER', True), field('name'), field('method'), field('url'), field('params'), field('headers'), field('auth'), field('bodyType'), field('bodyRef', nullable=True), field('timeouts'), field('options'), field('updatedAt', 'INTEGER')], ['id'], True),
    entity('api_history', [field('id', 'INTEGER'), field('method'), field('url'), field('responseMeta'), field('bodyFile', nullable=True), field('createdAt', 'INTEGER')], ['id'], True),
    entity('override_rules', [field('id', 'INTEGER'), field('sitePattern'), field('urlGlob'), field('name'), field('type'), field('mockStatus', 'INTEGER'), field('headersJson'), field('bodyFile', nullable=True), field('enabled', 'INTEGER'), field('sortOrder', 'INTEGER')], ['id'], True),
]

schema('BrowserDatabase', browser)
schema('ToolsDatabase', tools)
