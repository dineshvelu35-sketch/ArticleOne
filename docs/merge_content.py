#!/usr/bin/env python3
"""
Merges the four content_research agents' output (articles_part_1..4.json)
into the single app/src/main/assets/content/articles.json the app actually
loads, validating along the way. Run with: python3 docs/merge_content.py
"""
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CONTENT_DIR = ROOT / "app/src/main/assets/content"
PARTS_DIR = ROOT / "docs/content_parts"

REQUIRED_TOP_KEYS = {
    "id", "number", "part", "category", "title", "officialText",
    "textAvailable", "sourceNote", "explanation", "example", "quiz"
}


def load_part(n: int):
    path = PARTS_DIR / f"articles_part_{n}.json"
    if not path.exists():
        print(f"  (part {n} not present yet: {path.name})")
        return []
    with open(path, encoding="utf-8") as f:
        data = json.load(f)
    print(f"  part {n}: {len(data)} entries from {path.name}")
    return data


def validate(article, index):
    errors = []
    missing = REQUIRED_TOP_KEYS - set(article.keys())
    if missing:
        errors.append(f"entry {index} ({article.get('id')}): missing keys {missing}")
        return errors  # can't check further safely

    if not article["officialText"].get("en", "").strip():
        errors.append(f"{article['id']}: blank officialText.en")

    for field in ("explanation", "example"):
        for lang in ("en", "hi", "ta"):
            if not article[field].get(lang, "").strip():
                errors.append(f"{article['id']}: blank {field}.{lang}")

    quiz = article["quiz"]
    for lang in ("en", "hi", "ta"):
        opts = quiz["options"].get(lang, [])
        if len(opts) != 4:
            errors.append(f"{article['id']}: quiz.options.{lang} has {len(opts)} options, expected 4")
        if not quiz["question"].get(lang, "").strip():
            errors.append(f"{article['id']}: blank quiz.question.{lang}")
        if not quiz["explanation"].get(lang, "").strip():
            errors.append(f"{article['id']}: blank quiz.explanation.{lang}")
    if not (0 <= quiz.get("correctIndex", -1) <= 3):
        errors.append(f"{article['id']}: correctIndex out of range")

    ta = article["textAvailable"]
    ot = article["officialText"]
    if (ot.get("hi") is not None) != bool(ta.get("hi", False)):
        errors.append(f"{article['id']}: textAvailable.hi disagrees with officialText.hi presence")
    if (ot.get("ta") is not None) != bool(ta.get("ta", False)):
        errors.append(f"{article['id']}: textAvailable.ta disagrees with officialText.ta presence")

    return errors


TITLES_PATH = ROOT / "docs/titles_i18n.json"


def apply_titles(articles):
    """Adds titleI18n {en, hi, ta} from docs/titles_i18n.json (id -> [hi, ta])."""
    if not TITLES_PATH.exists():
        return
    with open(TITLES_PATH, encoding="utf-8") as f:
        titles = json.load(f)
    out = []
    for a in articles:
        t = titles.get(a.get("id"))
        if not t:
            print(f"  WARNING: no hi/ta title for {a.get('id')}")
            out.append(a)
            continue
        rebuilt = {}
        for k, v in a.items():
            rebuilt[k] = v
            if k == "title":
                rebuilt["titleI18n"] = {"en": v, "hi": t[0], "ta": t[1]}
        out.append(rebuilt)
    articles[:] = out


def main():
    print("Loading parts...")
    all_articles = []
    for n in (1, 2, 3, 4):
        all_articles.extend(load_part(n))

    if not all_articles:
        print("No content found yet. Nothing to merge.")
        sys.exit(1)

    print(f"\nTotal entries before validation: {len(all_articles)}")

    ids = [a.get("id") for a in all_articles]
    numbers = [a.get("number") for a in all_articles]
    dupe_ids = {i for i in ids if ids.count(i) > 1}
    dupe_numbers = {n for n in numbers if numbers.count(n) > 1}
    if dupe_ids:
        print(f"ERROR: duplicate ids: {dupe_ids}")
    if dupe_numbers:
        print(f"ERROR: duplicate numbers: {dupe_numbers}")

    all_errors = []
    for i, article in enumerate(all_articles):
        all_errors.extend(validate(article, i))

    hi_count = sum(1 for a in all_articles if a.get("officialText", {}).get("hi"))
    ta_count = sum(1 for a in all_articles if a.get("officialText", {}).get("ta"))
    print(f"\nOfficial text coverage: en={len(all_articles)}/{len(all_articles)}, "
          f"hi={hi_count}/{len(all_articles)}, ta={ta_count}/{len(all_articles)}")

    if all_errors:
        print(f"\n{len(all_errors)} VALIDATION ERRORS:")
        for e in all_errors[:50]:
            print(f"  - {e}")
        if len(all_errors) > 50:
            print(f"  ... and {len(all_errors) - 50} more")
        if dupe_ids or dupe_numbers:
            sys.exit(1)
        print("\n(Non-fatal content gaps above; review before shipping. Writing merged file anyway.)")

    apply_titles(all_articles)
    out_path = CONTENT_DIR / "articles.json"
    with open(out_path, "w", encoding="utf-8") as f:
        json.dump(all_articles, f, ensure_ascii=False, indent=2)
    print(f"\nWrote {len(all_articles)} articles to {out_path}")


if __name__ == "__main__":
    main()
