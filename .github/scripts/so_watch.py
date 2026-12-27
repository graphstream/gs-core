"""List Stack Overflow questions tagged 'graphstream' created in the last N days.

Writes a Markdown checklist to the file given as first argument and prints the
number of questions found. Uses only the public Stack Exchange API (no key).
"""
import gzip
import html
import json
import sys
import time
import urllib.request

DAYS = 7
since = int(time.time()) - DAYS * 24 * 3600
url = ("https://api.stackexchange.com/2.3/questions?tagged=graphstream"
       "&site=stackoverflow&sort=creation&order=desc&pagesize=100"
       f"&fromdate={since}")

with urllib.request.urlopen(url, timeout=30) as resp:
    raw = resp.read()
    if resp.headers.get("Content-Encoding") == "gzip":
        raw = gzip.decompress(raw)
items = json.loads(raw).get("items", [])

with open(sys.argv[1], "w") as out:
    out.write("New Stack Overflow questions tagged "
              "[graphstream](https://stackoverflow.com/questions/tagged/graphstream) "
              f"in the last {DAYS} days:\n\n")
    for q in items:
        title = html.unescape(q["title"])
        out.write(f"- [ ] [{title}]({q['link']}) — {q['answer_count']} answer(s)\n")

print(len(items))
