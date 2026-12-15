# ArticleOne content schema (authoritative contract)

All content ships as bundled JSON under `app/src/main/assets/content/`.
Do not invent legal text. Follow sourcing + fallback rules exactly.

## File: articles.json

A single JSON array. Each element is one "article" (or one Fundamental Duty
clause, treated as its own article for daily pacing). Schema per element:

```json
{
  "id": "art_14",                     // stable id: art_<number, lowercase, no spaces>, e.g. art_21a, art_51a_c, preamble
  "number": "14",                     // display label exactly as official, e.g. "14", "21A", "51A(c)", "Preamble"
  "part": "Part III",                 // official Part name, or "Preamble" / "Part IVA" etc.
  "partTitle": "Fundamental Rights",  // official Part title
  "category": "Fundamental Rights",   // one of: Preamble, Fundamental Rights, Directive Principles, Fundamental Duties, Union Executive, Parliament, Judiciary, States, Panchayats and Municipalities, Finance, Elections, Reservations and Commissions, Official Language, Emergency Provisions, Amendment, Special Provisions, Other
  "title": "Equality before law",     // short official title/marginal note
  "officialText": {
    "en": "The State shall not deny to any person equality before the law...", // VERBATIM official text. Required.
    "hi": "राज्य, भारत के राज्यक्षेत्र में किसी भी व्यक्ति को विधि के समक्ष समता...", // VERBATIM official GoI Hindi text, OR null if not verified
    "ta": null                        // VERBATIM official GoI Tamil text, OR null if not verified
  },
  "textAvailable": { "en": true, "hi": true, "ta": false },  // must match officialText nulls above
  "sourceNote": {
    "en": "Government of India, India Code - Constitution of India (as amended), Ministry of Law and Justice.",
    "hi": "भारत सरकार, विधायी विभाग, भारत का संविधान (हिन्दी), विधि एवं न्याय मंत्रालय।",
    "ta": null
  },
  "explanation": {                    // original simplified explanation, NOT official text. Required in all 3 languages (we author these, can translate ourselves).
    "en": "...",
    "hi": "...",
    "ta": "..."
  },
  "example": {                        // original real-life example illustrating the article
    "en": "...",
    "hi": "...",
    "ta": "..."
  },
  "quiz": {
    "question": { "en": "...", "hi": "...", "ta": "..." },
    "options": {
      "en": ["...", "...", "...", "..."],
      "hi": ["...", "...", "...", "..."],
      "ta": ["...", "...", "...", "..."]
    },
    "correctIndex": 2,
    "explanation": { "en": "...", "hi": "...", "ta": "..." }
  }
}
```

### Hard rules
1. `officialText.en` is REQUIRED for every article (sourced verbatim from
   India Code / legislative.gov.in — the Constitution of India consolidated
   text, Government of India, Ministry of Law and Justice).
2. `officialText.hi` / `officialText.ta`: include ONLY if you have
   high-confidence verbatim text from an official Government of India
   publication (legislative.gov.in Hindi PDF, Tamil 2008 official
   translation PDF, or lddashboard.legislative.gov.in). If you are not
   confident the transcription is accurate and complete, set to `null` and
   set the matching `textAvailable` flag to `false`. NEVER paraphrase or
   reconstruct official text from memory. NEVER machine-translate official
   legal text yourself and label it official — that is fabrication.
3. `explanation`, `example`, `quiz` text are original educational content
   you author yourself (not official text) — these may be written/translated
   by you in all three languages; keep them short, accurate to the real
   article, and age-appropriate/simple-language.
4. Every `id` must be unique. `number` must exactly match official numbering
   including letters (21A, 31A, 51A(a), etc).
5. Order articles in the JSON array in natural reading order (Preamble,
   then Part III in article order, Part IV, Part IVA duties a-k, then the
   rest grouped by category).
6. No stub/placeholder entries. Every entry in this file must have full,
   real content (at minimum complete English official text + explanation +
   example + quiz). Do not add an entry you haven't actually filled in.

### File: meta.json
```json
{
  "sourceEdition": "Constitution of India (as on <date found>), Government of India, Ministry of Law and Justice, Legislative Department",
  "revisionDate": "<date string found on the India Code / legislative.gov.in PDF title page>",
  "disclaimer": {
    "en": "This app is for educational purposes only and is not a substitute for the official Constitution of India or legal advice.",
    "hi": "...",
    "ta": "..."
  }
}
```

## Output location
Write directly to:
`/home/claude/ArticleOne/app/src/main/assets/content/articles_part_<N>.json`
(one file per batch, I will merge + validate + renumber at the end)
plus `/home/claude/ArticleOne/app/src/main/assets/content/meta.json` (only
one agent should write this one).

Also write a short `/home/claude/ArticleOne/docs/content_report_part_<N>.md`
noting: which articles you completed, which translations you could NOT
verify (and why), and exact source URLs used per language.
