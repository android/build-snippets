#!/usr/bin/env python3
# Copyright 2026 The Android Open Source Project
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
"""Validate DevSite snippet region tags across tracked repository files."""

import os
import re
import subprocess
import sys

START_RE = re.compile(r'\[START\s+([^\]]+)\]')
END_RE = re.compile(r'\[END\s+([^\]]+)\]')
EXCL_START_RE = re.compile(r'\[START_EXCLUDE(?:\s+silent)?\]')
EXCL_END_RE = re.compile(r'\[END_EXCLUDE\]')
SCANNED_EXTS = (
    '.kt',
    '.kts',
    '.java',
    '.xml',
    '.properties',
    '.toml',
    '.pro',
    '.gradle',
)


def validate_file(path, text, seen_tags):
  errors = []
  open_tags = {}
  in_exclude = False

  for lineno, line in enumerate(text.splitlines(), 1):
    for match in START_RE.finditer(line):
      tag = match.group(1).strip()
      if not tag.startswith('android_'):
        errors.append(
            f'{path}:{lineno}: region tag "{tag}" must start with "android_"'
        )
      if tag in open_tags:
        errors.append(
            f'{path}:{lineno}: duplicate open [START {tag}]'
            f' (already opened at line {open_tags[tag]})'
        )
      else:
        if tag in seen_tags:
          errors.append(
              f'{path}:{lineno}: duplicate region tag "{tag}"'
              f' (already defined in {seen_tags[tag]})'
          )
        else:
          seen_tags[tag] = f'{path}:{lineno}'
        open_tags[tag] = lineno

    for match in END_RE.finditer(line):
      tag = match.group(1).strip()
      if tag not in open_tags:
        errors.append(f'{path}:{lineno}: unmatched [END {tag}]')
      else:
        if in_exclude:
          errors.append(
              f'{path}:{lineno}: [END {tag}] closed while [START_EXCLUDE] is'
              ' still open'
          )
        del open_tags[tag]

    if EXCL_START_RE.search(line):
      if in_exclude:
        errors.append(f'{path}:{lineno}: nested [START_EXCLUDE] is not allowed')
      else:
        in_exclude = True

    if EXCL_END_RE.search(line):
      if not in_exclude:
        errors.append(f'{path}:{lineno}: unmatched [END_EXCLUDE]')
      else:
        in_exclude = False

  for tag, lineno in open_tags.items():
    errors.append(f'{path}:{lineno}: unclosed [START {tag}]')
  if in_exclude:
    errors.append(f'{path}: unclosed [START_EXCLUDE]')
  return errors


def main():
  files = subprocess.check_output(['git', 'ls-files'], text=True).splitlines()
  errors = []
  seen_tags = {}

  for path in files:
    if not path.endswith(SCANNED_EXTS) or not os.path.isfile(path):
      continue
    with open(path, encoding='utf-8', errors='replace') as fh:
      errors.extend(validate_file(path, fh.read(), seen_tags))

  if errors:
    for err in errors:
      print(f'ERROR: {err}', file=sys.stderr)
    return 1

  print(f'Validated {len(seen_tags)} region tag(s) cleanly.')
  return 0


if __name__ == '__main__':
  sys.exit(main())
