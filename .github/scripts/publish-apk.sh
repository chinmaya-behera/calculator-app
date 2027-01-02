#!/usr/bin/env bash
set -euo pipefail

apk=$1
test -s "$apk"
git fetch origin main
if [[ $(git rev-parse FETCH_HEAD) != "$GITHUB_SHA" ]]; then
    echo 'Main moved during the build. Its newer run will handle publication.'
    exit 0
fi
test "$(git rev-parse HEAD)" = "$GITHUB_SHA"

git config user.name 'github-actions[bot]'
git config user.email '41898282+github-actions[bot]@users.noreply.github.com'
cp "$apk" omnicalc.apk
git add -- omnicalc.apk
git commit --allow-empty -m "Update omnicalc.apk from verified build ${GITHUB_SHA:0:7}"
apk_commit=$(git rev-parse HEAD)

python3 - "$GITHUB_REPOSITORY" "$apk_commit" <<'PY'
from pathlib import Path
import re
import sys

repository, commit = sys.argv[1:]
readme = Path('README.md')
original = readme.read_bytes()
link = f'[Download omnicalc.apk](https://raw.githubusercontent.com/{repository}/{commit}/omnicalc.apk) from verified commit `{commit[:7]}`.'
updated, count = re.subn(rb'^\[Download omnicalc\.apk\]\(https://[^)\r\n]+\)[^\r\n]*', link.encode(), original, flags=re.MULTILINE)
if count != 1:
    raise SystemExit(f'Expected one README APK download line, found {count}')
readme.write_bytes(updated)
PY

git add -- README.md
git commit -m 'Point README to the verified APK'
# Push both commits together. A concurrent source push cannot be overwritten.
git push origin HEAD:refs/heads/main
