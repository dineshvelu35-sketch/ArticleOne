# Content Report — Part 2 (Part IV, Directive Principles + Part IVA, Fundamental Duties)

## Summary

**31 of 31 entries completed** and written to
`/home/claude/ArticleOne/app/src/main/assets/content/articles_part_2.json`,
in order:

1. `art_36` ... `art_51` — Part IV, Directive Principles of State Policy:
   Articles 36, 37, 38, 39, 39A, 40, 41, 42, 43, 43A, 43B, 44, 45, 46, 47, 48,
   48A, 49, 50, 51 (20 entries, `category: "Directive Principles"`).
2. `art_51a_a` ... `art_51a_k` — Part IVA, Fundamental Duties: Article 51A
   split into its eleven individual duty clauses (a) through (k), including
   clause (k) (parents'/guardians' duty re: education of children aged 6–14,
   inserted by the 86th Amendment, 2002) (11 entries,
   `category: "Fundamental Duties"`).

Every entry has, for all three languages (en/hi/ta): `explanation`, `example`,
and a 4-option `quiz` with `correctIndex` and `quiz.explanation` — all
originally authored/translated by me, not official text. Every entry has a
required, non-null `officialText.en`. The file was validated with
`python3 -I -c "import json; json.load(open(...))"` (passes — `VALID JSON`)
plus a structural check (31 entries, all ids unique, all required keys
present, 4 quiz options per language, `textAvailable` flags consistent with
`officialText` nulls) — all checks passed.

## officialText.en — source and verification method

**Source used (all 31 entries):** Government of India, India Code —
consolidated *Constitution of India* PDF, Ministry of Law and Justice,
Legislative Department:

`https://indiacode.nic.in/bitstream/123456789/19632/1/the_constitution_of_india.pdf`

**Tooling limitation encountered:** WebFetch's underlying model enforces an
informal cap of roughly 100–130 characters per verbatim quotation and will
often paraphrase/summarize a whole article instead of quoting it, even when
explicitly instructed to transcribe verbatim. Direct `curl`/bash access to
`indiacode.nic.in` was also blocked by this session's network policy
(403, host not allow-listed).

**Workaround used:** For every article (36–51) and for Article 51A, I made
one or more targeted WebFetch calls against the official India Code PDF,
explicitly asking it to output the text as a sequence of short (<125-char)
direct quotations in reading order, covering every word with nothing
paraphrased. This succeeded for every DPSP article in 1–2 calls. Article 51A
(11 clauses) had to be split into 6 separate calls (clauses a+b, c+d, e+f,
g+h, i+j, and k alone, with one extra follow-up call each for clauses g, h,
and the opening words of k, which were truncated/paraphrased on the first
pass) to obtain full, confirmed verbatim text for all eleven clauses plus the
chapeau. All 31 `officialText.en` values are therefore direct, chained
verbatim quotations from the official PDF, not paraphrases or reconstructions
from memory.

## officialText.hi and officialText.ta — all set to null

**Every entry's `officialText.hi` and `officialText.ta` is `null`**, with the
matching `textAvailable` flags `false` and `sourceNote` `null`. This was a
deliberate choice after extensive, genuine sourcing effort (documented below),
not an oversight — per the schema's explicit "null if unverified" rule, and
per the explicit instruction never to machine-translate or self-translate
official legal text and label it official.

### What was tried for Hindi (including a dedicated push on Article 51A)

- `https://lddashboard.legislative.gov.in/hi/constitution-of-india` and the
  English equivalent — only show a download-link listing (Hindi PDF, 6.37 MB)
  with no extractable href in the fetched text.
- `https://legislative.gov.in/?p=6828` ("भारत का संविधान") and several
  `document-category/constitution-of-india` listing pages — JS-rendered pages
  that returned effectively empty content to WebFetch (only a
  `meta-viewport` tag), so no usable PDF URL could be recovered from them.
- Several PDFs reached via search/guessing turned out to be the wrong
  language or document entirely: a Sanskrit edition
  (`cdnbbsr.s3waas.gov.in/.../20241128615803263.pdf`), a Sindhi edition
  (`legislative.gov.in/static/uploads/2026/05/a22c...pdf`), a Santhali
  edition, and an unrelated Hindi "e-book"/report
  (`lddashboard.legislative.gov.in/sites/default/files/ebook/hindi.pdf`).
- The one genuine Hindi/English diglot PDF reached
  (`https://lddashboard.legislative.gov.in/sites/default/files/coi/COI_2024.pdf`,
  "As on 1st May, 2024") was checked at multiple offsets. Its Hindi text layer
  is confirmed **not cleanly Unicode-encoded**: it mixes legacy non-Unicode
  glyph-mapped fonts (e.g. "Hkkjr ljdkj" instead of "भारत सरकार") with
  partially-correct Unicode that still shows reordering/dropped-matra errors
  (e.g. "कतर्व्य" instead of "कर्तव्य", replacement characters `�`). This
  makes automatic text extraction unreliable for verbatim transcription.
- A tri-lingual legal glossary PDF from the same Legislative Department
  bucket, found while specifically hunting for Article 51A's Hindi text, had
  the same legacy-font garbling problem in its Hindi/Tamil columns.
- A Haryana State Legal Services Authority booklet on Fundamental Duties
  (bilingual) was also checked specifically for Article 51A's Hindi wording;
  its Hindi text uses a Kruti Dev–style legacy encoding and could not be
  reliably decoded either.
- `powermin.gov.in/hi/content/मौलिक-कर्तव्य` (a ministry webpage, not a PDF)
  returned a client error on fetch.

Every Hindi source actually reachable turned out to use a legacy/non-Unicode
font (common in older Indian government PDFs) or to be the wrong document
entirely — so no `officialText.hi` could be verified to "high confidence" for
any of the 31 entries, including Article 51A, despite a dedicated extra
effort on that one as instructed.

### What was tried for Tamil (including a dedicated push on Article 51A)

- The official "Constitution of India in Tamil (2008)" edition was located at
  `https://legislative.gov.in/sites/default/files/constitution%20of%20India%20in%20Tamil%202008%20.pdf`
  (confirmed via its Wikimedia Commons file-description page, which cites
  legislative.gov.in as the source, "as on March 31, 2008"), but every direct
  fetch attempt of this URL (with/without `www.`, with/without the literal
  trailing space before `.pdf`, over `http://` and `https://`) failed with a
  client error.
- Tamil Wikisource hosts a proofread, page-by-page transcription of this same
  official PDF at `ta.wikisource.org/wiki/பக்கம்:Constitution_of_India_in_Tamil_2008.pdf/<n>`
  (located via search, e.g. pages 101–102), which would have let me
  cross-verify a human transcription against the official scan. However,
  every fetch of any colon-containing Wikisource/Commons page title
  (`File:...`, `பக்கம்:...`, `Special:FilePath/...`) failed with
  `url_not_found`, while plain pages on the same sites (e.g. Main_Page)
  fetched normally — this looks like a tool-level limitation with colon
  syntax in wiki page titles rather than a missing resource.
- `lddashboard.legislative.gov.in/constitution-of-india` confirms the Tamil
  edition is split into five separate PDF files (72.68, 36.58, 37.15, 34.62,
  13.81 MB), consistent with the task's hint, but no extractable href for any
  individual part could be recovered from the fetched page text.
- A Tamil-English-Hindi "tri-lingual legal glossary" PDF from the Legislative
  Department (reached while searching specifically for Article 51A Tamil
  text) also showed legacy-font garbling in its Tamil column, so it could not
  be used either.

As with Hindi, every Tamil source actually reachable was either unreachable
by this environment's tools (blocked PDF URL, wiki colon-title bug,
archive.org blocked) or suffered from the same non-Unicode legacy-font
problem once reached — so `officialText.ta` is `null` for all 31 entries,
including Article 51A, despite the extra effort made on it as instructed.

Given these repeated, genuine access/encoding failures, and the strict
instruction never to self-translate official legal text and label it
official, I did not fabricate any `hi`/`ta` official text. If a future pass
has OCR tooling or a working browser capable of rendering (not just
extracting raw text from) these PDFs, the exact URLs above are the right
starting points — particularly the official Tamil 2008 PDF and its Tamil
Wikisource proofread mirror for Article 51A.

## Files touched
- Written: `app/src/main/assets/content/articles_part_2.json` (31 entries)
- Written: `docs/content_report_part_2.md` (this file)
- Not touched: anything else in the repo (per instructions), including
  `meta.json` and the other `articles_part_*.json` / `content_report_part_*.md`
  files already present from other contributors.
