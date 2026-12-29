import json
import urllib.request
from pathlib import Path
from collections import defaultdict

root = Path(__file__).resolve().parents[1]
with urllib.request.urlopen("https://api.hearthstonejson.com/v1/latest/enUS/cards.json", timeout=60) as response:
    cards = json.load(response)
index = defaultdict(set)
for card in cards:
    if card.get("type") == "MINION" and card.get("isBattlegroundsPoolMinion") and not card.get("isBattlegroundsDuosExclusive") and not card.get("battlegroundsNormalDbfId"):
        index[card.get("name", "").casefold()].add(card["id"])
candidates = json.loads((root / "app/src/main/assets/builds-candidates.json").read_text())
report = []
for build in candidates:
    names = dict.fromkeys(build.get("requiredEnglishNames", []) + build.get("supportEnglishNames", []) + build.get("observedEnglishNames", []))
    resolved = {name: sorted(index[name.casefold()]) for name in names}
    report.append({"name": build["name"], "patch": build["patch"], "matches": resolved, "unresolved": [n for n, ids in resolved.items() if len(ids) != 1], "status": "identity_check_only"})
print(json.dumps(report, ensure_ascii=False, indent=2))
