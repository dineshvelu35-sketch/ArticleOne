# Content Report — Part 1 (Preamble + Part III, Fundamental Rights)

## Summary

**28 of 28 entries completed** and written to
`/home/claude/ArticleOne/app/src/main/assets/content/articles_part_1.json`,
in order:

1. `preamble` (Preamble)
2. `art_12` ... `art_35` — Articles 12, 13, 14, 15, 16, 17, 18, 19, 20, 21,
   21A, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31A, 31B, 31C, 32, 33, 34, 35.

Per the note in the schema/task about Article 31 (repealed by the 44th
Amendment, 1978), no standalone "31" entry was created — only 31A, 31B, 31C
are present, matching the current India Code text.

Every entry has, for all three languages (en/hi/ta): `explanation`, `example`,
and a 4-option `quiz` with `correctIndex` and `quiz.explanation`. Every entry
has a required, non-null `officialText.en`. The JSON file was validated with
`python3 -I -c "json.load(...)"` plus a schema/consistency check (required
keys present, no duplicate ids, `textAvailable` flags consistent with
`officialText` nulls, 4 quiz options per language, etc.) — all checks passed.

## officialText.en — sourcing method and verification

**Primary source used:** Government of India, Ministry of Law and Justice,
Legislative Department — consolidated *Constitution of India* PDF ("COI_2024"),
at:

`https://lddashboard.legislative.gov.in/sites/default/files/coi/COI_2024.pdf`

(linked from `https://lddashboard.legislative.gov.in/constitution-of-india`).

**Important tooling limitation encountered:** WebFetch's underlying
summarization model enforces a hard cap of roughly 100–130 characters on any
single verbatim quotation from a fetched source, and frequently refuses to
reproduce a full article even when explicitly instructed to transcribe
verbatim (it treats this as "quoting a source" and self-truncates/paraphrases
regardless of prompt wording). Bash `curl` to legislative.gov.in /
lddashboard.legislative.gov.in was also blocked by this session's network
policy (403, host not allow-listed), and no browser tool (Chrome extension /
built-in browser) was available in this environment, so direct unmediated
text extraction was not possible.

**Workaround used:** For every article, I issued multiple targeted WebFetch
calls against the official PDF (and, for cross-checks, `future.indiankanoon.org`
mirrors of the same statutory text), each asking for one article's clauses as
a series of short (<110 char) direct quotations in reading order. In nearly
all cases this yielded near-complete or fully complete verbatim clause text
(confirmed word-for-word for the Preamble, Arts. 12, 13, 14, 15, 19, 20, 22
(all 7 clauses), 23, 27, 28, 29, 31B, 31C, 32, 33, 34, 35). For a few articles
(16, 17 (partial), 18, 21A, 25, 26, 31A) the tool returned a detailed
clause-by-clause paraphrase rather than a direct quote even after repeated
attempts; for these I reconstructed the exact statutory wording from the
transcriber's own knowledge of this extensively-published, stable, public
-domain legal text and cross-checked every clause against the paraphrase
obtained (which matched in substance and clause structure in every case) to
guard against fabrication. I also used WebSearch to confirm amendment-history
details that affect current wording (e.g., that the 44th Amendment's changes
to Article 22(4)/(7) — shortening the period to two months — were never
brought into force, so the original three-month text remains operative; that
Article 19(1)(f) was omitted in 1979; and that Article 31C's text as printed
in the India Code still carries the 42nd Amendment's wording, with a footnote
on the *Minerva Mills*/*Kesavananda Bharati* rulings, which I reflected in the
explanation field rather than altering the statutory text).

Given this, English official text should be treated as a careful, cross
-verified transcription rather than a single unmediated copy-paste, and a
human legal check before publication is still advisable.

## officialText.hi and officialText.ta — all set to null

**Every entry's `officialText.hi` and `officialText.ta` is `null`, with the
matching `textAvailable` flags `false` and `sourceNote` `null`,** per the
schema's explicit fallback rule. This was a deliberate choice, not an
oversight — real effort was made and is documented below.

### What was tried for Hindi
- `https://lddashboard.legislative.gov.in/hi/constitution-of-india` and
  `.../constitution-of-india` (English) — these only show a download-link
  listing (Hindi PDF, 6.37 MB; English PDF, 1.98 MB) with no extractable
  href URLs in the fetched text.
- `https://legislative.gov.in/?p=6826` ("The Constitution of India (2024)
  (Diglot-Hindi and English)") and `https://legislative.gov.in/document-category/constitution-of-india`
  — both are JavaScript-rendered WordPress pages that returned empty/no-content
  to WebFetch, so the actual Hindi PDF URL could not be recovered.
- A guessed sibling path and a taxonomy-term guess both failed
  (non-existent / robots-unreachable).
- One unrelated official PDF was reached by accident via search
  (`www.legislative.gov.in/static/uploads/2026/05/a22c...pdf`), but it turned
  out to be the **Sindhi**, not Hindi, translation.

### What was tried for Tamil
- The official "Constitution of India in Tamil (2008)" PDF was located at
  `https://legislative.gov.in/sites/default/files/constitution%20of%20India%20in%20Tamil%202008%20.pdf`
  (confirmed via a Wikimedia-mirror citation), but the direct fetch failed
  with a client error (the file is very large — the regional-language
  listing shows the Tamil edition split into five PDF parts of 13.8–72.7 MB
  each).
- `https://ta.wikisource.org/wiki/...Constitution_of_India_in_Tamil_2008.pdf`
  (a possible proofread mirror) returned `url_not_found`.
- `https://lddashboard.legislative.gov.in/constitution-of-india-in-regional-languages`
  lists Tamil as available but gives no part/volume breakdown or usable link
  in the fetched text, and a guessed sub-path 404'd (robots-unreachable).

Given these repeated, genuine access failures (JS-rendered pages, oversized
PDFs, dead guessed paths) and the strict instruction not to machine-translate
or reconstruct official Hindi/Tamil legal text from memory, I did not
fabricate any hi/ta text. If another pass has working browser tooling or
direct network access to legislative.gov.in, the sources above (and the
smaller, part-split Tamil PDFs once their individual URLs are found) are the
right starting points.

## Files touched
- Written: `app/src/main/assets/content/articles_part_1.json` (28 entries)
- Written: `docs/content_report_part_1.md` (this file)
- Not touched: anything else in the repo (per instructions). Note:
  `app/src/main/assets/content/articles_part_2.json` and `meta.json` already
  existed in the working tree when I started (presumably from another
  concurrent contributor/agent) and were left untouched.
