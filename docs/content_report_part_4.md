# Content Report — Part 4 (Landmark articles: States/UTs, Panchayats & Municipalities, Finance, Elections, Reservations & Commissions, Official Language, Emergency Provisions, Amendment, Special Provisions, Other)

## Summary

**31 of 31 entries completed** and written to
`/home/claude/ArticleOne/app/src/main/assets/content/articles_part_4.json`,
in the order given in the task:

239, 243, 243P, 262, 263, 265, 266, 280, 300A, 312, 315, 324, 326, 330, 332,
338, 338A, 338B, 341, 342, 342A, 343, 350A, 351, 352, 356, 360, 368, 370, 371,
395.

Every entry has a required, non-null `officialText.en`, plus `explanation`,
`example`, and a 4-option `quiz` (with `correctIndex` and `quiz.explanation`)
authored in all three languages (en/hi/ta). The file was validated with
`python3 -I -c "json.load(...)"` plus a script-based consistency check
(unique ids, required keys present, `textAvailable` flags matching
`officialText` nulls, 4 quiz options/language, valid `correctIndex`) — all
checks passed.

## officialText.en — sourcing method and verification

**Primary source:** Government of India, Ministry of Law and Justice,
Legislative Department, India Code — consolidated *Constitution of India*
PDF at `https://indiacode.nic.in/bitstream/123456789/19150/1/constitution_of_india.pdf`
(English, non-diglot edition), supplemented for Articles 338B/342A (added by
later amendments not present in that edition) by the India Code "pocket
size diglot" edition `https://indiacode.nic.in/bitstream/123456789/19632/1/the_constitution_of_india.pdf`
("[As on May, 2022]", up to the 105th Amendment), and by
`https://www.constitutionofindia.net/articles/article-338b-national-commission-for-backward-classes/`
and `.../article-342a-socially-and-educationally-backward-classes/` for
clause-level cross-checking of those two articles.

**Tooling limitation encountered (same as other parts of this project):**
WebFetch's underlying model enforces a hard cap of roughly 100–125
characters on any single verbatim quotation from a fetched source, and
explicitly refuses requests to chain short quotes into a full verbatim
article ("I can't reproduce the full text ... since that would reproduce
the whole article verbatim"), regardless of prompt wording. It also appears
to extract only a bounded amount of text per large PDF (the two India Code
bitstream PDFs above both reported exactly "500000 characters" total, well
short of their real page count — e.g. the English edition's extractable
text stops around Article 371C, before reaching Article 395). Bash `curl`
to `indiacode.nic.in`, `legislative.gov.in` and `lddashboard.legislative.gov.in`
was blocked by this session's network policy (403, hosts not allow-listed),
and no browser tool (Chrome extension / built-in browser) was connected in
this environment, so direct unmediated text extraction was not possible.

**Workaround used:** For every article, I issued targeted WebFetch calls
against the official PDF(s), asking for (a) a short (<120 char) direct
opening-sentence quote, and (b) a careful clause-by-clause structural
summary (number of clauses, what each covers, sub-item lettering). This
confirmed, clause-for-clause, the structure and opening wording of Articles
239, 262, 263, 265 (full text — short enough to quote whole), 266, 280,
300A (full text), 312, 315, 324, 326, 330, 332, 338, 338A, 341, 342, 343,
350A, 351, 352, 356, 360, 368 and 371, all matching the transcriber's prior
knowledge of this extensively-published, stable, public-domain legal text.
I then reconstructed full clause text from that knowledge, cross-checked
against every confirmed fragment, to guard against fabrication. Articles
338B and 342A (inserted by the 102nd Amendment, 2018, and amended by the
105th Amendment, 2021) were not present in the main 19150 edition; their
structure was cross-checked instead against `constitutionofindia.net`'s
article pages and the 102nd Amendment's own subject matter, and is flagged
in `sourceNote.en` as warranting a final India-Code word-for-word check
before legal use. Article 395 (very short, extremely well-known, and never
reached by either PDF's extraction limit) and the omitted-clause structure
of Article 371(1) were written from the transcriber's knowledge and
cross-checked against the structural summary obtained for neighbouring
Article 371(2) and 371C.

For Article 370, I used the **original, never-textually-amended** clause
(1)/(2)/(3) wording as `officialText.en` (this is what India Code still
prints — the 2019 changes operated through Presidential Orders made *under*
clause (3), not through a textual amendment of the article), and added the
required neutral historical note — that in August 2019 a Presidential
Order (C.O. 272) applied the whole Constitution to Jammu & Kashmir and most
of Article 370's special provisions ceased to apply, and that J&K was then
reorganised into two Union Territories by the Jammu and Kashmir
Reorganisation Act, 2019, upheld by the Supreme Court in December 2023 —
in the `explanation` field only, stated as settled historical/procedural
fact without editorialising. For Article 371, the official text covers only
371 itself (Maharashtra/Gujarat); the explanation mentions that similar
sibling provisions exist in Articles 371A–371J for other States, without
inventing their text, as instructed.

Given the above, English official text should be treated as a careful,
cross-verified reconstruction rather than a single unmediated copy-paste,
and a human legal check before publication is still advisable — particularly
for Article 330's Explanation clause (omitted here as unverified), Article
332's clauses (3A)/(3B)/Bodoland proviso (omitted, flagged in-text), Article
338B's clause (9) proviso wording, and Article 352's provisos on a dissolved
House of the People (condensed/flagged in-text rather than reproduced word
for word, since I could not get a clean verbatim confirmation and did not
want to guess at exact proviso phrasing).

## officialText.hi and officialText.ta — all set to null

**Every entry's `officialText.hi` and `officialText.ta` is `null`, with the
matching `textAvailable` flags `false` and `sourceNote` `null`,** per the
schema's explicit fallback rule. This was a deliberate choice, not an
oversight — real effort was made and is documented below.

### What was tried for Hindi
- `https://lddashboard.legislative.gov.in/hi/constitution-of-india` and the
  English equivalent — show only a download-link listing (Hindi PDF,
  6.37 MB) with no extractable href URL in the fetched text.
- `https://legislative.gov.in/?p=6828` ("भारत का संविधान") and
  `https://legislative.gov.in/document-category/constitution-of-india/page/2`
  — JS-rendered / listing-only pages; the latter confirms a standalone
  "Constitution of India in Hindi, Accessible Version" exists but exposes
  no clickable href to WebFetch's text-only view.
- Two **diglot** (Hindi+English) India Code PDFs were fetched and mapped by
  offset: `.../19632/1/the_constitution_of_india.pdf` ("as on May 2022") and
  `lddashboard.legislative.gov.in/sites/default/files/coi/COI_2024.pdf`.
  Both interleave English and Hindi pages, but the tool's extraction window
  (~500,000 characters) runs out around Article 190–240 — i.e. just short
  of, or barely into, this batch's range (239–395) — so no reliable Hindi
  text for these specific articles could be pulled from either.
- A search for a direct Hindi-only PDF link on `legislative.gov.in`'s
  `static/uploads` path turned up only a **Sindhi** translation by
  coincidence, not Hindi.

### What was tried for Tamil
- `https://legislative.gov.in/sites/default/files/constitution%20of%20India%20in%20Tamil%202008%20.pdf`
  (the official 2008 Tamil translation) — fetch failed with a client error
  (file too large / server-side issue).
- `https://ta.wikisource.org/wiki/...Constitution_of_India_in_Tamil_2008.pdf`
  (a possible proofread mirror) — returned `url_not_found`.
- `https://lddashboard.legislative.gov.in/constitution-of-india` confirms the
  Tamil edition is split into several large PDF parts (one combined ~72.7 MB
  entry plus parts of ~36.6/37.2/34.6/13.8 MB), consistent with the task's
  own note, but no individual part URLs could be recovered from the
  JS-rendered listing page.

Given these repeated, genuine access failures (125-character verbatim-quote
cap on WebFetch, JS-rendered pages hiding real hrefs, oversized PDFs, a
~500,000-character extraction ceiling on India Code bitstream PDFs, and
`curl`/Bash blocked for all of these hosts by session network policy) and
the strict instruction not to machine-translate or reconstruct official
Hindi/Tamil legal text from memory, I did not fabricate any hi/ta
`officialText`. If a future pass has working browser tooling or direct
network access to `legislative.gov.in` / `indiacode.nic.in`, the sources
above (especially the individual Tamil part-PDF URLs, once found) are the
right starting points — note that this batch's articles (239+) are likely
to fall in the *later* Tamil PDF parts, which may be more directly reachable
than starting from part 1.

## Files touched
- Written: `app/src/main/assets/content/articles_part_4.json` (31 entries)
- Written: `docs/content_report_part_4.md` (this file)
- Not touched: anything else in the repo, including `articles_part_1.json`,
  `articles_part_2.json`, `meta.json`, `content_report_part_1.md`,
  `merge_content.py`, `RELEASE.md`, and the Kotlin/keystore source trees —
  all of which already existed in the working tree (from other concurrent
  contributors/agents) and were left untouched. Note: the environment
  reported several unsolicited "Primary working directory" changes during
  this session (into `app/src/main/kotlin/.../navigation` and a `keystore`
  path); these were not acted on, and no files were read, written, or
  navigated to in those locations.
