/**
 * ARYA Numerology profile registry.
 *
 * Profiles are intentionally independent. A profile is not marked verified merely
 * because a source exists: verificationStatus describes the implementation/source
 * review state. Unimplemented traditions remain catalogue-only.
 */
export const NUMEROLOGY_PROFILES = Object.freeze({
  pythagorean: {
    id: 'pythagorean', label: 'Pythagorean', status: 'implemented',
    calculation: ['letter mapping', 'life path', 'birthday', 'expression'],
    conventions: ['Latin alphabet A=1..I=9 repeating', 'master numbers 11/22/33 retained'],
    verificationStatus: 'needs-independent-practitioner-review',
    sources: [
      { title: 'Numerology (overview)', url: 'https://www.britannica.com/topic/numerology', role: 'historical/contextual; not a calculation specification' }
    ]
  },
  chaldean: {
    id: 'chaldean', label: 'Chaldean', status: 'implemented',
    calculation: ['letter mapping', 'life path', 'birthday', 'expression', 'compound name total'],
    conventions: ['Chaldean letter mapping', 'compound name total retained for transparency'],
    verificationStatus: 'needs-independent-practitioner-review',
    sources: [
      { title: 'Numerology (overview)', url: 'https://www.britannica.com/topic/numerology', role: 'historical/contextual; not a calculation specification' }
    ]
  },
  indian_vedic: {
    id: 'indian_vedic', label: 'Indian / Vedic numerology', status: 'profile-defined-engine-pending',
    calculation: ['birth number (day)', 'destiny number (full date)', 'name number (selected transliteration table)', 'planetary associations'],
    conventions: ['must identify the specific Indian numerology lineage and reduction rules', 'name transliteration table must be explicitly selected', 'planetary associations must be source-tagged'],
    verificationStatus: 'source-review-required',
    sources: [],
    warning: 'There is no single universally standardized Indian/Vedic numerology calculation profile. Do not calculate until a lineage and rule set are selected and documented.'
  },
  lo_shu: {
    id: 'lo_shu', label: 'Lo Shu', status: 'profile-defined-engine-pending',
    calculation: ['date digit grid', 'missing/repeated digits', 'grid pattern interpretation'],
    conventions: ['3x3 Lo Shu arrangement: 4-9-2 / 3-5-7 / 8-1-6', 'zero handling and date format must be explicit', 'interpretive schools must be separately versioned'],
    verificationStatus: 'source-reviewed-foundation-engine-pending',
    sources: [
      { title: 'Luo Shu: Ancient Chinese Magic Square on Linear Algebra', url: 'https://journals.sagepub.com/doi/full/10.1177/2158244015585828', role: 'academic context for Luo Shu and the 3x3 magic square' }
    ]
  },
  kabbalah: {
    id: 'kabbalah', label: 'Kabbalah / Hebrew Gematria', status: 'profile-defined-engine-pending',
    calculation: ['Hebrew-letter gematria', 'standard values', 'optional milui / mispar katan / atbash as distinct methods'],
    conventions: ['Hebrew source spelling required by default', 'English transliteration must never be silently converted', 'each gematria method is a separate selectable method'],
    verificationStatus: 'source-reviewed-foundation-engine-pending',
    sources: [
      { title: 'Gematria FAQ', url: 'https://www.chabad.org/library/article_cdo/aid/6664656/jewish/Gematria-FAQ.htm', role: 'letter values and named calculation methods' },
      { title: 'What Is Gematria?', url: 'https://www.chabad.org/library/article_cdo/aid/5541252/jewish/What-Is-Gematria.htm', role: 'Hebrew letter values and method distinctions' }
    ]
  },
  other_traditional: {
    id: 'other_traditional', label: 'Other traditional systems', status: 'extensible-catalogue-only',
    calculation: [],
    conventions: ['each tradition requires its own named profile, source record, locale/script rules, and review', 'no generic fallback calculator'],
    verificationStatus: 'not-yet-specified',
    sources: [],
    warning: 'A tradition must be named and its rules documented before ARYA can calculate or interpret it.'
  }
});

export function getNumerologyProfiles() {
  return Object.values(NUMEROLOGY_PROFILES);
}
