import json
import os
import time
import urllib.request

OUT_DIR = "app/src/main/assets/quran"
os.makedirs(OUT_DIR, exist_ok=True)

HEADERS = {"User-Agent": "AR-Guardian-Family-App/2.0"}
ok_count = 0

for surah in range(1, 115):
    out_path = os.path.join(OUT_DIR, f"{surah}.json")
    if os.path.exists(out_path) and os.path.getsize(out_path) > 100:
        ok_count += 1
        continue
    url = f"https://quranenc.com/api/v1/translation/sura/bengali_mokhtasar/{surah}"
    for attempt in range(3):
        try:
            req = urllib.request.Request(url, headers=HEADERS)
            with urllib.request.urlopen(req, timeout=20) as resp:
                data = json.loads(resp.read().decode("utf-8"))
            items = data.get("result", [])
            compact = [
                {
                    "a": int(x.get("aya", 0)),
                    "ar": x.get("arabic_text", ""),
                    "bn": x.get("translation", "")
                }
                for x in items
            ]
            with open(out_path, "w", encoding="utf-8") as f:
                json.dump(compact, f, ensure_ascii=False, separators=(",", ":"))
            ok_count += 1
            break
        except Exception as e:
            print(f"Retry {attempt + 1} surah {surah}: {e}")
            time.sleep(1.5)

print(f"Bundled {ok_count}/114 surahs into {OUT_DIR}")
